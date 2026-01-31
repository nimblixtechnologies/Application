package com.hrsaas.backend.model;

import com.hrsaas.backend.tenant.TenantContext;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Filter;
import org.hibernate.annotations.FilterDef;
import org.hibernate.annotations.ParamDef;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Base Entity to enforce Multi-tenancy on all child entities.
 * - Adds 'tenant_id' column
 * - Defines Hibernate Filter 'tenantFilter' for read isolation
 * - Automatically sets 'tenant_id' on write
 */
@Getter
@Setter
@MappedSuperclass
@FilterDef(
    name = "tenantFilter",
    parameters = @ParamDef(name = "tenantId", type = UUID.class)
)
@Filter(
    name = "tenantFilter",
    condition = "tenant_id = :tenantId"
)
@EntityListeners(BaseEntity.TenantListener.class)
public abstract class BaseEntity implements Serializable {

    @Column(name = "tenant_id", nullable = false, updatable = false)
    private UUID tenantId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    public void onPrePersist() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        
        // Auto-set Tenant ID if missing
        if (this.tenantId == null) {
            UUID current = TenantContext.getTenantId();
            if (current != null) {
                this.tenantId = current;
            } else {
                throw new IllegalStateException("Cannot persist entity: No Tenant ID in context");
            }
        }
    }

    @PreUpdate
    public void onPreUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // Inner listener class if strictly needed, but @PrePersist on the class works fine
    public static class TenantListener {
        // Placeholder if we wanted external listener logic
    }
}
