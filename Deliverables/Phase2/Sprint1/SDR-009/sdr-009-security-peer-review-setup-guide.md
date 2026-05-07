# SDR-009 Setup Guide: Security-Focused Peer Review
This guide covers the two steps needed to implement SDR-009.
Blocking direct commits to `main` and enforcing Security-focused Peer Review via branch protection rules and a `CODEOWNERS` file in the repository.

## 1. CODEOWNERS file
The `CODEOWNERS` file defines who must review changes to security-impacting paths. GitHub enforces it automatically once branch protection is configured.
(`.github/CODEOWNERS`)

```
# SDR-009 support: CODEOWNERS for security-impacting areas

* @Franciscopeixoto47 @andrereis26 @DiogoSilva1013 @GuilhermeCunha79 @KirinDev

# Security-critical backend areas
/backend/src/main/java/com/desofs/project/config/ @Franciscopeixoto47 @andrereis26 @DiogoSilva1013 @GuilhermeCunha79 @KirinDev
/backend/src/main/java/com/desofs/project/user/ @Franciscopeixoto47 @andrereis26 @DiogoSilva1013 @GuilhermeCunha79 @KirinDev
/backend/src/main/java/com/desofs/project/document/ @Franciscopeixoto47 @andrereis26 @DiogoSilva1013 @GuilhermeCunha79 @KirinDev
/backend/src/main/java/com/desofs/project/audit/ @Franciscopeixoto47 @andrereis26 @DiogoSilva1013 @GuilhermeCunha79 @KirinDev
/backend/src/main/java/com/desofs/project/infrastructure/ @Franciscopeixoto47 @andrereis26 @DiogoSilva1013 @GuilhermeCunha79 @KirinDev
/backend/src/main/java/com/desofs/project/shared/ @Franciscopeixoto47 @andrereis26 @DiogoSilva1013 @GuilhermeCunha79 @KirinDev

# Security-relevant configuration
/backend/src/main/resources/application*.yml @Franciscopeixoto47 @andrereis26 @DiogoSilva1013 @GuilhermeCunha79 @KirinDev
/backend/src/test/resources/application-test.yml @Franciscopeixoto47 @andrereis26 @DiogoSilva1013 @GuilhermeCunha79 @KirinDev
/docker-compose.yml @Franciscopeixoto47 @andrereis26 @DiogoSilva1013 @GuilhermeCunha79 @KirinDev

# Security tooling and gates
/scripts/verify-third-party-review.ps1 @Franciscopeixoto47 @andrereis26 @DiogoSilva1013 @GuilhermeCunha79 @KirinDev
/.github/workflows/ @Franciscopeixoto47 @andrereis26 @DiogoSilva1013 @GuilhermeCunha79 @KirinDev
CODEOWNERS

git add .github/CODEOWNERS
git commit -m "chore: add CODEOWNERS for SDR-009 security peer review"
git push origin main
```

### CODEOWNERS file explained

| Rule | Effect |
|---|---|
| `*` catch-all at the top | Every PR requires at least one of the five owners to approve, regardless of path |
| Specific `/backend/...` paths | Reinforces ownership explicitly on security-critical directories |
| `application*.yml` glob | Covers `application.yml` and all environment-specific variants |
| `/.github/workflows/` | Requires approval on any changes to CI/CD pipeline definitions |

---

## 2. Configure branch protection for `main`
### 2.1 Open branch protection settings
1. Go to the repository on GitHub.
2. Click **Settings**.
3. In the left sidebar, click **Branches** under *Code and automation*.

### 2.2 Add a branch protection rule
1. Click **Target Branch**, followed by **Add Target** in **Branch targeting criteria**.
2. Click **Include by Pattern**.
3. In the **Branch naming pattern** field, type `main`.
4. Enable the required settings:

| Setting | Value     | Purpose |
|---|-----------|---|
| Require a pull request before merging | Enabled   | Blocks all direct commits to `main`; all changes must go through a PR |
| Required number of approvals | 1 or more | At least one team member must approve before merge |
| Dismiss stale pull request approvals when new commits are pushed | Enabled   | Invalidates existing approvals when the PR is updated |
| Require review from Code Owners | Enabled   | **This is the critical toggle** — enforces the CODEOWNERS file; without it the file is informational only |
| Bypass list | Empty    | Prevents admins from skipping the rules |
| Enforcement status | Active   | Ensures the rules are enforced for all users |

5. Click **Create**.
---

## 3. How it works end-to-end

Once both steps are complete, the following flow applies to every change:
1. Developer creates a feature or fix branch and opens a pull request targeting `main`.
2. GitHub checks which paths are touched and requests a review from the relevant CODEOWNERS.
3. At least one listed owner reviews and approves the PR.
4. If the PR is updated after approval, the approval is dismissed and a fresh review is required.
5. Only after all required approvals are present does GitHub allow the merge.
6. Direct pushes to `main` are rejected regardless of the pusher's role.

