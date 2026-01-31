package com.hrsaas.backend.repository;

import com.hrsaas.backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
    // Standard JPA methods. 
    // The @Before Aspect will automatically append "WHERE tenant_id = ?" to these queries.
    Optional<User> findByEmail(String email);
}
