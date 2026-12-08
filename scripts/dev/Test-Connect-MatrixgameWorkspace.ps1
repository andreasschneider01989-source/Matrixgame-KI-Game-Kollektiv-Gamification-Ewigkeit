[CmdletBinding()]
param()

Set-StrictMode -Version Latest
$ErrorActionPreference = "Stop"

function Get-NormalizedPath {
    param([Parameter(Mandatory = $true)][string]$Path)
    return [System.IO.Path]::GetFullPath($Path).TrimEnd([char[]]@('\', '/'))
}

function Invoke-GitCheck {
    param(
        [Parameter(Mandatory = $true)][string]$WorkingDirectory,
        [Parameter(Mandatory = $true)][string[]]$Arguments
    )

    $output = & git -C $WorkingDirectory @Arguments 2>&1
    if ($LASTEXITCODE -ne 0) {
        throw ("Git check failed in " + $WorkingDirectory + ": git " +
            ($Arguments -join " ") + [Environment]::NewLine +
            ($output -join [Environment]::NewLine))
    }
    return $output
}

$repoRootOutput = & git -C $PSScriptRoot rev-parse --show-toplevel 2>&1
if ($LASTEXITCODE -ne 0) {
    throw "Run this test from a checkout of the Matrixgame repository."
}
$repoRoot = ([string]($repoRootOutput | Select-Object -First 1)).Trim()
$setupScript = Join-Path $repoRoot "scripts/dev/Connect-MatrixgameWorkspace.ps1"
$workspaceFile = Join-Path $repoRoot "Matrixgame-Collective-Workspace.code-workspace"
$worktreeRoot = Join-Path (Split-Path -Parent $repoRoot) "Matrixgame-Workspaces"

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

function Assert-WorkspaceState {
    if (-not (Test-Path -LiteralPath $workspaceFile -PathType Leaf)) {
        throw "Expected workspace file was not created: $workspaceFile"
    }

    $workspace = Get-Content -LiteralPath $workspaceFile -Raw | ConvertFrom-Json
    if ($workspace.folders.Count -ne 5) {
        throw "Expected one main folder and four worktrees; found $($workspace.folders.Count)."
    }

    $registered = Invoke-GitCheck -WorkingDirectory $repoRoot -Arguments @("worktree", "list", "--porcelain")
    $registeredPaths = @()
    foreach ($line in $registered) {
        if ($line -match '^worktree (.+)$') {
            $registeredPaths += $Matches[1]
        }
    }

    foreach ($target in $targets) {
        $destination = Join-Path $worktreeRoot $target.Folder
        if (-not (Test-Path -LiteralPath $destination -PathType Container)) {
            throw "Worktree directory is missing: $destination"
        }

        $expectedPath = "../Matrixgame-Workspaces/$($target.Folder)"
        $folderEntry = $workspace.folders |
            Where-Object { $_.path -eq $expectedPath -and $_.name -eq $target.DisplayName } |
            Select-Object -First 1
        if ($null -eq $folderEntry) {
            throw "Workspace file is missing the expected folder entry: $expectedPath"
        }

        $matchingPaths = @($registeredPaths | Where-Object {
            [string]::Equals(
                (Get-NormalizedPath -Path $_),
                (Get-NormalizedPath -Path $destination),
                [System.StringComparison]::OrdinalIgnoreCase
            )
        })
        if ($matchingPaths.Count -eq 0) {
            throw "Git does not list this destination as a registered worktree: $destination"
        }

        $actualBranch = Invoke-GitCheck -WorkingDirectory $destination -Arguments @("branch", "--show-current")
        $actualBranch = ([string]($actualBranch | Select-Object -First 1)).Trim()
        $expectedBranch = "workspace/$($target.Id)"
        if ($actualBranch -ne $expectedBranch) {
            throw "Unexpected branch in $($target.Folder): '$actualBranch' (expected '$expectedBranch')."
        }

        $actualUpstream = Invoke-GitCheck -WorkingDirectory $destination -Arguments @(
            "rev-parse", "--abbrev-ref", "--symbolic-full-name", '@{upstream}'
        )
        $actualUpstream = ([string]($actualUpstream | Select-Object -First 1)).Trim()
        $expectedUpstream = "origin/$($target.Branch)"
        if ($actualUpstream -ne $expectedUpstream) {
            throw "Unexpected upstream in $($target.Folder): '$actualUpstream' (expected '$expectedUpstream')."
        }

        $excludePathOutput = Invoke-GitCheck -WorkingDirectory $destination -Arguments @("rev-parse", "--git-path", "info/exclude")
        $excludePath = ([string]($excludePathOutput | Select-Object -First 1)).Trim()
        if (-not [System.IO.Path]::IsPathRooted($excludePath)) {
            $excludePath = Join-Path $destination $excludePath
        }
        $excludePath = [System.IO.Path]::GetFullPath($excludePath)
        if (-not (Test-Path -LiteralPath $excludePath -PathType Leaf)) {
            throw "Repository-local Git exclude file is missing: $excludePath"
        }
        $excludeLines = @(Get-Content -LiteralPath $excludePath)
        foreach ($pattern in @("**/.project", "**/.classpath", "**/.settings/", "**/build/", "**/target/", "**/__pycache__/", "**/node_modules/")) {
            if (@($excludeLines | Where-Object { $_ -eq $pattern }).Count -ne 1) {
                throw "Expected exactly one '$pattern' entry in $excludePath."
            }
        }
    }
}

Write-Host "Running workspace bootstrap (first pass)..." -ForegroundColor Cyan
& $setupScript -SkipOpen
Assert-WorkspaceState

Write-Host "Running workspace bootstrap again (idempotency pass)..." -ForegroundColor Cyan
& $setupScript -SkipOpen
Assert-WorkspaceState

Write-Host ""
Write-Host "Workspace bridge checks passed:" -ForegroundColor Green
Write-Host "- Four expected worktrees are registered on their dedicated local branches."
Write-Host "- Every worktree tracks its matching public feature branch."
Write-Host "- The generated multi-root workspace contains all five folders."
Write-Host "- One repository-local exclude list is shared by linked worktrees without duplicate entries."
Write-Host "- A second bootstrap run preserves the expected state."
