package com.hrsaas.backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.util.UUID;

/**
 * Tenant is the Root entity.
 * It DOES NOT extend BaseEntity because it doesn't have a tenant_id (it IS the tenant).
 */
@Entity
@Table(name = "tenants")
@Getter
@Setter
public class Tenant {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(name = "sub_domain", unique = true)
    private String subDomain;

    @Column(name = "plan_type")
    private String planType;

    @Column(name = "is_active")
    private Boolean isActive = true;
}
