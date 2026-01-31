package com.hrsaas.backend.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class ClockRequest {
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String deviceId;
    private String selfieUrl;
}
