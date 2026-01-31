package com.hrsaas.backend.repository;

import com.hrsaas.backend.model.SalaryStructure;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SalaryStructureRepository extends JpaRepository<SalaryStructure, UUID> {
    List<SalaryStructure> findByUser_IdOrderByEffectiveDateDesc(UUID userId);
    Optional<SalaryStructure> findTopByUser_IdOrderByEffectiveDateDesc(UUID userId);
}
