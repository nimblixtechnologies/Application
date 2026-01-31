package com.hrsaas.backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Filter;

import java.time.OffsetDateTime;

@Entity
@Table(name = "attendance_logs")
@Getter
@Setter
@Filter(name = "tenantFilter", condition = "tenant_id = :tenantId")
public class AttendanceLog extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private java.util.UUID id;

    @ManyToOne
    @JoinColumns({
            @JoinColumn(name = "user_id", referencedColumnName = "id"),
            @JoinColumn(name = "tenant_id", referencedColumnName = "tenant_id")
    })
    private User user;

    @Column(name = "punch_time", nullable = false)
    private OffsetDateTime punchTime;

    @Column(name = "type", nullable = false)
    private String type; // CLOCK_IN or CLOCK_OUT

    @Column(name = "latitude")
    private java.math.BigDecimal latitude;

    @Column(name = "longitude")
    private java.math.BigDecimal longitude;

    @Column(name = "device_id")
    private String deviceId;

    @Column(name = "selfie_url")
    private String selfieUrl;

    @Column(name = "is_verified")
    private Boolean isVerified = Boolean.FALSE;

    @Column(name = "verification_method")
    private String verificationMethod; // GPS, MANUAL, WIFI

    @Column(name = "rejection_reason")
    private String rejectionReason;
}
