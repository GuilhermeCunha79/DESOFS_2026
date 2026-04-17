# Threat Modeling Report - Department GET Endpoints Functionality

---

# 1. DFD Overview

## System Context

The department read functionality allows authenticated callers to request `GET /api/departments`, `GET /api/departments/{id}`, and `GET /api/departments/by-name/{name}`.
Requests cross the public API boundary, pass JWT-based authentication, evaluate authorization context, retrieve department data from persistence, and return list/single Department DTO responses.

System components:
- API Client (authenticated actor)
- Backend API (department GET endpoints)
- Authentication process
- Authorization process
- Department Service (read and mapping logic)
- Database (department persistence)

---

## DFD Diagram

![Get Department DFD](./images/getDepartmentDFD.png)

---

## Main Components

### Actor
- API Client (JWT-authenticated caller)

### Processes
- Backend API:
	- Coordinates authentication/authorization context and delegates read operations.
- Authentication:
	- Validates authentication context before protected processing.
- Authorization:
	- Returns caller permission decision/context used by backend flow.
- Department Service:
	- Retrieves department collection and single department records by id/name.
	- Maps results to Department DTO responses.

### Data Stores
- Database:
	- Stores department records used for get operations.

### Trust Boundaries
- Public API trust boundary between API Client and Backend API.
- Internal trust boundary around authentication/service/database interactions.

### Key Data Flows
- `get request` (API Client to Backend API for list/by-id/by-name)
- `authenticate` and `auth result` (Backend API and Authentication)
- `authenticate user` and `auth result` (Authentication and Database)
- `user` and `permissions` (Backend API and Authorization)
- `get Department` and `Department` (Department Service and Database)
- `get Department` and `Department DTO` (Backend API and Department Service)
- `response` (Backend API to API Client)

---

# 2. Identify and Rank Threats (STRIDE + DREAD)

## STRIDE Threat Table

| ID | STRIDE | Threat Description | Affected Component | Attack Scenario |
|----|--------|-------------------|-------------------|----------------|
| T-7-001 | S (Spoofing) | Stolen JWT used to read department data | Authentication / Backend API | Attacker reuses compromised bearer token to call list, by-id, or by-name endpoints |
| T-7-002 | S (Spoofing) | Forged identity or role claims | Authentication | Weak token/claim validation allows attacker to appear as privileged caller |
| T-7-003 | T (Tampering) | Lookup parameter tampering / IDOR | Backend API / Department Service | Attacker manipulates `{id}` or `{name}` to access departments outside allowed scope |
| T-7-004 | T (Tampering) | Authorization-context tampering | Backend API / Authorization flow | Inconsistent trust in derived permissions enables unauthorized reads |
| T-7-005 | R (Repudiation) | Caller denies sensitive read action | Logging and accountability process | Missing read-audit evidence prevents attribution of who accessed which department |
| T-7-006 | I (Info Disclosure) | Over-broad department data exposure | Department Service / response mapping | Endpoints return fields or records beyond caller need-to-know |
| T-7-007 | I (Info Disclosure) | Department enumeration via list and lookup behavior | Backend API responses | List results and distinct by-id/by-name errors reveal valid departments and naming patterns |
| T-7-008 | D (DoS) | High-rate read abuse on GET endpoints | Backend API / Database | Repeated list/by-id/by-name requests consume app and DB resources |
| T-7-009 | D (DoS) | UUID/name probing amplification | Authentication / Department Service / Database | Automated UUID scanning and name brute force trigger sustained validation and DB load |
| T-7-010 | E (Privilege Escalation) | Broken access control on department GET endpoints | Authorization / Department Service | Low-privilege users read restricted department data via one or more GET endpoints |
| T-7-011 | E (Privilege Escalation) | Cross-scope access bypass | Authorization policy | Caller accesses departments outside assigned organizational boundaries |

---

## DREAD Risk Ranking

| Threat ID | Damage | Reproducibility | Exploitability | Affected Users | Discoverability | Score |
|-----------|--------|----------------|---------------|---------------|----------------|-------|
| T-7-010 | 9 | 8 | 8 | 9 | 8 | **8.4** |
| T-7-003 | 9 | 9 | 8 | 8 | 8 | **8.4** |
| T-7-006 | 8 | 8 | 7 | 9 | 8 | **8.0** |
| T-7-008 | 7 | 9 | 8 | 8 | 8 | **8.0** |
| T-7-007 | 7 | 9 | 8 | 8 | 8 | **8.0** |
| T-7-001 | 8 | 7 | 7 | 8 | 6 | **7.2** |
| T-7-011 | 8 | 7 | 6 | 8 | 6 | **7.0** |
| T-7-002 | 8 | 6 | 6 | 8 | 6 | **6.8** |
| T-7-009 | 7 | 7 | 6 | 7 | 6 | **6.6** |
| T-7-004 | 7 | 6 | 6 | 7 | 6 | **6.4** |
| T-7-005 | 6 | 6 | 5 | 6 | 5 | **5.6** |

---

## Risk Prioritization

### High Risk
- T-7-010 Broken access control on department GET endpoints
- T-7-003 IDOR/lookup-parameter tampering on department identifiers
- T-7-006 Over-broad department data exposure
- T-7-007 Department enumeration through list and lookup response patterns
- T-7-008 High-rate abuse of department GET endpoints

### Medium Risk
- T-7-001 Token misuse for unauthorized reads
- T-7-011 Cross-scope access bypass
- T-7-002 Forged identity/role claims
- T-7-009 UUID/name probing load amplification
- T-7-004 Authorization-context tampering

### Low Risk
- T-7-005 Repudiation risk (low only when read-access evidence is not compliance-critical and telemetry is still sufficient for basic attribution)

---

# 3. Countermeasures and Mitigation

## Accept
- Exposure of non-sensitive metadata fields can be accepted only when data classification explicitly marks them as public to authenticated users.

## Eliminate
- Service paths that return department data without deny-by-default authorization checks.
- Error responses that differentiate unauthorized vs non-existent resources in ways that enable enumeration.
- Any dependency on client-supplied role/permission context.

## Mitigate

### Authentication and Authorization
- Enforce strict JWT validation.
- Apply endpoint-level and resource-level authorization in service layer for `listAll`, `findById`, and `findByName` using caller identity and scope.
- Enforce deny-by-default policy for unauthorized department reads.

### Input and Response Hardening
- Validate and normalize `{id}` and `{name}` before repository access.
- Return consistent failure behavior across list/by-id/by-name paths to reduce enumeration.
- Minimize DTO fields to least-privilege disclosure per caller role/scope.

### Availability Protection
- Rate limit read operations per token/IP.
- Detect and throttle UUID-scanning and name-bruteforce behavior patterns.
- Monitor database read load and tune indexes for authorized list and lookup paths.

### Logging and Accountability
- Log actor ID, requested department ID, decision (allow/deny), and timestamp for read attempts.
- Protect logs with tamper-evident controls and restricted write paths.
- Alert on repeated unauthorized access attempts to multiple department IDs.
- Define read-audit events for all department GET paths as a mandatory security requirement.

## Transfer
- Use API gateway/WAF protections for throttling and anomaly detection at ingress.
- Forward read-access security events to centralized SIEM for correlation and incident response.
