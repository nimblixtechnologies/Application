package com.hrsaas.backend.repository;

import com.hrsaas.backend.model.EmployeeProfile;
import com.hrsaas.backend.model.EmployeeProfileId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface EmployeeProfileRepository extends JpaRepository<EmployeeProfile, EmployeeProfileId> {
    List<EmployeeProfile> findByDepartment(String department);
    List<EmployeeProfile> findByDesignation(String designation);
    List<EmployeeProfile> findByIdUserId(UUID userId);
}
