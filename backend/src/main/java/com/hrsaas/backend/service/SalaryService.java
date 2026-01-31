package com.hrsaas.backend.service;

import com.hrsaas.backend.dto.AssignSalaryRequest;
import com.hrsaas.backend.dto.SalaryComponentDto;
import com.hrsaas.backend.dto.UpdateSalaryRequest;
import com.hrsaas.backend.exception.AppException;
import com.hrsaas.backend.model.SalaryComponent;
import com.hrsaas.backend.model.SalaryStructure;
import com.hrsaas.backend.model.User;
import com.hrsaas.backend.repository.SalaryComponentRepository;
import com.hrsaas.backend.repository.SalaryStructureRepository;
import com.hrsaas.backend.repository.UserRepository;
import com.hrsaas.backend.tenant.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SalaryService {

    private final SalaryStructureRepository structureRepository;
    private final SalaryComponentRepository componentRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;

    @Transactional
    public SalaryStructure assign(AssignSalaryRequest req) {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) throw new AppException("Missing tenant", HttpStatus.UNAUTHORIZED);

        User user = userRepository.findById(req.getUserId())
                .orElseThrow(() -> new AppException("User not found", HttpStatus.NOT_FOUND, "USER_NOT_FOUND"));

        SalaryStructure structure = new SalaryStructure();
        structure.setUser(user);
        structure.setEffectiveDate(req.getEffectiveDate());
        structure.setActive(true);
        structure = structureRepository.save(structure);

        for (SalaryComponentDto c : Optional.ofNullable(req.getComponents()).orElse(List.of())) {
            SalaryComponent sc = new SalaryComponent();
            sc.setStructure(structure);
            sc.setName(c.getName());
            sc.setAmount(c.getAmount());
            sc.setType(c.getType());
            sc.setDeduction(Boolean.TRUE.equals(c.getDeduction()));
            componentRepository.save(sc);
        }
        auditService.log("SALARY_ASSIGN", user, "SALARY_STRUCTURE", structure.getId(), "Assigned salary", "{\"components\":" + Optional.ofNullable(req.getComponents()).orElse(List.of()).size() + "}");
        return structure;
    }

    @Transactional
    public SalaryStructure update(UUID structureId, UpdateSalaryRequest req) {
        SalaryStructure structure = structureRepository.findById(structureId)
                .orElseThrow(() -> new AppException("Structure not found", HttpStatus.NOT_FOUND, "STRUCTURE_NOT_FOUND"));
        componentRepository.findByStructure_Id(structure.getId())
                .forEach(componentRepository::delete);
        for (SalaryComponentDto c : Optional.ofNullable(req.getComponents()).orElse(List.of())) {
            SalaryComponent sc = new SalaryComponent();
            sc.setStructure(structure);
            sc.setName(c.getName());
            sc.setAmount(c.getAmount());
            sc.setType(c.getType());
            sc.setDeduction(Boolean.TRUE.equals(c.getDeduction()));
            componentRepository.save(sc);
        }
        auditService.log("SALARY_UPDATE", null, "SALARY_STRUCTURE", structure.getId(), "Updated salary", "{\"components\":" + Optional.ofNullable(req.getComponents()).orElse(List.of()).size() + "}");
        return structure;
    }

    @Transactional(readOnly = true)
    public Optional<SalaryStructure> latestForUser(UUID userId) {
        return structureRepository.findTopByUser_IdOrderByEffectiveDateDesc(userId);
    }

    @Transactional(readOnly = true)
    public BigDecimal net(UUID structureId) {
        List<SalaryComponent> comps = componentRepository.findByStructure_Id(structureId);
        BigDecimal adds = comps.stream()
                .filter(c -> !Boolean.TRUE.equals(c.getDeduction()))
                .map(SalaryComponent::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal subs = comps.stream()
                .filter(c -> Boolean.TRUE.equals(c.getDeduction()))
                .map(SalaryComponent::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return adds.subtract(subs).setScale(2, RoundingMode.HALF_UP);
    }
}
