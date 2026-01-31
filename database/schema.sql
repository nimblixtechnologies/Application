-- Enable UUID extension
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- =================================================================================
-- 1. SAAS CORE (Multi-tenancy & Auth)
-- =================================================================================

-- Tenants: The Companies using the SaaS
CREATE TABLE tenants (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(255) NOT NULL,
    sub_domain VARCHAR(100) UNIQUE, -- e.g., company.hrsaas.com
    plan_type VARCHAR(50) DEFAULT 'FREE', -- FREE, PRO, ENTERPRISE
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- Users: Employees and Admins
CREATE TABLE users (
    id UUID DEFAULT uuid_generate_v4(),
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    
    -- Auth Credentials
    phone_number VARCHAR(20), -- Primary for Blue-collar
    email VARCHAR(255),       -- Primary for Admin/White-collar
    password_hash VARCHAR(255), -- Nullable if using OTP only
    
    -- Profile
    full_name VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (role IN ('SUPER_ADMIN', 'HR_ADMIN', 'MANAGER', 'EMPLOYEE')),
    is_active BOOLEAN DEFAULT TRUE,
    
    -- Metadata
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    -- Composite Primary Key for Multi-tenancy efficiency
    PRIMARY KEY (id, tenant_id),
    
    -- Constraints
    CONSTRAINT uq_users_phone_tenant UNIQUE (phone_number, tenant_id),
    CONSTRAINT uq_users_email_tenant UNIQUE (email, tenant_id)
);

-- Index for fast Auth lookups
CREATE INDEX idx_users_phone ON users(phone_number);
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_tenant ON users(tenant_id);

-- =================================================================================
-- 2. CORE HR (Employee Details)
-- =================================================================================

CREATE TABLE employee_profiles (
    user_id UUID NOT NULL,
    tenant_id UUID NOT NULL,
    
    department VARCHAR(100),
    designation VARCHAR(100),
    joining_date DATE,
    manager_id UUID, -- Reports to
    
    -- Banking & Statutory
    bank_account_no VARCHAR(50),
    ifsc_code VARCHAR(20),
    pan_number VARCHAR(20),
    aadhar_number VARCHAR(20),
    uan_number VARCHAR(20), -- PF
    
    PRIMARY KEY (user_id, tenant_id),
    FOREIGN KEY (user_id, tenant_id) REFERENCES users(id, tenant_id) ON DELETE CASCADE,
    FOREIGN KEY (manager_id, tenant_id) REFERENCES users(id, tenant_id)
);

-- =================================================================================
-- 3. SMART ATTENDANCE MODULE
-- =================================================================================

-- Office Locations (Geofencing)
CREATE TABLE office_locations (
    id UUID DEFAULT uuid_generate_v4(),
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    
    name VARCHAR(100) NOT NULL, -- e.g. "Mumbai HQ"
    latitude DECIMAL(10, 8) NOT NULL,
    longitude DECIMAL(11, 8) NOT NULL,
    radius_meters INTEGER DEFAULT 100,
    
    is_active BOOLEAN DEFAULT TRUE,
    
    PRIMARY KEY (id, tenant_id)
);

-- Work Shifts
CREATE TABLE work_shifts (
    id UUID DEFAULT uuid_generate_v4(),
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    
    name VARCHAR(100) NOT NULL, -- e.g. "General Shift"
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    grace_period_mins INTEGER DEFAULT 15,
    
    PRIMARY KEY (id, tenant_id)
);

-- Attendance Logs (Raw Punches)
-- High volume table, partitioned by time usually, but keeping simple for MVP
CREATE TABLE attendance_logs (
    id UUID DEFAULT uuid_generate_v4(),
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    user_id UUID NOT NULL,
    
    punch_time TIMESTAMP WITH TIME ZONE NOT NULL,
    type VARCHAR(10) CHECK (type IN ('CLOCK_IN', 'CLOCK_OUT')),
    
    -- Location Evidence
    latitude DECIMAL(10, 8),
    longitude DECIMAL(11, 8),
    device_id VARCHAR(100),
    selfie_url TEXT,
    
    -- Verification
    is_verified BOOLEAN DEFAULT FALSE, -- True if within geofence
    verification_method VARCHAR(20) DEFAULT 'GPS', -- GPS, MANUAL, WIFI
    rejection_reason TEXT,
    
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    
    PRIMARY KEY (id, tenant_id),
    FOREIGN KEY (user_id, tenant_id) REFERENCES users(id, tenant_id)
);

CREATE INDEX idx_attendance_user_date ON attendance_logs(user_id, punch_time);
CREATE INDEX idx_attendance_tenant_date ON attendance_logs(tenant_id, punch_time);

-- Daily Summary (Aggregated View for Payroll)
CREATE TABLE daily_attendance (
    id UUID DEFAULT uuid_generate_v4(),
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    user_id UUID NOT NULL,
    
    date DATE NOT NULL,
    shift_id UUID,
    
    first_in TIMESTAMP WITH TIME ZONE,
    last_out TIMESTAMP WITH TIME ZONE,
    total_hours DECIMAL(5, 2) DEFAULT 0,
    
    status VARCHAR(20) CHECK (status IN ('PRESENT', 'ABSENT', 'HALF_DAY', 'WEEKLY_OFF', 'HOLIDAY', 'LEAVE')),
    
    is_late BOOLEAN DEFAULT FALSE,
    late_minutes INTEGER DEFAULT 0,
    
    PRIMARY KEY (id, tenant_id),
    FOREIGN KEY (user_id, tenant_id) REFERENCES users(id, tenant_id),
    FOREIGN KEY (shift_id, tenant_id) REFERENCES work_shifts(id, tenant_id),
    
    CONSTRAINT uq_daily_attendance UNIQUE (user_id, date, tenant_id)
);

CREATE INDEX idx_daily_attendance_month ON daily_attendance(tenant_id, date);

-- =================================================================================
-- 4. LEAVE MANAGEMENT
-- =================================================================================

CREATE TABLE leave_types (
    id UUID DEFAULT uuid_generate_v4(),
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    
    name VARCHAR(50) NOT NULL, -- Sick, Casual, Earned
    annual_quota INTEGER DEFAULT 12,
    is_paid BOOLEAN DEFAULT TRUE,
    carry_forward_limit INTEGER DEFAULT 0,
    
    PRIMARY KEY (id, tenant_id)
);

CREATE TABLE leave_requests (
    id UUID DEFAULT uuid_generate_v4(),
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    user_id UUID NOT NULL,
    
    leave_type_id UUID NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    reason TEXT,
    
    status VARCHAR(20) DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED', 'CANCELLED')),
    approver_id UUID, -- Manager who approved
    
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    
    PRIMARY KEY (id, tenant_id),
    FOREIGN KEY (user_id, tenant_id) REFERENCES users(id, tenant_id),
    FOREIGN KEY (leave_type_id, tenant_id) REFERENCES leave_types(id, tenant_id),
    FOREIGN KEY (approver_id, tenant_id) REFERENCES users(id, tenant_id)
);

CREATE INDEX idx_leave_requests_user ON leave_requests(user_id, start_date);
CREATE INDEX idx_leave_requests_tenant_status ON leave_requests(tenant_id, status);

CREATE TABLE leave_balances (
    id UUID DEFAULT uuid_generate_v4(),
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    user_id UUID NOT NULL,
    leave_type_id UUID NOT NULL,
    
    used_count DECIMAL(5, 2) DEFAULT 0,
    remaining_count DECIMAL(5, 2) DEFAULT 0,
    year INTEGER NOT NULL,
    
    PRIMARY KEY (id, tenant_id),
    FOREIGN KEY (user_id, tenant_id) REFERENCES users(id, tenant_id),
    FOREIGN KEY (leave_type_id, tenant_id) REFERENCES leave_types(id, tenant_id),
    
    CONSTRAINT uq_leave_balance UNIQUE (user_id, leave_type_id, year, tenant_id)
);

-- =================================================================================
-- 5. PAYROLL ENGINE
-- =================================================================================

-- Salary Structure Template
CREATE TABLE salary_structures (
    id UUID DEFAULT uuid_generate_v4(),
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    user_id UUID NOT NULL,
    
    basic_salary DECIMAL(12, 2) DEFAULT 0,
    hra DECIMAL(12, 2) DEFAULT 0,
    special_allowance DECIMAL(12, 2) DEFAULT 0,
    
    -- Deductions
    pf_deduction DECIMAL(12, 2) DEFAULT 0,
    pt_deduction DECIMAL(12, 2) DEFAULT 0, -- Professional Tax
    
    net_salary DECIMAL(12, 2) GENERATED ALWAYS AS (basic_salary + hra + special_allowance - pf_deduction - pt_deduction) STORED,
    
    effective_date DATE NOT NULL,
    
    PRIMARY KEY (id, tenant_id),
    FOREIGN KEY (user_id, tenant_id) REFERENCES users(id, tenant_id)
);

-- Payroll Runs (Monthly Batch Header)
CREATE TABLE payroll_runs (
    id UUID DEFAULT uuid_generate_v4(),
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    
    month INTEGER NOT NULL CHECK (month BETWEEN 1 AND 12),
    year INTEGER NOT NULL,
    
    status VARCHAR(20) DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'PROCESSING', 'APPROVED', 'PAID')),
    total_payout DECIMAL(15, 2) DEFAULT 0,
    
    processed_at TIMESTAMP WITH TIME ZONE,
    approved_by UUID,
    
    PRIMARY KEY (id, tenant_id),
    FOREIGN KEY (approved_by, tenant_id) REFERENCES users(id, tenant_id),
    
    CONSTRAINT uq_payroll_run_month UNIQUE (tenant_id, month, year)
);

