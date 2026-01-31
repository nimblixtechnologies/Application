package com.hrsaas.backend.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class SalaryComponentDto {
    private String name;
    private BigDecimal amount;
    private String type;
    private Boolean deduction;
}
