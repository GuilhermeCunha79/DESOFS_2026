# Threat Modeling Report - Authentication Registration Functionality

---

# 1. Application Decomposition (DFD Overview)

## System Context

The registration functionality allows unauthenticated clients to submit user data to `POST /api/auth/register`.
The backend validates input, enforces registration rules, persists a new user with safe defaults, and logs the outcome.

System components:
- API Client (external actor)
- Auth Controller (HTTP registration entrypoint)
- User Service (registration and role assignment logic)
- User DB (identity and credential persistence)
- Audit Log Store (registration traceability)

---

## DFD Diagram

![Registration DFD](./images/registrationDFD.png)


---

## Main Components

### Actor
- API Client (untrusted external caller)

### Processes
- AuthController `POST /api/auth/register`:
	- Receives registration DTO and forwards validated payload.
- UserService:
	- Applies registration rules.
	- Assigns default role.
	- Persists new user.

### Data Stores
- User DB:
	- Relational store for users and credential hashes with uniqueness constraints.
- Audit Log Store:
	- Registration attempt and outcome records.

### Trust Boundaries
- Public API boundary for unauthenticated registration traffic.
- Internal trust boundary marker in the model around backend processing/data operations.

### Key Data Flows
- HTTPS `POST /api/auth/register` (public registration request)
- Validated registration DTO (controller to service)
- Create user record (service to user store)
- Write audit event (service to audit store)

---

# 2. Identify and Rank Threats (STRIDE + DREAD)

## STRIDE Threat Table

| ID | STRIDE | Threat Description | Affected Component | Attack Scenario |
|----|--------|-------------------|-------------------|----------------|
| T-2-001 | S (Spoofing) | Fake identity creation | Registration flow | Attacker creates accounts with forged or disposable identity data |
| T-2-002 | S (Spoofing) | Automated bot registration | Public API boundary | Botnet creates many accounts to enable later abuse |
| T-2-003 | T (Tampering) | Registration payload tampering | AuthController / UserService | Malicious payload attempts to bypass validation constraints |
| T-2-004 | T (Tampering) | Role field injection | UserService | Attacker submits elevated role in request and gains extra privileges |
| T-2-005 | R (Repudiation) | User denies account creation | Audit process | Missing evidence makes account-origin investigations unreliable |
| T-2-006 | I (Info Disclosure) | User enumeration on duplicates | Controller responses | Duplicate-user errors reveal which usernames/emails exist |
| T-2-007 | I (Info Disclosure) | PII leakage in logs/errors | Logging/response handling | Sensitive registration data becomes exposed via logs or API responses |
| T-2-008 | D (DoS) | Registration flood | AuthController / UserService | High-rate signup attempts exhaust CPU/DB capacity |
| T-2-009 | D (DoS) | Hashing-cost exhaustion | UserService | Expensive password hashing is abused to consume resources |
| T-2-010 | E (Privilege Escalation) | Unsafe default role assignment | UserService | Misconfiguration gives new users elevated role permissions |

---

## DREAD Risk Ranking

| Threat ID | Damage | Reproducibility | Exploitability | Affected Users | Discoverability | Score |
|-----------|--------|----------------|---------------|---------------|----------------|-------|
| T-2-004 | 9 | 8 | 8 | 9 | 8 | **8.4** |
| T-2-008 | 8 | 9 | 8 | 8 | 8 | **8.2** |
| T-2-006 | 6 | 9 | 8 | 8 | 9 | **8.0** |
| T-2-001 | 7 | 9 | 8 | 7 | 9 | **8.0** |
| T-2-010 | 9 | 7 | 7 | 9 | 6 | **7.6** |
| T-2-003 | 7 | 8 | 7 | 7 | 7 | **7.2** |
| T-2-007 | 7 | 7 | 6 | 8 | 7 | **7.0** |
| T-2-005 | 6 | 6 | 5 | 6 | 5 | **5.6** |

---

## Risk Prioritization

### High Risk
- T-2-004 Role field injection/elevation at registration
- T-2-008 Registration flood abuse
- T-2-006 User enumeration on registration errors
- T-2-010 Unsafe default role assignment

### Medium Risk
- T-2-001 Fake identity creation
- T-2-003 Registration payload tampering
- T-2-007 PII disclosure in logs/errors

### Low Risk
- T-2-005 Repudiation issues (if audit controls are complete and immutable)

---

# 3. Countermeasures and Mitigation

## Accept
- Low-impact UX telemetry gaps can be accepted if identity, role assignment, and audit fields remain complete.

## Eliminate
- Any client-controlled role assignment input.
- Verbose duplicate-user error semantics that enable enumeration.
- Logging of full registration payload fields that are not required for security audit.

## Mitigate

### Identity and Access Controls
- Assign role server-side only (`USER` by default), ignore client role fields.
- Enforce strict DTO validation (format, length, charset, and allowlists).
- Add optional out-of-band verification (email/phone) before account activation.

### Abuse Protection
- Apply per-IP and per-identity rate limiting for registration.
- Add CAPTCHA/challenge controls for anomalous registration patterns.
- Monitor spikes in account creation and repeated source patterns.

### Data Protection
- Hash passwords using strong adaptive algorithms and tuned cost factors.
- Return generic registration failure responses to reduce enumeration.
- Redact PII in logs and traces.

### Logging and Audit
- Record registration attempts with request metadata and security outcome.
- Protect audit logs with integrity controls and retention policy.
- Alert on suspicious registration campaigns.

## Transfer
- Use managed anti-automation and bot detection services for public registration endpoints.
- Integrate centralized SIEM/SOAR pipelines for registration abuse detection.

