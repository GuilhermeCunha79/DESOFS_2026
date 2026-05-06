# SDR-007 - Mandatory DevSecOps pipeline

## Objective
Integrate mandatory pre-merge security and quality gates in CI.

## Implemented artifact
- Workflow: `.github/workflows/sdr-007-mandatory-devsecops-pipeline.yml`

## Implemented required jobs
- Build and tests (`mvn test`)
- Third-party approval verification (SDR-003 script)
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

## Related controls
- NFR-004 Automated build and security gates
- SDR-001 Secure coding checklist
- SDR-003 Third-party review discipline
- SDR-009 Security-focused peer review

## Verification evidence
- Pull request checks showing successful execution of all required jobs.
- Branch protection requiring `Required DevSecOps gates` before merge.
