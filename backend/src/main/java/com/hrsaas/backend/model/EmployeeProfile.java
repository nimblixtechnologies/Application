package com.hrsaas.backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Filter;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "employee_profiles")
@Getter
@Setter
@Filter(name = "tenantFilter", condition = "tenant_id = :tenantId")
public class EmployeeProfile {

    @EmbeddedId
    private EmployeeProfileId id;

    @OneToOne
    @MapsId("userId")
    @JoinColumns({
            @JoinColumn(name = "user_id", referencedColumnName = "id"),
            @JoinColumn(name = "tenant_id", referencedColumnName = "tenant_id")
    })
    private User user;

    @Column(name = "department")
    private String department;

    @Column(name = "designation")
    private String designation;

    @Column(name = "joining_date")
    private LocalDate joiningDate;

    @ManyToOne
    @JoinColumns({
            @JoinColumn(name = "manager_id", referencedColumnName = "id"),
            @JoinColumn(name = "tenant_id", referencedColumnName = "tenant_id", insertable = false, updatable = false)
    })
    private User manager;

    @Column(name = "bank_account_no")
    private String bankAccountNo;

    @Column(name = "ifsc_code")
    private String ifscCode;

    @Column(name = "pan_number")
    private String panNumber;

    @Column(name = "aadhar_number")
    private String aadharNumber;

    @Column(name = "uan_number")
    private String uanNumber;

    public static EmployeeProfile of(User user, UUID tenantId) {
        EmployeeProfile p = new EmployeeProfile();
        EmployeeProfileId id = new EmployeeProfileId();
        id.setUserId(user.getId());
        id.setTenantId(tenantId);
        p.setId(id);
        p.setUser(user);
        return p;
    }
}
