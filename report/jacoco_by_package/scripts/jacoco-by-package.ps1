# =====================================================================
#  Report JaCoCo line / branch / method / instruction coverage by package
#  (ban port PowerShell cua 11_jacoco_by_package.sh)
#
#  Chay:  .\report\jacoco_by_package\scripts\jacoco-by-package.ps1
#  Tuy chon:
#    -SkipTests 1   chi doc jacoco.csv san co, khong chay lai test
#    -DbPassword    mat khau MySQL (mac dinh: env TEST_DB_PASSWORD)
#    -OutDir        thu muc xuat report (mac dinh: report\jacoco_by_package\results)
# =====================================================================
param(
    [int]$SkipTests = 0,
    [string]$TestMode = '',
    [string]$DbUrl = 'jdbc:mysql://localhost:3306/bookstore_test?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true',
    [string]$DbUsername = 'root',
    [string]$DbPassword = '',
    [string]$DbDriver = 'com.mysql.cj.jdbc.Driver',
    [string]$OutDir = ''
)

$ErrorActionPreference = 'Stop'

# ============================================================
# 0. PATHS / CONFIG
# ============================================================
$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$jacocoDir = Split-Path -Parent $scriptDir
$reportRoot = Split-Path -Parent $jacocoDir
$repoRoot = Split-Path -Parent $reportRoot
$backendDir = Join-Path $repoRoot 'bookstore_be'
$pom = Join-Path $backendDir 'pom.xml'
$logDir = Join-Path $jacocoDir 'logs'
$logFile = Join-Path $logDir 'jacoco-by-package.log'
if (-not $OutDir) { $OutDir = Join-Path $jacocoDir 'results' }

if ($SkipTests -notin @(0, 1)) { throw "SkipTests chi nhan 0 hoac 1; gia tri hien tai: $SkipTests" }
if (-not (Test-Path $backendDir)) { throw "Khong tim thay backend directory: $backendDir" }
if (-not (Test-Path $pom)) { throw "Khong tim thay Maven pom: $pom" }

New-Item -ItemType Directory -Force -Path $logDir | Out-Null
New-Item -ItemType Directory -Force -Path $OutDir | Out-Null

