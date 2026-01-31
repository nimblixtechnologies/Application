package com.hrsaas.backend.service;

import com.hrsaas.backend.model.AuditLog;
import com.hrsaas.backend.model.User;
import com.hrsaas.backend.repository.AuditLogRepository;
import com.hrsaas.backend.tenant.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    @Transactional
    public void log(String action, User actor, String entityType, UUID entityId, String description, String metadataJson) {
        AuditLog log = new AuditLog();
        log.setAction(action);
        log.setActor(actor);
        log.setEntityType(entityType);
        log.setEntityId(entityId);
        log.setDescription(description);
        log.setMetadataJson(metadataJson);
        if (actor != null) {
            log.setTenantId(actor.getTenantId());
        } else {
            UUID t = TenantContext.getTenantId();
            if (t != null) log.setTenantId(t);
        }
        auditLogRepository.save(log);
    }
}
