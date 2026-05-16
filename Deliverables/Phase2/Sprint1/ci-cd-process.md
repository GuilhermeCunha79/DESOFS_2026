# CI/CD Process and DevSecOps Pipeline

## 1. Purpose and Scope

This document explains the Continuous Integration and Continuous Delivery process implemented for Phase 2, Sprint 1. The process operationalizes the security and delivery controls planned in [Planning.md](Planning.md), especially `NFR-004 Automated build and security gates`, `SDR-001 Secure coding checklist`, and `SDR-007 Mandatory DevSecOps pipeline`.

The implemented process focuses on pre-merge and post-merge assurance. It now uses three GitHub Actions workflows: [Feature Branch CI](../../../../.github/workflows/branch-workflow.yml) for lightweight development-branch feedback, [Pull Request Validation](../../../../.github/workflows/pull-request-workflow.yml) for mandatory merge validation, and [Production DevSecOps Pipeline](../../../../.github/workflows/main-workflow.yml) for production-branch pushes and manual dispatch. The current delivery scope includes build, test, and security validation only; Docker image build, release, and deployment remain future placeholders.

## 2. Process Overview

The CI/CD process follows a layered control model:

1. Local development controls reduce preventable issues before code reaches the repository.
2. Branch-level CI gives early feedback while developers are still working outside the protected branch.
3. Pull request controls require explicit secure coding and review evidence through the embedded SDR-001 checklist gate.
4. GitHub Actions validates build correctness, test behavior, static security properties, dependency risk, and code quality.
5. The main workflow reserves release and deploy stages as placeholders until those delivery steps are intentionally introduced.
6. Pipeline outputs, reports, and documentation provide evidence for review and sprint traceability.

This structure links implementation activity to the Secure Software Development Life Cycle designed in Phase 1: requirements and secure development requirements are transformed into automated gates, and automated gates produce reviewable evidence for Phase 2 implementation.

## 3. Developer and Pull Request Entry Controls

Before CI executes, the project defines controls that shape developer behavior:

- [guidelines.md](guidelines.md) instructs contributors to install pre-commit hooks and avoid bypassing them.
- `.pre-commit-config.yaml` configures Gitleaks as a local secret-detection hook.
- `.github/PULL_REQUEST_TEMPLATE.md` requires developers to document the change, type of change, security impact, consulted ASVS controls, tests, evidence, and dependency/security review considerations.
- The `secure-coding-checklist` job inside `.github/workflows/pull-request-workflow.yml` enforces the `SDR-001` checklist for backend pull requests by failing the pull request when required checklist confirmations are missing.

These controls are important because CI/CD is not treated only as a technical build system. It is also used as a governance mechanism that requires developers and reviewers to explicitly reason about security impact before a change is merged.

### 3.1 Pull Request Template Rationale

The pull request template is implemented in `.github/PULL_REQUEST_TEMPLATE.md`. It was kept as part of the normal Pull Request Validation workflow instead of as a separate manual checklist because the pull request is the natural review boundary where code, discussion, automated checks, and approval evidence are already grouped.

The template is structured to make every change explain its purpose, risk, review needs, and validation evidence before merge:

| Template section | Decision | Rationale |
|---|---|---|
| Summary | Require a short explanation of what changed and why. | Reviewers need business and technical context before evaluating security or correctness impact. |
| Type of change | Classify the change as bug fix, feature, refactor, CI/tooling, or documentation. | Classification helps reviewers understand expected risk and whether the change should affect code, pipeline, documentation, or tests. |
| Secure coding checklist (`SDR-001`) | Require explicit confirmations for secure coding, input/output behavior, authentication/authorization impact, secrets, logging, and tests. | Security checks become part of the standard development workflow instead of being remembered informally after implementation. |
| Security impact (`SDR-009`) | Require the author to classify security impact as none, low, medium, or high. | Risk-based review is more practical than treating every pull request identically. Medium and high impact changes trigger stronger expectations. |
| OWASP ASVS consulted (`SDR-002`) | Ask authors to list relevant ASVS controls and how they influenced the change. | This preserves traceability between Phase 1 security requirements, implementation decisions, and review evidence. |
| Security review checklist | Group review questions by authentication, authorization, validation, file handling, secrets, logging, audit, and dependencies. | The checklist mirrors the main risk areas identified in Phase 1 and helps reviewers look for common failure modes consistently. |
| Dependencies (`SDR-003`) | Require explicit confirmation when third-party items are introduced or changed. | Dependency risk cannot be handled only by automated scanning; new dependencies also need a reason, ownership, and review discipline. |
| Tests and evidence | Require authors to list test runs, pipeline jobs, reports, screenshots, or other validation records. | Merge decisions should be based on verifiable evidence, not only on reviewer confidence or local assumptions. |

This template also supports automation. The embedded `secure-coding-checklist` job in the pull-request workflow reads the pull request body and fails backend pull requests when required secure coding confirmations are missing. This creates a direct link between human review discipline and CI enforcement.

## 4. Main Pipeline Architecture

The project uses three complementary GitHub Actions workflows:

