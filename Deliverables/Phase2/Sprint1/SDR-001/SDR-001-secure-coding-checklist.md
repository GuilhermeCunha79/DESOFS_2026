# SDR-001 - Secure coding checklist

## Objective
Adopt a lightweight secure coding checklist for every backend change and require it during PR review.

## Implemented artifacts
- PR template: `.github/PULL_REQUEST_TEMPLATE.md`
- Automated gate: `.github/workflows/sdr-001-secure-coding-checklist.yml`

## Gate behavior
The SDR-001 gate runs on pull requests and validates:
1. Whether backend files changed.
2. Presence of section `Secure coding checklist (SDR-001)` in PR body.
3. Checked confirmations for secure coding controls (OWASP/CERT, input validation and safe error behavior, auth/authz impact, secret/logging hygiene, and test updates).

If backend files are changed and checklist confirmations are missing, the check fails and blocks merge until the PR body is corrected.

## Review usage
Developers must complete the checklist in the PR description for every backend change. Reviewers verify claims against code changes and test evidence before approval.

## Verification evidence
- Workflow run of `SDR-001 Secure Coding Checklist Gate` in pull request checks.
- Pull request description populated from `.github/PULL_REQUEST_TEMPLATE.md` with checklist items checked.
