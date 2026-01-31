package com.hrsaas.backend.service;

import com.hrsaas.backend.exception.AppException;
import com.hrsaas.backend.model.Payslip;
import com.hrsaas.backend.model.User;
import com.hrsaas.backend.repository.PayslipRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PayslipService {

    private final PayslipRepository payslipRepository;

    @Transactional(readOnly = true)
    public List<Payslip> myPayslips(User actor) {
        return payslipRepository.findByUser_IdOrderByYearDescMonthDesc(actor.getId());
    }

    @Transactional(readOnly = true)
    public Payslip getPayslip(User actor, UUID payslipId) {
        Payslip p = payslipRepository.findById(payslipId)
                .orElseThrow(() -> new AppException("Payslip not found", HttpStatus.NOT_FOUND, "PAYSLIP_NOT_FOUND"));
        if ("EMPLOYEE".equalsIgnoreCase(actor.getRole())) {
            if (!p.getUser().getId().equals(actor.getId())) {
                throw new AppException("Forbidden", HttpStatus.FORBIDDEN, "FORBIDDEN");
            }
        }
        return p;
    }

    @Transactional(readOnly = true)
    public List<Payslip> forRun(UUID runId) {
        return payslipRepository.findByRun_Id(runId);
    }
}
