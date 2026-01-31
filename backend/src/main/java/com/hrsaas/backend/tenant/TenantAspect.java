package com.hrsaas.backend.tenant;

import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.hibernate.Session;
import org.springframework.stereotype.Component;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.UUID;

/**
 * Aspect to enable the Hibernate Tenant Filter on every DB session.
 * This ensures that 'SELECT *' queries automatically get 'WHERE tenant_id = ?' appended.
 */
@Aspect
@Component
public class TenantAspect {

    @PersistenceContext
    private EntityManager entityManager;

    // Run before any Repository method execution
    @Before("execution(* com.hrsaas.backend..repository..*(..))")
    public void enableTenantFilter() {
        UUID tenantId = TenantContext.getTenantId();
        
        // Only enable filter if we have a valid tenant context
        if (tenantId != null) {
            Session session = entityManager.unwrap(Session.class);
            session.enableFilter("tenantFilter")
                   .setParameter("tenantId", tenantId);
        }
    }
}
