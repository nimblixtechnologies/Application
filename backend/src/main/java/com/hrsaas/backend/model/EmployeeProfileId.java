package com.hrsaas.backend.model;

import jakarta.persistence.Embeddable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.UUID;

@Embeddable
@Getter
@Setter
@EqualsAndHashCode
public class EmployeeProfileId implements Serializable {
    private UUID userId;
    private UUID tenantId;
}
