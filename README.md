
# MEI DESOFS – Secure REST API

Project for the course **Secure Software Development (DESOFS)**.

## Objective

Develop a secure REST API following the SSDLC (Secure Software Development Life Cycle) process, applying Domain-Driven Design (DDD) principles and security best practices.

## What This App Is About

This project is a secure document management backend.

It allows users to register and authenticate, upload and manage documents, collaborate through departments, and keep an immutable audit trail of security-relevant actions.

The platform is designed for role-based governance (`ADMIN`, `MANAGER`, `USER`) with deny-by-default authorization and secure filesystem handling.

## Deliveries

- [Phase 1 Summary](Deliverables/Phase1/summary.md)

## Technologies

| Component | Technology |
|---|---|
| Framework | Spring Boot 3.2 (Java 17) |
| Database | PostgreSQL 15 |
| Migrations | Flyway |
| Authentication | JWT (Spring Security 6) |
| Build | Maven |
| Containerization | Docker / Docker Compose |

## Architecture – DDD

The application follows **Domain-Driven Design** with four main aggregates:

- **User** – User management and authentication
- **Document** – Document management with file storage
- **Audit** – Audit logging of all operations
- **Department** – Department, manager, and membership management

![Domain model diagram](Deliverables/Phase1/plantuml-others/images/domain-model.png)

## Core Diagrams

### Use Case Diagram

![Use case diagram](Deliverables/Phase1/plantuml-others/images/use-cases-diagram.svg)

### Component Diagram

![Component diagram](Deliverables/Phase1/plantuml-others/images/component-diagram.svg)

## Security Features

- **RBAC** with three roles: `ADMIN`, `MANAGER`, `USER`
- **JWT authentication** (stateless)
- **Password hashing** with BCrypt
- **File operations** protected against path traversal
- **Immutable audit log** for operations

## Repository Structure

```
├── backend/                  # Spring Boot source code
│   ├── src/main/java/com/desofs/project/
│   │   ├── config/           # Security configuration (JWT, Spring Security)
│   │   ├── domain/           # Business logic (DDD)
│   │   │   ├── user/         # Aggregate: Users
│   │   │   ├── document/     # Aggregate: Documents
│   │   │   ├── audit/        # Aggregate: Audit
│   │   │   └── department/   # Aggregate: Departments
│   │   ├── infrastructure/   # Infrastructure services (FileStorage)
│   │   └── interfaces/       # REST Controllers and DTOs
│   └── src/main/resources/
│       ├── application.yml   # Application configuration
│       └── db/migration/     # Flyway scripts
├── Deliverables/             # Documentation and OWASP ASVS checklists
│   ├── Phase1/               # Phase 1 summary
│   └── checklists/           # OWASP ASVS Checklist
├── .github/workflows/        # DevSecOps pipeline (SAST, SCA, Build)
├── docker-compose.yml        # PostgreSQL + Application
└── README.md
```


## How to Run

### Prerequisites

- Docker and Docker Compose
- Java 17+ and Maven (for local development)
- Duplicate the env.example file to .env and configure environment variables (optional, for local development)

### With Docker Compose

```bash
docker compose --env-file .env up -d --build
```

The API will be available at `http://localhost:8080`.

### Local Development

```bash
# Set environment variables
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/desofs_db
export SPRING_DATASOURCE_USERNAME=desofs_user
export SPRING_DATASOURCE_PASSWORD=desofs_pass
export JWT_SECRET=change-this-secret-to-a-very-long-random-string-in-production-min32chars
export FILE_STORAGE_PATH=/tmp/desofs-storage

# Start only the database
docker compose -f docker-compose-db.yml --env-file .env up

# Run the application
cd backend && mvn spring-boot:run
```

### Run Tests

```bash
cd backend && mvn test
```


## API Endpoints

