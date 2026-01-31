package com.hrsaas.backend.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class ManagerUpdateRequest {
    private UUID managerId;
}
