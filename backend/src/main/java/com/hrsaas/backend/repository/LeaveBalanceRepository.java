package com.hrsaas.backend.repository;

import com.hrsaas.backend.model.LeaveBalance;
import com.hrsaas.backend.model.LeaveType;
import com.hrsaas.backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LeaveBalanceRepository extends JpaRepository<LeaveBalance, UUID> {
    Optional<LeaveBalance> findByUser_IdAndLeaveType_IdAndYear(UUID userId, UUID leaveTypeId, Integer year);
    List<LeaveBalance> findByUser_IdAndYear(UUID userId, Integer year);
}
