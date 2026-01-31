# Smart Attendance Module - Technical Specification

## 1. Overview
The Smart Attendance module is a mobile-first feature allowing employees to mark their daily attendance using their smartphones. It leverages GPS Geofencing and Selfie Verification to ensure authenticity and prevent "buddy punching".

## 2. User Stories

### Employee
- **Clock In/Out**: I want to mark my attendance with a single tap.
- **Location Validation**: I want to know if I am within the allowed office radius before clocking in.
- **History**: I want to view my past attendance records and working hours.

### Admin / Manager
- **Geofence Configuration**: I want to set up office locations (Lat/Long + Radius) for valid attendance.
- **Live Monitoring**: I want to see who is currently in the office.
- **Regularization**: I want to approve/reject attendance correction requests.

## 3. Database Schema

### `office_locations`
Defines valid work sites.
| Column | Type | Description |
|--------|------|-------------|
| id | UUID | Primary Key |
| name | String | e.g., "HQ - Mumbai" |
| latitude | Decimal(10,8) | GPS Latitude |
| longitude | Decimal(11,8) | GPS Longitude |
| radius_meters | Integer | Allowed radius (e.g., 100m) |
| is_active | Boolean | Soft delete flag |

### `work_shifts`
Defines expected working hours.
| Column | Type | Description |
|--------|------|-------------|
| id | UUID | Primary Key |
| name | String | e.g., "General Shift" |
| start_time | Time | 09:30:00 |
| end_time | Time | 18:30:00 |
| grace_period_mins | Integer | Allowed late buffer (e.g., 15 mins) |

### `attendance_logs`
Raw punch data (Immutable).
| Column | Type | Description |
|--------|------|-------------|
| id | UUID | Primary Key |
| user_id | UUID | FK to Users |
| type | Enum | `CLOCK_IN`, `CLOCK_OUT` |
| punch_time | Timestamp | UTC Timestamp |
| latitude | Decimal | Captured location |
| longitude | Decimal | Captured location |
| device_id | String | Unique device identifier |
| selfie_url | String | Path to stored image |
| is_verified | Boolean | True if within geofence |
| verification_method| Enum | `GPS`, `WIFI`, `MANUAL` |

### `daily_attendance_summary`
Aggregated daily view (Derived from logs).
| Column | Type | Description |
|--------|------|-------------|
| id | UUID | Primary Key |
| user_id | UUID | FK to Users |
| date | Date | Attendance Date |
| first_in | Timestamp | First CLOCK_IN of the day |
| last_out | Timestamp | Last CLOCK_OUT of the day |
| total_hours | Float | Computed working hours |
| status | Enum | `PRESENT`, `ABSENT`, `HALF_DAY`, `LATE` |

## 4. API Endpoints

### Mobile App APIs

#### 1. Get Attendance Status
- **Endpoint**: `GET /api/v1/attendance/status`
- **Description**: Returns current day's status (In/Out) and shift details.
- **Response**:
  ```json
  {
    "status": "CLOCKED_OUT",
    "last_punch": "2023-10-27T10:00:00Z",
    "shift": { "start": "09:00", "end": "18:00" },
    "allowed_locations": [{ "lat": 19.0760, "long": 72.8777, "radius": 100 }]
  }
  ```

#### 2. Clock In
- **Endpoint**: `POST /api/v1/attendance/clock-in`
- **Body**:
  ```json
  {
    "latitude": 19.0760,
    "longitude": 72.8777,
    "accuracy": 15.5,
    "selfie_image": "base64_string..."
  }
  ```
- **Logic**:
  1. Validate User Auth.
  2. Calculate distance from assigned `office_location`.
  3. If distance > radius, mark `is_verified = false` or reject (based on policy).
  4. Store log.

#### 3. Clock Out
- **Endpoint**: `POST /api/v1/attendance/clock-out`
- **Body**: `{ "latitude": ..., "longitude": ... }`

## 5. Edge Cases & Handling

1. **GPS Spoofing (Mock Locations)**
   - **Risk**: Users using "Fake GPS" apps to mark attendance from home.
   - **Mitigation**: Mobile app must check `isMockLocation` flag (Android/iOS) and reject the punch if true.

2. **Offline Mode**
   - **Scenario**: No internet connectivity at the site.
   - **Handling**: App stores punch locally with local timestamp + GPS. Syncs when online. Server flags it as "Offline Sync".

3. **Timezone Issues**
   - **Scenario**: Global teams.
   - **Handling**: Always store `punch_time` in UTC. Display in local time based on User's assigned timezone setting.

4. **Battery Optimization / Background Kill**
   - **Scenario**: OS kills app, preventing auto-checkout (if implemented).
   - **Handling**: Do not rely on background tracking. Force user to open app to clock out.

5. **Device Changing**
   - **Risk**: One user marking for another using their credential.
   - **Mitigation**: Bind `device_id` to user on first login. Require Admin approval to reset/change device.
