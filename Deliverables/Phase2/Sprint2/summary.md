# Phase 2 - Sprint 2 Summary

## 1. Executive Summary

Phase 2 Sprint 2 extends the production delivery path with operational assurance after deployment. The sprint work keeps the Phase 1 SSDLC traceability model and adds controls that validate the deployed production service, fail the deployment when post-deploy checks fail, and trigger an automated rollback during the same workflow run.

The primary source for Sprint 2 scope is [Planning.md](Planning.md). This summary consolidates the implemented evidence for `SDR-011` and `SDR-012` and leaves placeholders for the remaining Sprint 2 workstreams so evidence can be added in the same structure as Sprint 1.

This summary also captures the document upload hardening work implemented in the backend. The upload path now enforces a configurable PDF-only allowlist and inspects PDF content before storage so the application accepts only valid, structurally safe PDF files.

### Phase 2 Sprint 2 Activities Summary

Sprint 2 work is organized around the following themes derived from [Planning.md](Planning.md):

- Production observability and operations: Prometheus monitoring, Grafana dashboards/logging, structured application logging, and backup/restore controls.
- Post-deployment assurance: production performance smoke tests, lightweight production security tests, public application URL validation, and workflow summaries.
- Rollback and deployment recovery: Swarm rollback automation, readiness checks after rollback, and deployment alert issues for review and auditability.
- Domain validation and security test expansion: domain-level value objects, additional deny-path tests, and updated engineering guidance.

### Information Organization Rationale

Sprint 2 follows the same traceability principle used in Sprint 1:

**planning item -> implementation area -> validation activity -> evidence -> sprint summary**

## 2. Scope of this Delivery

The current Sprint 2 delivery covers:

1. Sprint backlog planning with status, owner, priority, and dependencies.
2. `SDR-011` post-deployment validation tests after production deployment.
3. `SDR-012` automated rollback after failed post-deployment validation.
4. Deployment alert issue evidence with CODEOWNERS notification/assignment.
5. `SR-022` domain validation value objects for document metadata and audit fields.
6. Document upload hardening for PDF-only validation and malicious PDF detection.
7. Placeholders for the remaining Sprint 2 operational and domain-validation work.

## 3. Current Delivered Artifacts

- [Planning.md](Planning.md)
- [../../../.github/workflows/main-workflow.yml](../../../.github/workflows/main-workflow.yml)
- [../../../.github/scripts/post-deploy-performance.py](../../../.github/scripts/post-deploy-performance.py)
- [../../../.github/scripts/post-deploy-security.py](../../../.github/scripts/post-deploy-security.py)
- [../../../deployment/remote-deploy.sh](../../../deployment/remote-deploy.sh)
- [../../../deployment/remote-rollback.sh](../../../deployment/remote-rollback.sh)
- [../../../deployment/docker-compose.swarm.yml](../../../deployment/docker-compose.swarm.yml)
- [../../../deployment/README.md](../../../deployment/README.md)
- [../../../infrastructure/terraform/README.md](../../../infrastructure/terraform/README.md)
- [../../../infrastructure/terraform/envs/prod/outputs.tf](../../../infrastructure/terraform/envs/prod/outputs.tf)
- [images/deployment-notification-issue-list.png](images/deployment-notification-issue-list.png)
- [images/deployment-notification-issue-details.png](images/deployment-notification-issue-details.png)
- [../../../backend/src/main/java/com/desofs/project/document/model/DocumentMetadata.java](../../../backend/src/main/java/com/desofs/project/document/model/DocumentMetadata.java)
- [../../../backend/src/main/java/com/desofs/project/audit/model/AuditFields.java](../../../backend/src/main/java/com/desofs/project/audit/model/AuditFields.java)
- [../../../backend/src/test/java/com/desofs/project/document/model/DocumentTest.java](../../../backend/src/test/java/com/desofs/project/document/model/DocumentTest.java)
- [../../../backend/src/test/java/com/desofs/project/audit/model/AuditLogTest.java](../../../backend/src/test/java/com/desofs/project/audit/model/AuditLogTest.java)

## 4. Sprint 2 Evidence Register

