package com.hrsaas.backend.service.onboarding;

import com.hrsaas.backend.model.LeaveType;
import com.hrsaas.backend.model.Tenant;
import com.hrsaas.backend.model.WorkShift;
import com.hrsaas.backend.repository.LeaveTypeRepository;
import com.hrsaas.backend.repository.WorkShiftRepository;
import com.hrsaas.backend.tenant.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;

@Service
@RequiredArgsConstructor
public class CompanyOnboardingService {

    private final WorkShiftRepository workShiftRepository;
    private final LeaveTypeRepository leaveTypeRepository;

    /**
     * Creates default configurations for a newly registered tenant.
     * Assumes TenantContext is already set to the new tenant.
     */
    @Transactional
    public void setupDefaultSettings(Tenant tenant) {
        // 1. Create Default General Shift (09:30 - 18:30)
        WorkShift generalShift = new WorkShift();
        generalShift.setName("General Shift");
        generalShift.setStartTime(LocalTime.of(9, 30));
        generalShift.setEndTime(LocalTime.of(18, 30));
        generalShift.setGracePeriodMins(15);
        // TenantID is auto-set by BaseEntity listener from TenantContext
        workShiftRepository.save(generalShift);

        // 2. Create Standard Leave Types
        createLeaveType("Casual Leave", 12, true);
        createLeaveType("Sick Leave", 10, true);
        createLeaveType("Earned Leave", 15, true);
        createLeaveType("Loss of Pay", 0, false);
    }

    private void createLeaveType(String name, int quota, boolean isPaid) {
        LeaveType leave = new LeaveType();
        leave.setName(name);
        leave.setAnnualQuota(quota);
        leave.setIsPaid(isPaid);
        leaveTypeRepository.save(leave);
    }
}
