
# SDR-009 - Security-focused peer review

Security-focused peer review ensures all security-impacting pull requests receive appropriate, documented human review before merge.
Pull Requests that touch sensitive areas must declare security impact and include review evidence.

## Summary
This control combines three mechanisms:
- PR security checklist - document impact and validation steps in the PR description using the template below.
- Sensitive-path ownership - `.github/CODEOWNERS` routes reviews to security owners for sensitive files.
- Automated PR gate - workflow that rejects PRs touching sensitive paths unless required checklist sections are completed.

## Automated gate & review routing

Sensitive-path ownership
- File: `.github/CODEOWNERS`
- Purpose: automatically request review from security owners when PRs touch security-sensitive areas.

Automated PR gate
- File: `.github/workflows/sdr-009-security-focused-peer-review.yml`
- Purpose: fails the gate if a PR modifies security-sensitive paths and the PR description does not include the required
sections and confirmations (e.g., OWASP ASVS consulted, security tests updated) for Medium/High impact.

How the gate works
1. Collect changed files in the PR.
2. Match changed paths against configured sensitive prefixes (examples: auth/, user/, documents/, security config, workflows).
3. If a match is found, validate the PR description contains the required sections and confirmations.

This prevents merging security-impacting changes without explicit acknowledgement and review routing.
It does not replace manual verification - reviewers must validate the claims.

## Branch protection (recommended configuration)
On the default branch (main) enable:
- Require a pull request before merging
- Require approvals
- Require review from Code Owners (enforces `.github/CODEOWNERS`)

## Operating procedure
1) Developer opens a PR
- If touching sensitive paths, declare Medium or High impact.
- For Medium/High: confirm OWASP ASVS consulted and security tests added/updated.
- Complete the checklist and provide testing evidence.

2) Security-focused review (manual)
- Security reviewers verify the checklist items and the implementation (auth, auth, logging, file handling, secrets, tests).

3) Merge
- Merge only when the SDR-009 gate passes, required reviewers (including code owners) approve, and CI checks pass.

## Verification artifacts (evidence)
Good evidence includes a PR showing:
- PR description using the template with checklist completed
- SDR-009 Security Review Gate ran and passed
- Security/code-owner approval(s) present in the review history

---

## PR template
**Describe the change and why it is needed.**

### Type of change
- Bug fix
- Feature
- Refactor / cleanup
- CI / tooling
- Documentation

### Security impact (SDR-009)

Mark the security impact level and complete the checklist when applicable.

**Security impact level (select one):**
- None — no security-relevant behavior, config, dependencies, or surface changed
- Low — minor change; no auth/authz, file handling, secrets, crypto, or logging changes
- Medium — touches validation, error handling, logging/audit, or data access patterns
- High — touches authn/authz/session/JWT, file upload/download/storage, secrets/crypto, access control rules, or introduces new dependencies

**If Medium or High:**
- I consulted OWASP ASVS sections relevant to this change (link/notes below)
- I added/updated security tests (negative/abuse cases) and CI is green
- I requested review from a trained security reviewer (required for High)

### OWASP ASVS consulted (links/notes)
(Add relevant OWASP ASVS links or notes here)

### Security review checklist
Complete applicable items or mark **N/A** with a short reason.

**Authentication / Session / JWT (if applicable)**
- Token creation/validation correct (expiry, signature, algorithm, audience/issuer if used)
- No sensitive auth data logged (tokens, passwords, secrets)

**Authorization (RBAC + object-level)**
- Endpoints protected by default; public endpoints explicitly allowed
- Object-level checks enforced for reads and writes (owner/department/role)
- No privilege escalation paths introduced

**Input validation / output safety**
- Request DTOs validated; server rejects invalid/adversarial input deterministically
- Error responses do not leak internals (stack traces, SQL, filesystem paths, hints)

**File handling (upload/download/storage)**
- Filenames/paths sanitized; directory traversal prevented
- Size/type limits enforced where required
- Access control enforced for retrieval and deletion

**Secrets / crypto / config**
- No secrets committed; configuration uses environment variables or secret manager
- Crypto uses modern primitives and safe defaults (no custom crypto)

**Logging / audit**
- Security-relevant actions produce auditable events (actor, action, target, timestamp)
- Logs avoid PII/secrets; log levels appropriate

**Dependencies**
- If adding/updating deps: SDR-003 evidence provided and version is pinned
