package com.hrsaas.backend.repository;

import com.hrsaas.backend.model.Payslip;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PayslipRepository extends JpaRepository<Payslip, UUID> {
    List<Payslip> findByUser_IdOrderByYearDescMonthDesc(UUID userId);
    List<Payslip> findByRun_Id(UUID runId);
}
