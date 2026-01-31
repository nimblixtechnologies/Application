package com.hrsaas.backend.controller;

import com.hrsaas.backend.dto.ApiResponse;
import com.hrsaas.backend.model.Payslip;
import com.hrsaas.backend.model.User;
import com.hrsaas.backend.service.PayslipService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/payslips")
@RequiredArgsConstructor
public class PayslipController {

    private final PayslipService payslipService;

    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('ADMIN','HR','EMPLOYEE')")
    public ResponseEntity<ApiResponse<List<Payslip>>> myPayslips(Authentication auth) {
        User actor = (User) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(payslipService.myPayslips(actor)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','HR','EMPLOYEE')")
    public ResponseEntity<ApiResponse<Payslip>> get(Authentication auth, @PathVariable UUID id) {
        User actor = (User) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(payslipService.getPayslip(actor, id)));
    }

    @GetMapping("/run/{runId}")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<ApiResponse<List<Payslip>>> forRun(@PathVariable UUID runId) {
        return ResponseEntity.ok(ApiResponse.success(payslipService.forRun(runId)));
    }
}
