param([ValidateSet('unit','integration','e2e','all')][string]$Level = 'all')
$ErrorActionPreference = 'Stop'
$taskRoot = Split-Path $PSScriptRoot -Parent
$failed = $false
Push-Location (Join-Path $taskRoot 'backend')
try {
    if ($Level -eq 'unit') { & mvn -B test }
    elseif ($Level -eq 'all') { & mvn -B clean verify -Pall-tests }
    else { & mvn -B verify "-P$Level" }
    if ($LASTEXITCODE -ne 0) { $failed = $true }
} finally { Pop-Location }
Push-Location (Join-Path $taskRoot 'frontend')
try {
    if ($Level -eq 'all') {
        & npm.cmd run test:coverage
        if ($LASTEXITCODE -ne 0) { $failed = $true }
        & npm.cmd run test:e2e
    } else { & npm.cmd run "test:$Level" }
    if ($LASTEXITCODE -ne 0) { $failed = $true }
} finally { Pop-Location }
& python (Join-Path $PSScriptRoot 'test_report.py')
if ($LASTEXITCODE -ne 0) { $failed = $true }
if ($failed) { exit 1 }
