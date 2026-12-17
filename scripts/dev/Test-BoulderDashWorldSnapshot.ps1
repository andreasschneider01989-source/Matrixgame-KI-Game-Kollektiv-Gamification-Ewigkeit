[CmdletBinding()]
param(
    [string]$BoulderDashPath
)

Set-StrictMode -Version Latest
$ErrorActionPreference = "Stop"

function Invoke-Native {
    param(
        [Parameter(Mandatory = $true)][string]$Command,
        [Parameter(Mandatory = $true)][string[]]$Arguments
    )

    & $Command @Arguments
    if ($LASTEXITCODE -ne 0) {
        throw "$Command failed with exit code $LASTEXITCODE."
    }
}

if ([string]::IsNullOrWhiteSpace($BoulderDashPath)) {
    $repoRootOutput = & git rev-parse --show-toplevel
    if ($LASTEXITCODE -ne 0) {
        throw "Run this script from inside the Matrixgame Git repository."
    }
    $repoRoot = ([string]($repoRootOutput | Select-Object -First 1)).Trim()
    $parentDirectory = Split-Path -Parent $repoRoot
    $BoulderDashPath = Join-Path $parentDirectory "Matrixgame-Workspaces\BoulderDash-WorldSnapshot"
}

$BoulderDashPath = [System.IO.Path]::GetFullPath($BoulderDashPath)
if (-not (Test-Path -LiteralPath $BoulderDashPath)) {
    throw "BoulderDash worktree not found: $BoulderDashPath. Run Connect-MatrixgameWorkspace.ps1 first."
}

$sourcePaths = @(
    "MatrixgameBoulderDash.java",
    "src/boulderdash/LevelDefinition.java",
    "src/boulderdash/LevelEditorPanel.java",
    "src/boulderdash/BoulderDashWorldSnapshotExporter.java",
    "tests/boulderdash/MatrixgameBoulderDashSelfTest.java",
    "tests/boulderdash/LevelDefinitionSelfTest.java",
    "tests/boulderdash/BoulderDashLevelIntegrationSelfTest.java",
    "tests/boulderdash/BoulderDashMouseEditorSelfTest.java",
    "tests/boulderdash/BoulderDashWorldSnapshotExporterSelfTest.java"
)

$fullSources = foreach ($relativePath in $sourcePaths) {
    $fullPath = Join-Path $BoulderDashPath $relativePath
    if (-not (Test-Path -LiteralPath $fullPath -PathType Leaf)) {
        throw "Required source file is missing: $relativePath. Check the BoulderDash worktree branch."
    }
    $fullPath
}

$javac = Get-Command "javac" -ErrorAction SilentlyContinue
$java = Get-Command "java" -ErrorAction SilentlyContinue
if ($null -eq $javac -or $null -eq $java) {
    throw "A JDK 17 or newer must be installed and java/javac must be available on PATH."
}

$versionText = (& javac -version 2>&1 | Out-String)
if ($versionText -notmatch 'javac\s+(\d+)') {
    throw "Could not read javac version: $versionText"
}
$majorVersion = [int]$Matches[1]
if ($majorVersion -lt 17) {
    throw "JDK 17 or newer is required. Detected: $versionText"
}

$buildDirectory = Join-Path $BoulderDashPath "build\boulderdash"
New-Item -ItemType Directory -Force -Path $buildDirectory | Out-Null

Write-Host "Compiling BoulderDash with Java 17 compatibility..." -ForegroundColor Cyan
Invoke-Native -Command "javac" -Arguments (@(
    "--release", "17",
    "-encoding", "UTF-8",
    "-d", $buildDirectory
) + $fullSources)

$testClasses = @(
    "matrixgame.boulderdash.MatrixgameBoulderDashSelfTest",
    "matrixgame.boulderdash.LevelDefinitionSelfTest",
    "matrixgame.boulderdash.BoulderDashLevelIntegrationSelfTest",
    "matrixgame.boulderdash.BoulderDashMouseEditorSelfTest",
    "matrixgame.boulderdash.BoulderDashWorldSnapshotExporterSelfTest"
)

foreach ($testClass in $testClasses) {
    Write-Host "Running $testClass ..." -ForegroundColor Cyan
    Invoke-Native -Command "java" -Arguments @(
        "-Djava.awt.headless=true",
        "-cp", $buildDirectory,
        $testClass
    )
}

Write-Host ""
Write-Host "All five BoulderDash regression suites completed successfully." -ForegroundColor Green
Write-Host "Build output: $buildDirectory"
Write-Host ("To launch the Swing game: java -cp '" + $buildDirectory + "' matrixgame.boulderdash.MatrixgameBoulderDash")
