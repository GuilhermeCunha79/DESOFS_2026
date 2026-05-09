# SDR-007 - Mandatory DevSecOps pipeline

## Objective
Integrate mandatory pre-merge security and quality gates in CI.

## Implemented artifact
- Workflow: `.github/workflows/sdr-007-mandatory-devsecops-pipeline.yml`

## Implemented required jobs
- Build and tests (`mvn test`)
- Third-party approval verification (`Deliverables/Phase2/Sprint1/SDR-003/scripts/verify-third-party-review.ps1`)
- Secret scanning (Gitleaks)
- Static analysis security scan (SpotBugs + FindSecBugs)
- Dependency vulnerability scan (OWASP Dependency-Check)
- SonarQube scan
- Container artifact scan (Trivy image scan)

## Required final gate
The workflow includes a final aggregation job:
- `Required DevSecOps gates`

This job fails when any required upstream gate fails and is the recommended branch-protection required status check.

## Required configuration
- `SONAR_TOKEN` repository secret is required for SonarQube scan.
- `NVD_API_KEY` repository secret is required for OWASP Dependency-Check.
- Branch protection must require the final `Required DevSecOps gates` status check before merge.

## Static analysis configuration
SpotBugs is configured in `backend/pom.xml` with `failOnError=true`, FindSecBugs enabled, and a documented exclusion file at `backend/config/spotbugs-exclude.xml`.

The exclusion file suppresses broad Lombok/JPA mutable-representation noise and documented path-traversal false positives where file operations are normalized and checked against the configured storage root.

## Related controls
- NFR-004 Automated build and security gates
- SDR-001 Secure coding checklist
- SDR-003 Third-party review discipline
- SDR-009 Security-focused peer review

## Verification evidence
- Pull request checks showing successful execution of all required jobs.
- Branch protection requiring `Required DevSecOps gates` before merge.
- Local validation on 2026-05-09:
  - `mvn -f backend\pom.xml test` completed with 21 tests, 0 failures, 0 errors.
  - `mvn -f backend\pom.xml -B -DskipTests "-Dspotbugs.failOnError=true" spotbugs:check` completed with `BugInstance size is 0`.
  - `mvn -f backend\pom.xml -B -DskipTests dependency-check:check` failed locally because no `NVD_API_KEY` was available and the NVD API returned 403/404; the workflow now validates and passes `NVD_API_KEY` explicitly.
