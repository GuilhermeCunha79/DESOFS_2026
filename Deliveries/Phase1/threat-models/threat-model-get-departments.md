# Threat Modeling Report - Department Listing Functionality

---

# 1. Application Decomposition (DFD Overview)

## System Context

The department listing functionality allows authenticated callers to request `GET /api/departments`.
Requests cross the public API boundary, pass JWT verification, trigger role-aware read logic, fetch records from persistence, and record access in audit logs.

System components:
- API Client (authenticated actor)
- Security Filter Chain + JWT Authentication Filter
- Department Controller (list endpoint)
- Department DB (department data store)
- Audit Log Store (read-access accountability)

---

## DFD Diagram

![GET Departments DFD](./images/getDepartmentsDFD.png)

---

## Main Components

### Actor
- API Client (JWT-authenticated caller)

### Processes
- SecurityFilterChain + JwtAuthenticationFilter:
	- Validates bearer token before controller access.
- DepartmentController `GET /api/departments`:
	- Validates request.
	- Checks caller role/scope.
	- Delegates read operation.

### Data Stores
- Department DB:
	- Relational store with least-privilege read access assumptions.
- Audit Log Store:
	- Security-relevant access records for department listing outcomes.

### Trust Boundaries
- Public API boundary for external network ingress and authentication context.
- Internal trust boundary marker in the model around backend processing/data operations.

### Key Data Flows
- HTTPS `GET /api/departments` (authenticated read request)
- Authenticated principal context (security filter to controller)
- Read departments (controller/service to persistence)
- Write audit event (service to audit store)

---

# 2. Identify and Rank Threats (STRIDE + DREAD)

## STRIDE Threat Table

| ID | STRIDE | Threat Description | Affected Component | Attack Scenario |
|----|--------|-------------------|-------------------|----------------|
| T-4-001 | S (Spoofing) | Stolen JWT used to read department data | Security filter / auth context | Attacker reuses compromised token to access organizational metadata |
| T-4-002 | S (Spoofing) | Forged role claims in auth context | JWT validation path | Weak claim validation causes elevated read permissions |
| T-4-003 | T (Tampering) | Query parameter tampering | Controller/service query path | Crafted parameters bypass intended filtering or pagination limits |
| T-4-004 | T (Tampering) | Cache/response tampering | API edge or intermediate layers | Manipulated cached responses expose stale or unauthorized data |
| T-4-005 | R (Repudiation) | Caller denies sensitive read access | Audit process | Incomplete logs cannot prove data access by principal |
| T-4-006 | I (Info Disclosure) | Over-broad department dataset exposure | Department service/query policy | Endpoint returns records outside caller's allowed scope |
| T-4-007 | I (Info Disclosure) | Organizational structure enumeration | API endpoint | Repeated listing enables mapping of internal hierarchy |
| T-4-008 | D (DoS) | High-rate listing abuse | Controller / Department DB | Repeated list calls consume application and DB resources |
| T-4-009 | D (DoS) | Query amplification | Department DB | Expensive sort/filter combinations cause sustained load |
| T-4-010 | E (Privilege Escalation) | Broken access control on list endpoint | Service layer authorization | User role reads restricted department records |
| T-4-011 | E (Privilege Escalation) | Scope bypass across organizational boundaries | Domain authorization | Caller reads cross-scope departments via weak policy checks |

---

## DREAD Risk Ranking

| Threat ID | Damage | Reproducibility | Exploitability | Affected Users | Discoverability | Score |
|-----------|--------|----------------|---------------|---------------|----------------|-------|
| T-4-010 | 9 | 8 | 7 | 9 | 8 | **8.2** |
| T-4-007 | 7 | 9 | 8 | 8 | 9 | **8.2** |
| T-4-006 | 8 | 8 | 7 | 9 | 8 | **8.0** |
| T-4-008 | 7 | 8 | 8 | 8 | 8 | **7.8** |
| T-4-001 | 8 | 7 | 7 | 8 | 6 | **7.2** |
| T-4-002 | 8 | 7 | 6 | 8 | 6 | **7.0** |
| T-4-003 | 7 | 7 | 6 | 7 | 7 | **6.8** |
| T-4-011 | 8 | 6 | 6 | 8 | 6 | **6.8** |
| T-4-009 | 7 | 7 | 6 | 7 | 6 | **6.6** |
| T-4-005 | 5 | 6 | 5 | 6 | 5 | **5.4** |

---

## Risk Prioritization

### High Risk
- T-4-010 Broken access control on department listing
- T-4-006 Over-broad data exposure
- T-4-007 Organizational enumeration via repeated reads
- T-4-008 High-rate listing abuse

### Medium Risk
- T-4-001 Token misuse for unauthorized reads
- T-4-002 Role-claim spoofing
- T-4-003 Query tampering
- T-4-011 Scope bypass

### Low Risk
- T-4-005 Repudiation issues (if read-access audit coverage is complete)

---

# 3. Countermeasures and Mitigation

## Accept
- Low business-impact metadata exposure can be accepted only when fields are explicitly classified as non-sensitive.

## Eliminate
- Broad default queries that return all departments without role/scope constraints.
- Unbounded list operations (no pagination/limits).
- Verbose access-denied responses that leak authorization policy details.

## Mitigate

### Access Control
- Enforce deny-by-default authorization for list operations.
- Apply role and scope checks in service layer, not only at controller annotations.
- Limit response fields to minimum required data per role.

### Query and Output Hardening
- Validate and constrain query parameters (pagination, sorting, filters).
- Apply strict server-side max limits to page size and query complexity.
- Use consistent response/error behavior to minimize information leaks.

### Availability Protection
- Rate limit repeated read requests per token/IP.
- Add caching with strict authorization-aware cache keys where appropriate.
- Monitor DB query cost and add indexes for common secure access patterns.

### Logging and Audit
- Log principal ID, role, request scope/filter, and outcome for list operations.
- Ensure immutable or tamper-evident audit storage.
- Alert on enumeration-like read patterns.

## Transfer
- Use API gateway/WAF controls for read-endpoint throttling and anomaly detection.
- Forward access telemetry to centralized SIEM for correlation and incident response.

