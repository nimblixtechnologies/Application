package com.hrsaas.backend.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
public class ApplyLeaveRequest {
    private UUID leaveTypeId;
    private LocalDate startDate;
    private LocalDate endDate;
    private String reason;
}
