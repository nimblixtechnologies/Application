package com.hrsaas.backend.controller;

import com.hrsaas.backend.dto.AddEmployeeRequest;
import com.hrsaas.backend.dto.ApiResponse;
import com.hrsaas.backend.dto.UpdateEmployeeRequest;
import com.hrsaas.backend.model.EmployeeProfile;
import com.hrsaas.backend.model.User;
import com.hrsaas.backend.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    @PostMapping
    public ResponseEntity<ApiResponse<User>> add(@RequestBody AddEmployeeRequest request) {
        User user = employeeService.addEmployee(request);
        return ResponseEntity.ok(ApiResponse.success(user));
    }

    @PutMapping("/{userId}")
    public ResponseEntity<ApiResponse<EmployeeProfile>> update(
            @PathVariable UUID userId,
            @RequestBody UpdateEmployeeRequest request
    ) {
        EmployeeProfile profile = employeeService.updateEmployee(userId, request);
        return ResponseEntity.ok(ApiResponse.success(profile));
    }

    @PostMapping("/{userId}/deactivate")
    public ResponseEntity<ApiResponse<String>> deactivate(@PathVariable UUID userId) {
        employeeService.deactivateEmployee(userId);
        return ResponseEntity.ok(ApiResponse.success("DEACTIVATED"));
    }

    @GetMapping("/departments")
    public ResponseEntity<ApiResponse<Set<String>>> departments() {
        return ResponseEntity.ok(ApiResponse.success(employeeService.listDepartments()));
    }

    @GetMapping("/designations")
    public ResponseEntity<ApiResponse<Set<String>>> designations() {
        return ResponseEntity.ok(ApiResponse.success(employeeService.listDesignations()));
    }
}
