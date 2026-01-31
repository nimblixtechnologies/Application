package com.hrsaas.backend.service;

import com.hrsaas.backend.dto.AddEmployeeRequest;
import com.hrsaas.backend.dto.UpdateEmployeeRequest;
import com.hrsaas.backend.model.EmployeeProfile;
import com.hrsaas.backend.model.EmployeeProfileId;
import com.hrsaas.backend.model.User;
import com.hrsaas.backend.repository.EmployeeProfileRepository;
import com.hrsaas.backend.repository.UserRepository;
import com.hrsaas.backend.tenant.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.hrsaas.backend.exception.AppException;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final UserRepository userRepository;
    private final EmployeeProfileRepository profileRepository;

    @Transactional
    public User addEmployee(AddEmployeeRequest request) {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new AppException("Missing tenant", HttpStatus.UNAUTHORIZED);
        }
        Optional<User> existing = userRepository.findByEmail(request.getEmail());
        if (existing.isPresent()) {
            throw new AppException("Email exists", HttpStatus.CONFLICT, "EMPLOYEE_EMAIL_EXISTS");
        }
        User user = new User();
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setRole("EMPLOYEE");
        user.setIsActive(true);
        userRepository.save(user);

        EmployeeProfile profile = EmployeeProfile.of(user, tenantId);
        profile.setDepartment(request.getDepartment());
        profile.setDesignation(request.getDesignation());
        profile.setJoiningDate(request.getJoiningDate());
        if (request.getManagerId() != null) {
            Optional<User> mgr = userRepository.findById(request.getManagerId());
            profile.setManager(mgr.orElse(null));
        }
        profileRepository.save(profile);
        return user;
    }

    @Transactional
    public EmployeeProfile updateEmployee(UUID userId, UpdateEmployeeRequest request) {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new AppException("Missing tenant", HttpStatus.UNAUTHORIZED);
        }
        EmployeeProfileId id = new EmployeeProfileId();
        id.setUserId(userId);
        id.setTenantId(tenantId);
        EmployeeProfile profile = profileRepository.findById(id)
                .orElseThrow(() -> new AppException("Not found", HttpStatus.NOT_FOUND, "EMPLOYEE_NOT_FOUND"));
        if (request.getDepartment() != null) profile.setDepartment(request.getDepartment());
        if (request.getDesignation() != null) profile.setDesignation(request.getDesignation());
        if (request.getJoiningDate() != null) profile.setJoiningDate(request.getJoiningDate());
        if (request.getManagerId() != null) {
            Optional<User> mgr = userRepository.findById(request.getManagerId());
            profile.setManager(mgr.orElse(null));
        }
        return profileRepository.save(profile);
    }

    @Transactional
    public void deactivateEmployee(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException("Not found", HttpStatus.NOT_FOUND, "EMPLOYEE_NOT_FOUND"));
        user.setIsActive(false);
        userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public Set<String> listDepartments() {
        return profileRepository.findAll().stream()
                .map(EmployeeProfile::getDepartment)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    @Transactional(readOnly = true)
    public Set<String> listDesignations() {
        return profileRepository.findAll().stream()
                .map(EmployeeProfile::getDesignation)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }
}
