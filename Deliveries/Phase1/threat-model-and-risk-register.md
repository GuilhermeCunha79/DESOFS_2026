# Phase 1 - Threat Model and Risk Register

## 1. Objective and Method
This threat model identifies design-stage risks before implementation.

Method:
- STRIDE for threat identification.
- Likelihood/Impact scoring (1-5 each).
- Risk formula: `Risk = Likelihood x Impact`.

Severity scale:
- Critical: 20-25
- High: 12-19
- Medium: 6-11
- Low: 1-5

## 2. Target System Context
System under design: secure REST API for user, document, department, and audit management.

Planned architectural elements:
- API layer for authenticated and public flows.
- Service layer with authorization and domain rules.
- Persistence layer for relational data.
- Filesystem adapter for document storage.
- Security middleware for token-based authentication.

## 3. Assets, Actors, and Trust Boundaries

### 3.1 Critical Assets
- A-001: User credentials and authentication material.
- A-002: Access tokens and signing secrets.
- A-003: Identity, role, and profile data.
- A-004: Department relationships and governance data.
- A-005: Document metadata and stored content.
- A-006: Audit record integrity and completeness.
- A-007: Build pipeline outputs and dependency trust chain.

### 3.2 Threat Actors
- TA-001: Unauthenticated external attacker.
- TA-002: Authenticated malicious user.
- TA-003: Authenticated malicious manager.
- TA-004: Insider/operator with deployment influence.

### 3.3 Trust Boundaries
| Boundary ID | Source -> Destination | Notes |
|---|---|---|
| TB-001 | Client -> API gateway/security boundary | Public internet ingress and authentication boundary |
| TB-002 | API/service -> relational database | Domain data and audit persistence boundary |
| TB-003 | API/service -> filesystem storage | File write/read/delete boundary |
| TB-004 | SCM/CI -> build/dependency/container ecosystem | Supply-chain and release boundary |

## 4. Attack Surface Inventory
- Public authentication endpoints.
- Authenticated user/department/document endpoints.
- Token and secret management configuration.
- File upload and filesystem handling flows.
- Query and filter inputs that influence database access behavior.
- CI pipeline and build/dependency chain.

## 5. STRIDE Threat Register

- L: Likelihood (1-5)
- I: Impact (1-5)
- Score: L x I
- Severity: Critical (20-25), High (12-19), Medium (6-11), Low (1-5)

| Threat ID | STRIDE | Scenario | Affected Assets | Planned Control Direction | L | I | Score | Severity | Residual Risk Focus |
|---|---|---|---|---|---:|---:|---:|---|---|
| T-001 | Spoofing | Credential stuffing/brute force on login | A-001, A-003 | Rate limiting, lockout, monitoring | 4 | 3 | 12 | High | Authentication abuse resistance |
| T-002 | DoS / Abuse | Automated mass registration | A-003 | Registration abuse controls and throttling | 4 | 2 | 8 | Medium | Endpoint abuse prevention |
| T-003 | Spoofing | Token tampering or forgery attempts | A-002, A-003 | Strong signing, token verification, secret policy | 2 | 5 | 10 | Medium | Secret hygiene and validation rigor |
| T-004 | Spoofing | Replay of stolen valid token | A-002, A-003 | Short token TTL and revocation strategy | 3 | 4 | 12 | High | Session lifecycle and revocation |
| T-005 | Elevation of Privilege | Privilege escalation through client role manipulation | A-003 | Server-side role assignment policy | 1 | 5 | 5 | Low | Role assignment invariants |
| T-006 | Information Disclosure / EoP | Unauthorized profile read/update (IDOR) | A-003 | Ownership + role authorization checks | 2 | 4 | 8 | Medium | Object-level access control |
| T-007 | Elevation of Privilege | Department governance bypass | A-004 | Department-manager/admin authorization model | 2 | 4 | 8 | Medium | Relationship-based authorization |
| T-008 | Information Disclosure | Cross-tenant/cross-department document access | A-005 | Role + ownership + membership controls | 2 | 5 | 10 | Medium | Access model completeness |
| T-009 | Tampering / EoP | Unauthorized document upload to protected department context | A-004, A-005 | Upload policy bound to department membership | 2 | 4 | 8 | Medium | Upload authorization matrix |
| T-010 | Tampering / Info Disclosure | Path traversal through file path or filename | A-005 | Canonical path verification and sanitization | 2 | 5 | 10 | Medium | Filesystem safety enforcement |
| T-011 | Tampering | Malicious file upload and unsafe content persistence | A-005 | File validation and content security controls | 3 | 4 | 12 | High | Content trust and scanning |
| T-012 | Information Disclosure | Overly detailed error responses | A-003, A-004, A-005 | Generic error model with sanitized details | 3 | 2 | 6 | Medium | Error-message hardening |
| T-013 | Repudiation | Missing or incomplete security event logging | A-006 | Mandatory audit controls on sensitive actions | 3 | 4 | 12 | High | Audit completeness governance |
| T-014 | Spoofing | Unsafe privileged bootstrap process | A-001, A-003, A-004 | Controlled initial admin provisioning policy | 4 | 5 | 20 | Critical | Initial access hardening |
| T-015 | Spoofing | Weak or default secret management in deployment | A-002 | Secret strength policy and rotation process | 3 | 5 | 15 | High | Operational key management |
| T-016 | Denial of Service | Repeated high-volume requests/uploads | A-005, A-007 | Throttling and resilient resource policies | 3 | 3 | 9 | Medium | API and storage resilience |
| T-017 | Tampering / Information Disclosure / EoP | SQL injection through untrusted query/filter inputs | A-003, A-004, A-005 | Parameterized queries, ORM-safe data access, and strict validation for queryable fields | 3 | 5 | 15 | High | Unsafe native/dynamic query paths |

## 6. Priority Risk Treatment Plan

### Immediate design priorities
- R-001: Define secure privileged-bootstrap policy and prohibit unsafe defaults (`T-014`).
- R-002: Define secret lifecycle policy (generation, rotation, non-default enforcement) (`T-015`).
- R-003: Define anti-automation controls for auth endpoints (`T-001`, `T-002`, `T-016`).

### High-priority implementation planning
- R-004: Define and implement token revocation strategy (`T-004`).
- R-005: Define malicious upload/content handling policy (`T-011`).
- R-006: Define mandatory audit coverage and verification gates (`T-013`).
- R-010: Define SQL injection prevention baseline (parameterized-query policy + negative payload tests) (`T-017`).

### Medium-priority hardening planning
- R-007: Expand object-level authorization negative tests (`T-006`, `T-007`, `T-008`, `T-009`).
- R-008: Define adversarial filesystem traversal tests (`T-010`).
- R-009: Standardize safe error response contract (`T-012`).

## 7. Overall Risk Assessment
Design-stage posture: **Medium to High**, with one **Critical** risk requiring early mitigation planning.

Main risk concentration:
- Authentication abuse resistance.
- Secret/bootstrap operational security.
- Upload and filesystem threat containment.
- Injection-resistant persistence access paths.

## 8. Assumptions and Limitations
- This is a pre-implementation threat model.
- Scores prioritize planning and do not replace formal quantitative risk analysis.
- Runtime and penetration findings will refine this register in Phase 2.
