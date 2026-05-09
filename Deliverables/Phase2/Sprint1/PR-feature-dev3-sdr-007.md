# Pull Request: feature/dev3/sdr-007-devsecops-pipeline

## Summary
Add `.github/workflows/run.sh` to `.gitignore` to avoid committing a local helper script used for manual execution of the DevSecOps pipeline.

## Type of change
- [ ] Bug fix
- [ ] Feature
- [ ] Refactor / cleanup
- [x] CI / tooling
- [ ] Documentation

## Secure coding checklist (SDR-001)
- [ ] I applied OWASP Secure Coding Practices and CERT Oracle Java rules to this change.  
  Note: N/A — this change only updates repository ignore rules, no backend code modified.
- [ ] I validated input handling, validation, and output/error behavior for affected endpoints.  
  Note: N/A
- [ ] I validated authentication/authorization/session impact (or marked N/A in notes).  
  Note: N/A
- [x] I confirmed no secrets are hardcoded and no sensitive data is logged.
- [ ] I added or updated automated tests (unit/integration/security) or justified why not needed.  
  Note: Not required for `.gitignore` change.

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
N/A — non-functional repository maintenance change.

## Security review checklist
Authentication / session / JWT (if applicable)
- [ ] Token creation and validation remain correct (expiry, signature, algorithm, issuer/audience when used). — N/A
- [ ] No sensitive authentication data is logged. — N/A

Authorization (RBAC + object-level)
- [ ] Endpoints are protected by default and public routes are explicit. — N/A
- [ ] Object-level authorization checks exist for affected read/write flows. — N/A
- [ ] No privilege escalation path was introduced. — N/A

Input validation and safe output
- [ ] DTO/domain validation rejects invalid or adversarial input deterministically. — N/A
- [ ] Error responses do not leak internals. — N/A

File handling (if applicable)
- [ ] Filename/path sanitization and traversal protection remain enforced. — N/A
- [ ] Upload limits and file access controls remain enforced. — N/A

Secrets / crypto / configuration
- [x] No secrets committed and configuration uses environment/secret management.
- [ ] No insecure cryptographic primitive or custom crypto introduced. — N/A

Logging / audit
- [ ] Security-relevant actions remain auditable (actor, action, target, timestamp). — N/A
- [ ] Logs avoid secrets and unnecessary sensitive data. — N/A

Dependencies (SDR-003)
- [x] No new third-party items introduced.
- [ ] If third-party items were introduced/changed, SDR-003 review evidence and approvals were updated. — N/A

## Tests and evidence
- Branch: `feature/dev3/sdr-007-devsecops-pipeline` (created locally).  
- Commit: `ci: ignore local run.sh helper script` (local commit on branch).  
- Files changed:
  - `.gitignore`: added entry to ignore local helper script.
- Rationale / notes:
  - The helper script is at `.github/workflows/run.sh` and is intended for local/manual execution only; adding it to `.gitignore` prevents accidental commits and potential leakage of local configs.
  - No backend source code, build logic, or CI workflow definitions were changed.
  - No secrets were added or altered.

## Next steps
1. Push the branch and open a Pull Request:
```bash
git push origin feature/dev3/sdr-007-devsecops-pipeline
# then open PR via GitHub UI or CLI:
# gh pr create --fill --base main --head feature/dev3/sdr-007-devsecops-pipeline
```
2. Optionally request a quick peer review to confirm the change.
