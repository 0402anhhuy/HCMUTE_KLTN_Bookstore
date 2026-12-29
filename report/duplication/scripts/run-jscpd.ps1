# =====================================================================
#  Chay lai phan tich trung lap ma nguon (jscpd) cho BookStore
#
#  Cach dung:  .\report\duplication\scripts\run-jscpd.ps1
#  Tham so:
#    -MinTokens   so token toi thieu (mac dinh 50)
#    -MinLines    so dong toi thieu (mac dinh 5)
#    -IncludeTests 1 = quet ca *.test.js (mac dinh 0)
#    -OutDir      thu muc ket qua (mac dinh report\duplication\results)
# =====================================================================
param(
    [int]$MinTokens = 50,
    [int]$MinLines = 5,
    [int]$IncludeTests = 0,
    [string]$OutDir = ''
)

$ErrorActionPreference = 'Stop'

$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$dupDir = Split-Path -Parent $scriptDir
$reportRoot = Split-Path -Parent $dupDir
$repoRoot = Split-Path -Parent $reportRoot
$backendSrc = Join-Path $repoRoot 'bookstore_be\src\main\java'
$frontendSrc = Join-Path $repoRoot 'bookstore_fe\src'
$logFile = Join-Path $dupDir 'logs\jscpd.log'
if (-not $OutDir) { $OutDir = Join-Path $dupDir 'results' }

if (-not (Test-Path $backendSrc)) { throw "Khong tim thay thu muc nguon backend: $backendSrc" }
if (-not (Test-Path $frontendSrc)) { throw "Khong tim thay thu muc nguon frontend: $frontendSrc" }
New-Item -ItemType Directory -Force -Path (Split-Path -Parent $logFile) | Out-Null
New-Item -ItemType Directory -Force -Path $OutDir | Out-Null

$jscpdCmd = $null
$jscpdLocal = Join-Path $repoRoot 'bookstore_fe\node_modules\.bin\jscpd.cmd'
if (Test-Path $jscpdLocal) {
    $jscpdCmd = @($jscpdLocal)
} elseif (Test-Path (Join-Path $repoRoot 'node_modules\.bin\jscpd.cmd')) {
    $jscpdCmd = @((Join-Path $repoRoot 'node_modules\.bin\jscpd.cmd'))
} else {
    $jscpdCmd = @('npx', 'jscpd')
}

$ignore = @(
    '**/node_modules/**', '**/target/**', '**/build/**', '**/dist/**', '**/coverage/**',
    '**/*.css', '**/*.md', '**/*.min.js'
)
if ($IncludeTests -ne 1) { $ignore += '**/*.test.js' }

$argsList = @(
    $backendSrc, $frontendSrc,
    '--min-tokens', "$MinTokens",
    '--min-lines', "$MinLines",
    '--reporters', 'json,html,console',
    '--output', $OutDir,
    '--ignore', ($ignore -join ','),
    '--format', 'java,javascript,jsx,typescript,tsx',
    '--absolute'
)

Write-Host "Chay jscpd ($($jscpdCmd -join ' ')) min-tokens=$MinTokens min-lines=$MinLines ..."
$jscpdExe = $jscpdCmd[0]
$jscpdPrefix = @()
if ($jscpdCmd.Count -gt 1) { $jscpdPrefix = $jscpdCmd[1..($jscpdCmd.Count - 1)] }
$allArgs = $jscpdPrefix + $argsList
$result = & $jscpdExe @allArgs 2>&1 | Tee-Object -FilePath $logFile
$exitCode = $LASTEXITCODE
Write-Host "jscpd exit code: $exitCode"

$jsonPath = Join-Path $OutDir 'jscpd-report.json'
if (Test-Path $jsonPath) {
    $r = Get-Content $jsonPath -Raw | ConvertFrom-Json
    $t = $r.statistics.total
    Write-Host ("Clones: {0} | Lines: {1}/{2} ({3:0.00}%) | Tokens: {4}/{5} ({6:0.00}%)" -f `
        $t.clones, $t.duplicatedLines, $t.lines, $t.percentage, $t.duplicatedTokens, $t.tokens, $t.percentageTokens)
    Write-Host "Ket qua: $jsonPath"
} else {
    Write-Host "Khong thay $jsonPath - xem log: $logFile"
}
exit $exitCode