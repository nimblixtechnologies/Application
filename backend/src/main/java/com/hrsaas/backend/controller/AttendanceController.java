package com.hrsaas.backend.controller;

import com.hrsaas.backend.dto.ApiResponse;
import com.hrsaas.backend.dto.ClockRequest;
import com.hrsaas.backend.dto.ManualAttendanceRequest;
import com.hrsaas.backend.model.DailyAttendance;
import com.hrsaas.backend.model.User;
import com.hrsaas.backend.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;

    @PostMapping("/clock-in")
    @PreAuthorize("hasAnyRole('ADMIN','HR','EMPLOYEE')")
    public ResponseEntity<ApiResponse<Object>> clockIn(Authentication auth, @RequestBody(required = false) ClockRequest req) {
        User actor = (User) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(attendanceService.clockIn(actor, req)));
    }

    @PostMapping("/clock-out")
    @PreAuthorize("hasAnyRole('ADMIN','HR','EMPLOYEE')")
    public ResponseEntity<ApiResponse<Object>> clockOut(Authentication auth, @RequestBody(required = false) ClockRequest req) {
        User actor = (User) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(attendanceService.clockOut(actor, req)));
    }

    @PostMapping("/manual")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<ApiResponse<DailyAttendance>> manual(@RequestBody ManualAttendanceRequest req) {
        return ResponseEntity.ok(ApiResponse.success(attendanceService.manualEntry(req)));
    }

    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('ADMIN','HR','EMPLOYEE')")
    public ResponseEntity<ApiResponse<List<DailyAttendance>>> summary(
            Authentication auth,
            @RequestParam int month,
            @RequestParam int year,
            @RequestParam(required = false) UUID userId
    ) {
        User actor = (User) auth.getPrincipal();
        UUID targetUser = userId != null ? userId : actor.getId();
        return ResponseEntity.ok(ApiResponse.success(attendanceService.monthlySummary(targetUser, month, year)));
    }
}
