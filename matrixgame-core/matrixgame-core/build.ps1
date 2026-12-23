$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot

$outputDirectory = Join-Path $PSScriptRoot 'out'
New-Item -ItemType Directory -Path $outputDirectory -Force | Out-Null
$javaSources = @(Get-ChildItem -Path 'src', 'test' -Filter '*.java' -Recurse | ForEach-Object { $_.FullName })
if ($javaSources.Count -eq 0) {
    throw 'No Java sources found under src/ and test/.'
}

& javac --release 21 -Xlint:all -d $outputDirectory $javaSources
if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}
Write-Output "Build OK -> $outputDirectory"