- `.github/workflows/branch-workflow.yml`, named `Feature Branch CI`, for early validation of non-protected development branches.
- `.github/workflows/pull-request-workflow.yml`, named `Pull Request Validation`, for mandatory pull request validation and the embedded SDR-001 checklist gate.
- `.github/workflows/main-workflow.yml`, named `Production DevSecOps Pipeline`, for protected branch pushes and manual dispatch.

### 4.1 Feature Branch CI

The branch pipeline runs on pushes to development branches, excluding `main` and `master`:

```text
on:
  push:
    branches-ignore:
      - main
      - master
```

Its purpose is to give fast feedback before a pull request is opened or updated. This helps developers detect build and secret-management issues while the work is still isolated in a feature branch.

The Feature Branch CI workflow contains four jobs:

| Job | Objective |
|---|---|
| `build` | Runs a lightweight Maven `clean package` build with tests skipped to catch compile or packaging regressions early. |
| `unit-tests` | Runs Maven verification with integration tests skipped so the branch still gets fast unit feedback. |
| `integration-tests` | Runs Maven verification with unit tests skipped so the branch also validates integration behavior. |
| `secret-scan` | Runs Gitleaks to detect committed secrets in branch changes. |

The workflow also uses concurrency control with `cancel-in-progress: true`, so newer pushes to the same branch cancel older branch runs. This keeps the feedback focused on the latest branch state and avoids wasting CI capacity on obsolete commits.

The branch pipeline is intentionally lighter than the mandatory pull request pipeline. It is an early feedback mechanism, not the final merge authority. A branch can pass `Feature Branch CI` and still be required to pass the full Pull Request Validation workflow before merge.

### 4.2 Pull Request Validation

The primary mandatory validation workflow is `.github/workflows/pull-request-workflow.yml`, named `Pull Request Validation`.

The workflow runs on pull requests when they are opened, synchronized, reopened, or marked ready for review.

It executes the same validation chain as the main workflow, except for the future release and deploy placeholders. The workflow also includes the `secure-coding-checklist` job, which enforces the SDR-001 PR description checks before merge.

The workflow also defines concurrency control so that older runs for the same workflow and reference are cancelled when newer commits arrive. This avoids reviewing stale results and keeps the latest commit as the authoritative validation target.

The pipeline uses GitHub-hosted Ubuntu runners, Java 17 through Temurin, Maven caching, and a shared Maven command baseline:

```text
MAVEN_CLI_OPTS: -B -ntp -f backend/pom.xml
```

## 5. Implemented Gates

| Gate | Workflow job | Objective | Evidence produced |
|---|---|---|---|
| Build | `build` | Compile and package the backend to confirm the codebase can produce a build artifact. | Backend classes and JAR artifact. |
| Unit tests | `unit-tests` | Execute unit-level verification through Maven/Surefire. | Surefire reports and JaCoCo coverage artifacts. |
| Integration tests | `integration-tests` | Execute integration-level verification through Maven/Failsafe. | Failsafe reports and integration coverage artifacts. |
| Secure coding checklist | `secure-coding-checklist` | Enforce the SDR-001 PR description requirements for backend changes. | GitHub Actions check result. |
| Secret scanning | `secret-scan` | Detect committed secrets using Gitleaks. | GitHub Actions check result. |
| SAST | `sast-spotbugs` | Detect static security issues using SpotBugs with FindSecBugs. | SpotBugs XML reports. |
| SCA | `sca-dependency-check` | Detect vulnerable third-party dependencies using OWASP Dependency-Check. | Dependency-Check XML and HTML reports. |
| Code quality gate | `sonarcloud` | Submit code, test, and coverage context to SonarQube/SonarCloud. | SonarCloud quality information and summary output. |
| Required aggregate gate | `required-devsecops-gates` | Fail the pipeline if any required upstream gate fails. | Test, security, and Sonar summaries plus final pass/fail status. |

The final job is named `required-devsecops-gates`. This is the status check that should be configured as mandatory in branch protection. By aggregating all upstream gates, the branch protection rule can depend on one stable required check while still enforcing the full validation chain.

## 6. Security Tooling and Failure Rules

### 6.1 Secret Scanning

Secret detection is implemented in two layers:

- Local pre-commit scanning through Gitleaks.
- CI pull request and branch scanning through the Gitleaks GitHub Action.

This reduces the chance that credentials, API keys, tokens, or sensitive configuration values are committed and merged.

### 6.2 Static Application Security Testing

SAST is implemented with SpotBugs and FindSecBugs in `backend/pom.xml`. The configuration uses high-effort analysis, a medium threshold, XML output, and `failOnError=true`.

The pipeline first compiles the backend and then runs:

```text
mvn -B -ntp -f backend/pom.xml -Dmaven.test.skip=true -Djacoco.skip=true -Dspotbugs.failOnError=true spotbugs:check
```

Documented exclusions are centralized in `backend/config/spotbugs-exclude.xml`. This keeps accepted false positives explicit instead of hiding them in pipeline behavior.

### 6.3 Software Composition Analysis

