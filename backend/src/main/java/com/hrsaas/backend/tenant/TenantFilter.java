package com.hrsaas.backend.tenant;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.core.annotation.Order;
import org.springframework.core.Ordered;

import java.io.IOException;
import java.util.UUID;

/**
 * Filter to extract Tenant ID from the request header.
 * In a real app, this would extract it from the JWT Token.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class TenantFilter implements Filter {

    private static final String TENANT_HEADER = "X-Tenant-ID";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest req = (HttpServletRequest) request;
        String tenantHeader = req.getHeader(TENANT_HEADER);

        try {
            if (tenantHeader != null && !tenantHeader.isBlank()) {
                // In Prod: Validate if this UUID actually exists in 'tenants' table
                // For MVP: We trust the Auth layer (not implemented yet) to provide valid IDs
                TenantContext.setTenantId(UUID.fromString(tenantHeader));
            } else {
                // If no tenant header, we might be in a public endpoint or super-admin context
                // Or we should throw 401. For now, we leave it empty.
            }
            chain.doFilter(request, response);
        } finally {
            // Always clear to prevent memory leaks in thread pooling
            TenantContext.clear();
        }
    }
}
