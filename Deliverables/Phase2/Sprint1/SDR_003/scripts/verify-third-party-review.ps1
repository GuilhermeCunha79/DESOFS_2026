<#
.SYNOPSIS
  SDR-003 gate: verifies that every third-party dependency/plugin/image currently referenced by the repo
  has a corresponding approved entry in Deliverables/Phase2/Sprint1/SDR_003/approvals.json.

.DESCRIPTION
  This script is intentionally strict:
    - If backend/pom.xml references a dependency/plugin/annotation processor that is not recorded in approvals.json, it fails.
    - If docker-compose.yml references an image that is not recorded in approvals.json, it fails.
    - Decisions must be either "approved" or "approved_with_conditions".

  This makes third-party review a required pre-merge step: adding a new dependency must also add an approval entry.
#>

$ErrorActionPreference = 'Stop'

function Fail([string]$Message) {
  Write-Host "[SDR-003] ERROR: $Message" -ForegroundColor Red
  exit 1
}

function Warn([string]$Message) {
  Write-Host "[SDR-003] WARN: $Message" -ForegroundColor Yellow
}

function Info([string]$Message) {
  Write-Host "[SDR-003] $Message" -ForegroundColor Cyan
}

function Test-IsFloatingVersion([string]$Version) {
  if ([string]::IsNullOrWhiteSpace($Version)) { return $false }
  $v = $Version.Trim()

  # Maven version ranges: [1.0,2.0), (1.0,), etc.
  if ($v.Contains('[') -or $v.Contains(']') -or $v.Contains('(') -or $v.Contains(')') -or $v.Contains(',')) { return $true }

  # Forbidden tokens
  if ($v -match '^(?i)(LATEST|RELEASE)$') { return $true }

  return $false
}

function Get-RepoRoot {
  # Walk up from Deliverables/Phase2/Sprint1/SDR_003/scripts to repo root.
  $root = $PSScriptRoot
  for ($i = 0; $i -lt 5; $i++) {
    $root = Split-Path -Parent $root
  }
  return (Resolve-Path $root).Path
}

function Add-FoundItem {
  param(
    [Parameter(Mandatory=$true)][AllowEmptyCollection()][System.Collections.IList]$List,
    [Parameter(Mandatory=$true)][string]$Type,
    [Parameter(Mandatory=$true)][string]$Id,
    [string]$Version,
    [string]$Where
  )

  $null = $List.Add([PSCustomObject]@{
    type = $Type
    id = $Id
    version = $Version
    where = $Where
  })
}

$repoRoot = Get-RepoRoot
$pomPath = Join-Path (Join-Path $repoRoot 'backend') 'pom.xml'
$approvalsPath = Join-Path (Join-Path (Join-Path (Join-Path (Join-Path $repoRoot 'Deliverables') 'Phase2') 'Sprint1') 'SDR_003') 'approvals.json'
$composePath = Join-Path $repoRoot 'docker-compose.yml'
$backendDockerfilePath = Join-Path (Join-Path $repoRoot 'backend') 'Dockerfile'

if (-not (Test-Path $pomPath)) { Fail "Missing backend/pom.xml at $pomPath" }
if (-not (Test-Path $approvalsPath)) { Fail "Missing approvals.json at $approvalsPath" }

Info "Loading approvals: $approvalsPath"
$approvalsJson = Get-Content -Raw -Path $approvalsPath | ConvertFrom-Json
if (-not $approvalsJson.items) { Fail "approvals.json has no 'items' array" }

# Build lookup: key = "type|id"
$approvalLookup = @{}
foreach ($item in $approvalsJson.items) {
  if (-not $item.type -or -not $item.id) { continue }
  $key = "{0}|{1}" -f $item.type, $item.id
  $approvalLookup[$key] = $item
}

$found = New-Object System.Collections.ArrayList

Info "Parsing Maven coordinates from backend/pom.xml"
[xml]$pom = Get-Content -Raw -Path $pomPath

# Maven namespace handling
$ns = New-Object System.Xml.XmlNamespaceManager($pom.NameTable)
$ns.AddNamespace('m', $pom.Project.NamespaceURI)

