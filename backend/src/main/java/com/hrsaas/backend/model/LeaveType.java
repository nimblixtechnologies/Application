package com.hrsaas.backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "leave_types")
@Getter
@Setter
public class LeaveType extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable = false)
    private String name;
    @Column(name = "annual_quota")
    private Integer annualQuota = 12;
    @Column(name = "is_paid")
    private Boolean isPaid = Boolean.TRUE;
    @Column(name = "carry_forward_limit")
    private Integer carryForwardLimit = 0;
}
