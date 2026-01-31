package com.hrsaas.backend.repository;

import com.hrsaas.backend.model.PayrollItem;
import com.hrsaas.backend.model.PayrollRun;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PayrollItemRepository extends JpaRepository<PayrollItem, UUID> {
    List<PayrollItem> findByRun_Id(UUID runId);
}