| Evidence area | Related planning items | Current artifact |
|---|---|---|
| Sprint planning and workstreams | All Sprint 2 items | [Planning.md](Planning.md) |
| Post-deployment performance and security validation | `SDR-011`, `NFR-004`, `SDR-007` | `post-deploy-validation` job in [main-workflow.yml](../../../.github/workflows/main-workflow.yml), [post-deploy-performance.py](../../../.github/scripts/post-deploy-performance.py), [post-deploy-security.py](../../../.github/scripts/post-deploy-security.py) |
| Public production validation URL configuration | `SDR-011`, `NFR-009` | `AWS_APP_BASE_URL` handling in [main-workflow.yml](../../../.github/workflows/main-workflow.yml), [Terraform outputs](../../../infrastructure/terraform/envs/prod/outputs.tf), [deployment README](../../../deployment/README.md) |
| Automated rollback after validation failure | `SDR-012`, `SDR-011` | `rollback-on-post-deploy-failure` job in [main-workflow.yml](../../../.github/workflows/main-workflow.yml), [remote-rollback.sh](../../../deployment/remote-rollback.sh), Swarm rollback settings in [docker-compose.swarm.yml](../../../deployment/docker-compose.swarm.yml) |
| Deployment alert and CODEOWNERS notification evidence | `SDR-011`, `SDR-012`, `SDR-009`, `SDR-010` | `notify-deployment` job in [main-workflow.yml](../../../.github/workflows/main-workflow.yml), [issue list screenshot](images/deployment-notification-issue-list.png), [issue details screenshot](images/deployment-notification-issue-details.png) |
| Production Prometheus monitoring | `NFR-010` | Placeholder: add Prometheus UI/dashboard evidence and scrape configuration references when complete. |
| Grafana logging and observability integration | `NFR-011` | Placeholder: add Grafana dashboard/log evidence when complete. |
| Automated volume backups | `NFR-012` | Placeholder: add backup script, schedule, restore command, and restore evidence when complete. |
| Structured application logging | `NFR-013` | Placeholder: add logging configuration and parsed log evidence when complete. |
| Domain validation value objects for user and department | `SR-021` | Placeholder: add value object classes, mapper updates, and test evidence when complete. |
| Domain validation value objects for document and audit | `SR-022`, `SR-008`, `SR-010` | [DocumentMetadata](../../../backend/src/main/java/com/desofs/project/document/model/DocumentMetadata.java), [AuditFields](../../../backend/src/main/java/com/desofs/project/audit/model/AuditFields.java), mapper hydration in [DocumentPersistenceMapper](../../../backend/src/main/java/com/desofs/project/document/mapper/DocumentPersistenceMapper.java) and [AuditPersistenceMapper](../../../backend/src/main/java/com/desofs/project/audit/mapper/AuditPersistenceMapper.java), invalid-object tests in [DocumentTest](../../../backend/src/test/java/com/desofs/project/document/model/DocumentTest.java), [AuditLogTest](../../../backend/src/test/java/com/desofs/project/audit/model/AuditLogTest.java), [DocumentPersistenceMapperTest](../../../backend/src/test/java/com/desofs/project/document/mapper/DocumentPersistenceMapperTest.java), and [AuditPersistenceMapperTest](../../../backend/src/test/java/com/desofs/project/audit/mapper/AuditPersistenceMapperTest.java). |
| PDF upload validation and malicious content inspection | `SDR-014`, `SR-022`, security hardening | [DocumentUploadValidationService](../../../backend/src/main/java/com/desofs/project/document/services/DocumentUploadValidationService.java), configurable allowlist in [application.yml](../../../backend/src/main/resources/application.yml), upload flow integration in [DocumentService](../../../backend/src/main/java/com/desofs/project/document/services/DocumentService.java), and validation tests in [DocumentUploadValidationServiceTest](../../../backend/src/test/java/com/desofs/project/document/services/DocumentUploadValidationServiceTest.java) and [DocumentControllerIT](../../../backend/src/test/java/com/desofs/project/document/controller/DocumentControllerIT.java). |
| Additional security-focused tests | `SDR-014`, `SDR-008` | Placeholder: add JUnit/MockMvc deny-path tests and CI evidence when complete. |

## 5. Current Consolidated Evidence

The following evidence is consolidated here to avoid maintaining duplicated sprint evidence across operational READMEs.

### SDR-011 - Post-Deployment Validation Tests

`SDR-011` is implemented through the `post-deploy-validation` job in the production workflow. The job runs after `deploy-production` and executes two production-facing checks:

