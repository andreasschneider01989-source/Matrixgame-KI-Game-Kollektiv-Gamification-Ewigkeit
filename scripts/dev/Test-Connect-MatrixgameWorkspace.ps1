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
        SparsePaths = @(
            "/MatrixgameBoulderDash.java",
            "/src/boulderdash/BoulderDashWorldSnapshotExporter.java",
            "/src/boulderdash/LevelDefinition.java",
            "/src/boulderdash/LevelEditorPanel.java",
            "/tests/boulderdash/BoulderDashLevelIntegrationSelfTest.java",
            "/tests/boulderdash/BoulderDashMouseEditorSelfTest.java",
            "/tests/boulderdash/BoulderDashWorldSnapshotExporterSelfTest.java",
            "/tests/boulderdash/LevelDefinitionSelfTest.java",
            "/tests/boulderdash/MatrixgameBoulderDashSelfTest.java",
            "/docs/BOULDERDASH_LEVEL_JSON_V1.md",
            "/.github/workflows/boulderdash-worldsnapshot.yml"
        )
    },
    [pscustomobject]@{
        Id = "infinity-canvas-boulderdash"
        Folder = "InfinityCanvas-BoulderDash"
        DisplayName = "02 Infinity Canvas BoulderDash"
        Branch = "feature/infinity-canvas-boulderdash-grid-view-2026-12-01"
        SparsePaths = @(
            "/apps/infinity-canvas-mvp/",
            "/schemas/",
            "/.github/workflows/infinity-canvas-worldsnapshot.yml"
        )
    },
    [pscustomobject]@{
        Id = "forecast-ledger-backtest"
        Folder = "ForecastLedger-RollingOrigin"
        DisplayName = "03 Forecast Ledger Backtest"
        Branch = "feature/rolling-origin-backtest-2026-12-06"
        SparsePaths = @(
            "/modules/forecast-ledger-core/README.md",
            "/modules/forecast-ledger-core/docs/ARCHITECTURE.md",
            "/modules/forecast-ledger-core/docs/ROLLING_ORIGIN_BACKTEST.md",
            "/modules/forecast-ledger-core/examples/forecast-ledger-synthetic-v0.1.json",
            "/modules/forecast-ledger-core/schemas/forecast-ledger-v0.1.schema.json",
            "/modules/forecast-ledger-core/src/matrixgame/forecast/ForecastLedgerCore.java",
            "/modules/forecast-ledger-core/src/matrixgame/forecast/RollingOriginBacktestRunner.java",
            "/modules/forecast-ledger-core/tests/matrixgame/forecast/ForecastLedgerSelfTest.java",
            "/modules/forecast-ledger-core/tests/matrixgame/forecast/RollingOriginBacktestSelfTest.java",
            "/modules/forecast-ledger-core/tests/validate_fixture.py",
            "/.github/workflows/forecast-ledger-core.yml"
        )
    },
    [pscustomobject]@{
        Id = "causal-engine-canvas"
        Folder = "CausalEngine-Canvas"
        DisplayName = "04 Causal Engine and Canvas"
        Branch = "feature/infinity-canvas-causal-graph-2026-12-03"
        SparsePaths = @(
            "/apps/infinity-canvas-mvp/",
            "/schemas/",
            "/docs/CAUSAL_GRAPH_ADAPTER_v0.1.md",
            "/docs/CAUSAL_GRAPH_VIEW_v0.1.md",
            "/docs/CAUSAL_STATE_ENGINE_v0.1.md",
            "/.github/workflows/formula-contract-validation.yml",
            "/.github/workflows/infinity-canvas-mvp.yml"
        )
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

        $actualSparsePaths = @(Invoke-GitCheck -WorkingDirectory $destination -Arguments @("sparse-checkout", "list") |
            ForEach-Object { ([string]$_).Trim() } |
            Where-Object { $_.Length -gt 0 })
        $expectedSparsePaths = @($target.SparsePaths | ForEach-Object { ([string]$_).Trim() })
        $sparseDifferences = Compare-Object -ReferenceObject @($expectedSparsePaths | Sort-Object) -DifferenceObject @($actualSparsePaths | Sort-Object)
        if ($null -ne $sparseDifferences) {
            throw "Unexpected sparse-checkout paths in $($target.Folder)."
        }

        $sparseEnabled = Invoke-GitCheck -WorkingDirectory $destination -Arguments @("config", "--bool", "--get", "core.sparseCheckout")
        $coneEnabled = Invoke-GitCheck -WorkingDirectory $destination -Arguments @("config", "--bool", "--get", "core.sparseCheckoutCone")
        if (([string]($sparseEnabled | Select-Object -First 1)).Trim() -ne "true" -or
            ([string]($coneEnabled | Select-Object -First 1)).Trim() -ne "false") {
            throw "Expected non-cone sparse-checkout in $($target.Folder)."
        }

        foreach ($sparsePath in $target.SparsePaths) {
            $relativeSparsePath = ([string]$sparsePath).TrimStart("/")
            $localSparsePath = Join-Path $destination ($relativeSparsePath.Replace("/", [System.IO.Path]::DirectorySeparatorChar))
            if (-not (Test-Path -LiteralPath $localSparsePath)) {
                throw "Sparse path was not materialized in $($target.Folder): $sparsePath"
            }
        }

        $trackedStatus = @(Invoke-GitCheck -WorkingDirectory $destination -Arguments @("status", "--porcelain", "--untracked-files=no"))
        if ($trackedStatus.Count -gt 0) {
            throw "Tracked files are not clean after sparse materialization in $($target.Folder): $($trackedStatus -join '; ')"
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
Write-Host "- Four project worktrees are registered on dedicated local branches with explicit sparse-checkout scopes."
Write-Host "- Every worktree tracks its matching public feature branch without checking out the historical archive."
Write-Host "- The generated multi-root workspace contains all five folders."
Write-Host "- Non-cone sparse-checkout paths are materialized from the index; the tracked worktrees stay clean and repository-local excludes are shared without duplicates."
Write-Host "- A second bootstrap run preserves the expected state."
