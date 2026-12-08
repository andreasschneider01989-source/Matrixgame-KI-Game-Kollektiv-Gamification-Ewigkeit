[CmdletBinding()]
param(
    [switch]$SkipOpen
)

Set-StrictMode -Version Latest
$ErrorActionPreference = "Stop"

function Invoke-Git {
    param(
        [Parameter(Mandatory = $true)][string]$WorkingDirectory,
        [Parameter(Mandatory = $true)][string[]]$Arguments
    )

    $output = & git -C $WorkingDirectory @Arguments 2>&1
    if ($LASTEXITCODE -ne 0) {
        $message = "Git command failed in " + $WorkingDirectory + ": git " +
            ($Arguments -join " ") + [Environment]::NewLine +
            ($output -join [Environment]::NewLine)
        throw $message
    }

    return $output
}

function Test-GitRef {
    param(
        [Parameter(Mandatory = $true)][string]$WorkingDirectory,
        [Parameter(Mandatory = $true)][string]$Ref
    )

    & git -C $WorkingDirectory show-ref --verify --quiet $Ref
    return ($LASTEXITCODE -eq 0)
}

function Get-WorktreeEntries {
    param([Parameter(Mandatory = $true)][string]$WorkingDirectory)

    $lines = Invoke-Git -WorkingDirectory $WorkingDirectory -Arguments @("worktree", "list", "--porcelain")
    $entries = [System.Collections.Generic.List[object]]::new()
    $current = $null

    foreach ($line in $lines) {
        if ($line -match '^worktree (.+)$') {
            if ($null -ne $current) {
                $entries.Add([pscustomobject]$current)
            }
            $current = @{ Path = $Matches[1]; Branch = $null }
        }
        elseif (($line -match '^branch (.+)$') -and ($null -ne $current)) {
            $current.Branch = $Matches[1]
        }
    }

    if ($null -ne $current) {
        $entries.Add([pscustomobject]$current)
    }

    return $entries
}

