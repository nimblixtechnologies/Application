package com.hrsaas.backend.controller;

import com.hrsaas.backend.dto.ApiResponse;
import com.hrsaas.backend.dto.ApplyLeaveRequest;
import com.hrsaas.backend.dto.CreateLeaveTypeRequest;
import com.hrsaas.backend.dto.UpdateLeaveTypeRequest;
import com.hrsaas.backend.model.LeaveBalance;
import com.hrsaas.backend.model.LeaveRequest;
import com.hrsaas.backend.model.LeaveType;
import com.hrsaas.backend.model.User;
import com.hrsaas.backend.service.LeaveService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/leave")
@RequiredArgsConstructor
public class LeaveController {

    private final LeaveService leaveService;

    @PostMapping("/types")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<ApiResponse<LeaveType>> createType(@RequestBody CreateLeaveTypeRequest req) {
        return ResponseEntity.ok(ApiResponse.success(leaveService.createType(req)));
    }

    @PutMapping("/types/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<ApiResponse<LeaveType>> updateType(@PathVariable UUID id, @RequestBody UpdateLeaveTypeRequest req) {
        return ResponseEntity.ok(ApiResponse.success(leaveService.updateType(id, req)));
    }

    @GetMapping("/types")
    @PreAuthorize("hasAnyRole('ADMIN','HR','EMPLOYEE')")
    public ResponseEntity<ApiResponse<List<LeaveType>>> listTypes() {
        return ResponseEntity.ok(ApiResponse.success(leaveService.listTypes()));
    }

    @PostMapping("/apply")
    @PreAuthorize("hasAnyRole('ADMIN','HR','EMPLOYEE')")
    public ResponseEntity<ApiResponse<LeaveRequest>> apply(Authentication auth, @RequestBody ApplyLeaveRequest req) {
        User actor = (User) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(leaveService.apply(actor, req)));
    }

    @PostMapping("/requests/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<ApiResponse<LeaveRequest>> approve(Authentication auth, @PathVariable UUID id) {
        User approver = (User) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(leaveService.approve(id, approver)));
    }

    @PostMapping("/requests/{id}/reject")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<ApiResponse<LeaveRequest>> reject(Authentication auth, @PathVariable UUID id) {
        User approver = (User) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(leaveService.reject(id, approver)));
    }

    @GetMapping("/balances")
    @PreAuthorize("hasAnyRole('ADMIN','HR','EMPLOYEE')")
    public ResponseEntity<ApiResponse<List<LeaveBalance>>> balances(
            Authentication auth,
            @RequestParam Integer year,
            @RequestParam(required = false) UUID userId
    ) {
        User actor = (User) auth.getPrincipal();
        UUID target = userId != null ? userId : actor.getId();
        return ResponseEntity.ok(ApiResponse.success(leaveService.balances(target, year)));
    }
}
