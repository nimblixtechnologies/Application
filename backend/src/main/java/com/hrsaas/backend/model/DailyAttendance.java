package com.hrsaas.backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Filter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "daily_attendance")
@Getter
@Setter
@Filter(name = "tenantFilter", condition = "tenant_id = :tenantId")
public class DailyAttendance extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private java.util.UUID id;

    @ManyToOne
    @JoinColumns({
            @JoinColumn(name = "user_id", referencedColumnName = "id"),
            @JoinColumn(name = "tenant_id", referencedColumnName = "tenant_id")
    })
    private User user;

    @Column(name = "date", nullable = false)
    private LocalDate date;

    @Column(name = "first_in")
    private OffsetDateTime firstIn;

    @Column(name = "last_out")
    private OffsetDateTime lastOut;

    @Column(name = "total_hours")
    private BigDecimal totalHours = BigDecimal.ZERO;

    @Column(name = "status")
    private String status; // PRESENT, ABSENT, HALF_DAY, WEEKLY_OFF, HOLIDAY, LEAVE

    @Column(name = "is_late")
    private Boolean isLate = Boolean.FALSE;

    @Column(name = "late_minutes")
    private Integer lateMinutes = 0;
}
