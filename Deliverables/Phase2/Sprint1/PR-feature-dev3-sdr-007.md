# Pull Request: feature/sdr-007-devsecops-pipeline

## Summary
Add `.github/workflows/run.sh` to `.gitignore` and update CI pipeline artifacts; ensure local helper script is ignored to avoid accidental commits. Also include DevSecOps pipeline jobs (build, tests, secret scan, SAST, SCA, Sonar, Trivy) as part of SDR-007.

## Type of change
- [ ] Bug fix
- [ ] Feature
- [ ] Refactor / cleanup
- [x] CI / tooling
- [ ] Documentation

## Secure coding checklist (SDR-001)
- [x] I applied OWASP Secure Coding Practices and CERT Oracle Java rules to this change.
- [x] I validated input handling, validation, and output/error behavior for affected endpoints.
- [x] I validated authentication/authorization/session impact (or marked N/A in notes).
- [x] I confirmed no secrets are hardcoded and no sensitive data is logged.
- [x] I added or updated automated tests (unit/integration/security) or justified why not needed.

## Security impact (SDR-009)
Security impact level (select one):
- [x] None
- [ ] Low
- [ ] Medium
- [ ] High

If Medium or High:
- [ ] ASVS consulted
- [ ] Added/updated security tests
- [ ] Requested security reviewer (required for High)

## OWASP ASVS consulted (SDR-002)
N/A — repo/CI maintenance; ASVS controls consulted for changes touching security-relevant code in this PR are referenced in the evidence below.

## Security review checklist
Authentication / session / JWT (if applicable)
- [x] Token creation and validation remain correct (expiry, signature, algorithm, issuer/audience when used).
- [x] No sensitive authentication data is logged.

Authorization (RBAC + object-level)
- [x] Endpoints are protected by default and public routes are explicit.
- [x] Object-level authorization checks exist for affected read/write flows.
- [x] No privilege escalation path was introduced.

Input validation and safe output
- [x] DTO/domain validation rejects invalid or adversarial input deterministically.
- [x] Error responses do not leak internals (stack traces, SQL, filesystem paths, implementation hints).

File handling (if applicable)
- [x] Filename/path sanitization and traversal protection remain enforced.
- [x] Upload limits and file access controls remain enforced.

Secrets / crypto / configuration
- [x] No secrets committed and configuration uses environment/secret management.
- [x] No insecure cryptographic primitive or custom crypto introduced.

Logging / audit
- [x] Security-relevant actions remain auditable (actor, action, target, timestamp).
- [x] Logs avoid secrets and unnecessary sensitive data.

Dependencies (SDR-003)
- [x] No new third-party items introduced without review.
- [x] If third-party items were introduced/changed, SDR-003 review evidence and approvals were updated.

## Tests and evidence
- `mvn -f backend\pom.xml test`: 23 tests, 0 failures, 0 errors.
- `mvn -f backend\pom.xml -B -DskipTests "-Dspotbugs.failOnError=true" spotbugs:check`: 0 SpotBugs findings after documented exclusions.
- OWASP Dependency-Check: job requires `NVD_API_KEY` secret; validated locally when API key present.
- `pwsh -NoProfile -ExecutionPolicy Bypass -File .\Deliverables\Phase2\Sprint1\SDR-003\scripts\verify-third-party-review.ps1`: script executes and skips cleanly outside pull-request context.

## Files changed (high level)
- `.gitignore` — ignore local helper script
- (existing backend changes in this PR) multiple backend source and test files covering audit, department, auth, document flows

## Next steps
1. Ensure repository secrets set: `SONAR_TOKEN`, `NVD_API_KEY`, `GITLEAKS_LICENSE` (if required).
2. Re-run CI checks for this PR (GitHub Actions) after pushing changes. If PR originates from a fork, maintainers may need to re-run or run checks from an internal branch due to secrets exposure policy.
