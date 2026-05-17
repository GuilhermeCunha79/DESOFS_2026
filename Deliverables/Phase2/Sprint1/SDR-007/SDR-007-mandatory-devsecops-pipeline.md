# SDR-007 - Mandatory DevSecOps pipeline

## Objective
Integrate mandatory pre-merge security and quality gates in CI.

## Implemented artifact
- Production DevSecOps Pipeline: `.github/workflows/main-workflow.yml`
- Pull Request Validation workflow: `.github/workflows/pull-request-workflow.yml`

## Implemented required jobs
- Build and tests (`mvn clean package`, `mvn verify` with unit/integration splits)
- Secret scanning (Gitleaks)
- Static analysis security scan (SpotBugs + FindSecBugs)
- Dependency vulnerability scan (OWASP Dependency-Check)
- SonarQube scan
- Required DevSecOps aggregation gate (`required-devsecops-gates`)
- SDR-001 secure-coding-checklist gate embedded in the pull-request workflow

## Required final gate
The workflow includes a final aggregation job:
- `Required DevSecOps gates`

This job fails when any required upstream gate fails and is the recommended branch-protection required status check.

## Required configuration
- `SONAR_TOKEN` repository secret is required for SonarQube scan.
- `NVD_API_KEY` repository secret is required for OWASP Dependency-Check.
- `GITLEAKS_LICENSE` repository secret is optional, depending on the selected Gitleaks configuration.
- Branch protection must require the final `required-devsecops-gates` status check before merge.

## Static analysis configuration
SpotBugs is configured in `backend/pom.xml` with `failOnError=true`, FindSecBugs enabled, and a documented exclusion file at `backend/config/spotbugs-exclude.xml`.

The exclusion file suppresses broad Lombok/JPA mutable-representation noise and documented path-traversal false positives where file operations are normalized and checked against the configured storage root.

## Related controls
- NFR-004 Automated build and security gates
- SDR-001 Secure coding checklist
- SDR-009 Security-focused peer review

## Verification evidence
- Pull request checks showing successful execution of all required jobs.
- Branch protection requiring `required-devsecops-gates` before merge.
- Local validation on 2026-05-09:
  - `mvn -f backend\pom.xml test` completed with 21 tests, 0 failures, 0 errors.
  - `mvn -f backend\pom.xml -B -DskipTests "-Dspotbugs.failOnError=true" spotbugs:check` completed with `BugInstance size is 0`.
  - `mvn -f backend\pom.xml -B -DskipTests dependency-check:check` failed locally because no `NVD_API_KEY` was available and the NVD API returned 403/404; the workflow now validates and passes `NVD_API_KEY` explicitly.
