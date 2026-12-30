# =====================================================================
#  Chay lai PerformanceSlaBenchmarkTest (79 CN) voi MySQL local
#
#  Cach dung (PowerShell):
#    $env:TEST_DB_PASSWORD = '<mat khau MySQL>'
#    .\report\benchmark_sla\scripts\run-sla-benchmark.ps1
#
#  Tham so:
#    -DbUrl      jdbc url (mac dinh localhost:3306/bookstore_test)
#    -DbUsername user MySQL (mac dinh root)
#    -DbPassword mat khau MySQL (mac dinh tu env TEST_DB_PASSWORD)
#    -DbDriver   driver JDBC (mac dinh com.mysql.cj.jdbc.Driver)
#    -OutDir     thu muc ket qua (mac dinh report\benchmark_sla\results)
# =====================================================================
param(
    [string]$DbUrl = 'jdbc:mysql://localhost:3306/bookstore_test?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true',
    [string]$DbUsername = 'root',
    [string]$DbPassword = '',
    [string]$DbDriver = 'com.mysql.cj.jdbc.Driver',
    [string]$OutDir = ''
)

$ErrorActionPreference = 'Stop'

$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$slaDir = Split-Path -Parent $scriptDir
$reportRoot = Split-Path -Parent $slaDir
$repoRoot = Split-Path -Parent $reportRoot
$backendDir = Join-Path $repoRoot 'bookstore_be'
$pom = Join-Path $backendDir 'pom.xml'
$logFile = Join-Path $slaDir 'logs\sla-benchmark-test.log'
if (-not $OutDir) { $OutDir = Join-Path $slaDir 'results' }

if (-not (Test-Path $pom)) { throw "Khong tim thay pom.xml tai: $pom" }
if (-not $DbPassword) {
    if ($env:TEST_DB_PASSWORD) {
        $DbPassword = $env:TEST_DB_PASSWORD
    } else {
        $profileEnv = Join-Path $env:USERPROFILE '.bookstore\profile.env'
        if (Test-Path $profileEnv) {
            foreach ($line in Get-Content $profileEnv) {
                if ($line -match '^\s*#|^\s*$') { continue }
                if ($line -match '^([^=]+)=(.*)$' -and $Matches[1] -eq 'TEST_DB_PASSWORD') { $DbPassword = $Matches[2].Trim() }
            }
        }
        if (-not $DbPassword) {
            throw "Chua co mat khau MySQL. Set `$env:TEST_DB_PASSWORD, tao $env:USERPROFILE\.bookstore\profile.env hoac truyen -DbPassword."
        }
    }
}
New-Item -ItemType Directory -Force -Path (Split-Path -Parent $logFile) | Out-Null
New-Item -ItemType Directory -Force -Path $OutDir | Out-Null

$env:TEST_DB_URL = $DbUrl
$env:TEST_DB_USERNAME = $DbUsername
$env:TEST_DB_PASSWORD = $DbPassword
$env:TEST_DB_DRIVER = $DbDriver

Write-Host "Chay PerformanceSlaBenchmarkTest (MySQL: $DbUrl) ..."
Push-Location $backendDir
try {
    # PowerShell 5.1: stderr cua mvnw.cmd (vd: Mockito warning) bi coi la NativeCommandError
    # khi ErrorActionPreference='Stop' -> tam thoi ha xuong 'Continue' khi goi native.
    $prevEap = $ErrorActionPreference
    $ErrorActionPreference = 'Continue'
    try {
        & .\mvnw.cmd -B -f $pom test -Dtest=PerformanceSlaBenchmarkTest *> $logFile
        $mavenExit = $LASTEXITCODE
    } finally {
        $ErrorActionPreference = $prevEap
    }
} finally {
    Pop-Location
}
Write-Host "Maven exit code: $mavenExit"
if ($mavenExit -ne 0) { exit $mavenExit }

# Sao lai ket qua test sinh ra
$docsDir = Join-Path $backendDir 'docs'
$sfDir = Join-Path $backendDir 'target\surefire-reports'
foreach ($pair in @(
    @((Join-Path $docsDir 'benchmark_sla_data.csv'), (Join-Path $OutDir 'benchmark_sla_data.csv')),
    @((Join-Path $docsDir 'BENCHMARK_SLA_REPORT.md'), (Join-Path $OutDir 'BENCHMARK_SLA_REPORT.md')),
    @((Join-Path $sfDir 'TEST-com.kltn.bookstore_be.PerformanceSlaBenchmarkTest.xml'),
      (Join-Path $OutDir 'TEST-com.kltn.bookstore_be.PerformanceSlaBenchmarkTest.xml'))
)) {
    if (Test-Path $pair[0]) { Copy-Item $pair[0] $pair[1] -Force }
}

# Tong hop tu CSV + Surefire XML
$csv = Join-Path $OutDir 'benchmark_sla_data.csv'
$xml = Join-Path $OutDir 'TEST-com.kltn.bookstore_be.PerformanceSlaBenchmarkTest.xml'
if (Test-Path $csv) {
    $rows = Import-Csv $csv
    $vals = $rows | ForEach-Object { [int]$_.'Thời gian phản hồi (ms)' }
    $m = $vals | Measure-Object -Average -Minimum -Maximum
    $pass = @($vals | Where-Object { $_ -le 3000 }).Count
    Write-Host ("CSV: {0} CN | TB {1:0.00} ms | nhanh {2} ms | lau {3} ms | dat SLA {4}/{0}" -f `
        $vals.Count, $m.Average, $m.Minimum, $m.Maximum, $pass)
}
if (Test-Path $xml) {
    [xml]$d = Get-Content $xml
    $s = $d.testsuite
    Write-Host ("Surefire: tests={0} failures={1} errors={2} skipped={3} time={4}s timestamp={5}" -f `
        $s.tests, $s.failures, $s.errors, $s.skipped, $s.time, $s.timestamp)
}
Write-Host "Ket qua: $OutDir"
exit $mavenExit