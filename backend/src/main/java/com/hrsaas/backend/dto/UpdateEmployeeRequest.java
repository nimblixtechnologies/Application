package com.hrsaas.backend.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
public class UpdateEmployeeRequest {
    private String department;
    private String designation;
    private LocalDate joiningDate;
    private UUID managerId;
}
