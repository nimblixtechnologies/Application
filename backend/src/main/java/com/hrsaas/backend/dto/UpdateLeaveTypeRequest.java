package com.hrsaas.backend.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateLeaveTypeRequest {
    private String name;
    private Integer annualQuota;
    private Boolean isPaid;
    private Integer carryForwardLimit;
}
