# Threat Modeling Report - Authentication Login Functionality

---

# 1. Application Decomposition (DFD Overview)

## System Context

The login functionality allows an external client to submit credentials to `POST /api/auth/login`.
If authentication succeeds, the backend issues a JWT and records the outcome in audit logs.

System components:
- API Client (external actor)
- Auth Controller (HTTP entrypoint)
- Auth Service (credential verification and token issuance)
- User DB (user records and password hashes)
- Audit Log Store (security event traceability)

---

## DFD Diagram

![Login DFD](./images/loginDFD.png)


---

## Main Components

### Actor
- API Client (untrusted external caller)

### Processes
- AuthController `POST /api/auth/login`:
	- Receives login DTO and maps authentication failures to generic responses.
- AuthService:
	- Validates credentials.
	- Enforces throttling policy.
	- Issues JWT token.

### Data Stores
- User DB:
	- Relational store for users and password hashes.
- Audit Log Store:
	- Audit records for login attempts and outcomes.

### Trust Boundaries
- Public API boundary between external client traffic and backend authentication entrypoint.
- Internal trust boundary marker in the model around backend processing/data operations.

### Key Data Flows
- HTTPS `POST /api/auth/login` (credential submission)
- Validated login DTO (controller to service)
- Verify credentials (service to user store)
- Write login audit event (service to audit store)

---

# 2. Identify and Rank Threats (STRIDE + DREAD)

## STRIDE Threat Table

| ID | STRIDE | Threat Description | Affected Component | Attack Scenario |
|----|--------|-------------------|-------------------|----------------|
| T-1-001 | S (Spoofing) | Credential stuffing/account takeover | AuthService | Attacker reuses breached credentials to authenticate as valid users |
| T-1-002 | S (Spoofing) | Forged JWT issuance path | AuthService / token handling | Weak key handling enables creation of forged authentication context |
| T-1-003 | T (Tampering) | Login payload tampering in transit | Public API flow | MITM manipulates request payload if transport controls are weakened |
| T-1-004 | T (Tampering) | Audit event manipulation | Audit Log Store | Attacker/insider modifies login evidence to hide malicious access |
| T-1-005 | R (Repudiation) | User denies malicious login | Audit process | Incomplete audit data cannot prove who logged in and when |
| T-1-006 | I (Info Disclosure) | User enumeration via error behavior | AuthController responses | Response wording/timing reveals whether a username exists |
| T-1-007 | I (Info Disclosure) | Credential/token leakage in logs | Controller/service logging | Sensitive auth material is stored in logs and later disclosed |
| T-1-008 | D (DoS) | Brute-force login flood | AuthController / AuthService | High-rate attempts exhaust authentication and DB capacity |
| T-1-009 | D (DoS) | Password-hash verification exhaustion | AuthService | Expensive hash checks are abused to consume CPU |
| T-1-010 | E (Privilege Escalation) | Incorrect role claims in issued JWT | AuthService / JWT claims | Flawed token-claim construction grants elevated privileges |

---

## DREAD Risk Ranking

| Threat ID | Damage | Reproducibility | Exploitability | Affected Users | Discoverability | Score |
|-----------|--------|----------------|---------------|---------------|----------------|-------|
| T-1-001 | 9 | 9 | 9 | 8 | 9 | **8.8** |
| T-1-008 | 8 | 9 | 8 | 9 | 8 | **8.4** |
| T-1-006 | 6 | 9 | 8 | 8 | 9 | **8.0** |
| T-1-010 | 10 | 6 | 6 | 9 | 6 | **7.4** |
| T-1-007 | 8 | 7 | 6 | 8 | 7 | **7.2** |
| T-1-003 | 8 | 5 | 5 | 8 | 5 | **6.2** |
| T-1-004 | 7 | 6 | 5 | 7 | 5 | **6.0** |
| T-1-005 | 6 | 6 | 5 | 6 | 5 | **5.6** |

---

## Risk Prioritization

### High Risk
- T-1-001 Credential stuffing/account takeover
- T-1-008 Brute-force login flood
- T-1-006 User enumeration (enables targeted attacks)
- T-1-010 Privilege escalation via token claims

### Medium Risk
- T-1-007 Credential/token leakage
- T-1-003 Request tampering in transport path
- T-1-004 Audit trail tampering

### Low Risk
- T-1-005 Repudiation gaps (if audit integrity controls remain strong)

---

# 3. Countermeasures and Mitigation

## Accept
- Minor non-security telemetry gaps can be accepted if authentication and audit-critical fields stay mandatory.

## Eliminate
- Detailed authentication error responses that differentiate user-not-found vs wrong-password.
- Logging of raw passwords, password hashes, or full bearer tokens.
- Weak JWT signing-key management and unvalidated claim construction.

## Mitigate

### Authentication and Abuse Protection
- Enforce strong password policy and optional MFA for privileged accounts.
- Apply per-account and per-IP rate limiting with exponential backoff.
- Add lockout/challenge controls for repeated failed attempts.

### Token Security
- Use strong JWT signing keys with rotation and strict issuer/audience/expiry validation.
- Keep claims minimal and derive sensitive authorization context server-side where possible.
- Use short token TTL and secure refresh handling.

### Data and Transport Protection
- Enforce TLS and HSTS for all auth traffic.
- Normalize authentication response patterns to reduce enumeration.
- Redact secrets in logs and traces.

### Logging and Audit
- Log user identifier, source IP, timestamp, and outcome for every login attempt.
- Protect audit logs with append-only or tamper-evident storage.
- Alert on anomalous login patterns.

## Transfer
- Use managed bot-detection/identity-protection services for credential abuse defense.
- Route security telemetry to centralized SIEM for anomaly detection and retention.

