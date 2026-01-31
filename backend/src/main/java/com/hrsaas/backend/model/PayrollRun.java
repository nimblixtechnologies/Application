package com.hrsaas.backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "payroll_runs")
@Getter
@Setter
public class PayrollRun extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private Integer month;

    @Column(nullable = false)
    private Integer year;

    @Column(nullable = false)
    private String status = "DRAFT"; // DRAFT, PROCESSING, APPROVED, PAID

    @Column(name = "total_payout")
    private BigDecimal totalPayout = BigDecimal.ZERO;

    @Column(name = "processed_at")
    private OffsetDateTime processedAt;

    @ManyToOne
    @JoinColumns({
            @JoinColumn(name = "approved_by", referencedColumnName = "id"),
            @JoinColumn(name = "tenant_id", referencedColumnName = "tenant_id", insertable = false, updatable = false)
    })
    private User approvedBy;
}
