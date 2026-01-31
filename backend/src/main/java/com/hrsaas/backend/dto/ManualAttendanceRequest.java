package com.hrsaas.backend.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
public class ManualAttendanceRequest {
    private UUID userId;
    private LocalDate date;
    private OffsetDateTime firstIn;
    private OffsetDateTime lastOut;
    private String status; // PRESENT, ABSENT, HALF_DAY, WEEKLY_OFF, HOLIDAY, LEAVE
}