- `post-deploy-performance.py` sends repeated HTTP requests to `PERF_TARGET_URLS`, records latency, computes average and p95 response time, and fails when requests fail, unexpected statuses are returned, or latency thresholds are exceeded.
- `post-deploy-security.py` performs lightweight production security checks by verifying that unauthenticated access and invalid bearer tokens are rejected on a protected endpoint, and that invalid login credentials do not succeed.

The workflow resolves validation targets using `AWS_APP_BASE_URL`, not the EC2-local `AWS_HEALTHCHECK_URL`. This distinction is important because `AWS_HEALTHCHECK_URL` points at the management readiness endpoint on `127.0.0.1` and is only valid inside the EC2 host during deploy and rollback. GitHub-hosted runners validate the public application URL instead.

The performance smoke test targets `/api/users`, which is a protected endpoint. A reachable production deployment should return `401` or `403` for unauthenticated requests. The performance script therefore supports `PERF_SUCCESS_STATUSES`, and the workflow sets it to `401,403` for this post-deploy smoke test.

Local validation evidence collected during Sprint 2:

- `curl -i <AWS_APP_BASE_URL>/api/users` returned `401`, confirming the production API was reachable on the configured public port and protected from unauthenticated access.
- `py -3 .github/scripts/post-deploy-performance.py` returned `Performance checks passed.` with `PERF_TARGET_URLS=<AWS_APP_BASE_URL>/api/users` and `PERF_SUCCESS_STATUSES=401,403`.
- `py -3 .github/scripts/post-deploy-security.py` returned `Security checks passed.` with `SECURITY_BASE_URL=<AWS_APP_BASE_URL>`. The HTTP warning is expected until HTTPS is configured for production.
- `py -3 -m py_compile .github/scripts/post-deploy-performance.py .github/scripts/post-deploy-security.py` passed.

Acceptance status: failures in either script return a non-zero exit code, causing `post-deploy-validation` to fail and marking the deployment result as failed in the pipeline.

### SDR-012 - Automated Rollback On Validation Failure

`SDR-012` is implemented through the `rollback-on-post-deploy-failure` job in the production workflow. The job depends on both `deploy-production` and `post-deploy-validation` and runs with:

```yaml
if: ${{ always() && needs.post-deploy-validation.result == 'failure' }}
```

When post-deploy validation fails, the workflow reconnects to the AWS Docker Swarm host over SSH and runs `deployment/remote-rollback.sh`. The rollback script:

- verifies Docker and curl are available;
- verifies Swarm is active;
- checks that the `${STACK_NAME}_app` service exists;
- executes `docker service rollback`;
- waits for the service to converge to the desired replica count;
- checks the EC2-local readiness endpoint until it reports `UP`;
- fails the rollback job if the service does not stabilize.

The deployment path also keeps a rollout-level safety net in `remote-deploy.sh`: if the initial Swarm service convergence or readiness check fails during rollout, the script calls `docker service rollback` before exiting.

Acceptance status: a post-deploy validation failure triggers rollback in the same workflow run through `rollback-on-post-deploy-failure`. The rollback outcome is recorded in the workflow logs and reflected in the deployment notification issue.

### Deployment Notification Evidence

The `notify-deployment` job creates a GitHub Issue after deployment status is computed. The issue records the deployment version, image reference, result, failure reason when applicable, workflow run URL, CODEOWNERS reviewer mentions, and assignees for individual CODEOWNERS users.

![Deployment notification issue list](images/deployment-notification-issue-list.png)

![Deployment notification issue details](images/deployment-notification-issue-details.png)

### SDR-013 - Engineering Guidelines Updates

`SDR-013` is implemented through the Sprint 2 updates to [guidelines.md](guidelines.md). The goal was to make local 
secure-development checks easy for a new developer to reproduce before opening a pull request.

The updated guidelines document:

- SonarLint/SonarQube for IDE setup for Visual Studio Code and IntelliJ IDEA;
- connected mode with organization `desofs2026-wed-ffs-2` and project key `desofs2026-wed-ffs-2_desofs2026-wed-ffs-2`;
- the need to build the backend once so SonarLint has Java bytecode for deeper analysis;
- local OWASP Dependency-Check execution with `NVD_API_KEY`;
- generated report locations under `backend/target`;
- the rule that High or Critical dependency findings are blocking unless an exception is documented and approved;
- local testing expectations for security-relevant changes, including negative-path cases such as `401`, `403`, forbidden 
object access, and invalid input.

