package com.hrsaas.backend.service;

import com.hrsaas.backend.config.JwtService;
import com.hrsaas.backend.dto.AuthenticationRequest;
import com.hrsaas.backend.dto.AuthenticationResponse;
import com.hrsaas.backend.dto.RegisterRequest;
import com.hrsaas.backend.model.Tenant;
import com.hrsaas.backend.model.User;
import com.hrsaas.backend.repository.TenantRepository;
import com.hrsaas.backend.repository.UserRepository;
import com.hrsaas.backend.tenant.TenantContext;
import com.hrsaas.backend.service.onboarding.CompanyOnboardingService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final TenantRepository tenantRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final CompanyOnboardingService onboardingService;
    private final AuditService auditService;

    @Transactional
    public AuthenticationResponse register(RegisterRequest request) {
        // 1. Create Tenant
        Tenant tenant = new Tenant();
        tenant.setName(request.getCompanyName());
        tenant.setSubDomain(request.getSubdomain());
        tenant.setPlanType("FREE");
        Tenant savedTenant = tenantRepository.save(tenant);

        // 2. Set Context for Isolation
        TenantContext.setTenantId(savedTenant.getId());
        
        try {
            // 3. Create Admin User
            User user = new User();
            user.setFullName(request.getFullName());
            user.setEmail(request.getEmail());
            user.setPassword(passwordEncoder.encode(request.getPassword()));
            user.setRole("ADMIN");
            user.setTenantId(savedTenant.getId()); // Explicitly set

            userRepository.save(user);

            // 4. Setup Default Settings (Shifts, Leaves, etc.)
            onboardingService.setupDefaultSettings(savedTenant);

            String jwtToken = jwtService.generateToken(user);
            return AuthenticationResponse.builder()
                    .accessToken(jwtToken)
                    .build();
        } finally {
            TenantContext.clear();
        }
    }

    public AuthenticationResponse authenticate(AuthenticationRequest request) {
        // This authenticate method uses the AuthenticationProvider we configured.
        // It calls UserDetailsService.loadUserByUsername -> which finds user by Email.
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );
        
        // If we get here, user is authenticated.
        // We need to fetch the user object to generate token.
        // Note: We assume email is unique globally for MVP login convenience.
        // If not, we'd need to ask for TenantID in login request.
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow();
        
        String jwtToken = jwtService.generateToken(user);
        auditService.log("LOGIN", user, "USER", user.getId(), "Login success", null);
        return AuthenticationResponse.builder()
                .accessToken(jwtToken)
                .build();
    }
}
