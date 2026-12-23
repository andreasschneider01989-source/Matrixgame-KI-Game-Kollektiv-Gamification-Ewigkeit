$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot

$appClass = Join-Path $PSScriptRoot 'out\matrixgame\planning\GentleRoutineApp.class'
if (-not (Test-Path -LiteralPath $appClass)) {
    & (Join-Path $PSScriptRoot 'build.ps1')
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
}

& java -cp (Join-Path $PSScriptRoot 'out') matrixgame.planning.GentleRoutineApp
exit $LASTEXITCODE
