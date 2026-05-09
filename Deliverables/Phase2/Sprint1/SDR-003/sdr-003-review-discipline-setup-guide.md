# SDR-003 Setup Guide: IntelliJ Review Plugin and GitHub Dependabot
How to set up IntelliJ IDEA for dependency review and GitHub Dependabot for repository-level dependency monitoring and update pull requests.
IntelliJ IDEA includes the Package Checker plugin for reviewing vulnerable and malicious dependencies,
while GitHub Dependabot provides alerts and automated security or version update pull requests.

## 1. Set up IntelliJ IDEA
### 1.1 Verify that Package Checker is enabled
1. Open IntelliJ IDEA.
2. Go to **Settings**
3. Open **Plugins**.
4. Search for **Package Checker** in the installed plugins list.
5. Confirm it is enabled.

### 1.2 Use it during dependency review
1. Open the dependency file for the project, such as `pom.xml`.
2. Review highlighted dependencies in the editor.
3. Hover a flagged dependency and press **Alt+Enter**.
4. Choose the relevant action, such as updating the dependency, opening more details, or ignoring the issue.

### 1.3 Run a project-wide inspection
1. Run IntelliJ inspections for the project.
2. Open the **Problems** tool window.
3. Review the findings related to vulnerable dependencies.
4. Resolve, justify, or track the findings before adopting the dependency.

### 1.4 Enable commit-time malicious dependency checks
1. Open the **Commit** tool window.
2. Find the option **Check malicious dependencies**.
3. Enable it for the project workflow.
4. Use it whenever new third-party packages are being introduced.


## 2. Set up GitHub Dependabot
### 2.1 Enable Dependabot features in the repository
1. Open the repository in GitHub.
2. Go to **Settings**.
3. Open **Advanced Security**.
4. Enable **Dependabot alerts**.
5. Enable **Dependabot security updates**.
6. Optionally enable **Dependabot version updates**.

### 2.2 Review alerts
1. Open the repository **Security** tab.
2. Open the Dependabot alerts section.
3. Review each alert for severity, affected package, and remediation guidance.
4. Use the alert details to decide whether to update, dismiss with justification, or track the issue.

### 2.3 Let Dependabot create security update pull requests
When **Dependabot security updates** is enabled, GitHub can open pull requests to update vulnerable dependencies on the
default branch to the minimum secure version needed to fix the alert.

Recommended review step:
1. Wait for the Dependabot pull request.
2. Review the dependency change.
3. Run project validation or tests.
4. Merge only after the change is accepted.

### 2.4 Add `dependabot.yml` for scheduled version updates
Create the file `.github/dependabot.yml` in the repository - ``\.github\dependabot.yml``.
GitHub documents that version updates are configured through a `.github/dependabot.yml` file, which defines the package ecosystem, directory, and update schedule.


## 3. Review process
To make the review step repeatable, apply the same sequence whenever a new dependency, external snippet, or generated external code is proposed for adoption:

1. Add or propose the external dependency or code.
2. Review dependency findings in IntelliJ IDEA using Package Checker.
3. Check repository alerts in GitHub Dependabot.
4. Review any Dependabot pull request before merge.
5. Record the decision in the pull request, issue, or task comment.

## 4. Automated gate support
The repository includes a pull-request gate script:

- `Deliverables/Phase2/Sprint1/SDR-003/scripts/verify-third-party-review.ps1`

The script checks dependency, workflow, container, and external-source adoption files changed in a pull request. When those files change, the pull request body must confirm either that no new third-party items were introduced or that SDR-003 review evidence and approvals were updated.

This script is called by the SDR-007 DevSecOps workflow and supports repeatable evidence for third-party review discipline.
