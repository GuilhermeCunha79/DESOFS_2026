Set-StrictMode -Version Latest
$ErrorActionPreference = "Stop"

function Get-NormalizedPath {
    param([Parameter(Mandatory = $true)][string]$Path)
    return $Path.Replace("\", "/")
}

function Test-ThirdPartyRelevantPath {
    param([Parameter(Mandatory = $true)][string]$Path)

    $normalized = Get-NormalizedPath -Path $Path
    return $normalized -eq "backend/pom.xml" `
        -or $normalized -eq "docker-compose.yml" `
        -or $normalized -eq ".github/dependabot.yml" `
        -or $normalized -like ".github/workflows/*" `
        -or $normalized -eq "backend/Dockerfile" `
        -or $normalized -like "*/Dockerfile"
}

if ([string]::IsNullOrWhiteSpace($env:GITHUB_EVENT_PATH) -or -not (Test-Path $env:GITHUB_EVENT_PATH)) {
    Write-Host "No GitHub event payload found; skipping SDR-003 review gate."
    exit 0
}

$eventPayload = Get-Content $env:GITHUB_EVENT_PATH -Raw | ConvertFrom-Json
$pullRequestProperty = $eventPayload.PSObject.Properties["pull_request"]
if ($null -eq $pullRequestProperty -or $null -eq $pullRequestProperty.Value) {
    Write-Host "No pull request payload found; SDR-003 review gate only applies before merge."
    exit 0
}

$pullRequest = $pullRequestProperty.Value
$baseSha = [string]$pullRequest.base.sha
$headSha = [string]$pullRequest.head.sha

if ([string]::IsNullOrWhiteSpace($baseSha) -or [string]::IsNullOrWhiteSpace($headSha)) {
    throw "Unable to determine pull request base/head SHAs for SDR-003 review gate."
}

$changedFiles = @(git diff --name-only $baseSha $headSha)
$thirdPartyRelevantFiles = @($changedFiles | Where-Object { Test-ThirdPartyRelevantPath -Path $_ })

if ($thirdPartyRelevantFiles.Count -eq 0) {
    Write-Host "No dependency, workflow, container, or external-source adoption files changed. SDR-003 gate passes."
    exit 0
}

$body = ""
if ($pullRequest.PSObject.Properties["body"] -and $pullRequest.body) {
    $body = ([string]$pullRequest.body).ToLowerInvariant()
}

$hasNoThirdPartyConfirmation = $body -match "\[x\].*no new third-party items introduced"
$hasReviewEvidenceConfirmation = $body -match "\[x\].*sdr-003 review evidence and approvals were updated"

if ($hasNoThirdPartyConfirmation -or $hasReviewEvidenceConfirmation) {
    Write-Host "SDR-003 review confirmation found in pull request body."
    exit 0
}

$changedList = ($thirdPartyRelevantFiles | ForEach-Object { "- $_" }) -join [Environment]::NewLine
throw @"
SDR-003 third-party review gate failed.

The pull request changes dependency, workflow, container, or external-source adoption files:
$changedList

Update the pull request description using .github/PULL_REQUEST_TEMPLATE.md and check either:
- No new third-party items introduced.
- If third-party items were introduced/changed, SDR-003 review evidence and approvals were updated.
"@
