# Threat Modeling Report - Document Deletion Functionality

---

# 1. DFD Overview

## System Context

The document deletion functionality allows authenticated callers to request deletion using `DELETE /api/documents/{id}`.
Requests cross the public API boundary, pass through JWT validation, reach controller/service logic, affect document persistence, and generate audit events.

System components:
- API Client (authenticated actor)
- Security Filter Chain + JWT Authentication Filter
- Document Controller (delete endpoint)
- Document DB (document metadata/persistence state)
- Audit Log Store (deletion accountability)

---

## DFD Diagram

![Delete Document DFD](./images/deleteDocumentDFD.svg)


---

## Main Components

### Actor
- API Client

### Processes
- Backend API (document deletion endpoint)
- Authentication
- Authorization
- Delete Document Processing
- File Processing
- Audit Logging

### Data Stores
- Database (document records and audit entries)
- File System (stored files)

### Trust Boundaries
- Between API Client and Backend API (public API boundary)
- Between document deletion processing and Database (internal trust boundary)
- Between file processing and File System (internal trust boundary)

---

# 2. Identify and Rank Threats (STRIDE + DREAD)

## STRIDE Threat Table

| ID | STRIDE | Threat Description | Affected Component | Attack Scenario |
|----|--------|-------------------|-------------------|----------------|
| T-3-001 | S (Spoofing) | Stolen JWT used for deletion | Authentication | Attacker uses a compromised token to delete victim documents |
| T-3-002 | S (Spoofing) | Token replay from intercepted context | Between API Client and Backend API (public API boundary) | Captured bearer token is replayed to trigger repeated deletes |
| T-3-003 | T (Tampering) | IDOR on document identifier | Authorization / Delete Document Processing | Caller manipulates `{id}` to delete documents outside ownership/scope |
| T-3-004 | T (Tampering) | Request parameter tampering | Backend API (document deletion endpoint) / Delete Document Processing | Crafted delete requests bypass intended constraints or target incorrect records |
| T-3-005 | R (Repudiation) | Deleter denies action | Audit Logging | Missing actor/context in logs prevents forensic attribution |
| T-3-006 | I (Info Disclosure) | Existence disclosure via delete responses | Backend API (document deletion endpoint) | Different responses reveal whether a document ID exists |
| T-3-007 | I (Info Disclosure) | Leaked deletion metadata | Audit Logging | Sensitive document identifiers leak through logs or traces |
| T-3-008 | D (DoS) | Delete flood/data-loss abuse | Backend API (document deletion endpoint) / Database (document records and audit entries) / File System (stored files) | High-rate delete requests degrade availability and integrity |
| T-3-009 | D (DoS) | DB lock/contention amplification | Database (document records and audit entries) | Concurrent deletes cause lock pressure and service degradation |
| T-3-010 | E (Privilege Escalation) | Broken authorization on delete | Authorization | User role can delete documents beyond policy permissions |
| T-3-011 | E (Privilege Escalation) | Scope bypass for department ownership | Authorization | Caller escalates by deleting cross-department documents |

---

## DREAD Risk Ranking

| Threat ID | Damage | Reproducibility | Exploitability | Affected Users | Discoverability | Score |
|-----------|--------|----------------|---------------|---------------|----------------|-------|
| T-3-003 | 10 | 9 | 8 | 9 | 9 | **9.0** |
| T-3-010 | 10 | 8 | 7 | 9 | 8 | **8.4** |
| T-3-001 | 9 | 7 | 7 | 9 | 6 | **7.6** |
| T-3-008 | 8 | 8 | 7 | 8 | 7 | **7.6** |
| T-3-006 | 6 | 8 | 8 | 7 | 8 | **7.4** |
| T-3-004 | 8 | 7 | 7 | 8 | 7 | **7.4** |
| T-3-011 | 8 | 7 | 6 | 8 | 6 | **7.0** |
| T-3-009 | 7 | 7 | 6 | 7 | 6 | **6.6** |
| T-3-005 | 7 | 6 | 6 | 7 | 5 | **6.2** |

---

## Risk Prioritization

### High Risk
- T-3-003 IDOR on delete target
- T-3-010 Broken authorization allowing unauthorized deletions
- T-3-001 Stolen JWT misuse
- T-3-008 Delete flood abuse

### Medium Risk
- T-3-004 Request tampering leading to wrong-target deletion
- T-3-006 Existence disclosure via delete responses
- T-3-011 Scope bypass across ownership/department boundaries

### Low Risk
- T-3-005 Repudiation issues (if audit events are complete and immutable)

---

# 3. Countermeasures and Mitigation

## Accept
- Minor non-security metadata omissions can be accepted if actor identity, target ID, and outcome remain mandatory in audit records.

## Eliminate
- Authorization logic that relies only on client-supplied identifiers.
- Verbose delete responses that disclose record existence.
- Direct delete permissions without ownership/scope checks in service layer.

## Mitigate

### Authentication and Authorization
- Enforce strict JWT validation (signature, expiry, issuer, audience).
- Apply deny-by-default delete authorization in service layer.
- Validate caller role and document ownership/department scope before deletion.

### Request and Data Integrity
- Validate and normalize `{id}` parameters before repository access.
- Use transactional delete semantics to avoid partial inconsistent state.
- Consider soft-delete plus retention/restore controls for high-value records.

### Availability Protection
- Rate limit destructive operations per principal and per source.
- Add anomaly detection for bursts of delete actions.
- Apply DB safeguards (timeouts, lock tuning, and retries with backoff).

### Logging and Audit
- Log actor ID, target document ID, timestamp, source IP, and outcome.
- Protect audit data with tamper-evident storage and restricted write paths.
- Alert on suspicious delete patterns (cross-department or bulk behavior).

## Transfer
- Use centralized WAF/API gateway policies for brute-force and request anomaly filtering.
- Send security events to external SIEM for retention, correlation, and incident response.

