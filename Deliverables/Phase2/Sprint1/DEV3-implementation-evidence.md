# Dev3 Sprint 1 Implementation Evidence

Date: 2026-05-09

## Scope
Dev3 scope from Sprint 1 planning:

- FR-006 Department management and membership
- FR-010 Immutable audit trail generation
- NFR-003 Repeatable schema evolution
- NFR-004 Automated build and security gates
- SR-010 Audit event completeness
- SR-012 Non-predictable identifiers
- SR-013 Uniqueness constraints
- SDR-001 Secure coding checklist
- SDR-007 Mandatory DevSecOps pipeline

## Implementation Summary
- FR-006 is implemented through `DepartmentController`, `DepartmentService`, department repositories, DTOs, and persistence mapping. Create, list, get, update, delete, and join flows are covered.
- FR-010 and SR-010 are implemented through `AuditService` and `AuditRepositoryImpl`. Audit events now require actor, action, target, and timestamp. The repository rejects saves with an existing audit id, making audit writes append-only through application code.
- NFR-003 is implemented through Flyway migrations in `backend/src/main/resources/db/migration`, with `spring.jpa.hibernate.ddl-auto=validate` and Flyway enabled in production configuration.
- NFR-004 and SDR-007 are implemented through `.github/workflows/sdr-007-mandatory-devsecops-pipeline.yml`, covering build/tests, third-party review gate, secret scanning, SpotBugs/FindSecBugs, OWASP Dependency-Check, SonarQube, Trivy image scanning, and a final aggregate required gate.
- SDR-001 is implemented through `.github/PULL_REQUEST_TEMPLATE.md` and `.github/workflows/sdr-001-secure-coding-checklist.yml`.
- SR-012 is implemented with UUID identifiers in entities and migrations.
- SR-013 is implemented with application-level duplicate checks and database unique constraints for users and departments.

## Validation Evidence
- `mvn -f backend\pom.xml test`: 21 tests, 0 failures, 0 errors.
- `mvn -f backend\pom.xml -B -DskipTests "-Dspotbugs.failOnError=true" spotbugs:check`: 0 SpotBugs findings after documented exclusions.
- `pwsh -NoProfile -ExecutionPolicy Bypass -File .\Deliverables\Phase2\Sprint1\SDR-003\scripts\verify-third-party-review.ps1`: script executes and skips cleanly outside pull-request context.
- `mvn -f backend\pom.xml -B -DskipTests dependency-check:check`: attempted locally; failed because no `NVD_API_KEY` was configured and NVD returned 403/404. CI now requires `NVD_API_KEY` before running OWASP Dependency-Check.

## Required Repository Settings
- Configure GitHub Actions secrets:
  - `SONAR_TOKEN`
  - `NVD_API_KEY`
  - Any Gitleaks license/secret required by the selected Gitleaks action configuration.
- Configure branch protection to require `Required DevSecOps gates` before merge.
