# SDR-003 — Third-party review discipline

**No third‑party additions are merged unless they have a documented review + approval decision**.

## Definition of “third‑party”
If a change comes from outside the project, it must be reviewed first.
The change must trigger a third‑party review when it introduces any of the following (directly or indirectly):

1. **New dependencies**
   - Maven dependencies in `backend/pom.xml` (including build plugins, annotation processors)
   - Docker images in `docker-compose.yml`
   - Docker base images in `backend/Dockerfile` (`FROM ...`)
2. **External code snippets**
   - Any source code copied from the internet, blog posts, StackOverflow, Gists, etc.
3. **Generated external code**
   - Any generated code produced from a third‑party schema/spec (e.g., OpenAPI/Swagger codegen), or copied generated sources.

## Steps to take
Before the approval, the following steps must be taken for each third‑party addition:

### Checklist
#### Item
- Type: (dependency | build-plugin | annotation-processor | docker-image | snippet | generated-code)
- Identifier:
    - Maven: `groupId:artifactId`
    - Docker image: `name:tag`
    - Snippet/generated: file paths + source URL
- Version/tag: (exact version or exact tag)
- Where used: (module/file)

#### 1) Identify anything third-party
- Confirmed it originates outside this repository.
- Confirmed it is necessary (no simpler built-in alternative).

#### 2) Source trustworthiness
- Source URL(s)
- Is the source official/well-known? Why?
- Supply chain checks performed (publisher namespace, repo authenticity, checksums/signatures if available)

#### 3) Maintenance activity
- Latest release date
- Release cadence / activity signals

#### 4) Known vulnerabilities
- Use OWASP Dependency-Check Maven plugin (alreay existing in `backend/pom.xml`)
- CVE/advisory source(s) checked
- Result summary (severity and fixes)
- Mitigations/compensating controls

#### 5) Check license compatibility
- Record the license and confirm it is compatible with the project and its distribution.

#### 6) Decision
- Each approval decision must be one of:
  - `approved`
  - `rejected`
  - `approved_with_conditions`
- Reviewed by/date

#### 8) Gate adoption on approval
There is a verification script and CI gate that fails when:
- a dependency/plugin/annotation processor referenced by `backend/pom.xml` is missing from `approvals.json`
- a docker image in `docker-compose.yml` is missing from `approvals.json`
- any item is present but not in an approved decision state

##### How to run the gate locally
```powershell
# From repo root
powershell -ExecutionPolicy Bypass -File .\Deliverables\Phase2\Sprint1\SDR_003\scripts\verify-third-party-review.ps1
```

## Third-party review discipline completion criteria
Third-party review discipline is complete when every third‑party addition has:
- a documented review,
- an approval decision,
- and an exact version pinned (or managed by a pinned parent/BOM) if it is a dependency.

### Evidence recorded
- **Checklist** – Add/update an entry for the item in the checklist
- **Approval log (required for gating)** – Add/updated `Deliverables/Phase2/Sprint1/SDR_003/approvals.json`



## Pull Requests Security / SDR checklist
- This PR does **not** introduce new third-party dependencies/plugins/images/snippets 

**OR**
- Each third-party addition has:
    - a completed review (see `Deliverables/Phase2/Sprint1/SDR_003/SDR-003-third-party-review.md`)
    - an entry in `Deliverables/Phase2/Sprint1/SDR_003/approvals.json`

### Notes
- If the CI gate fails with missing approvals, update `approvals.json` and add the supporting review evidence.
