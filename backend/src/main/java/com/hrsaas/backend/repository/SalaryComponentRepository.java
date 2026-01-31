package com.hrsaas.backend.repository;

import com.hrsaas.backend.model.SalaryComponent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface SalaryComponentRepository extends JpaRepository<SalaryComponent, UUID> {
    List<SalaryComponent> findByStructure_Id(UUID structureId);
}
