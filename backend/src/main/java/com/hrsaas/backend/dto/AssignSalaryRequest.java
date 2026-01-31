package com.hrsaas.backend.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
public class AssignSalaryRequest {
    private UUID userId;
    private LocalDate effectiveDate;
    private List<SalaryComponentDto> components;
}
