# System Architecture Design - HR & Payroll SaaS MVP

## 1. High-Level Architecture Diagram

```mermaid
graph TD
    %% Clients
    UserMobile[Mobile App (Flutter)] -->|HTTPS/REST| CDN
    AdminWeb[Web Dashboard (React)] -->|HTTPS/REST| CDN
    
    %% Entry Point
    CDN[Cloudflare / CDN] --> LB[Load Balancer]
    
    %% Backend Cluster
    subgraph "Application Cluster (Kubernetes/Docker)"
        LB --> API_GW[API Gateway / Nginx]
        
        API_GW --> AuthSvc[Auth Service]
        API_GW --> CoreSvc[Core HR Service]
        API_GW --> AttendSvc[Attendance Service]
        API_GW --> PayrollSvc[Payroll Service]
        
        %% Async Processing
        CoreSvc -.-> Queue[Message Queue (Redis/RabbitMQ)]
        AttendSvc -.-> Queue
        PayrollSvc -.-> Queue
        
        Queue --> Workers[Worker Nodes]
    end
    
    %% Data Layer
    subgraph "Data Persistence"
        AuthSvc --> Redis[(Redis Cache)]
        CoreSvc --> DB_Primary[(PostgreSQL Primary)]
        AttendSvc --> DB_Primary
        PayrollSvc --> DB_Primary
        
        Workers --> DB_Primary
        Workers --> S3[Object Storage (Docs/Images)]
        
        DB_Primary -.-> DB_Replica[(PostgreSQL Read Replica)]
    end

    %% External
    Workers --> EmailProvider[Email/SMS Gateway]
```

## 2. Component Details

### A. Frontend Layer
1.  **Mobile App (Employee Facing)**:
    *   **Tech**: Flutter (Single codebase for iOS/Android).
    *   **Focus**: Performance on low-end devices, Offline capabilities (local SQLite for attendance sync).
    *   **Key Libs**: `geolocator` (GPS), `camera` (Selfies), `sqflite` (Offline storage).

2.  **Web Dashboard (Admin Facing)**:
    *   **Tech**: React.js + TypeScript + Tailwind CSS.
    *   **Focus**: Data-heavy tables, Payroll wizard, Reporting charts.
    *   **Key Libs**: `TanStack Query` (State), `Recharts` (Analytics).

### B. Backend Layer (Modular Monolith)
For MVP, we use a **Modular Monolith** architecture. This provides code isolation like microservices but deploys as a single unit to reduce DevOps overhead. It can be split later.

*   **Tech**: Node.js (NestJS) or Go (Gin/Fiber).
*   **Modules**:
    *   `auth-module`: JWT issuance, OTP validation.
    *   `core-hr-module`: Employee CRUD, Onboarding.
    *   `attendance-module`: Geofencing logic, Check-in/out.
    *   `payroll-module`: Salary formulas, Tax calc, Payslip generation.
*   **Async Workers**: Separate processes consuming from Redis Queue (BullMQ) to handle:
    *   Bulk Payroll Calculation (CPU intensive).
    *   Payslip PDF Generation (IO intensive).
    *   Push Notifications/SMS.

### C. Database & Storage
*   **Primary DB**: PostgreSQL 15+.
    *   Why? Strong relational integrity for financial data (Payroll).
    *   JSONB support for flexible salary structures.
*   **Caching**: Redis.
    *   Session management (revoking JWTs).
    *   Caching frequent configs (Leave Policies, Holiday Lists).
    *   Geospatial index (optional) for fast geofence lookups.
*   **Object Storage**: AWS S3 / MinIO.
    *   Employee Documents (Aadhar/PAN).
    *   Attendance Selfies.
    *   Generated Payslip PDFs.

## 3. Multi-Tenant Strategy

**Chosen Strategy: Row-Level Isolation (Shared Database, Shared Schema)**

Since this is a high-volume SaaS with potentially thousands of small SMBs, creating a database-per-tenant is too expensive and hard to migrate.

*   **Implementation**:
    *   Every table (except system configs) has a `tenant_id` (UUID) column.
    *   **Composite Primary Keys**: `PRIMARY KEY (id, tenant_id)` to ensure data locality and partition capability later.
    *   **Application Layer Enforcement**: A global Interceptor/Middleware extracts `tenant_id` from the User's JWT and automatically injects it into every DB query's `WHERE` clause.
    *   **Indexes**: All indexes start with `tenant_id` (e.g., `CREATE INDEX idx_emp_email ON employees(tenant_id, email)`).

## 4. Authentication Flow

### A. Mobile (Employee) - Phone Number First
1.  **Input**: User enters Mobile Number.
2.  **Verify**: Backend sends OTP via SMS Gateway.
3.  **Exchange**: User enters OTP -> Backend verifies -> Checks if user exists in any Tenant.
    *   *Edge Case*: If user belongs to multiple companies, return list of Tenants to choose.
4.  **Token**: Backend issues **Access Token (JWT)** (short-lived, 15m) and **Refresh Token** (long-lived, 7d).
5.  **Payload**: JWT contains `sub: user_id`, `tid: tenant_id`, `role: employee`.

### B. Web (Admin) - Email/Password
1.  **Input**: Email + Password.
2.  **Verify**: Standard bcrypt hash check.
3.  **Token**: Issue JWT.

## 5. API Communication

*   **Style**: RESTful API (Standard, easy for mobile/web).
*   **Security**:
    *   HTTPS only (TLS 1.2+).
    *   Rate Limiting (Redis-based) per IP/User to prevent abuse.
    *   Input Validation (Zod/Joi) strictly on all endpoints.
*   **Versioning**: URI Versioning (`/api/v1/...`).

### Critical API Performance Patterns
*   **Attendance Sync**: Use a "Batch Sync" endpoint for offline punches. Mobile app sends array of punches `[{time, lat, long}, ...]` when back online.
*   **Pagination**: Cursor-based pagination for large lists (Attendance logs) to avoid `OFFSET` penalties.

## 6. Scalability Roadmap
*   **Phase 1 (MVP)**: Single DB, Node.js Cluster, Redis Queue. (Handles ~10k users).
*   **Phase 2**: Read Replicas for DB (Offload Reporting queries).
*   **Phase 3**: Database Partitioning (Sharding) by `tenant_id` if a single tenant becomes massive or total data exceeds TBs.
