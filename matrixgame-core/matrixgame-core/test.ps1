$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
$javaArgs = @('-Xms16m', '-Xmx128m', '-XX:+UseSerialGC')

& (Join-Path $PSScriptRoot 'build.ps1')
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

& java @javaArgs -ea -cp (Join-Path $PSScriptRoot 'out') matrixgame.SelfCheck
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
& java @javaArgs -ea -cp (Join-Path $PSScriptRoot 'out') matrixgame.planning.ProjectPlannerSelfCheck
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
& java @javaArgs -ea -cp (Join-Path $PSScriptRoot 'out') matrixgame.planning.GentleRoutineSelfCheck
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
& java @javaArgs -ea -cp (Join-Path $PSScriptRoot 'out') matrixgame.physics.GravityLawSelfCheck
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
& java @javaArgs -ea -cp (Join-Path $PSScriptRoot 'out') matrixgame.strategy.StrategyAndGoSelfCheck
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
& java @javaArgs -ea -cp (Join-Path $PSScriptRoot 'out') matrixgame.cognition.MemoryTrainingSelfCheck
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

& java @javaArgs -ea -cp (Join-Path $PSScriptRoot 'out') matrixgame.gridtactics.GridTacticsSelfCheck
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
& java @javaArgs -ea -cp (Join-Path $PSScriptRoot 'out') matrixgame.gridtactics.GridTacticsAdvancedSelfCheck
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
