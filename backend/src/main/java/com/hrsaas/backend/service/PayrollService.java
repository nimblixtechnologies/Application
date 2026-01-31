package com.hrsaas.backend.service;

import com.hrsaas.backend.dto.CreatePayrollRunRequest;
import com.hrsaas.backend.exception.AppException;
import com.hrsaas.backend.model.*;
import com.hrsaas.backend.repository.*;
import com.hrsaas.backend.tenant.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PayrollService {

    private final PayrollRunRepository runRepository;
    private final PayrollItemRepository itemRepository;
    private final UserRepository userRepository;
    private final DailyAttendanceRepository dailyAttendanceRepository;
    private final SalaryStructureRepository salaryStructureRepository;
    private final SalaryComponentRepository salaryComponentRepository;
    private final PayslipRepository payslipRepository;
    private final AuditService auditService;

    @Transactional
    public PayrollRun createRun(CreatePayrollRunRequest req) {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) throw new AppException("Missing tenant", HttpStatus.UNAUTHORIZED);
        Optional<PayrollRun> existing = runRepository.findByMonthAndYear(req.getMonth(), req.getYear());
        if (existing.isPresent()) {
            throw new AppException("Run exists", HttpStatus.CONFLICT, "PAYROLL_RUN_EXISTS");
        }
        PayrollRun run = new PayrollRun();
        run.setMonth(req.getMonth());
        run.setYear(req.getYear());
        run.setStatus("DRAFT");
        PayrollRun saved = runRepository.save(run);
        auditService.log("PAYROLL_RUN_CREATE", null, "PAYROLL_RUN", saved.getId(), "Created payroll run", null);
        return saved;
    }

    @Transactional
    public PayrollRun process(UUID runId) {
        PayrollRun run = runRepository.findById(runId)
                .orElseThrow(() -> new AppException("Run not found", HttpStatus.NOT_FOUND, "PAYROLL_RUN_NOT_FOUND"));
        if (!"DRAFT".equals(run.getStatus())) {
            throw new AppException("Run not in DRAFT", HttpStatus.CONFLICT, "RUN_NOT_DRAFT");
        }
        run.setStatus("PROCESSING");
        run.setProcessedAt(OffsetDateTime.now());
        runRepository.save(run);

        LocalDate start = LocalDate.of(run.getYear(), run.getMonth(), 1);
        LocalDate end = start.plusMonths(1).minusDays(1);

        BigDecimal totalPayout = BigDecimal.ZERO;
        List<User> users = userRepository.findAll();
        for (User user : users) {
            if (!Boolean.TRUE.equals(user.getIsActive())) continue;
            if (!"EMPLOYEE".equalsIgnoreCase(user.getRole())) continue;

            Optional<SalaryStructure> structureOpt = salaryStructureRepository.findTopByUser_IdOrderByEffectiveDateDesc(user.getId());
            if (structureOpt.isEmpty()) continue;
            SalaryStructure structure = structureOpt.get();
            List<SalaryComponent> comps = salaryComponentRepository.findByStructure_Id(structure.getId());
            BigDecimal adds = comps.stream()
                    .filter(c -> !Boolean.TRUE.equals(c.getDeduction()))
                    .map(SalaryComponent::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal subs = comps.stream()
                    .filter(c -> Boolean.TRUE.equals(c.getDeduction()))
                    .map(SalaryComponent::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            List<DailyAttendance> monthDays = dailyAttendanceRepository.findByUser_IdAndDateBetween(user.getId(), start, end);
            long presentDays = monthDays.stream().filter(d ->
                    "PRESENT".equals(d.getStatus()) || "WEEKLY_OFF".equals(d.getStatus()) || "HOLIDAY".equals(d.getStatus()) || "LEAVE".equals(d.getStatus())
            ).count();
            long lopDays = monthDays.stream().filter(d ->
                    "ABSENT".equals(d.getStatus())
            ).count();

            PayrollItem item = new PayrollItem();
            item.setRun(run);
            item.setUser(user);
            item.setGrossEarnings(adds.setScale(2, RoundingMode.HALF_UP));

            BigDecimal pfWage = comps.stream()
                    .filter(c -> "basic".equalsIgnoreCase(c.getName()) || "da".equalsIgnoreCase(c.getName()))
                    .map(SalaryComponent::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal pfBaseCapped = pfWage.min(BigDecimal.valueOf(15000));
            BigDecimal pf = pfBaseCapped.multiply(BigDecimal.valueOf(0.12)).setScale(2, RoundingMode.HALF_UP);

            BigDecimal pt;
            BigDecimal gross = adds;
            if (gross.compareTo(BigDecimal.valueOf(7500)) <= 0) {
                pt = BigDecimal.ZERO;
            } else if (gross.compareTo(BigDecimal.valueOf(10000)) <= 0) {
                pt = BigDecimal.valueOf(175);
            } else {
                pt = BigDecimal.valueOf(200);
            }

            BigDecimal esi = gross.compareTo(BigDecimal.valueOf(21000)) <= 0
                    ? gross.multiply(BigDecimal.valueOf(0.0075)).setScale(2, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;

            item.setPfDeducted(pf);
            item.setPtDeducted(pt);

            BigDecimal totalDeductions = subs.add(pf).add(pt).add(esi).setScale(2, RoundingMode.HALF_UP);
            item.setTotalDeductions(totalDeductions);
            item.setNetPay(adds.subtract(totalDeductions).setScale(2, RoundingMode.HALF_UP));
            item.setPayableDays(BigDecimal.valueOf(presentDays));
            item.setLopDays(BigDecimal.valueOf(lopDays));
            itemRepository.save(item);

            StringBuilder sb = new StringBuilder();
            sb.append("{\"components\":[");
            for (int i = 0; i < comps.size(); i++) {
                SalaryComponent c = comps.get(i);
                sb.append("{\"name\":\"").append(c.getName()).append("\",")
                  .append("\"amount\":").append(c.getAmount().toPlainString()).append(",")
                  .append("\"type\":\"").append(c.getType()).append("\",")
                  .append("\"deduction\":").append(Boolean.TRUE.equals(c.getDeduction())).append("}");
                if (i < comps.size() - 1) sb.append(",");
            }
            sb.append("],");
            sb.append("\"pf\":").append(pf.toPlainString()).append(",");
            sb.append("\"pt\":").append(pt.toPlainString()).append(",");
            sb.append("\"esi\":").append(esi.toPlainString()).append("}");

            Payslip payslip = new Payslip();
            payslip.setRun(run);
            payslip.setItem(item);
            payslip.setUser(user);
            payslip.setMonth(run.getMonth());
            payslip.setYear(run.getYear());
            payslip.setGross(item.getGrossEarnings());
            payslip.setTotalDeductions(item.getTotalDeductions());
            payslip.setNetPay(item.getNetPay());
            payslip.setPf(pf);
            payslip.setPt(pt);
            payslip.setEsi(esi);
            payslip.setPayableDays(item.getPayableDays());
            payslip.setLopDays(item.getLopDays());
            payslip.setBreakdownJson(sb.toString());
            payslip.setGeneratedAt(OffsetDateTime.now());
            payslipRepository.save(payslip);

            totalPayout = totalPayout.add(item.getNetPay());
        }

        run.setTotalPayout(totalPayout.setScale(2, RoundingMode.HALF_UP));
        run.setStatus("APPROVED");
        PayrollRun savedRun = runRepository.save(run);
        auditService.log("PAYROLL_RUN_PROCESS", null, "PAYROLL_RUN", savedRun.getId(), "Processed payroll run", "{\"totalPayout\":" + savedRun.getTotalPayout().toPlainString() + "}");
        return savedRun;
    }

    @Transactional
    public PayrollRun lock(UUID runId, User approver) {
        PayrollRun run = runRepository.findById(runId)
                .orElseThrow(() -> new AppException("Run not found", HttpStatus.NOT_FOUND, "PAYROLL_RUN_NOT_FOUND"));
        if (!"APPROVED".equals(run.getStatus())) {
            throw new AppException("Run must be APPROVED to lock", HttpStatus.CONFLICT, "RUN_NOT_APPROVED");
        }
        run.setApprovedBy(approver);
        // Lock by moving to PAID-ready status; no further modifications allowed
        run.setStatus("PAID");
        PayrollRun saved = runRepository.save(run);
        auditService.log("PAYROLL_RUN_LOCK", approver, "PAYROLL_RUN", saved.getId(), "Locked payroll run", null);
        return saved;
    }

    @Transactional(readOnly = true)
    public List<PayrollRun> listRuns() {
        return runRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<PayrollItem> items(UUID runId) {
        return itemRepository.findByRun_Id(runId);
    }
}