# Dependencies
$depNodes = $pom.SelectNodes('/m:project/m:dependencies/m:dependency', $ns)
foreach ($d in $depNodes) {
  $gid = $d.groupId.'#text'
  $aid = $d.artifactId.'#text'
  if ([string]::IsNullOrWhiteSpace($gid) -or [string]::IsNullOrWhiteSpace($aid)) { continue }

  $ver = $null
  if ($d.version) { $ver = $d.version.'#text' }

  Add-FoundItem -List $found -Type 'dependency' -Id "$gid`:$aid" -Version $ver -Where 'backend/pom.xml <dependencies>'
}

# Build plugins
$pluginNodes = $pom.SelectNodes('/m:project/m:build/m:plugins/m:plugin', $ns)
foreach ($p in $pluginNodes) {
  $gid = $p.groupId.'#text'
  $aid = $p.artifactId.'#text'
  if ([string]::IsNullOrWhiteSpace($gid) -or [string]::IsNullOrWhiteSpace($aid)) { continue }

  $ver = $null
  if ($p.version) { $ver = $p.version.'#text' }

  Add-FoundItem -List $found -Type 'build-plugin' -Id "$gid`:$aid" -Version $ver -Where 'backend/pom.xml <build><plugins>'

  # Nested plugin dependencies (e.g., spotbugs -> findsecbugs)
  $nested = $p.SelectNodes('.//m:configuration/m:plugins/m:plugin', $ns)
  foreach ($np in $nested) {
    $ngid = $np.groupId.'#text'
    $naid = $np.artifactId.'#text'
    if ([string]::IsNullOrWhiteSpace($ngid) -or [string]::IsNullOrWhiteSpace($naid)) { continue }

    $nver = $null
    if ($np.version) { $nver = $np.version.'#text' }

    Add-FoundItem -List $found -Type 'build-plugin' -Id "$ngid`:$naid" -Version $nver -Where 'backend/pom.xml plugin configuration'
  }
}

# Annotation processors (compiler plugin configuration)
$apNodes = $pom.SelectNodes('/m:project/m:build/m:plugins/m:plugin/m:configuration/m:annotationProcessorPaths/m:path', $ns)
foreach ($ap in $apNodes) {
  $gid = $ap.groupId.'#text'
  $aid = $ap.artifactId.'#text'
  if ([string]::IsNullOrWhiteSpace($gid) -or [string]::IsNullOrWhiteSpace($aid)) { continue }

  $ver = $null
  if ($ap.version) { $ver = $ap.version.'#text' }

  Add-FoundItem -List $found -Type 'annotation-processor' -Id "$gid`:$aid" -Version $ver -Where 'backend/pom.xml annotationProcessorPaths'
}

# docker-compose images
if (Test-Path $composePath) {
  Info "Parsing Docker images from docker-compose.yml"
  $composeLines = Get-Content -Path $composePath
  foreach ($line in $composeLines) {
    if ($line -match '^\s*image:\s*(.+?)\s*$') {
      $img = $Matches[1].Trim().Trim('"').Trim("'")
      if (-not [string]::IsNullOrWhiteSpace($img)) {
        $tagOrDigest = $null

        if ($img -match '@') {
          # name@sha256:...
          $tagOrDigest = $img.Split('@')[1]
        } else {
          $lastColon = $img.LastIndexOf(':')
          $lastSlash = $img.LastIndexOf('/')
          if ($lastColon -gt $lastSlash) {
            $tagOrDigest = $img.Substring($lastColon + 1)
          }
        }

        Add-FoundItem -List $found -Type 'docker-image' -Id $img -Version $tagOrDigest -Where 'docker-compose.yml image'
      }
    }
  }
} else {
  Warn "docker-compose.yml not found at repo root; skipping docker image checks"
}

