package com.hrsaas.backend.tenant;

import com.hrsaas.backend.model.Tenant;
import com.hrsaas.backend.model.User;
import com.hrsaas.backend.repository.TenantRepository;
import com.hrsaas.backend.repository.UserRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@SpringBootTest
@ActiveProfiles("test")
public class TenantIsolationTest {

    @Autowired
    private TenantRepository tenantRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    @Transactional
    public void testTenantIsolation() {
        // 1. Setup: Create 2 Tenants
        Tenant tenantA = new Tenant();
        tenantA.setName("Company A");
        tenantA = tenantRepository.save(tenantA);

        Tenant tenantB = new Tenant();
        tenantB.setName("Company B");
        tenantB = tenantRepository.save(tenantB);

        // 2. Create Users for Tenant A
        TenantContext.setTenantId(tenantA.getId());
        User userA1 = new User();
        userA1.setFullName("Alice");
        userA1.setEmail("alice@companya.com");
        userA1.setRole("EMPLOYEE");
        userRepository.save(userA1);
        TenantContext.clear(); // Clear context

        // 3. Create Users for Tenant B
        TenantContext.setTenantId(tenantB.getId());
        User userB1 = new User();
        userB1.setFullName("Bob");
        userB1.setEmail("bob@companyb.com");
        userB1.setRole("EMPLOYEE");
        userRepository.save(userB1);
        TenantContext.clear();

        // 4. Verify Isolation:
        // When logged in as Tenant A, I should ONLY see Alice.
        TenantContext.setTenantId(tenantA.getId());
        List<User> usersA = userRepository.findAll();
        Assertions.assertEquals(1, usersA.size());
        Assertions.assertEquals("Alice", usersA.get(0).getFullName());
        
        // When logged in as Tenant B, I should ONLY see Bob.
        TenantContext.setTenantId(tenantB.getId());
        List<User> usersB = userRepository.findAll();
        Assertions.assertEquals(1, usersB.size());
        Assertions.assertEquals("Bob", usersB.get(0).getFullName());
        
        TenantContext.clear();
    }
}
