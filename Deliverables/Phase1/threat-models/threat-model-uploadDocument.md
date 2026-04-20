# 📄 Threat Modeling Report — Document Upload Functionality

---

# 1. DFD Overview

## System Context

The Document Upload functionality allows authenticated users to upload files that are validated, stored, and logged by the system.

System components:
- Frontend Web Application
- Backend API (Spring Boot)
- Database (metadata storage)
- File System (file storage)
- Audit Logging (internal service)

---

## DFD Diagram

![Upload Document DFD](./images/uploadDocumentDFD.svg)


---

## Main Components

### Actor
- User (Authenticated)

### Processes
- API Client
- Backend API (Upload Controller)
- Authentication
- Authorization
- Document Processing
- File Processing
- Audit Logging

### Data Stores
- Database (file metadata)
- File System (uploaded files)

### Trust Boundaries
- Between API Client and Backend (trusted)
- Between Backend and File System (trusted)
- Between Backend and Database (trusted)

---

# 2. Identify and Rank Threats (STRIDE + DREAD)

---

## STRIDE Threat Table

| ID | STRIDE | Threat Description | Affected Component           | Attack Scenario |
|----|--------|-------------------|------------------------------|----------------|
| T-6-001 | S (Spoofing) | JWT token theft or forgery | Authentication (Backend API) | Attacker reuses stolen JWT to upload files |
| T-6-002 | S (Spoofing) | User impersonation via session hijack | Backend                      | Attacker uploads files as another user |
| T-6-003 | T (Tampering) | File content modified in transit | Network / Upload API         | MITM modifies uploaded file payload |
| T-6-004 | T (Tampering) | Malicious file disguised as safe type | File Processing              | Upload of executable disguised as image |
| T-6-005 | T (Tampering) | Path traversal attack | File Processing              | `../../etc/passwd` written outside upload dir |
| T-6-006 | R (Repudiation) | User denies file upload | Audit Logging                | Missing or incomplete audit trail |
| T-6-007 | I (Info Disclosure) | Unauthorized file access | File System                  | Predictable file paths allow file download |
| T-6-008 | I (Info Disclosure) | Metadata leakage | Database                     | Sensitive file metadata exposed via API |
| T-6-009 | D (DoS) | Large file upload exhaustion | Upload Controller            | Storage or memory exhaustion via large files |
| T-6-010 | D (DoS) | Zip bomb / decompression abuse | File Processing              | CPU exhaustion via compressed files |
| T-6-011 | E (Privilege Escalation) | Upload to restricted system path | File Processing              | Overwrite system files via path manipulation |
| T-6-012 | E (Privilege Escalation) | Bypass upload authorization | Backend API                  | Unauthenticated upload request accepted |

---

## DREAD Risk Ranking

| Threat ID | Damage | Reproducibility | Exploitability | Affected Users | Discoverability | Score |
|-----------|--------|----------------|---------------|---------------|----------------|-------|
| T-6-005 | 9 | 8 | 8 | 10 | 9 | **8.8** |
| T-6-004 | 9 | 9 | 9 | 8 | 8 | **8.6** |
| T-6-001 | 10 | 6 | 7 | 10 | 6 | **7.8** |
| T-6-009 | 8 | 8 | 7 | 9 | 7 | **7.8** |
| T-6-011 | 9 | 7 | 7 | 9 | 6 | **7.6** |
| T-6-003 | 8 | 6 | 6 | 8 | 7 | **7.0** |
| T-6-008 | 6 | 7 | 7 | 7 | 7 | **6.8** |
| T-6-006 | 7 | 6 | 6 | 6 | 5 | **6.0** |

---

## Risk Prioritization

### High Risk
- T-6-005 Path Traversal
- T-6-004 Malicious File Upload
- T-6-001 JWT Spoofing
- T-6-009 Storage Exhaustion

### Medium Risk
- T-6-011 Privilege Escalation
- T-6-003 File Tampering
- T-6-008 Metadata leakage

### Low Risk
- T-6-006 Repudiation issues (if logs exist and are secure)

---

# 3. Countermeasures and Mitigation

---

## Accept
- Low impact logging inconsistencies (if centralized audit system exists)

---

## Eliminate
- User-controlled file paths
- Direct filesystem exposure from API input
- Execution permissions on upload directories

---

## Mitigate

### Authentication & Access Control
- Strict JWT validation (signature, expiry, issuer)
- Enforce authorization checks on upload endpoint

### File Security
- Server-side file validation (MIME, extension, signature)
- Generate server-side filenames (no user input paths)
- Restrict upload directory access
- Prevent execution of uploaded files

### System Protection
- File size limits
- Rate limiting per user/IP
- Sandbox processing for uploaded files

### Data Protection
- Encrypt sensitive files at rest (if needed)
- Use randomized file identifiers

### Logging & Audit
- Immutable audit logs
- Include userId, timestamp, IP, file hash
- Monitor anomalous upload patterns

---

## Transfer

- External storage (e.g., S3-compatible object storage)
- External antivirus/malware scanning service
- External file processing service (sandboxed environment)