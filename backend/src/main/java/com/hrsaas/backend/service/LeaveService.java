package com.hrsaas.backend.service;

import com.hrsaas.backend.dto.ApplyLeaveRequest;
import com.hrsaas.backend.dto.CreateLeaveTypeRequest;
import com.hrsaas.backend.dto.UpdateLeaveTypeRequest;
import com.hrsaas.backend.exception.AppException;
import com.hrsaas.backend.model.*;
import com.hrsaas.backend.repository.LeaveBalanceRepository;
import com.hrsaas.backend.repository.LeaveRequestRepository;
import com.hrsaas.backend.repository.LeaveTypeRepository;
import com.hrsaas.backend.repository.DailyAttendanceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LeaveService {

    private final LeaveTypeRepository leaveTypeRepository;
    private final LeaveRequestRepository leaveRequestRepository;
    private final LeaveBalanceRepository leaveBalanceRepository;
    private final DailyAttendanceRepository dailyAttendanceRepository;

    @Transactional
    public LeaveType createType(CreateLeaveTypeRequest req) {
        LeaveType type = new LeaveType();
        type.setName(req.getName());
        type.setAnnualQuota(req.getAnnualQuota());
        type.setIsPaid(req.getIsPaid());
        type.setCarryForwardLimit(req.getCarryForwardLimit());
        return leaveTypeRepository.save(type);
    }

    @Transactional
    public LeaveType updateType(UUID id, UpdateLeaveTypeRequest req) {
        LeaveType t = leaveTypeRepository.findById(id)
                .orElseThrow(() -> new AppException("Leave type not found", HttpStatus.NOT_FOUND, "LEAVE_TYPE_NOT_FOUND"));
        if (req.getName() != null) t.setName(req.getName());
        if (req.getAnnualQuota() != null) t.setAnnualQuota(req.getAnnualQuota());
        if (req.getIsPaid() != null) t.setIsPaid(req.getIsPaid());
        if (req.getCarryForwardLimit() != null) t.setCarryForwardLimit(req.getCarryForwardLimit());
        return leaveTypeRepository.save(t);
    }

    @Transactional(readOnly = true)
    public List<LeaveType> listTypes() {
        return leaveTypeRepository.findAll();
    }

    @Transactional
    public LeaveRequest apply(User actor, ApplyLeaveRequest req) {
        LeaveType type = leaveTypeRepository.findById(req.getLeaveTypeId())
                .orElseThrow(() -> new AppException("Leave type not found", HttpStatus.NOT_FOUND, "LEAVE_TYPE_NOT_FOUND"));
        LeaveRequest lr = new LeaveRequest();
        lr.setUser(actor);
        lr.setLeaveType(type);
        lr.setStartDate(req.getStartDate());
        lr.setEndDate(req.getEndDate());
        lr.setReason(req.getReason());
        lr.setStatus("PENDING");
        return leaveRequestRepository.save(lr);
    }

    @Transactional
    public LeaveRequest approve(UUID requestId, User approver) {
        LeaveRequest lr = leaveRequestRepository.findById(requestId)
                .orElseThrow(() -> new AppException("Leave request not found", HttpStatus.NOT_FOUND, "LEAVE_REQUEST_NOT_FOUND"));
        lr.setStatus("APPROVED");
        lr.setApprover(approver);
        leaveRequestRepository.save(lr);
        int days = (int) (lr.getEndDate().toEpochDay() - lr.getStartDate().toEpochDay()) + 1;
        int year = lr.getStartDate().getYear();

        LeaveBalance bal = leaveBalanceRepository
                .findByUser_IdAndLeaveType_IdAndYear(lr.getUser().getId(), lr.getLeaveType().getId(), year)
                .orElseGet(() -> {
                    LeaveBalance b = new LeaveBalance();
                    b.setUser(lr.getUser());
                    b.setLeaveType(lr.getLeaveType());
                    b.setYear(year);
                    BigDecimal quota = BigDecimal.valueOf(Optional.ofNullable(lr.getLeaveType().getAnnualQuota()).orElse(12));
                    b.setUsedCount(BigDecimal.ZERO);
                    b.setRemainingCount(quota);
                    return b;
                });
        BigDecimal used = bal.getUsedCount().add(BigDecimal.valueOf(days));
        BigDecimal remaining = bal.getRemainingCount().subtract(BigDecimal.valueOf(days));
        bal.setUsedCount(used);
        bal.setRemainingCount(remaining.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : remaining);
        leaveBalanceRepository.save(bal);

        LocalDate d = lr.getStartDate();
        while (!d.isAfter(lr.getEndDate())) {
            DailyAttendance daily = dailyAttendanceRepository.findByUser_IdAndDate(lr.getUser().getId(), d).orElse(null);
            if (daily == null) {
                daily = new DailyAttendance();
                daily.setUser(lr.getUser());
                daily.setDate(d);
            }
            daily.setStatus("LEAVE");
            daily.setFirstIn(null);
            daily.setLastOut(null);
            daily.setTotalHours(BigDecimal.ZERO);
            dailyAttendanceRepository.save(daily);
            d = d.plusDays(1);
        }
        return lr;
    }

    @Transactional
    public LeaveRequest reject(UUID requestId, User approver) {
        LeaveRequest lr = leaveRequestRepository.findById(requestId)
                .orElseThrow(() -> new AppException("Leave request not found", HttpStatus.NOT_FOUND, "LEAVE_REQUEST_NOT_FOUND"));
        lr.setStatus("REJECTED");
        lr.setApprover(approver);
        return leaveRequestRepository.save(lr);
    }

    @Transactional(readOnly = true)
    public List<LeaveBalance> balances(UUID userId, Integer year) {
        return leaveBalanceRepository.findByUser_IdAndYear(userId, year);
    }
}
