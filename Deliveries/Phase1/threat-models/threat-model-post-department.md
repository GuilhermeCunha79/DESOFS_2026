# Threat Modeling Report - Department Creation Functionality

---

# 1. Application Decomposition (DFD Overview)

## System Context

The department creation functionality allows authenticated `ADMIN`/`MANAGER` callers to submit `POST /api/departments`.
Requests cross the public API boundary, pass JWT validation, execute role-aware create logic, persist validated records, and generate audit events.

System components:
- API Client (authenticated actor)
- Security Filter Chain + JWT Authentication Filter
- Department Controller (create endpoint)
- Department DB (department persistence with integrity constraints)
- Audit Log Store (creation accountability)

---

## DFD Diagram

![Upload Document DFD](./images/uploadDocumentDFD.png)


---

## Main Components

### Actor
- API Client (JWT-authenticated `ADMIN`/`MANAGER` caller)

### Processes
- SecurityFilterChain + JwtAuthenticationFilter:
	- Validates bearer token before controller execution.
- DepartmentController `POST /api/departments`:
	- Validates request.
	- Checks role permissions.
	- Delegates create operation.

### Data Stores
- Department DB:
	- Relational store with uniqueness constraints and least-privilege access.
- Audit Log Store:
	- Security-relevant records for department creation outcomes.

### Trust Boundaries
- Public API boundary for external network ingress and authentication context.
- Internal trust boundary marker in the model around backend processing/data operations.

### Key Data Flows
- HTTPS `POST /api/departments` (authenticated create request)
- Authenticated principal context (security filter to controller)
- Persist department (controller/service to persistence)
- Write audit event (service to audit store)

---

# 2. Identify and Rank Threats (STRIDE + DREAD)

## STRIDE Threat Table

| ID | STRIDE | Threat Description | Affected Component | Attack Scenario |
|----|--------|-------------------|-------------------|----------------|
| T-5-001 | S (Spoofing) | Stolen JWT used to create departments | Security filter / auth context | Attacker reuses compromised admin/manager token for unauthorized creation |
| T-5-002 | S (Spoofing) | Forged privileged claims | JWT validation path | Weak claim validation allows non-privileged callers to appear as ADMIN/MANAGER |
| T-5-003 | T (Tampering) | Department payload tampering | Controller/service validation | Malicious fields bypass validation and create invalid records |
| T-5-004 | T (Tampering) | Duplicate/race creation tampering | Department DB / create flow | Concurrent crafted requests abuse uniqueness windows to create inconsistent entries |
| T-5-005 | R (Repudiation) | Creator denies create action | Audit process | Incomplete logs prevent attribution of who created what |
| T-5-006 | I (Info Disclosure) | Validation/database error leakage | API responses | Detailed errors expose schema or business-rule internals |
| T-5-007 | I (Info Disclosure) | Creation metadata exposure | Logs/response payloads | Sensitive internal identifiers leak to unauthorized observers |
| T-5-008 | D (DoS) | Department creation flood | Controller/service/DB | High-rate create operations exhaust application and DB resources |
| T-5-009 | D (DoS) | Constraint contention amplification | Department DB | Repeated conflicting writes cause lock contention and degradation |
| T-5-010 | E (Privilege Escalation) | Broken RBAC on create endpoint | Service layer authorization | `USER` role can create departments due to weak policy checks |
| T-5-011 | E (Privilege Escalation) | Scope abuse by privileged role | Domain authorization rules | MANAGER creates departments outside assigned administrative scope |

---

## DREAD Risk Ranking

| Threat ID | Damage | Reproducibility | Exploitability | Affected Users | Discoverability | Score |
|-----------|--------|----------------|---------------|---------------|----------------|-------|
| T-5-010 | 10 | 8 | 7 | 9 | 8 | **8.4** |
| T-5-002 | 9 | 7 | 7 | 9 | 7 | **7.8** |
| T-5-008 | 8 | 8 | 7 | 8 | 7 | **7.6** |
| T-5-003 | 8 | 8 | 7 | 8 | 7 | **7.6** |
| T-5-004 | 7 | 8 | 7 | 7 | 7 | **7.2** |
| T-5-006 | 6 | 8 | 7 | 7 | 8 | **7.2** |
| T-5-011 | 8 | 7 | 6 | 8 | 6 | **7.0** |
| T-5-001 | 8 | 6 | 6 | 8 | 6 | **6.8** |
| T-5-009 | 7 | 7 | 6 | 7 | 6 | **6.6** |
| T-5-005 | 6 | 6 | 5 | 6 | 5 | **5.6** |

---

## Risk Prioritization

### High Risk
- T-5-010 Broken RBAC allowing unauthorized department creation
- T-5-002 Forged privileged claims in auth context
- T-5-008 Creation flood abuse
- T-5-003 Payload tampering creating invalid or malicious records

### Medium Risk
- T-5-004 Duplicate/race-condition integrity issues
- T-5-006 Detailed error disclosure
- T-5-011 Scope abuse by privileged roles

### Low Risk
- T-5-005 Repudiation issues (if create audit events remain complete and immutable)

---

# 3. Countermeasures and Mitigation

## Accept
- Minor UX-level validation message simplifications can be accepted if security controls and audit semantics remain complete.

## Eliminate
- Client-side role assumptions without server-side authorization enforcement.
- Acceptance of unmanaged or unknown fields in department create payloads.
- Detailed database exception leaks in API responses.

## Mitigate

### Authentication and RBAC
- Enforce strict JWT validation and claim verification.
- Keep deny-by-default create authorization in service layer (`ADMIN`/`MANAGER` only).
- Add scope constraints so managers can only create within assigned governance boundaries.

### Input and Persistence Integrity
- Apply strict DTO validation (length, charset, normalization, allowlists).
- Enforce uniqueness constraints and transactional create semantics.
- Implement idempotency or duplicate-request protections where appropriate.

### Availability Protection
- Rate limit create operations by principal/IP.
- Detect anomalous create bursts and repeated conflict attempts.
- Tune DB write path and lock handling for controlled contention behavior.

### Logging and Audit
- Log actor role, department payload fingerprint, timestamp, and outcome.
- Store immutable/tamper-evident audit entries for create actions.
- Alert on unauthorized create attempts and repeated policy denials.

## Transfer
- Use API gateway/WAF protections for abuse throttling and request anomaly screening.
- Forward create-operation security events to SIEM for correlation and incident handling.

