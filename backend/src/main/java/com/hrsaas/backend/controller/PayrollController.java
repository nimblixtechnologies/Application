package com.hrsaas.backend.controller;

import com.hrsaas.backend.dto.ApiResponse;
import com.hrsaas.backend.dto.CreatePayrollRunRequest;
import com.hrsaas.backend.model.PayrollItem;
import com.hrsaas.backend.model.PayrollRun;
import com.hrsaas.backend.model.User;
import com.hrsaas.backend.service.PayrollService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/payroll")
@RequiredArgsConstructor
public class PayrollController {

    private final PayrollService payrollService;

    @PostMapping("/runs")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<ApiResponse<PayrollRun>> createRun(@RequestBody CreatePayrollRunRequest req) {
        return ResponseEntity.ok(ApiResponse.success(payrollService.createRun(req)));
    }

    @PostMapping("/runs/{id}/process")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<ApiResponse<PayrollRun>> process(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(payrollService.process(id)));
    }

    @PostMapping("/runs/{id}/lock")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<ApiResponse<PayrollRun>> lock(Authentication auth, @PathVariable UUID id) {
        User approver = (User) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(payrollService.lock(id, approver)));
    }

    @GetMapping("/runs")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<ApiResponse<List<PayrollRun>>> runs() {
        return ResponseEntity.ok(ApiResponse.success(payrollService.listRuns()));
    }

    @GetMapping("/runs/{id}/items")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<ApiResponse<List<PayrollItem>>> items(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(payrollService.items(id)));
    }
}