# Dockerfile base images
if (Test-Path $backendDockerfilePath) {
  Info "Parsing Docker base images from backend/Dockerfile"
  $dockerfileLines = Get-Content -Path $backendDockerfilePath
  foreach ($line in $dockerfileLines) {
    if ($line -match '^\s*FROM\s+([^\s]+)') {
      $img = $Matches[1].Trim()

      $tagOrDigest = $null
      if ($img -match '@') {
        $tagOrDigest = $img.Split('@')[1]
      } else {
        $lastColon = $img.LastIndexOf(':')
        $lastSlash = $img.LastIndexOf('/')
        if ($lastColon -gt $lastSlash) {
          $tagOrDigest = $img.Substring($lastColon + 1)
        }
      }

      Add-FoundItem -List $found -Type 'docker-image' -Id $img -Version $tagOrDigest -Where 'backend/Dockerfile FROM'
    }
  }
} else {
  Warn "backend/Dockerfile not found; skipping Docker base image checks"
}

# Validate pinning rules
$pinningViolations = @()
foreach ($item in $found) {
  if ($item.type -in @('dependency','build-plugin','annotation-processor')) {
    if (Test-IsFloatingVersion $item.version) {
      $pinningViolations += "$($item.type) $($item.id) uses non-pinned version '$($item.version)' at $($item.where)"
    }
  }

  if ($item.type -eq 'docker-image') {
    # Must have a tag (name:tag) and must not be :latest
    if ($item.id -notmatch '.+:.+') {
      $pinningViolations += "docker image '$($item.id)' is not pinned to a tag (missing ':tag')"
    } elseif ($item.id -match ':(?i)latest$') {
      $pinningViolations += "docker image '$($item.id)' uses the forbidden 'latest' tag"
    }
  }
}

if ($pinningViolations.Count -gt 0) {
  Write-Host "[SDR-003] Version pinning violations:" -ForegroundColor Red
  $pinningViolations | ForEach-Object { Write-Host "  - $_" -ForegroundColor Red }
  exit 1
}

# Approval checks
$missing = @()
$notApproved = @()
$versionMismatch = @()

foreach ($item in $found) {
  $key = "{0}|{1}" -f $item.type, $item.id
  if (-not $approvalLookup.ContainsKey($key)) {
    $missing += "$($item.type) $($item.id) (referenced in $($item.where))"
    continue
  }

  $approval = $approvalLookup[$key]
  $decision = "$($approval.decision)".Trim()
  if ($decision -notin @('approved','approved_with_conditions')) {
    $notApproved += "$($item.type) $($item.id) decision='$decision'"
  }

  # If the POM explicitly pins a version, enforce match with approvals.json.
  # Skip comparison when the POM uses a property expression (e.g., ${mapstruct.version}).
  if (-not [string]::IsNullOrWhiteSpace($item.version) -and $item.version -notmatch '^\s*\$\{.+\}\s*$') {
    $approvedVersion = "$($approval.version)".Trim()
    if (-not [string]::IsNullOrWhiteSpace($approvedVersion) -and $approvedVersion -ne $item.version) {
      $versionMismatch += "$($item.type) $($item.id): pom='$($item.version)' approvals.json='$approvedVersion'"
    }
  }
}

if ($missing.Count -gt 0 -or $notApproved.Count -gt 0 -or $versionMismatch.Count -gt 0) {
  if ($missing.Count -gt 0) {
    Write-Host "[SDR-003] Missing approval entries in approvals.json:" -ForegroundColor Red
    $missing | Sort-Object -Unique | ForEach-Object { Write-Host "  - $_" -ForegroundColor Red }
  }

  if ($notApproved.Count -gt 0) {
    Write-Host "[SDR-003] Items present but not approved:" -ForegroundColor Red
    $notApproved | Sort-Object -Unique | ForEach-Object { Write-Host "  - $_" -ForegroundColor Red }
  }

  if ($versionMismatch.Count -gt 0) {
    Write-Host "[SDR-003] Version mismatches (pom.xml vs approvals.json):" -ForegroundColor Red
    $versionMismatch | Sort-Object -Unique | ForEach-Object { Write-Host "  - $_" -ForegroundColor Red }
  }

  exit 1
}

Info "OK - all referenced third-party items are approved and recorded."
exit 0






