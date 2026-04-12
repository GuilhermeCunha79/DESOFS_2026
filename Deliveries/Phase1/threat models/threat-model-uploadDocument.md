# 📄 Threat Modeling Report — Document Upload Functionality

---

# 1. Application Decomposition (DFD Overview)

## 🧩 System Context

The Document Upload functionality allows authenticated users to upload files that are validated, stored, and logged by the system.

System components:
- Frontend Web Application
- Backend API (Spring Boot)
- Database (metadata storage)
- File System (file storage)
- Audit Logging (internal service)

---

## 📊 DFD Diagram (Level 1 Overview)

![Upload Document DFD](./images/uploadDocumentDFD.png)


---

## 🧱 Main Components

### 👤 Actor
- User (Authenticated)

### 🖥️ Processes
- Frontend (Upload UI)
- Backend API (Upload Controller)
- Document Service
- File System Service
- Audit Logging Service (internal)

### 💾 Data Stores
- Database (file metadata)
- File System (uploaded files)

### Trust Boundaries
- Between User and Frontend (trusted)
- Between Frontend and Backend (trusted)
- Between Backend and File System (trusted)
- Between Backend and Database (trusted)

---

# 2. Identify and Rank Threats (STRIDE + DREAD)

---

## 🛡️ STRIDE Threat Table

| ID | STRIDE | Threat Description | Affected Component | Attack Scenario |
|----|--------|-------------------|-------------------|----------------|
| T1 | S (Spoofing) | JWT token theft or forgery | Authentication (Backend API) | Attacker reuses stolen JWT to upload files |
| T2 | S (Spoofing) | User impersonation via session hijack | Frontend / Backend | Attacker uploads files as another user |
| T3 | T (Tampering) | File content modified in transit | Network / Upload API | MITM modifies uploaded file payload |
| T4 | T (Tampering) | Malicious file disguised as safe type | File Validation Module | Upload of executable disguised as image |
| T5 | T (Tampering) | Path traversal attack | File Storage Handler | `../../etc/passwd` written outside upload dir |
| T6 | R (Repudiation) | User denies file upload | Audit Logging Service | Missing or incomplete audit trail |
| T7 | I (Info Disclosure) | Unauthorized file access | File System | Predictable file paths allow file download |
| T8 | I (Info Disclosure) | Metadata leakage | Database API | Sensitive file metadata exposed via API |
| T9 | D (DoS) | Large file upload exhaustion | Upload Controller | Storage or memory exhaustion via large files |
| T10 | D (DoS) | Zip bomb / decompression abuse | Validation Module | CPU exhaustion via compressed files |
| T11 | E (Privilege Escalation) | Upload to restricted system path | File Storage Handler | Overwrite system files via path manipulation |
| T12 | E (Privilege Escalation) | Bypass upload authorization | Backend API | Unauthenticated upload request accepted |

---

## 📊 DREAD Risk Ranking

| Threat ID | Damage | Reproducibility | Exploitability | Affected Users | Discoverability | Score |
|-----------|--------|----------------|---------------|---------------|----------------|-------|
| T5 | 9 | 8 | 8 | 10 | 9 | **8.8** |
| T4 | 9 | 9 | 9 | 8 | 8 | **8.6** |
| T1 | 10 | 6 | 7 | 10 | 6 | **7.8** |
| T9 | 8 | 8 | 7 | 9 | 7 | **7.8** |
| T11 | 9 | 7 | 7 | 9 | 6 | **7.6** |
| T3 | 8 | 6 | 6 | 8 | 7 | **7.0** |
| T8 | 6 | 7 | 7 | 7 | 7 | **6.8** |
| T6 | 7 | 6 | 6 | 6 | 5 | **6.0** |

---

## 📌 Risk Prioritization

### 🔴 High Risk
- T5 Path Traversal
- T4 Malicious File Upload
- T1 JWT Spoofing
- T9 Storage Exhaustion

### 🟠 Medium Risk
- T11 Privilege Escalation
- T3 File Tampering
- T8 Metadata leakage

### 🟡 Low Risk
- T6 Repudiation issues (if logs exist and are secure)

---

# 3. Countermeasures and Mitigation

---

## 🛡️ Accept
- Low impact logging inconsistencies (if centralized audit system exists)

---

## 🧹 Eliminate
- User-controlled file paths
- Direct filesystem exposure from API input
- Execution permissions on upload directories

---

## 🛠️ Mitigate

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
- Malware scanning (optional but recommended)
- Sandbox processing for uploaded files

### Data Protection
- Encrypt sensitive files at rest (if needed)
- Use randomized file identifiers

### Logging & Audit
- Immutable audit logs
- Include userId, timestamp, IP, file hash
- Monitor anomalous upload patterns

---

## 🔁 Transfer

- External storage (e.g., S3-compatible object storage)
- External antivirus/malware scanning service
- External file processing service (sandboxed environment)