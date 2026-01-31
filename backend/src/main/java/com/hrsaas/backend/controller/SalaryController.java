package com.hrsaas.backend.controller;

import com.hrsaas.backend.dto.ApiResponse;
import com.hrsaas.backend.dto.AssignSalaryRequest;
import com.hrsaas.backend.dto.UpdateSalaryRequest;
import com.hrsaas.backend.model.SalaryStructure;
import com.hrsaas.backend.model.User;
import com.hrsaas.backend.service.SalaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequestMapping("/salary")
@RequiredArgsConstructor
public class SalaryController {

    private final SalaryService salaryService;

    @PostMapping("/structure")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<ApiResponse<SalaryStructure>> assign(@RequestBody AssignSalaryRequest req) {
        return ResponseEntity.ok(ApiResponse.success(salaryService.assign(req)));
    }

    @PutMapping("/structure/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<ApiResponse<SalaryStructure>> update(@PathVariable UUID id, @RequestBody UpdateSalaryRequest req) {
        return ResponseEntity.ok(ApiResponse.success(salaryService.update(id, req)));
    }

    @GetMapping("/structure/me")
    @PreAuthorize("hasAnyRole('ADMIN','HR','EMPLOYEE')")
    public ResponseEntity<ApiResponse<SalaryStructure>> myStructure(Authentication auth) {
        User actor = (User) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(salaryService.latestForUser(actor.getId()).orElse(null)));
    }

    @GetMapping("/structure/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<ApiResponse<SalaryStructure>> structureForUser(@PathVariable UUID userId) {
        return ResponseEntity.ok(ApiResponse.success(salaryService.latestForUser(userId).orElse(null)));
    }

    @GetMapping("/structure/{id}/net")
    @PreAuthorize("hasAnyRole('ADMIN','HR','EMPLOYEE')")
    public ResponseEntity<ApiResponse<BigDecimal>> net(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(salaryService.net(id)));
    }
}