# ============================================================
# 1. RUN MAVEN TESTS + JACOCO
# ============================================================
if ($SkipTests -ne 1) {
    if (-not $DbPassword) {
        if ($env:TEST_DB_PASSWORD) { $DbPassword = $env:TEST_DB_PASSWORD }
        else {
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
    $env:TEST_DB_URL = $DbUrl
    $env:TEST_DB_USERNAME = $DbUsername
    $env:TEST_DB_PASSWORD = $DbPassword
    $env:TEST_DB_DRIVER = $DbDriver

    $jacocoGoals = @(
        'org.jacoco:jacoco-maven-plugin:0.8.12:prepare-agent',
        'verify',
        'org.jacoco:jacoco-maven-plugin:0.8.12:report'
    )
    Write-Host "Chay Maven: $(@($jacocoGoals) -join ' ') (MySQL: $DbUrl)"
    Push-Location $backendDir
    try {
        $prevPref = $ErrorActionPreference
        $ErrorActionPreference = 'Continue'
        & .\mvnw.cmd -B -f $pom @jacocoGoals *> $logFile
        $mavenExit = $LASTEXITCODE
        $ErrorActionPreference = $prevPref
    } finally {
        Pop-Location
    }
    Write-Host "Maven exit code: $mavenExit"
    if ($mavenExit -ne 0) { exit $mavenExit }
}

# ============================================================
# 2. LOAD JACOCO CSV
# ============================================================
$csv = Join-Path $backendDir 'target\site\jacoco\jacoco.csv'
if (-not (Test-Path $csv)) {
    throw "Khong tim thay bao cao JaCoCo: $csv (chay voi SkipTests=0 de tao jacoco.csv)"
}

$rows = Import-Csv $csv
$required = @('PACKAGE','CLASS','INSTRUCTION_MISSED','INSTRUCTION_COVERED','BRANCH_MISSED','BRANCH_COVERED',
              'LINE_MISSED','LINE_COVERED','METHOD_MISSED','METHOD_COVERED')
if ($rows.Count -eq 0) { throw "JaCoCo CSV khong co dong class de tong hop." }
foreach ($c in $required) {
    if (-not ($rows[0].PSObject.Properties.Name -contains $c)) {
        throw "JaCoCo CSV thieu cot coverage can thiet: $c"
    }
}

function Get-Pct([double]$covered, [double]$missed) {
    $total = $covered + $missed
    if ($total -gt 0) { return ('{0:F2}%' -f (100.0 * $covered / $total)) }
    return 'n/a'
}

# ============================================================
# 3. AGGREGATE COVERAGE BY PACKAGE
# ============================================================
$pkgs = @{}
$tot = [ordered]@{
    classes = 0
    lm = 0; lc = 0; bm = 0; bc = 0; mm = 0; mc = 0; im = 0; ic = 0
}

foreach ($r in $rows) {
    $pkg = $r.PACKAGE
    if (-not $pkg) { $pkg = '(default)' }
    if (-not $r.CLASS) { continue }

    if (-not $pkgs.ContainsKey($pkg)) {
        $pkgs[$pkg] = [ordered]@{ classes = 0; lm = 0; lc = 0; bm = 0; bc = 0; mm = 0; mc = 0; im = 0; ic = 0 }
    }
    $p = $pkgs[$pkg]
    $p.classes++
    $p.lm += [int]$r.LINE_MISSED;          $p.lc += [int]$r.LINE_COVERED
    $p.bm += [int]$r.BRANCH_MISSED;        $p.bc += [int]$r.BRANCH_COVERED
    $p.mm += [int]$r.METHOD_MISSED;        $p.mc += [int]$r.METHOD_COVERED
    $p.im += [int]$r.INSTRUCTION_MISSED;   $p.ic += [int]$r.INSTRUCTION_COVERED

    $tot.classes++
    $tot.lm += [int]$r.LINE_MISSED;        $tot.lc += [int]$r.LINE_COVERED
    $tot.bm += [int]$r.BRANCH_MISSED;      $tot.bc += [int]$r.BRANCH_COVERED
    $tot.mm += [int]$r.METHOD_MISSED;      $tot.mc += [int]$r.METHOD_COVERED
    $tot.im += [int]$r.INSTRUCTION_MISSED; $tot.ic += [int]$r.INSTRUCTION_COVERED
}

$lineTotal = $tot.lc + $tot.lm
$branchTotal = $tot.bc + $tot.bm
$methodTotal = $tot.mc + $tot.mm
$instrTotal = $tot.ic + $tot.im

$linePct = if ($lineTotal -gt 0) { [math]::Round(100.0 * $tot.lc / $lineTotal, 2) } else { 0 }
$branchPct = Get-Pct $tot.bc $tot.bm
$methodPctStr = Get-Pct $tot.mc $tot.mm
$instrPctStr = Get-Pct $tot.ic $tot.im
$linePctStr = ('{0:F2}%' -f $linePct)

$pkgRows = $pkgs.GetEnumerator() | Sort-Object Name | ForEach-Object {
    $v = $_.Value
    [pscustomobject]@{
        Package = $_.Key
        Classes = $v.classes
        LineCovered = $v.lc
        LineTotal = $v.lc + $v.lm
        LinePct = Get-Pct $v.lc $v.lm
        BranchPct = Get-Pct $v.bc $v.bm
        MethodPct = Get-Pct $v.mc $v.mm
        InstructionPct = Get-Pct $v.ic $v.im
    }
}

# ============================================================
# 4. PRINT CONSOLE REPORT
# ============================================================
Write-Host ''
Write-Host ('{0,-58} {1,6} {2,13} {3,9} {4,9} {5,9} {6,12}' -f 'PACKAGE','CLASS','LINE (C/T)','LINE %','BRANCH %','METHOD %','INSTRUCTION %')
foreach ($r in $pkgRows) {
    Write-Host ('{0,-58} {1,6} {2,5}/{3,-7} {4,9} {5,9} {6,9} {7,12}' -f `
        $r.Package.Substring(0, [Math]::Min(58, $r.Package.Length)), $r.Classes, $r.LineCovered, $r.LineTotal, `
        $r.LinePct, $r.BranchPct, $r.MethodPct, $r.InstructionPct)
}
Write-Host '---------------------------------------------------------------------------------------------------------------'
Write-Host ('{0,-58} {1,6} {2,5}/{3,-7} {4,9} {5,9} {6,9} {7,12}' -f `
    'TONG', $tot.classes, $tot.lc, $lineTotal, $linePctStr, $branchPct, $methodPctStr, $instrPctStr)
Write-Host ''
Write-Host "Do phu dong toan Backend: $linePctStr (nguong >= 70%, tham chieu: 82.76%)"
Write-Host "Do phu nhanh: $branchPct"
Write-Host "Do phu phuong thuc: $methodPctStr"
Write-Host "Do phu instruction: $instrPctStr"

# ============================================================
# 5. EXPORT REPORT FILES
# ============================================================
$reportTimestamp = Get-Date -Format 'yyyyMMdd_HHmmss'
$markdownReport = Join-Path $OutDir "backend-coverage-$reportTimestamp.md"
$packageReport = Join-Path $OutDir "backend-coverage-packages-$reportTimestamp.csv"
$reportDate = Get-Date -Format 'yyyy-MM-dd HH:mm:ss zzz'

Push-Location $repoRoot
try {
    $gitCommit = git rev-parse HEAD 2>$null
    if ($LASTEXITCODE -ne 0 -or -not $gitCommit) { $gitCommit = 'Unknown' }
} finally { Pop-Location }

if ($SkipTests -eq 1) { $testMode = 'Existing JaCoCo report (SkipTests=1)' }
else { $testMode = 'Maven verify + JaCoCo' }
if ($TestMode) { $testMode = $TestMode }

# Package CSV
$outCsv = @('Package,Classes,Line_Covered,Line_Total,Line_Coverage,Branch_Coverage,Method_Coverage,Instruction_Coverage')
foreach ($r in $pkgRows) {
    $outCsv += ('"{0}",{1},{2},{3},{4},{5},{6},{7}' -f $r.Package, $r.Classes, $r.LineCovered, $r.LineTotal, $r.LinePct, $r.BranchPct, $r.MethodPct, $r.InstructionPct)
}
Set-Content -Path $packageReport -Value $outCsv -Encoding UTF8

$thresholdPass = ($linePct -ge 70)
$md = @()
$md += '# Backend JaCoCo Coverage Report'
$md += ''
$md += '| Thông tin | Giá trị |'
$md += '|---|---|'
$md += "| Thời gian chạy | $reportDate |"
$md += "| Git commit | ``$gitCommit`` |"
$md += "| Chế độ chạy | $testMode |"
$md += "| Backend directory | ``$backendDir`` |"
$md += "| JaCoCo CSV | ``$csv`` |"
$md += ''
$md += '## 1. Tổng quan coverage'
$md += ''
$md += '| Chỉ số | Covered | Total | Coverage |'
$md += '|---|---:|---:|---:|'
$md += "| Line | $($tot.lc) | $lineTotal | $linePctStr |"
$md += "| Branch | $($tot.bc) | $branchTotal | $branchPct |"
$md += "| Method | $($tot.mc) | $methodTotal | $methodPctStr |"
$md += "| Instruction | $($tot.ic) | $instrTotal | $instrPctStr |"
$md += ''
$md += '## 2. Thống kê class'
$md += ''
$md += "- Tổng số class: $($tot.classes)"
$md += '- Line coverage threshold: 70%'
$md += ''
if ($thresholdPass) { $md += '**Kết quả: ĐẠT ngưỡng line coverage >= 70%.**' }
else { $md += '**Kết quả: KHÔNG ĐẠT ngưỡng line coverage >= 70%.**' }
$md += ''
$md += '## 3. Coverage theo package'
$md += ''
$md += '| Package | Classes | Line Covered | Line Total | Line % | Branch % | Method % | Instruction % |'
$md += '|---|---:|---:|---:|---:|---:|---:|---:|'
foreach ($r in $pkgRows) {
    $md += "| $($r.Package) | $($r.Classes) | $($r.LineCovered) | $($r.LineTotal) | $($r.LinePct) | $($r.BranchPct) | $($r.MethodPct) | $($r.InstructionPct) |"
}
$md += ''
$md += '## 4. File báo cáo'
$md += ''
$md += "- Markdown: ``$(Split-Path -Leaf $markdownReport)``"
$md += "- Package CSV: ``$(Split-Path -Leaf $packageReport)``"
$md += "- JaCoCo HTML: ``$backendDir\target\site\jacoco\index.html``"
$md += ''
$md += '---'
$md += '*Generated automatically by jacoco-by-package.ps1 (port tu 11_jacoco_by_package.sh)*'
Set-Content -Path $markdownReport -Value $md -Encoding UTF8

Write-Host ''
Write-Host '============================================================'
Write-Host 'JACOCO REPORT EXPORTED'
Write-Host '============================================================'
Write-Host "Markdown    : $markdownReport"
Write-Host "Package CSV : $packageReport"
Write-Host "HTML        : $(Join-Path $backendDir 'target\site\jacoco\index.html')"
Write-Host '============================================================'

if ($thresholdPass) { Write-Host 'Ket qua line coverage: DAT nguong.' }
else { Write-Host 'Ket qua line coverage: KHONG DAT nguong.'; exit 1 }
exit 0