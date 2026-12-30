# =====================================================================
#  Chay lai do JaCoCo coverage cho backend bookstore_be
#  (MySQL local bookstore_test)
#
#  Cach dung (PowerShell):
#    $env:TEST_DB_PASSWORD = '<mat khau MySQL cua ban>'
#    .\report\jacoco\scripts\run-jacoco.ps1
#
#  Tham so:
#    -DbPassword  mat khau MySQL root (mac dinh lay tu env TEST_DB_PASSWORD)
#    -SkipTests   chi xay dung bao cao tu target\jacoco.exec (khong chay test)
#    -OutDir      thu muc luu ket qua (mac dinh report\jacoco\results)
# =====================================================================
param(
    [string]$DbUrl = 'jdbc:mysql://localhost:3306/bookstore_test?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true',
    [string]$DbUsername = 'root',
    [string]$DbPassword = '',
    [string]$DbDriver = 'com.mysql.cj.jdbc.Driver',
    [switch]$SkipTests,
    [string]$OutDir = ''
)

$ErrorActionPreference = 'Stop'

$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$jacocoDir = Split-Path -Parent $scriptDir
$reportRoot = Split-Path -Parent $jacocoDir
$repoRoot = Split-Path -Parent $reportRoot
$backendDir = Join-Path $repoRoot 'bookstore_be'
$pom = Join-Path $backendDir 'pom.xml'
$logFile = Join-Path $jacocoDir 'logs\jacoco-test.log'

if (-not (Test-Path $pom)) {
    throw "Khong tim thay pom.xml tai: $pom"
}
if (-not $OutDir) { $OutDir = Join-Path $jacocoDir 'results' }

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

$goals = @()
if (-not $SkipTests) {
    $goals += 'org.jacoco:jacoco-maven-plugin:0.8.12:prepare-agent'
    $goals += 'test'
}
$goals += 'org.jacoco:jacoco-maven-plugin:0.8.12:report'

Write-Host "Chay Maven $(@($goals) -join ' ') ..."
Push-Location $backendDir
try {
    # PowerShell 5.1: stderr cua mvnw.cmd (vd: Mockito warning) bi coi la NativeCommandError
    # khi ErrorActionPreference='Stop' -> tam thoi ha xuong 'Continue' khi goi native.
    $prevEap = $ErrorActionPreference
    $ErrorActionPreference = 'Continue'
    try {
        & .\mvnw.cmd -f $pom @goals *> $logFile
        $mavenExit = $LASTEXITCODE
    } finally {
        $ErrorActionPreference = $prevEap
    }
} finally {
    Pop-Location
}

Write-Host "Maven exit code: $mavenExit"
if ($mavenExit -ne 0) { exit $mavenExit }

$siteDir = Join-Path $backendDir 'target\site\jacoco'
foreach ($name in @('jacoco.csv', 'jacoco.xml', 'index.html')) {
    $src = Join-Path $siteDir $name
    if (Test-Path $src) { Copy-Item $src (Join-Path $OutDir $name) -Force }
}

# Tong hop theo package
$csvPath = Join-Path $OutDir 'jacoco.csv'
$rows = Import-Csv $csvPath
$pkg = @()
$rows | Group-Object PACKAGE | Sort-Object Name | ForEach-Object {
    $g = $_.Group
    $lc = 0; $lm = 0; $bc = 0; $bm = 0; $mc = 0; $mm = 0; $ic = 0; $im = 0
    foreach ($r in $g) {
        $lc += [int]$r.LINE_COVERED; $lm += [int]$r.LINE_MISSED
        $bc += [int]$r.BRANCH_COVERED; $bm += [int]$r.BRANCH_MISSED
        $mc += [int]$r.METHOD_COVERED; $mm += [int]$r.METHOD_MISSED
        $ic += [int]$r.INSTRUCTION_COVERED; $im += [int]$r.INSTRUCTION_MISSED
    }
    $pkg += [pscustomobject]@{
        Package = $_.Name; Classes = $g.Count
        LineCovered = $lc; LineMissed = $lm; LineTotal = $lc + $lm
        BranchCovered = $bc; BranchMissed = $bm
        MethodCovered = $mc; MethodMissed = $mm
        InstructionCovered = $ic; InstructionMissed = $im
    }
}
$pkgPath = Join-Path $OutDir 'jacoco-packages.csv'
$pkg | Export-Csv -Path $pkgPath -NoTypeInformation -Encoding UTF8

$lineCovered = ($rows | ForEach-Object { [int]$_.LINE_COVERED } | Measure-Object -Sum).Sum
$lineTotal = $lineCovered + ($rows | ForEach-Object { [int]$_.LINE_MISSED } | Measure-Object -Sum).Sum
$pct = [math]::Round(100.0 * $lineCovered / $lineTotal, 2)
Write-Host ("Xong. Line coverage: {0:0.00}% ({1}/{2}) tren {3} class -> {4}" -f $pct, $lineCovered, $lineTotal, $rows.Count, $csvPath)