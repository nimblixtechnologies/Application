package com.hrsaas.backend.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class UpdateSalaryRequest {
    private List<SalaryComponentDto> components;
}
