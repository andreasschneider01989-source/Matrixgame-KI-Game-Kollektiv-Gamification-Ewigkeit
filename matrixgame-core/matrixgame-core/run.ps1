param(
    [Parameter(ValueFromRemainingArguments = $true)]
    [string[]] $ArenaArguments
)

$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot

$arenaClass = Join-Path $PSScriptRoot 'out\matrixgame\arena\Arena.class'
if (-not (Test-Path -LiteralPath $arenaClass)) {
    & (Join-Path $PSScriptRoot 'build.ps1')
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
}

& java -cp (Join-Path $PSScriptRoot 'out') matrixgame.arena.Arena @ArenaArguments
exit $LASTEXITCODE
