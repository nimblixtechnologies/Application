package com.hrsaas.backend.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreatePayrollRunRequest {
    private Integer month;
    private Integer year;
}
