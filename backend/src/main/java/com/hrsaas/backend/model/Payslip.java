package com.hrsaas.backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "payslips")
@Getter
@Setter
public class Payslip extends BaseEntity {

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
            @JoinColumn(name = "payroll_item_id", referencedColumnName = "id"),
            @JoinColumn(name = "tenant_id", referencedColumnName = "tenant_id")
    })
    private PayrollItem item;

    @ManyToOne
    @JoinColumns({
            @JoinColumn(name = "user_id", referencedColumnName = "id"),
            @JoinColumn(name = "tenant_id", referencedColumnName = "tenant_id")
    })
    private User user;

    @Column(nullable = false)
    private Integer month;

    @Column(nullable = false)
    private Integer year;

    @Column(name = "gross")
    private BigDecimal gross;

    @Column(name = "total_deductions")
    private BigDecimal totalDeductions;

    @Column(name = "net_pay")
    private BigDecimal netPay;

    @Column(name = "pf")
    private BigDecimal pf;

    @Column(name = "pt")
    private BigDecimal pt;

    @Column(name = "esi")
    private BigDecimal esi;

    @Column(name = "payable_days")
    private BigDecimal payableDays;

    @Column(name = "lop_days")
    private BigDecimal lopDays;

    @Column(name = "breakdown_json", columnDefinition = "TEXT")
    private String breakdownJson;

    @Column(name = "generated_at")
    private OffsetDateTime generatedAt;
}