| Method | Endpoint | Role | Description |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Register user |
| POST | `/api/auth/login` | Public | Authenticate and obtain JWT |
| POST | `/api/auth/logout` | Authenticated | Logout (stateless; client removes JWT) |
| GET | `/api/users` | ADMIN, MANAGER | List users |
| GET | `/api/users/{id}` | Authenticated | Get user |
| PUT | `/api/users/{id}` | Self, ADMIN | Update user |
| POST | `/api/documents/upload` | Authenticated | Upload document |
| GET | `/api/documents` | Authenticated | List documents |
| GET | `/api/documents/{id}` | Authenticated | Get document |
| DELETE | `/api/documents/{id}` | Self, department manager (member and/or manager), ADMIN | Delete document |
| PUT | `/api/documents/{id}/replace` | Self, department manager, ADMIN | Replace existing document |
| GET | `/api/departments` | Authenticated | List departments |
| GET | `/api/departments/{id}` | Authenticated | Get department by id |
| GET | `/api/departments/by-name/{name}` | Authenticated | Get department by name |
| POST | `/api/departments/{id}/join` | Authenticated | Join department |
| POST | `/api/departments` | ADMIN, MANAGER | Create department |
| PUT | `/api/departments/{id}` | ADMIN, department manager | Update department |
| DELETE | `/api/departments/{id}` | ADMIN, department manager | Delete department |


## Access Matrix (Role x Action) – Department + Document

### Department

| Action | ADMIN | MANAGER | USER |
|---|---|---|---|
| List departments | ✅ | ✅ | ✅ |
| Get department (id/name) | ✅ | ✅ | ✅ |
| Create department | ✅ | ✅ (own departments) | ❌ |
| Update department | ✅ | ✅ (if manager of department) | ❌ |
| Delete department | ✅ | ✅ (if manager of department) | ❌ |
| Join department (`join`) | ✅ | ✅ | ✅ |

### Document

| Action | ADMIN | MANAGER | USER |
|---|---|---|---|
| List/get documents | ✅ (all) | ✅ (departments where member and/or manager; and own) | ✅ (own) |
| Upload document | ✅ | ✅ (in departments where member and/or manager) | ✅ (own; department only if member) |
| Replace document | ✅ (all) | ✅ (departments where manager; or own) | ✅ (own) |
| Delete document | ✅ (all) | ✅ (departments where member and/or manager; or own) | ✅ (own) |


## Test Users
| Username | Password | Role | Department |
|---|---|---|---|
| bootstrap_admin | ChangeMe123! | ADMIN | - |
| bootstrap_manager | ChangeMe123! | MANAGER | Engineering |
| bootstrap_manager_2 | ChangeMe123! | MANAGER | Operations |
| bootstrap_manager_3 | ChangeMe123! | MANAGER | Compliance |
| bootstrap_user | ChangeMe123! | USER | Engineering |
| bootstrap_user_2 | ChangeMe123! | USER | Operations |
| bootstrap_user_3 | ChangeMe123! | USER | Compliance |
| bootstrap_user_4 | ChangeMe123! | USER | Engineering |


## DevSecOps Pipeline

Mandatory security and quality gates are enforced with GitHub Actions:

- `SDR-001 Secure Coding Checklist Gate` (`.github/workflows/sdr-001-secure-coding-checklist.yml`)
	- Requires secure coding checklist confirmations in PR description for backend changes.
- `SDR-003 Third-Party Review Gate` (`.github/workflows/sdr-003-third-party-review.yml`)
	- Verifies that dependencies/plugins/images are approved in `Deliverables/Phase2/Sprint1/SDR_003/approvals.json`.
- `SDR-007 Mandatory DevSecOps Pipeline` (`.github/workflows/sdr-007-mandatory-devsecops-pipeline.yml`)
	- Runs build/tests, secret scanning (Gitleaks), SAST (SpotBugs + FindSecBugs), SCA (OWASP Dependency-Check), SonarQube scan, and artifact scan (Trivy).
	- Exposes a final required gate job: `Required DevSecOps gates`.
- `SDR-009 Security Review Gate` (`.github/workflows/sdr-009-security-focused-peer-review.yml`)
	- Enforces security-impact classification and review checklist for PRs touching security-sensitive paths.

Required repository secrets for full pipeline operation:

- `SONAR_TOKEN` for SonarQube scan.