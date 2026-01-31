package com.hrsaas.backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "payroll_items")
@Getter
@Setter
public class PayrollItem extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumns({
            @JoinColumn(name = "payroll_run_id", referencedColumnName = "id"),
            @JoinColumn(name = "tenant_id", referencedColumnName = "tenant_id")
    })
    private PayrollRun run;

    @ManyToOne
    @JoinColumns({
            @JoinColumn(name = "user_id", referencedColumnName = "id"),
            @JoinColumn(name = "tenant_id", referencedColumnName = "tenant_id")
    })
    private User user;

    @Column(name = "payable_days")
    private BigDecimal payableDays;

    @Column(name = "lop_days")
    private BigDecimal lopDays;

    @Column(name = "gross_earnings")
    private BigDecimal grossEarnings;

    @Column(name = "pf_deducted")
    private BigDecimal pfDeducted;

    @Column(name = "pt_deducted")
    private BigDecimal ptDeducted;

    @Column(name = "total_deductions")
    private BigDecimal totalDeductions;

    @Column(name = "net_pay")
    private BigDecimal netPay;

    @Column(name = "status")
    private String status = "GENERATED"; // GENERATED, PAID, FAILED
}
