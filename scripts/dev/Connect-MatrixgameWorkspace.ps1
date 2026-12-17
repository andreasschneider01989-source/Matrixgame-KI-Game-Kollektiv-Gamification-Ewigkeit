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

function Add-RepositoryLocalExcludes {
    param([Parameter(Mandatory = $true)][string]$RepositoryRoot)

    $gitPathOutput = Invoke-Git -WorkingDirectory $RepositoryRoot -Arguments @("rev-parse", "--git-path", "info/exclude")
    $gitPath = ([string]($gitPathOutput | Select-Object -First 1)).Trim()

    if ([System.IO.Path]::IsPathRooted($gitPath)) {
        $excludePath = $gitPath
    }
    else {
        $excludePath = Join-Path $RepositoryRoot $gitPath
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

function Invoke-GitRawOutput {
    param(
        [Parameter(Mandatory = $true)][string]$WorkingDirectory,
        [Parameter(Mandatory = $true)][string]$Arguments
    )

    $startInfo = New-Object System.Diagnostics.ProcessStartInfo
    $startInfo.FileName = "git"
    $startInfo.Arguments = '-C "' + $WorkingDirectory + '" ' + $Arguments
    $startInfo.WorkingDirectory = $WorkingDirectory
    $startInfo.UseShellExecute = $false
    $startInfo.CreateNoWindow = $true
    $startInfo.RedirectStandardOutput = $true
    $startInfo.RedirectStandardError = $true
    $startInfo.StandardOutputEncoding = New-Object System.Text.UTF8Encoding($false)
    $startInfo.StandardErrorEncoding = New-Object System.Text.UTF8Encoding($false)

    $process = New-Object System.Diagnostics.Process
    $process.StartInfo = $startInfo
    if (-not $process.Start()) {
        throw "Could not start Git process: $Arguments"
    }

    $stdoutTask = $process.StandardOutput.ReadToEndAsync()
    $stderrTask = $process.StandardError.ReadToEndAsync()
    if (-not $process.WaitForExit(120000)) {
        $process.Kill()
        throw "Git command timed out after 120 seconds: $Arguments"
    }
    $process.WaitForExit()
    $stdout = $stdoutTask.Result
    $stderr = $stderrTask.Result

    if ($process.ExitCode -ne 0) {
        throw ("Git command failed in " + $WorkingDirectory + ": git " + $Arguments +
            [Environment]::NewLine + $stderr)
    }

    return $stdout
}

function Invoke-GitRawBytes {
    param(
        [Parameter(Mandatory = $true)][string]$WorkingDirectory,
        [Parameter(Mandatory = $true)][string]$Arguments
    )

    $startInfo = New-Object System.Diagnostics.ProcessStartInfo
    $startInfo.FileName = "git"
    $startInfo.Arguments = '-C "' + $WorkingDirectory + '" ' + $Arguments
    $startInfo.WorkingDirectory = $WorkingDirectory
    $startInfo.UseShellExecute = $false
    $startInfo.CreateNoWindow = $true
    $startInfo.RedirectStandardOutput = $true
    $startInfo.RedirectStandardError = $true

    $process = New-Object System.Diagnostics.Process
    $process.StartInfo = $startInfo
    if (-not $process.Start()) {
        throw "Could not start Git process: $Arguments"
    }

    $stderrTask = $process.StandardError.ReadToEndAsync()
    $memory = New-Object System.IO.MemoryStream
    $process.StandardOutput.BaseStream.CopyTo($memory)

    if (-not $process.WaitForExit(120000)) {
        $process.Kill()
        throw "Git command timed out after 120 seconds: $Arguments"
    }
    $process.WaitForExit()
    $stderr = $stderrTask.Result

    if ($process.ExitCode -ne 0) {
        throw ("Git command failed in " + $WorkingDirectory + ": git " + $Arguments +
            [Environment]::NewLine + $stderr)
    }

    return ,($memory.ToArray())
}

function Invoke-GitBytesInput {
    param(
        [Parameter(Mandatory = $true)][string]$WorkingDirectory,
        [Parameter(Mandatory = $true)][string]$Arguments,
        [Parameter(Mandatory = $true)][AllowEmptyCollection()][byte[]]$Bytes
    )

    $startInfo = New-Object System.Diagnostics.ProcessStartInfo
    $startInfo.FileName = "git"
    $startInfo.Arguments = '-C "' + $WorkingDirectory + '" ' + $Arguments
    $startInfo.WorkingDirectory = $WorkingDirectory
    $startInfo.UseShellExecute = $false
    $startInfo.CreateNoWindow = $true
    $startInfo.RedirectStandardInput = $true
    $startInfo.RedirectStandardError = $true

    $process = New-Object System.Diagnostics.Process
    $process.StartInfo = $startInfo
    if (-not $process.Start()) {
        throw "Could not start Git process: $Arguments"
    }

    $stderrTask = $process.StandardError.ReadToEndAsync()
    $inputWriteError = $null
    try {
        $process.StandardInput.BaseStream.Write($Bytes, 0, $Bytes.Length)
    }
    catch {
        $inputWriteError = $_.Exception.Message
    }
    finally {
        try { $process.StandardInput.Close() } catch { }
    }

    if (-not $process.WaitForExit(120000)) {
        $process.Kill()
        throw "Git command timed out after 120 seconds: $Arguments"
    }
    $process.WaitForExit()
    $stderr = $stderrTask.Result

    if ($process.ExitCode -ne 0) {
        throw ("Git command failed in " + $WorkingDirectory + ": git " + $Arguments +
            [Environment]::NewLine + $stderr +
            [Environment]::NewLine + "Standard input status: " + $inputWriteError)
    }

    if ($null -ne $inputWriteError) {
        throw ("Could not send raw bytes to Git command: " + $Arguments +
            [Environment]::NewLine + $inputWriteError)
    }
}

function Invoke-GitTextInput {
    param(
        [Parameter(Mandatory = $true)][string]$WorkingDirectory,
        [Parameter(Mandatory = $true)][string]$Arguments,
        [Parameter(Mandatory = $true)][AllowEmptyString()][string]$TextInput
    )

    $startInfo = New-Object System.Diagnostics.ProcessStartInfo
    $startInfo.FileName = "git"
    $startInfo.Arguments = '-C "' + $WorkingDirectory + '" ' + $Arguments
    $startInfo.WorkingDirectory = $WorkingDirectory
    $startInfo.UseShellExecute = $false
    $startInfo.CreateNoWindow = $true
    $startInfo.RedirectStandardInput = $true
    $startInfo.RedirectStandardError = $true
    $startInfo.StandardInputEncoding = New-Object System.Text.UTF8Encoding($false)
    $startInfo.StandardErrorEncoding = New-Object System.Text.UTF8Encoding($false)

    $process = New-Object System.Diagnostics.Process
    $process.StartInfo = $startInfo
    if (-not $process.Start()) {
        throw "Could not start Git process: $Arguments"
    }

    $stderrTask = $process.StandardError.ReadToEndAsync()
    $inputWriteError = $null
    try {
        $process.StandardInput.Write($TextInput)
    }
    catch {
        $inputWriteError = $_.Exception.Message
    }
    finally {
        try { $process.StandardInput.Close() } catch { }
    }

    if (-not $process.WaitForExit(120000)) {
        $process.Kill()
        throw "Git command timed out after 120 seconds: $Arguments"
    }
    $process.WaitForExit()
    $stderr = $stderrTask.Result

    if ($process.ExitCode -ne 0) {
        throw ("Git command failed in " + $WorkingDirectory + ": git " + $Arguments +
            [Environment]::NewLine + $stderr +
            [Environment]::NewLine + "Standard input status: " + $inputWriteError)
    }

    if ($null -ne $inputWriteError) {
        throw ("Could not send input to Git command: " + $Arguments +
            [Environment]::NewLine + $inputWriteError)
    }
}

function Test-SparsePathIncluded {
    param(
        [Parameter(Mandatory = $true)][string]$Path,
        [Parameter(Mandatory = $true)][string[]]$SparsePaths
    )

    foreach ($sparsePath in $SparsePaths) {
        $pattern = ([string]$sparsePath).TrimStart([char]"/")

        if ($pattern.Length -eq 0) {
            return $true
        }

        if ($pattern.EndsWith("/", [System.StringComparison]::Ordinal)) {
            $pattern = $pattern + "*"
        }

        if ($Path -clike $pattern) {
            return $true
        }
    }

    return $false
}

function Set-SparseWorktreeIndex {
    param(
        [Parameter(Mandatory = $true)][string]$WorktreePath,
        [Parameter(Mandatory = $true)][string]$LocalBranch,
        [Parameter(Mandatory = $true)][string]$SourceRef,
        [Parameter(Mandatory = $true)][string[]]$SparsePaths
    )

    $localCommit = ([string](Invoke-Git -WorkingDirectory $WorktreePath -Arguments @("rev-parse", $LocalBranch) | Select-Object -First 1)).Trim()
    $sourceCommit = ([string](Invoke-Git -WorkingDirectory $WorktreePath -Arguments @("rev-parse", $SourceRef) | Select-Object -First 1)).Trim()
    if ($localCommit -ne $sourceCommit) {
        throw "Local branch $LocalBranch does not point to source ref $SourceRef. Local=$localCommit Source=$sourceCommit"
    }

    Write-Host "  Reading branch tree as raw Git bytes for $SourceRef ($sourceCommit)..." -ForegroundColor Cyan
    $treeBytes = Invoke-GitRawBytes -WorkingDirectory $WorktreePath -Arguments ("ls-tree -r -z --full-tree " + $SourceRef)

    $excludedStream = New-Object System.IO.MemoryStream
    $entryCount = 0
    $includedCount = 0
    $includedExamples = New-Object System.Collections.Generic.List[string]
    $utf8 = New-Object System.Text.UTF8Encoding($false, $false)

    # Parse NUL-delimited tree records by byte offset. Keep original path bytes:
    # some historical Git names are not valid UTF-8 and cannot round-trip
    # safely through a Windows PowerShell string.
    $recordStart = 0
    for ($cursor = 0; $cursor -le $treeBytes.Length; $cursor++) {
        if ($cursor -lt $treeBytes.Length -and $treeBytes[$cursor] -ne 0) {
            continue
        }

        $recordLength = $cursor - $recordStart
        if ($recordLength -gt 0) {
            $tabOffset = -1
            for ($offset = 0; $offset -lt $recordLength; $offset++) {
                if ($treeBytes[$recordStart + $offset] -eq 9) {
                    $tabOffset = $offset
                    break
                }
            }
            if ($tabOffset -lt 0) {
                throw "Unexpected git ls-tree record without a path separator."
            }

            $pathStart = $recordStart + $tabOffset + 1
            $pathLength = $recordLength - $tabOffset - 1
            $pathBytes = New-Object byte[] $pathLength
            [Array]::Copy($treeBytes, $pathStart, $pathBytes, 0, $pathLength)
            $path = $utf8.GetString($pathBytes)

            $entryCount++
            if (Test-SparsePathIncluded -Path $path -SparsePaths $SparsePaths) {
                $includedCount++
                if ($includedExamples.Count -lt 12) {
                    $includedExamples.Add($path)
                }
            }
            else {
                $excludedStream.Write($pathBytes, 0, $pathBytes.Length)
                $excludedStream.WriteByte(0)
            }
        }

        $recordStart = $cursor + 1
    }

    if ($entryCount -eq 0) {
        throw "The selected branch returned an empty Git tree."
    }

    $excludedBytes = $excludedStream.ToArray()
    $excludedCount = 0
    foreach ($value in $excludedBytes) {
        if ($value -eq 0) { $excludedCount++ }
    }

    Write-Host "  Prepared $entryCount index entries; $includedCount selected, $excludedCount excluded." -ForegroundColor Cyan
    Write-Host ("  Selected examples: " + ($includedExamples -join ", ")) -ForegroundColor DarkGray
    if ($includedCount -eq 0) {
        throw "The sparse manifest selected no files on branch $LocalBranch. Review its SparsePaths before creating this worktree."
    }

    # Populate the index without updating the working tree. Omitting -u is
    # essential here: Git can retain Windows-invalid historical path names in
    # the index without trying to create those files on disk. The one-command
    # protectNTFS override is limited to index-only plumbing; it is not saved
    # in repository/worktree config and is not used for checkout-index.
    Write-Host "  Loading the full branch tree into the index without checkout..." -ForegroundColor Cyan
    Invoke-Git -WorkingDirectory $WorktreePath -Arguments @("-c", "core.protectNTFS=false", "read-tree", "HEAD") | Out-Null

    if ($excludedCount -gt 0) {
        Write-Host "  Marking excluded archive entries skip-worktree using raw path bytes..." -ForegroundColor Cyan
        Invoke-GitBytesInput -WorkingDirectory $WorktreePath -Arguments "-c core.protectNTFS=false update-index -z --skip-worktree --stdin" -Bytes $excludedBytes
    }

    # Use -t rather than -v: -v lowercases assume-unchanged entries, which is
    # a different index bit. -t reports the skip-worktree tag directly.
    $indexFlagBytes = Invoke-GitRawBytes -WorkingDirectory $WorktreePath -Arguments "ls-files -t -z"
    $skipWorktreeCount = 0
    $indexedEntryCount = 0
    $flagCounts = @{}
    $nonSkipExamples = New-Object System.Collections.Generic.List[string]
    $flagRecordStart = 0
    for ($cursor = 0; $cursor -le $indexFlagBytes.Length; $cursor++) {
        if ($cursor -lt $indexFlagBytes.Length -and $indexFlagBytes[$cursor] -ne 0) {
            continue
        }

        $recordLength = $cursor - $flagRecordStart
        if ($recordLength -gt 0) {
            if ($recordLength -lt 3 -or $indexFlagBytes[$flagRecordStart + 1] -ne 32) {
                throw "Unexpected git ls-files -t record while verifying sparse index flags."
            }

            $tag = [string][char]$indexFlagBytes[$flagRecordStart]
            if (-not $flagCounts.ContainsKey($tag)) { $flagCounts[$tag] = 0 }
            $flagCounts[$tag]++
            $indexedEntryCount++

            if ($tag -eq "S") {
                $skipWorktreeCount++
            }
            elseif ($nonSkipExamples.Count -lt 8) {
                $pathLength = $recordLength - 2
                $statusPathBytes = New-Object byte[] $pathLength
                [Array]::Copy($indexFlagBytes, $flagRecordStart + 2, $statusPathBytes, 0, $pathLength)
                $statusPath = $utf8.GetString($statusPathBytes)
                $pathHex = [System.BitConverter]::ToString($statusPathBytes)
                $nonSkipExamples.Add("$tag " + (ConvertTo-Json -InputObject $statusPath -Compress) + " [path-bytes=$pathHex]")
            }
        }

        $flagRecordStart = $cursor + 1
    }

    $flagSummary = @($flagCounts.Keys | Sort-Object | ForEach-Object { "$_=$($flagCounts[$_])" }) -join ", "
    Write-Host "  Git index flags: $flagSummary" -ForegroundColor DarkGray

    if ($indexedEntryCount -ne $entryCount) {
        throw "Git reports $indexedEntryCount index entries after loading $entryCount tree entries. Refusing to materialize an incomplete sparse worktree."
    }

    if ($skipWorktreeCount -ne $excludedCount) {
        $sampleSummary = if ($nonSkipExamples.Count -gt 0) { $nonSkipExamples -join "; " } else { "<none>" }
        throw "Expected $excludedCount skip-worktree entries, but Git reports $skipWorktreeCount. Index entries=$indexedEntryCount; flags=[$flagSummary]; non-skip samples=$sampleSummary. Refusing to materialize an incomplete sparse worktree."
    }
    Write-Host "  Verified $skipWorktreeCount skip-worktree flags." -ForegroundColor Cyan

    Write-Host "  Materializing selected project files..." -ForegroundColor Cyan
    Invoke-Git -WorkingDirectory $WorktreePath -Arguments @("checkout-index", "--all", "--force") | Out-Null
    Write-Host "  Sparse worktree materialized." -ForegroundColor Green
}

function Assert-SparseCheckout {
    param(
        [Parameter(Mandatory = $true)][string]$WorktreePath,
        [Parameter(Mandatory = $true)][object]$Target
    )

    try {
        $actualSparsePaths = @(Invoke-Git -WorkingDirectory $WorktreePath -Arguments @("sparse-checkout", "list") |
            ForEach-Object { ([string]$_).Trim() } |
            Where-Object { $_.Length -gt 0 })
    }
    catch {
        throw "Existing worktree has no verified sparse-checkout configuration. It was left unchanged: $WorktreePath. Details: $($_.Exception.Message)"
    }

    $expectedSparsePaths = @($Target.SparsePaths | ForEach-Object { ([string]$_).Trim() })
    $differences = Compare-Object -ReferenceObject @($expectedSparsePaths | Sort-Object) -DifferenceObject @($actualSparsePaths | Sort-Object)
    if ($null -ne $differences) {
        throw "Existing worktree has different sparse paths than this workspace definition. It was left unchanged: $WorktreePath"
    }

    $sparseEnabled = Invoke-Git -WorkingDirectory $WorktreePath -Arguments @("config", "--bool", "--get", "core.sparseCheckout")
    $coneEnabled = Invoke-Git -WorkingDirectory $WorktreePath -Arguments @("config", "--bool", "--get", "core.sparseCheckoutCone")
    if (([string]($sparseEnabled | Select-Object -First 1)).Trim() -ne "true" -or
        ([string]($coneEnabled | Select-Object -First 1)).Trim() -ne "false") {
        throw "Existing worktree must use non-cone sparse-checkout. It was left unchanged: $WorktreePath"
    }
}

function Initialize-SparseWorktree {
    param(
        [Parameter(Mandatory = $true)][string]$WorktreePath,
        [Parameter(Mandatory = $true)][string]$LocalBranch,
        [Parameter(Mandatory = $true)][object]$Target
    )

    Invoke-Git -WorkingDirectory $WorktreePath -Arguments @("sparse-checkout", "init", "--no-cone") | Out-Null
    Invoke-Git -WorkingDirectory $WorktreePath -Arguments (@("sparse-checkout", "set", "--no-cone") + [string[]]$Target.SparsePaths) | Out-Null
    $sourceRef = "origin/$($Target.Branch)"
    Set-SparseWorktreeIndex -WorktreePath $WorktreePath -LocalBranch $LocalBranch -SourceRef $sourceRef -SparsePaths ([string[]]$Target.SparsePaths)

    Assert-SparseCheckout -WorktreePath $WorktreePath -Target $Target
}

$workspaceFolders = [System.Collections.Generic.List[object]]::new()
$workspaceFolders.Add(@{ path = "."; name = "00 Matrixgame Main" })

foreach ($target in $targets) {
    $destination = Join-Path $worktreeRoot $target.Folder
    $localBranch = "workspace/$($target.Id)"
    $remoteRef = "refs/remotes/origin/$($target.Branch)"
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

        Assert-SparseCheckout -WorktreePath $destination -Target $target
        Write-Host "Keeping verified sparse worktree: $($target.Folder)" -ForegroundColor Yellow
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

            Write-Host "Adding existing local branch $localBranch without checking out the full archive..." -ForegroundColor Cyan
            Invoke-Git -WorkingDirectory $repoRoot -Arguments @("worktree", "add", "--no-checkout", $destination, $localBranch) | Out-Null
        }
        else {
            Write-Host "Adding sparse worktree for $($target.Branch)..." -ForegroundColor Cyan
            Invoke-Git -WorkingDirectory $repoRoot -Arguments @("worktree", "add", "--no-checkout", "-b", $localBranch, $destination, $remoteRef) | Out-Null
        }

        Invoke-Git -WorkingDirectory $repoRoot -Arguments @("branch", "--set-upstream-to=$expectedUpstream", $localBranch) | Out-Null
        Initialize-SparseWorktree -WorktreePath $destination -LocalBranch $localBranch -Target $target
    }

    $workspaceFolders.Add(@{
        path = "../Matrixgame-Workspaces/$($target.Folder)"
        name = $target.DisplayName
    })
}

# Git stores info/exclude in the repository's common Git directory. The
# repository-local patterns are therefore shared by all linked worktrees.
Add-RepositoryLocalExcludes -RepositoryRoot $repoRoot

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
