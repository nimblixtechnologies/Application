package com.hrsaas.backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "leave_balances")
@Getter
@Setter
public class LeaveBalance extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumns({
            @JoinColumn(name = "user_id", referencedColumnName = "id"),
            @JoinColumn(name = "tenant_id", referencedColumnName = "tenant_id")
    })
    private User user;

    @ManyToOne
    @JoinColumns({
            @JoinColumn(name = "leave_type_id", referencedColumnName = "id"),
            @JoinColumn(name = "tenant_id", referencedColumnName = "tenant_id")
    })
    private LeaveType leaveType;

    @Column(name = "used_count")
    private BigDecimal usedCount = BigDecimal.ZERO;

    @Column(name = "remaining_count")
    private BigDecimal remainingCount = BigDecimal.ZERO;

    @Column(name = "year", nullable = false)
    private Integer year;
}
