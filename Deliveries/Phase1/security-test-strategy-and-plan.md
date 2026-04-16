# Phase 1 - Security Test Strategy and Detailed Plan

## 1. Test Strategy Objective
Define a design-stage verification strategy for Phase 2 implementation.

Goals:
- Convert requirements and threats into executable security tests.
- Prioritize tests by risk and implementation order.
- Maintain explicit traceability to requirement, threat, control, and ASVS references.


## 2. Security Testing Methodology 


### 2.1 Shift-Left Security Methodology
Objective: Define the core methodology that will govern our DevSecOps workflow during Phase 2 implementation.

Instead of treating security as a final gate, our methodology adopts a Shift-Left approach, integrating security testing continuously from design through deployment.

Core Methodological Principles for Phase 2:
- Threat-Informed Backlog: Security acceptance criteria and negative testing scenarios (derived from our Abuse Cases) will be defined as first-class work items in sprint planning before coding begins.
- Link each planned security test to requirement IDs (`FR-*`, `SR-*`, `NFR-*`) and threat IDs (`T-*`) before coding starts.
- Continuous Automation: Fast security feedback loops (Unit, SAST, SCA) will be enforced on every pull request, preventing insecure code patterns from merging into the main branch.
- Apply deny-by-default authorization verification in service-layer tests.


### 2.2 Static Application Security Testing (SAST)
Objective: detect insecure coding patterns early in Java source code and configuration before runtime.

Planned tooling and usage:
- SonarQube: Static Application Security Testing (SAST) tool to identify code quality issues and security vulnerabilities before runtime.
- SonarLint: IDE plugin to perform real-time static analysis while developers write code.

Primary rules of interest for this project:

- Injection Vulnerabilities: Strict detection of unparameterized database queries and unsafe data access patterns. This directly addresses our identified SQL injection misuse case (AB-013) and mitigates the high-priority threat T-017.

- Insecure File Handling & Path Traversal: Enforcement of canonical path verification to prevent attackers from escaping the intended storage root. This rule is critical to mitigate the traversal scenarios defined in AB-009 and T-010.

- Broken Access Control & IDOR: Detection of missing method-level security annotations and insecure ownership validations. This automated check supports the mitigation of unauthorized profile/department access (AB-005, AB-006, AB-007) and related threats (T-006, T-007).

- Hardcoded Secrets and Weak Bootstrap: Identification of plain-text credentials, tokens, or weak default configurations committed to the source code, directly supporting our operational security priorities (AB-012, T-014, T-015).

- Improper Error Handling & Information Exposure: Detection of generic exception handling that could leak sensitive stack traces or system details, mitigating the risk of over-detailed error responses (T-012).


### 2.3 Software Composition Analysis (SCA)
Objective: identify vulnerable third-party libraries and transitive dependencies before release.

Planned tooling and usage:
- Dependabot: continuous dependency advisory monitoring and automated update pull requests.
- Snyk: full dependency graph scan during CI for Maven packages.

Coverage scope:
- `backend/pom.xml` direct and transitive dependencies.
- Base image and package risks where applicable to containerized runtime.
- Risk Mitigation Focus: Preventing inherited vulnerabilities that could bypass our primary security controls, such as vulnerable JWT parsers enabling token forgery (T-003) or unsafe file-handling libraries facilitating traversal/malicious uploads (T-010, T-011).

SCA gate policy:
- Fail pipeline on vulnerabilities with CVSS >= 7.0 unless approved exception exists.
- Prioritize fixes for internet-exposed attack paths (auth, document handling, file I/O).
- Enforce dependency update cadence and verify fix effectiveness with rescan.


### 2.4 Security Unit and Integration Testing
Objective: enforce security requirements as executable tests in the codebase.

Security Unit Test Plan:

- RBAC Policy Assertions: Use parameterized JUnit tests to validate method-level role decisions (matrix of ADMIN, MANAGER, USER), ensuring a strictly "deny-by-default" response for unmapped roles (T-005).

- Sanitization & Input Logic: Test utility classes responsible for filename sanitization and canonical path verification against known traversal strings (e.g., ../, null bytes). This guarantees the foundational logic resisting AB-009 and T-010 works in isolation.

- Token Handling Logic: Unit test the JWT utility classes to ensure expired, malformed, or incorrectly signed tokens throw the expected cryptographic exceptions natively (AB-003, T-003)

Security Integration Test Plan:

- Endpoint Authorization (MockMvc): Execute mock HTTP requests to verify that protected endpoints correctly return 401 Unauthorized (missing/invalid tokens) or 403 Forbidden (insufficient roles), addressing session abuse scenarios (AB-004, T-004).

- Cross-Tenant Restrictions: Instantiate isolated test environments with seeded data (e.g., Mock DB) to assert that cross-department and cross-user document actions are physically denied by the persistence layer, mitigating IDOR and governance bypasses (AB-005, AB-007, T-006, T-008).

- Injection Safety in Repositories: Write Spring Data JPA integration tests passing adversarial payloads (e.g., ' OR 1=1--) into query parameters to strictly prove the ORM layer neutralizes them natively (AB-013, T-017).


### 2.5 DAST and IAST for Running API Security Validation
Objective: validate runtime behavior against real attack patterns, focusing on authorization abuse and injection vectors.

DAST approach (OWASP ZAP):
- Run authenticated scans against a deployed test environment with seeded roles (`ADMIN`, `MANAGER`, `USER`).
- Execute baseline scan on pull requests and deeper active scan in scheduled/nightly pipelines.
- Include targeted attack scripts for project-critical threats.

DAST Focus Areas & Threat Traceability:

- Authentication & Session Abuse: Fuzzing login and registration endpoints to validate rate-limiting and anti-automation controls (AB-001, AB-002, T-001, T-002). Testing token forgery, expiration, and reuse scenarios against the running gateway (AB-003, AB-004, T-003, T-004).

- Broken Access Control (BAC) & IDOR: Attempting vertical privilege escalation and horizontal cross-tenant access. This dynamically validates our mitigations against unauthorized profile updates, governance bypasses, and cross-department document access (AB-005, AB-006, AB-007, AB-008, T-006, T-007, T-008).

- Injection & Path Traversal: Sending adversarial payloads (SQLi strings, OS command operators, encoded traversal variants like ../) against exposed request parameters and upload flows to verify runtime rejection (AB-009, AB-013, T-010, T-017).

IAST approach:
- Enable IAST instrumentation during integration test execution in a controlled environment.
- Correlate request input sources to sensitive sinks (filesystem access, command execution, persistence layer).
- Flag confirmed exploitable flows with code-level context to accelerate remediation.

DAST/IAST gate policy:
- Fail release gate on confirmed exploitable `High`/`Critical` findings.
- Require security sign-off for unresolved runtime findings.




### 2.6 Pipeline Integration as Security Gates (GitHub Actions)
Security tooling is integrated as progressive gates before deployment.

Planned CI security flow:
1. Build and unit tests.
2. SAST (SonarQube in CI, with SonarLint feedback during development).
3. SCA (Dependabot alerts + Snyk scan).
4. Integration tests with security assertions and IAST instrumentation.
5. DAST against running API test environment.
6. Security gate decision before deploy.

Gate decision criteria:
- No open `Critical` findings from SAST, SCA, DAST, or IAST.
- No open `High` findings in internet-exposed attack surfaces.
- Required security unit/integration suites must pass.