Project impact: developers can catch static-analysis issues, dependency vulnerabilities, and missing security tests 
earlier, reducing failed CI runs and keeping local development aligned with the mandatory pipeline gates.

Acceptance status: the SonarLint and Dependency-Check setup steps are documented with the project identifiers and commands 
needed for a new developer to follow them.

### SR-022 - Domain Validation Value Objects For Document And Audit

`SR-022` is implemented through domain value objects for document metadata and audit fields:

- `DocumentMetadata` validates filename, filepath, content type length, and non-negative document size before a `Document` can be constructed or updated.
- `AuditFields` validates actor, action, target entity type, target id, optional details, and timestamp before an `AuditLog` can be constructed or hydrated from persistence.
- `DocumentPersistenceMapper` and `AuditPersistenceMapper` now create these value objects when loading database entities into domain models, so invalid persisted rows are rejected at the domain boundary instead of silently flowing through services.

Local validation evidence collected during Sprint 2:

- `mvn -B -ntp -f backend/pom.xml test` passed with 37 tests, 0 failures, and 0 errors.
- Negative-path tests cover invalid document metadata, incomplete audit fields, and invalid mapper hydration.

Acceptance status: invalid document and audit domain objects are rejected before persistence-facing domain objects are returned to services.

### PDF Upload Validation And Security Inspection

The document upload path now enforces two checks before a file is stored:

- The upload allowlist is configurable through `app.file-upload.allowed-content-types` in [application.yml](../../../backend/src/main/resources/application.yml). By default, only `application/pdf` is accepted.
- The service uses Apache Tika to detect the real file type from the uploaded bytes instead of trusting the client-provided content type.
- PDF files are parsed with Apache PDFBox before storage. The validator rejects PDFs that contain active or dangerous structures such as JavaScript actions, launch actions, rich media execution, form submission actions, embedded-file references, or other additional actions on the catalog, page, or annotation layers.

This means the application does not just check the filename or the declared MIME type. It confirms that the uploaded content is actually a PDF and blocks common malicious PDF behaviors before the file can be written to disk.

If the file is not a PDF, the API returns `415 Unsupported Media Type`. If the file is a PDF but fails the security inspection, the API returns `400 Bad Request` with a safe problem detail response. The upload and replace flows share the same validation service, so the policy is enforced consistently in both entry points.

Local validation evidence collected during Sprint 2:

- `DocumentUploadValidationServiceTest` covers acceptance of a safe generated PDF, rejection of non-PDF content, and rejection of a PDF containing JavaScript.
- `DocumentControllerIT` covers the upload and replace endpoints, including the PDF-only policy and the malicious-PDF rejection path.

Acceptance status: only configured PDF types are accepted, and PDFs are scanned for dangerous active content before storage.

## 6. Sprint 2 Placeholders For Remaining Evidence

- `NFR-010 Production Prometheus monitoring`: add Prometheus deployment evidence, scrape target evidence, and dashboard/screenshot references.
- `NFR-011 Grafana logging and observability integration`: add Grafana provisioning evidence, dashboard exports, and logs/metrics screenshots.
- `NFR-012 Automated volume backups`: add backup script references, schedule configuration, and restore verification output.
- `NFR-013 Structured application logging`: add logging configuration references and evidence that logs are parseable by the observability stack.
- `SR-021 Domain validation value objects (User, Department)`: add implementation references and invalid-object test evidence.
- `SDR-014 Additional security-focused tests`: add new deny-path/security test references and CI evidence.

## 7. Sprint 2 Handoff Priorities

- Configure `AWS_APP_BASE_URL` as the externally reachable production application URL, including the port when the public application port is not `80`.
- Keep Terraform `app_published_port`, Doppler `APP_PUBLISHED_PORT`, and GitHub `AWS_APP_BASE_URL` aligned.
- Keep `AWS_HEALTHCHECK_URL` scoped to EC2-local deploy and rollback readiness checks.
- Capture a failure-path pipeline run, if required by assessors, to provide direct screenshot evidence of `rollback-on-post-deploy-failure` executing after a forced post-deploy validation failure.