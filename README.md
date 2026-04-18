# LicenseIQ Backend

Spring Boot 3 REST API for the LicenseIQ SaaS License Management Platform.

---

## Tech Stack

| Layer        | Choice                          |
|--------------|---------------------------------|
| Framework    | Spring Boot 3.2                 |
| Security     | Spring Security + JWT (jjwt)    |
| Database     | PostgreSQL 15+                  |
| ORM          | Spring Data JPA + Hibernate     |
| Migrations   | Flyway                          |
| Encryption   | AES-256-GCM (javax.crypto)      |
| Scheduler    | Spring `@Scheduled`             |
| Build        | Maven                           |

---

## Project Structure

```
src/main/java/com/licenseiq/
├── LicenseIQApplication.java
├── config/
│   ├── CorsConfig.java
│   ├── EncryptionService.java
│   └── SecurityConfig.java
├── security/
│   ├── AuthController.java       # POST /api/auth/login|refresh
│   ├── JwtFilter.java
│   ├── JwtUtil.java
│   ├── UserDetailsServiceImpl.java
│   └── UserPrincipal.java
├── common/
│   ├── ApiResponse.java
│   ├── Audited.java              # @Audited annotation
│   ├── AuditAspect.java          # AOP auto-logging
│   ├── BusinessException.java
│   ├── GlobalExceptionHandler.java
│   └── ResourceNotFoundException.java
├── domain/
│   ├── user/                     # GET|POST|PUT|DELETE /api/users
│   ├── tool/                     # GET|POST|PUT|DELETE /api/tools
│   ├── license/                  # GET|POST /api/licenses, DELETE /revoke
│   ├── request/                  # GET|POST /api/requests, PUT /approve|reject
│   ├── credential/               # GET|POST|DELETE /api/credentials
│   ├── audit/                    # GET /api/audit-logs
│   └── analytics/                # GET /api/analytics/summary|by-tool|inactive|optimization
└── jobs/
    └── ScheduledJobs.java        # InactivityDetectionJob, RenewalAlertJob
```

---

## Setup

### 1. PostgreSQL

```sql
CREATE DATABASE licenseiq;
CREATE USER licenseiq_user WITH PASSWORD 'yourpassword';
GRANT ALL PRIVILEGES ON DATABASE licenseiq TO licenseiq_user;
```

### 2. Environment Variables

```bash
export DB_USERNAME=licenseiq_user
export DB_PASSWORD=yourpassword
export JWT_SECRET=your-super-secret-key-at-least-256-bits-long
export ENCRYPTION_KEY=your-32-character-aes-key-here!!
```

### 3. Run

```bash
mvn spring-boot:run
```

Flyway will automatically create all tables and seed demo data on first run.

---

## API Reference

### Auth
```
POST   /api/auth/login          { email, password }  → { accessToken, refreshToken, role }
POST   /api/auth/refresh        { refreshToken }      → { accessToken, refreshToken }
```

### Users  *(Admin only)*
```
GET    /api/users
GET    /api/users/{id}
POST   /api/users/invite        { name, email, role, department }
PUT    /api/users/{id}
DELETE /api/users/{id}
```

### Tools
```
GET    /api/tools               (all roles)
GET    /api/tools/{id}          (all roles)
POST   /api/tools               (Admin)
PUT    /api/tools/{id}          (Admin)
DELETE /api/tools/{id}          (Admin)
```

### Licenses
```
GET    /api/licenses             (Admin)
GET    /api/licenses/user/{id}   (all roles — own data)
POST   /api/licenses/assign      (Admin) { userId, toolId }
DELETE /api/licenses/{id}/revoke (Admin)
PUT    /api/licenses/{uid}/{tid}/ping  — update last active timestamp
```

### Requests
```
GET    /api/requests             (Admin)
GET    /api/requests/mine        (Employee)
POST   /api/requests             (Employee) { toolId, reason }
PUT    /api/requests/{id}/approve (Admin)
PUT    /api/requests/{id}/reject  (Admin)
```

### Credentials  *(Admin only)*
```
GET    /api/credentials
GET    /api/credentials/{id}/reveal    → plain text value (logged)
POST   /api/credentials         { toolId, keyName, value }
DELETE /api/credentials/{id}
```

### Analytics  *(Admin only)*
```
GET    /api/analytics/summary
GET    /api/analytics/by-tool
GET    /api/analytics/inactive?days=30
GET    /api/analytics/optimization
```

### Audit Logs  *(Admin only)*
```
GET    /api/audit-logs?page=0&size=50
GET    /api/audit-logs/actor/{actorId}
```

---

## Demo Credentials

| Role     | Email            | Password     |
|----------|------------------|--------------|
| Admin    | arjun@acme.com   | admin123     |
| Employee | priya@acme.com   | admin123     |

*(Password hash in V5 seed = bcrypt of "admin123")*

---

## Scheduled Jobs

| Job                    | Schedule       | What it does                                      |
|------------------------|----------------|---------------------------------------------------|
| `InactivityDetectionJob` | Daily 02:00  | Auto-revokes licenses inactive for 60+ days       |
| `RenewalAlertJob`       | Daily 08:00   | Logs alerts for tools renewing within 14 days     |

---

## Connecting to the React Frontend

In your React app set:
```
VITE_API_URL=http://localhost:8080
```

All API calls should include:
```
Authorization: Bearer <accessToken>
```