Dependency risk is controlled through OWASP Dependency-Check. The Maven plugin is configured to generate all report formats and fail the build when a dependency finding reaches CVSS 9 or above.

The CI workflow requires the repository secret `NVD_API_KEY` before running this gate. This is necessary because the Dependency-Check analyzer relies on NVD data and unauthenticated or missing configuration can produce unreliable or failed scans.

### 6.4 SonarQube/SonarCloud Quality Gate

The SonarQube job depends on the build, unit test, and integration test jobs. It downloads compiled classes and test artifacts so that the analysis has context for Java bytecode, JUnit reports, and JaCoCo coverage data.

The job requires `SONAR_TOKEN` and uses `sonar-project.properties` to identify the project and organization. This supports centralized visibility over maintainability, reliability, coverage, and security-related quality indicators.

### 6.5 Future Container Artifact Scanning

The current workflow set intentionally does not build Docker images or perform release/deploy promotion. Those delivery stages are reserved as placeholders in the main workflow until the team is ready to operationalize them.

When that work is introduced, the container artifact scan should validate the produced runtime image before release or deployment. Until then, the CI/CD system stops at build, test, secret scanning, SAST, SCA, and SonarQube validation.

## 7. Evidence Collection

The pipeline preserves evidence in multiple forms:

- Completed pull request template sections, including secure coding, security impact, ASVS consultation, dependency review, and validation evidence.
- Feature Branch CI results for feature-branch pushes, including build, unit test, integration test, and Gitleaks outcomes.
- Maven test reports for unit and integration tests.
- JaCoCo coverage reports.
- SpotBugs XML reports.
- OWASP Dependency-Check XML and HTML reports.
- GitHub Actions job results for Gitleaks, SonarQube, and the required aggregation gate.
- Summary output generated by `.github/scripts/test-summary.py`, `.github/scripts/security-summary.py`, and `.github/scripts/sonar-summary.py`.

Sprint 1 validation evidence is consolidated in [summary.md](summary.md) and in the specific SDR documentation. The CI/CD process requires `SONAR_TOKEN`, `NVD_API_KEY`, and optional `GITLEAKS_LICENSE` configuration to preserve the intended evidence chain.

## 8. Traceability to Sprint 1 Planning

The implemented CI/CD process directly supports the following Sprint 1 planning items:

| Planning item | CI/CD contribution |
|---|---|
| `NFR-004 Automated build and security gates` | Branch-level build/test/secret checks and mandatory pull request build, unit test, integration test, SAST, SCA, secret scan, SonarQube, and artifact scan gates execute automatically. |
| `SDR-001 Secure coding checklist` | Pull request template and embedded checklist gate require secure coding confirmations. |
| `SDR-003 Third-party review discipline` | Dependency changes are surfaced through the PR template and reinforced by dependency scanning. |
| `SDR-004 Secret leak prevention controls` | Gitleaks runs locally through pre-commit and centrally in CI. |
| `SDR-005 Automated static analysis and review gates` | SpotBugs and FindSecBugs run as mandatory SAST gates. |
| `SDR-006 Continuous dependency risk control` | Dependency-Check and Dependabot support recurring dependency visibility. |
| `SDR-007 Mandatory DevSecOps pipeline` | The full workflow set implements the required mandatory pre-merge gate chain. |
| `SDR-010 Documentation and evidence upkeep` | Pipeline evidence and Sprint 1 documentation preserve reviewable proof of implementation. |

## 9. Required Repository Configuration

The pipeline requires the following repository and branch settings:

- `SONAR_TOKEN` must be configured as a GitHub Actions secret.
- `NVD_API_KEY` must be configured as a GitHub Actions secret.
- `GITLEAKS_LICENSE` may be configured if required by the selected Gitleaks action usage.
- Branch protection must require the `required-devsecops-gates` status check before merge.
- Pull requests affecting backend code must use the project PR template and complete the secure coding checklist embedded in the pull-request workflow.

Without these settings, the workflow may run but the intended governance model is incomplete because merges could bypass the security evidence chain.

## 10. Limitations and Future Improvements

The current process is intentionally focused on CI and delivery readiness. The main limitations are:

- No automatic Docker image build, release, or deployment is implemented yet.
- No DAST or runtime security test stage is currently present.
- Release artifact signing, provenance generation, and SBOM publication are not yet implemented.
- Dependency-Check depends on correct NVD API configuration and external data availability.

Future iterations should consider adding Docker build, release, deployment, runtime smoke tests, DAST, SBOM generation, artifact signing, and stricter release controls once the team is ready to manage the resulting operational workload.

## 11. Conclusion

The implemented CI/CD process converts Sprint 1 security planning into enforceable DevSecOps controls. It provides early branch-level feedback through `Feature Branch CI`, validates code quality, test behavior, dependency risk, secret hygiene, and static security properties before merge through `Pull Request Validation`, and uses `Production DevSecOps Pipeline` for production-branch validation with future release/deploy placeholders. The final required gate provides a single branch-protection control point while preserving detailed evidence for auditability and sprint review.