-- Payroll Line Items (Payslip Data per Employee)
CREATE TABLE payroll_items (
    id UUID DEFAULT uuid_generate_v4(),
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    payroll_run_id UUID NOT NULL,
    user_id UUID NOT NULL,
    
    -- Attendance Stats for this month
    payable_days DECIMAL(4, 1) NOT NULL,
    lop_days DECIMAL(4, 1) DEFAULT 0, -- Loss of Pay
    
    -- Final Calculated Components
    basic_earned DECIMAL(12, 2),
    hra_earned DECIMAL(12, 2),
    allowances_earned DECIMAL(12, 2),
    gross_earnings DECIMAL(12, 2),
    
    pf_deducted DECIMAL(12, 2),
    pt_deducted DECIMAL(12, 2),
    total_deductions DECIMAL(12, 2),
    
    net_pay DECIMAL(12, 2),
    
    payslip_url TEXT, -- Link to generated PDF
    status VARCHAR(20) DEFAULT 'GENERATED' CHECK (status IN ('GENERATED', 'PAID', 'FAILED')),
    
    PRIMARY KEY (id, tenant_id),
    FOREIGN KEY (payroll_run_id, tenant_id) REFERENCES payroll_runs(id, tenant_id) ON DELETE CASCADE,
    FOREIGN KEY (user_id, tenant_id) REFERENCES users(id, tenant_id)
);

CREATE INDEX idx_payroll_items_run ON payroll_items(payroll_run_id);
CREATE INDEX idx_payroll_items_user ON payroll_items(user_id);
