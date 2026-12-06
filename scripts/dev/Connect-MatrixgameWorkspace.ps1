[CmdletBinding()]
param(
    [switch]$SkipOpen
)

Set-StrictMode -Version Latest
$ErrorActionPreference = "Stop"

function Invoke-Git {
    param([Parameter(Mandatory = $true)][string[]]$Arguments)

    $output = & git @Arguments 2>&1
    if ($LASTEXITCODE -ne 0) {
        $message = "Git command failed: git " + ($Arguments -join " ") + [Environment]::NewLine + ($output -join [Environment]::NewLine)
        throw $message
    }
    return $output
}

function Test-GitRef {
    param([Parameter(Mandatory = $true)][string]$Ref)
    & git show-ref --verify --quiet $Ref
    return ($LASTEXITCODE -eq 0)
}

$repoRootOutput = Invoke-Git -Arguments @("rev-parse", "--show-toplevel")
$repoRoot = ([string]($repoRootOutput | Select-Object -First 1)).Trim()
if ([string]::IsNullOrWhiteSpace($repoRoot)) {
    throw "Could not determine the repository root."
}

$origin = Invoke-Git -Arguments @("remote", "get-url", "origin")
$originUrl = ([string]($origin | Select-Object -First 1)).Trim()
if ($originUrl -notmatch 'github\.com[:/]andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit(?:\.git)?
Write-Host "Preparing the selected project branches..." -ForegroundColor Cyan

$parentDirectory = Split-Path -Parent $repoRoot
$worktreeRoot = Join-Path $parentDirectory "Matrixgame-Workspaces"
New-Item -ItemType Directory -Force -Path $worktreeRoot | Out-Null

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

$selectedRefspecs = foreach ($target in $targets) {
    "+refs/heads/$($target.Branch):refs/remotes/origin/$($target.Branch)"
}
$publicReadUrl = "https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit.git"
$previousTerminalPrompt = $env:GIT_TERMINAL_PROMPT
$previousGcmInteractive = $env:GCM_INTERACTIVE
try {
    # These branches are public. Fetch them anonymously so setup does not launch a
    # credential/browser sign-in flow just to read public source code.
    $env:GIT_TERMINAL_PROMPT = "0"
    $env:GCM_INTERACTIVE = "Never"
    Invoke-Git -Arguments (@("-c", "credential.helper=", "-c", "credential.interactive=never", "fetch", $publicReadUrl) + $selectedRefspecs) | Out-Null
}
finally {
    if ($null -eq $previousTerminalPrompt) { Remove-Item Env:GIT_TERMINAL_PROMPT -ErrorAction SilentlyContinue }
    else { $env:GIT_TERMINAL_PROMPT = $previousTerminalPrompt }
    if ($null -eq $previousGcmInteractive) { Remove-Item Env:GCM_INTERACTIVE -ErrorAction SilentlyContinue }
    else { $env:GCM_INTERACTIVE = $previousGcmInteractive }
}

$workspaceFolders = [System.Collections.Generic.List[object]]::new()
$workspaceFolders.Add(@{ path = "."; name = "00 Matrixgame Main" })

foreach ($target in $targets) {
    $remoteRef = "refs/remotes/origin/$($target.Branch)"
    if (-not (Test-GitRef -Ref $remoteRef)) {
        throw "Expected remote branch was not found after fetch: origin/$($target.Branch)"
    }

    $destination = Join-Path $worktreeRoot $target.Folder
    $localBranch = "workspace/$($target.Id)"

    if (Test-Path -LiteralPath $destination) {
        $existingRoot = & git -C $destination rev-parse --show-toplevel 2>$null
        if ($LASTEXITCODE -ne 0) {
            throw "Destination already exists but is not a Git worktree. Nothing was changed: $destination"
        }

        $existingRoot = ([string]($existingRoot | Select-Object -First 1)).Trim()
        $resolvedDestination = [System.IO.Path]::GetFullPath($destination).TrimEnd('\', '/')
        $resolvedExisting = [System.IO.Path]::GetFullPath($existingRoot).TrimEnd('\', '/')
        if (-not [string]::Equals($resolvedDestination, $resolvedExisting, [System.StringComparison]::OrdinalIgnoreCase)) {
            throw "Destination resolves to a different repository. Nothing was changed: $destination"
        }

        Write-Host "Keeping existing worktree: $($target.Folder)" -ForegroundColor Yellow
    }
    else {
        Write-Host "Adding $($target.Branch) as $($target.Folder)..." -ForegroundColor Cyan
        if (Test-GitRef -Ref "refs/heads/$localBranch") {
            Invoke-Git -Arguments @("worktree", "add", $destination, $localBranch) | Out-Null
        }
        else {
            Invoke-Git -Arguments @("worktree", "add", "-b", $localBranch, $destination, "origin/$($target.Branch)") | Out-Null
        }

        Invoke-Git -Arguments @("-C", $destination, "branch", "--set-upstream-to=origin/$($target.Branch)", $localBranch) | Out-Null
    }

    $relativePath = "../Matrixgame-Workspaces/$($target.Folder)"
    $workspaceFolders.Add(@{ path = $relativePath; name = $target.DisplayName })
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

$excludePathOutput = Invoke-Git -Arguments @("rev-parse", "--git-path", "info/exclude")
$excludePathText = ([string]($excludePathOutput | Select-Object -First 1)).Trim()
if (-not [System.IO.Path]::IsPathRooted($excludePathText)) {
    $excludePathText = Join-Path $repoRoot $excludePathText
}
$localExcludeLines = @("**/.project", "**/.classpath", "**/.settings/", "**/build/", "**/target/", "**/__pycache__/", "**/node_modules/")
$existingExcludeLines = @()
if (Test-Path -LiteralPath $excludePathText) {
    $existingExcludeLines = Get-Content -LiteralPath $excludePathText
}
foreach ($line in $localExcludeLines) {
    if ($existingExcludeLines -notcontains $line) {
        Add-Content -LiteralPath $excludePathText -Value $line -Encoding UTF8
    }
}

$workspaceFile = Join-Path $repoRoot "Matrixgame-Collective-Workspace.code-workspace"
$json = ConvertTo-Json -InputObject $workspace -Depth 12
$utf8NoBom = New-Object System.Text.UTF8Encoding($false)
[System.IO.File]::WriteAllText($workspaceFile, $json, $utf8NoBom)

Write-Host ""
Write-Host "Workspace created:" -ForegroundColor Green
Write-Host $workspaceFile
Write-Host "Worktrees are separate branches; no branches were merged or reset."
Write-Host "Existing worktrees were kept unchanged."

if (-not $SkipOpen) {
    $codeCommand = Get-Command "code" -ErrorAction SilentlyContinue
    if ($null -ne $codeCommand) {
        & $codeCommand.Source $workspaceFile
    }
    else {
        Write-Host "VS Code CLI 'code' was not found. Open the .code-workspace file from VS Code."
    }
}
) {
    throw "The origin remote does not point to the expected Matrixgame repository. No files or worktrees were changed."
}

Write-Host "Preparing the selected project branches..." -ForegroundColor Cyan

$parentDirectory = Split-Path -Parent $repoRoot
$worktreeRoot = Join-Path $parentDirectory "Matrixgame-Workspaces"
New-Item -ItemType Directory -Force -Path $worktreeRoot | Out-Null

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

$selectedRefspecs = foreach ($target in $targets) {
    "+refs/heads/$($target.Branch):refs/remotes/origin/$($target.Branch)"
}
Invoke-Git -Arguments (@("fetch", "origin") + $selectedRefspecs) | Out-Null

$workspaceFolders = [System.Collections.Generic.List[object]]::new()
$workspaceFolders.Add(@{ path = "."; name = "00 Matrixgame Main" })

foreach ($target in $targets) {
    $remoteRef = "refs/remotes/origin/$($target.Branch)"
    if (-not (Test-GitRef -Ref $remoteRef)) {
        throw "Expected remote branch was not found after fetch: origin/$($target.Branch)"
    }

    $destination = Join-Path $worktreeRoot $target.Folder
    $localBranch = "workspace/$($target.Id)"

    if (Test-Path -LiteralPath $destination) {
        $existingRoot = & git -C $destination rev-parse --show-toplevel 2>$null
        if ($LASTEXITCODE -ne 0) {
            throw "Destination already exists but is not a Git worktree. Nothing was changed: $destination"
        }

        $existingRoot = ([string]($existingRoot | Select-Object -First 1)).Trim()
        $resolvedDestination = [System.IO.Path]::GetFullPath($destination).TrimEnd('\', '/')
        $resolvedExisting = [System.IO.Path]::GetFullPath($existingRoot).TrimEnd('\', '/')
        if (-not [string]::Equals($resolvedDestination, $resolvedExisting, [System.StringComparison]::OrdinalIgnoreCase)) {
            throw "Destination resolves to a different repository. Nothing was changed: $destination"
        }

        Write-Host "Keeping existing worktree: $($target.Folder)" -ForegroundColor Yellow
    }
    else {
        Write-Host "Adding $($target.Branch) as $($target.Folder)..." -ForegroundColor Cyan
        if (Test-GitRef -Ref "refs/heads/$localBranch") {
            Invoke-Git -Arguments @("worktree", "add", $destination, $localBranch) | Out-Null
        }
        else {
            Invoke-Git -Arguments @("worktree", "add", "-b", $localBranch, $destination, "origin/$($target.Branch)") | Out-Null
        }

        Invoke-Git -Arguments @("-C", $destination, "branch", "--set-upstream-to=origin/$($target.Branch)", $localBranch) | Out-Null
    }

    $relativePath = "../Matrixgame-Workspaces/$($target.Folder)"
    $workspaceFolders.Add(@{ path = $relativePath; name = $target.DisplayName })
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

$excludePathOutput = Invoke-Git -Arguments @("rev-parse", "--git-path", "info/exclude")
$excludePathText = ([string]($excludePathOutput | Select-Object -First 1)).Trim()
if (-not [System.IO.Path]::IsPathRooted($excludePathText)) {
    $excludePathText = Join-Path $repoRoot $excludePathText
}
$localExcludeLines = @("**/.project", "**/.classpath", "**/.settings/", "**/build/", "**/target/", "**/__pycache__/", "**/node_modules/")
$existingExcludeLines = @()
if (Test-Path -LiteralPath $excludePathText) {
    $existingExcludeLines = Get-Content -LiteralPath $excludePathText
}
foreach ($line in $localExcludeLines) {
    if ($existingExcludeLines -notcontains $line) {
        Add-Content -LiteralPath $excludePathText -Value $line -Encoding UTF8
    }
}

$workspaceFile = Join-Path $repoRoot "Matrixgame-Collective-Workspace.code-workspace"
$json = ConvertTo-Json -InputObject $workspace -Depth 12
$utf8NoBom = New-Object System.Text.UTF8Encoding($false)
[System.IO.File]::WriteAllText($workspaceFile, $json, $utf8NoBom)

Write-Host ""
Write-Host "Workspace created:" -ForegroundColor Green
Write-Host $workspaceFile
Write-Host "Worktrees are separate branches; no branches were merged or reset."
Write-Host "Existing worktrees were kept unchanged."

if (-not $SkipOpen) {
    $codeCommand = Get-Command "code" -ErrorAction SilentlyContinue
    if ($null -ne $codeCommand) {
        & $codeCommand.Source $workspaceFile
    }
    else {
        Write-Host "VS Code CLI 'code' was not found. Open the .code-workspace file from VS Code."
    }
}
