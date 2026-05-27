# Phase 2 - Sprint 2 Planning

Sprint goal: deliver production-ready operations (monitoring, logging, backups), extend CI/CD with post-deploy validation and rollback, and strengthen domain validation and security testing.

Status rule: `Done` means the current implementation already satisfies the documented item at sprint planning time. `To Do` means the item is missing or only partially covered and must be completed during Sprint 2.

ASVS note: the scoped ASVS items from Phase 1 remain the validation baseline for this sprint. Sprint 2 work must preserve coverage and extend traceability for new operational and validation controls.

| ID | Title | Description | Priority | Status | Assignee | Dependencies |
|---|---|---|---|--------|---|---|
| NFR-010 | Production Prometheus monitoring | Deploy Prometheus with scrape configs for API, database, and host metrics; Deliverables: deployment compose updates and alert rules; Acceptance: metrics visible in Prometheus UI after deploy. | High | To Do | Francisco Peixoto (1211648) | NFR-009 |
| NFR-011 | Grafana logging and observability integration | Provision Grafana with logging/observability stack and baseline dashboards; Deliverables: deployment configs and dashboard exports; Acceptance: API logs and metrics visible in Grafana. | High | To Do | Guilherme Cunha (1201506) | NFR-009 |
| NFR-012 | Automated volume backups | Implement scheduled backups for PostgreSQL and Redis Docker volumes with retention and restore steps; Deliverables: backup scripts, schedule, and runbook; Acceptance: restore verification succeeds in staging. | High | To Do | Francisco Peixoto (1211648) | NFR-009 |
| SDR-011 | Post-deployment validation tests | Add pipeline step to run performance and lightweight security tests against production after deploy; Deliverables: test scripts and CI job; Acceptance: failures mark the deployment as failed. | High | To Do | Andre Reis (1191256) | NFR-004, SDR-007 |
| SDR-012 | Automated rollback on validation failure | Trigger automatic rollback to the previous stable version when post-deploy validation fails; Deliverables: rollback automation integrated with Swarm; Acceptance: rollback completes during the same pipeline run. | High | To Do | Andre Reis (1191256) | SDR-011 |
| SDR-013 | Engineering guidelines updates | Document SonarLint setup, local dependency-check-maven usage, and the post-deploy testing and rollback workflow; Deliverables: updates in README and deployment docs; Acceptance: steps reproducible by a new developer. | Medium | To Do | Diogo Silva (1211634) | - |
| NFR-013 | Structured application logging | Introduce structured JSON logging with consistent fields to support Grafana ingestion; Deliverables: logging configuration and app-level context fields; Acceptance: logs are parseable by the logging stack. | High | To Do | Guilherme Cunha (1201506) | - |
| SR-021 | Domain validation value objects (User, Department) | Add value objects for user identity and department attributes with domain-level validation; Deliverables: value objects, mapper updates, and tests; Acceptance: invalid domain objects are rejected. | High | To Do | Diogo Silva (1211634) | SR-008 |
| SR-022 | Domain validation value objects (Document, Audit) | Add value objects for document metadata and audit fields with domain-level validation; Deliverables: value objects, mapper updates, and tests; Acceptance: invalid domain objects are rejected. | High | To Do | Pedro Ferreira (1210825) | SR-008, SR-010 |
| SDR-014 | Additional security-focused tests | Add new security-focused tests for Sprint 2 changes and deny-path scenarios; Deliverables: new JUnit/MockMvc tests and evidence updates; Acceptance: tests run in CI and pass. | High | To Do | Pedro Ferreira (1210825) | SDR-008 |