function Get-NormalizedPath {
    param([Parameter(Mandatory = $true)][string]$Path)

    return [System.IO.Path]::GetFullPath($Path).TrimEnd([char[]]@('\', '/'))
}

function Add-WorktreeLocalExcludes {
    param([Parameter(Mandatory = $true)][string]$WorktreePath)

    $gitPathOutput = Invoke-Git -WorkingDirectory $WorktreePath -Arguments @("rev-parse", "--git-path", "info/exclude")
    $gitPath = ([string]($gitPathOutput | Select-Object -First 1)).Trim()

    if ([System.IO.Path]::IsPathRooted($gitPath)) {
        $excludePath = $gitPath
    }
    else {
        $excludePath = Join-Path $WorktreePath $gitPath
    }
    $excludePath = [System.IO.Path]::GetFullPath($excludePath)

    $excludeDirectory = Split-Path -Parent $excludePath
    if (-not (Test-Path -LiteralPath $excludeDirectory -PathType Container)) {
        New-Item -ItemType Directory -Force -Path $excludeDirectory | Out-Null
    }

    $patterns = @(
        "**/.project",
        "**/.classpath",
        "**/.settings/",
        "**/build/",
        "**/target/",
        "**/__pycache__/",
        "**/node_modules/"
    )

    $existing = @()
    if (Test-Path -LiteralPath $excludePath -PathType Leaf) {
        $existing = @(Get-Content -LiteralPath $excludePath)
    }

    $missing = @($patterns | Where-Object { $existing -notcontains $_ })
    if ($missing.Count -gt 0) {
        $encoding = New-Object System.Text.UTF8Encoding($false)
        [System.IO.File]::AppendAllLines($excludePath, [string[]]$missing, $encoding)
    }
}

# Resolve the main checkout from the current directory. No path outside the
# repository is inspected; the only additional directory created is a sibling
# folder named Matrixgame-Workspaces.
$repoRootOutput = & git rev-parse --show-toplevel 2>&1
if ($LASTEXITCODE -ne 0) {
    throw "Run this script from inside the Matrixgame Git repository."
}
$repoRoot = Get-NormalizedPath -Path ([string]($repoRootOutput | Select-Object -First 1)).Trim()

$originOutput = Invoke-Git -WorkingDirectory $repoRoot -Arguments @("remote", "get-url", "origin")
$originUrl = ([string]($originOutput | Select-Object -First 1)).Trim()
$expectedOriginPattern = '^(?:https://github\.com/|git@github\.com:|ssh://git@github\.com/)andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit(?:\.git)?/?$'
if ($originUrl -notmatch $expectedOriginPattern) {
    throw "The origin remote does not point to the expected Matrixgame repository. No worktrees were changed."
}

$targets = @(
    [pscustomobject]@{
        Id = "boulderdash-worldsnapshot"
        Folder = "BoulderDash-WorldSnapshot"
        DisplayName = "01 BoulderDash WorldSnapshot"
        Branch = "feature/boulderdash-worldsnapshot-exporter-2026-12-01"
    },
    [pscustomobject]@{
        Id = "infinity-canvas-boulderdash"
        Folder = "InfinityCanvas-BoulderDash"
        DisplayName = "02 Infinity Canvas BoulderDash"
        Branch = "feature/infinity-canvas-boulderdash-grid-view-2026-12-01"
    },
    [pscustomobject]@{
        Id = "forecast-ledger-backtest"
        Folder = "ForecastLedger-RollingOrigin"
        DisplayName = "03 Forecast Ledger Backtest"
        Branch = "feature/rolling-origin-backtest-2026-12-06"
    },
    [pscustomobject]@{
        Id = "causal-engine-canvas"
        Folder = "CausalEngine-Canvas"
        DisplayName = "04 Causal Engine and Canvas"
        Branch = "feature/infinity-canvas-causal-graph-2026-12-03"
    }
)

$parentDirectory = Split-Path -Parent $repoRoot
$worktreeRoot = Join-Path $parentDirectory "Matrixgame-Workspaces"
$publicReadUrl = "https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit.git"

$selectedRefspecs = @(
    foreach ($target in $targets) {
        "+refs/heads/$($target.Branch):refs/remotes/origin/$($target.Branch)"
    }
)

Write-Host "Fetching the selected public feature branches..." -ForegroundColor Cyan

$previousTerminalPrompt = $env:GIT_TERMINAL_PROMPT
$previousGcmInteractive = $env:GCM_INTERACTIVE
try {
    # These branches are public. The read-only fetch must not invoke a browser
    # sign-in or use a saved credential helper.
    $env:GIT_TERMINAL_PROMPT = "0"
    $env:GCM_INTERACTIVE = "Never"
    Invoke-Git -WorkingDirectory $repoRoot -Arguments (
        @(
            "-c", "credential.helper=",
            "-c", "credential.interactive=never",
            "fetch", "--no-tags", $publicReadUrl
        ) + $selectedRefspecs
    ) | Out-Null
}
finally {
    if ($null -eq $previousTerminalPrompt) {
        Remove-Item Env:GIT_TERMINAL_PROMPT -ErrorAction SilentlyContinue
    }
    else {
        $env:GIT_TERMINAL_PROMPT = $previousTerminalPrompt
    }

    if ($null -eq $previousGcmInteractive) {
        Remove-Item Env:GCM_INTERACTIVE -ErrorAction SilentlyContinue
    }
    else {
        $env:GCM_INTERACTIVE = $previousGcmInteractive
    }
}

foreach ($target in $targets) {
    $remoteRef = "refs/remotes/origin/$($target.Branch)"
    if (-not (Test-GitRef -WorkingDirectory $repoRoot -Ref $remoteRef)) {
        throw "Expected public branch was not found after fetch: origin/$($target.Branch)"
    }
}

if (-not (Test-Path -LiteralPath $worktreeRoot)) {
    New-Item -ItemType Directory -Force -Path $worktreeRoot | Out-Null
}

$workspaceFolders = [System.Collections.Generic.List[object]]::new()
$workspaceFolders.Add(@{ path = "."; name = "00 Matrixgame Main" })

foreach ($target in $targets) {
    $destination = Join-Path $worktreeRoot $target.Folder
    $localBranch = "workspace/$($target.Id)"
    $expectedUpstream = "origin/$($target.Branch)"
    $registeredWorktrees = Get-WorktreeEntries -WorkingDirectory $repoRoot

    if (Test-Path -LiteralPath $destination) {
        $resolvedDestination = Get-NormalizedPath -Path $destination
        $entry = $registeredWorktrees |
            Where-Object { (Get-NormalizedPath -Path $_.Path) -eq $resolvedDestination } |
            Select-Object -First 1

        if ($null -eq $entry) {
            throw "Destination exists but is not a registered worktree of this repository. Nothing was changed: $destination"
        }

        if ($entry.Branch -ne "refs/heads/$localBranch") {
            throw "Existing worktree uses '$($entry.Branch)' instead of 'refs/heads/$localBranch'. It was left unchanged: $destination"
        }

        $upstreamOutput = & git -C $destination rev-parse --abbrev-ref --symbolic-full-name '@{upstream}' 2>$null
        if ($LASTEXITCODE -ne 0) {
            throw "Existing worktree has no configured upstream. It was left unchanged: $destination"
        }
        $actualUpstream = ([string]($upstreamOutput | Select-Object -First 1)).Trim()
        if ($actualUpstream -ne $expectedUpstream) {
            throw "Existing worktree upstream is '$actualUpstream', expected '$expectedUpstream'. It was left unchanged: $destination"
        }

        Write-Host "Keeping verified worktree: $($target.Folder)" -ForegroundColor Yellow
    }
    else {
        $localRef = "refs/heads/$localBranch"
        if (Test-GitRef -WorkingDirectory $repoRoot -Ref $localRef) {
            $upstreamOutput = & git -C $repoRoot for-each-ref "--format=%(upstream:short)" $localRef
            if ($LASTEXITCODE -ne 0) {
                throw "Could not inspect upstream for existing local branch: $localBranch"
            }
            $existingUpstream = ([string]($upstreamOutput | Select-Object -First 1)).Trim()
            if (($existingUpstream.Length -gt 0) -and ($existingUpstream -ne $expectedUpstream)) {
                throw "Local branch '$localBranch' tracks '$existingUpstream', expected '$expectedUpstream'. No worktree was created."
            }

            Write-Host "Adding existing local branch $localBranch..." -ForegroundColor Cyan
            Invoke-Git -WorkingDirectory $repoRoot -Arguments @("worktree", "add", $destination, $localBranch) | Out-Null
        }
        else {
            Write-Host "Adding $($target.Branch) as $($target.Folder)..." -ForegroundColor Cyan
            Invoke-Git -WorkingDirectory $repoRoot -Arguments @(
                "worktree", "add", "-b", $localBranch, $destination, $remoteRef
            ) | Out-Null
        }

        Invoke-Git -WorkingDirectory $repoRoot -Arguments @(
            "branch", "--set-upstream-to=$expectedUpstream", $localBranch
        ) | Out-Null
    }

    $workspaceFolders.Add(@{
        path = "../Matrixgame-Workspaces/$($target.Folder)"
        name = $target.DisplayName
    })
}

# Local excludes are per worktree. Apply them to the main checkout and all
# four linked worktrees so IDE/build metadata do not appear as source changes.
Add-WorktreeLocalExcludes -WorktreePath $repoRoot
foreach ($target in $targets) {
    Add-WorktreeLocalExcludes -WorktreePath (Join-Path $worktreeRoot $target.Folder)
}

$workspace = [ordered]@{
    folders = $workspaceFolders
    settings = [ordered]@{
        "java.configuration.updateBuildConfiguration" = "automatic"
        "java.import.maven.enabled" = $true
        "files.exclude" = @{
            "**/build" = $true
            "**/target" = $true
            "**/__pycache__" = $true
            "**/node_modules" = $true
        }
        "search.exclude" = @{
            "**/build/**" = $true
            "**/target/**" = $true
            "**/__pycache__/**" = $true
            "**/node_modules/**" = $true
        }
    }
    extensions = @{
        recommendations = @(
            "vscjava.vscode-java-pack",
            "ms-python.python",
            "ms-python.vscode-pylance"
        )
    }
}

$workspaceFile = Join-Path $repoRoot "Matrixgame-Collective-Workspace.code-workspace"
$json = ConvertTo-Json -InputObject $workspace -Depth 12
$utf8NoBom = New-Object System.Text.UTF8Encoding($false)
[System.IO.File]::WriteAllText($workspaceFile, $json, $utf8NoBom)

Write-Host ""
Write-Host "Workspace created:" -ForegroundColor Green
Write-Host $workspaceFile
Write-Host "Each project remains on its own branch; no branch was merged, reset, cleaned, or deleted."
Write-Host "Verified existing worktrees were left unchanged."
Write-Host "The workspace file is local and ignored by Git."

if (-not $SkipOpen) {
    $codeCommand = Get-Command "code" -ErrorAction SilentlyContinue
    if ($null -ne $codeCommand) {
        & $codeCommand.Source $workspaceFile
        if ($LASTEXITCODE -ne 0) {
            throw "VS Code could not open the generated workspace. The workspace file remains available at: $workspaceFile"
        }
    }
    else {
        Write-Host "VS Code CLI 'code' was not found. Open the .code-workspace file from VS Code." -ForegroundColor Yellow
    }
}
