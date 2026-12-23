$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot

& (Join-Path $PSScriptRoot 'build.ps1')
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

& java -ea -cp (Join-Path $PSScriptRoot 'out') matrixgame.SelfCheck
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
& java -ea -cp (Join-Path $PSScriptRoot 'out') matrixgame.planning.ProjectPlannerSelfCheck
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
& java -ea -cp (Join-Path $PSScriptRoot 'out') matrixgame.planning.GentleRoutineSelfCheck
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
& java -ea -cp (Join-Path $PSScriptRoot 'out') matrixgame.physics.GravityLawSelfCheck
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
