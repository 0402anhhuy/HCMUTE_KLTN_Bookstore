# =====================================================================
#  SpotBugs static analysis report (ban PowerShell)
#  Chay:  .\report\spotbugs\scripts\run-spotbugs.ps1
#  Tuy chon:
#    -SkipRun 1      chi doc bookstore_be\target\spotbugsXml.xml san co, khong chay Maven
#    -OutDir         thu muc xuat ket qua (mac dinh: report\spotbugs\results)
#    -ReportName     ten file .md/.csv (mac dinh: spotbugs-report)
# =====================================================================
param(
    [int]$SkipRun = 0,
    [string]$OutDir = '',
    [string]$ReportName = 'spotbugs-report'
)

$ErrorActionPreference = 'Stop'

# ============================================================
# 0. PATHS / CONFIG
# ============================================================
$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$spotbugsDir = Split-Path -Parent $scriptDir
$reportRoot = Split-Path -Parent $spotbugsDir
$repoRoot = Split-Path -Parent $reportRoot

$configFile = Join-Path $spotbugsDir 'config\spotbugs.config'
if (-not (Test-Path $configFile)) { throw "Khong tim thay config: $configFile" }
$cfg = @{}
foreach ($line in Get-Content $configFile) {
    $t = $line.Trim()
    if ($t -eq '' -or $t.StartsWith('#')) { continue }
    $i = $t.IndexOf('=')
    if ($i -gt 0) { $cfg[$t.Substring(0, $i).Trim()] = $t.Substring($i + 1).Trim() }
}

$backendRel = if ($cfg.ContainsKey('BACKEND_DIR')) { $cfg['BACKEND_DIR'] } else { 'bookstore_be' }
$spotbugsGoal = if ($cfg.ContainsKey('SPOTBUGS_GOAL')) { $cfg['SPOTBUGS_GOAL'] } else { 'com.github.spotbugs:spotbugs-maven-plugin:4.8.6.6:spotbugs' }
$xmlRel = if ($cfg.ContainsKey('SPOTBUGS_XML')) { $cfg['SPOTBUGS_XML'] } else { 'target/spotbugsXml.xml' }
$htmlRel = if ($cfg.ContainsKey('SPOTBUGS_HTML')) { $cfg['SPOTBUGS_HTML'] } else { 'target/spotbugs.html' }

$backendDir = Join-Path $repoRoot $backendRel
$pom = Join-Path $backendDir 'pom.xml'
$xmlFile = Join-Path $backendDir $xmlRel
$htmlFile = Join-Path $backendDir $htmlRel
$logDir = Join-Path $spotbugsDir 'logs'
$logFile = Join-Path $logDir 'spotbugs.log'
if (-not $OutDir) { $OutDir = Join-Path $spotbugsDir 'results' }
if (-not $ReportName) { $ReportName = 'spotbugs-report' }
$stamp = (Get-Date).ToString('yyyyMMdd_HHmmss')

if ($SkipRun -notin @(0, 1)) { throw "SkipRun chi nhan 0 hoac 1; gia tri hien tai: $SkipRun" }
if (-not (Test-Path $backendDir)) { throw "Khong tim thay backend directory: $backendDir" }
if (-not (Test-Path $pom)) { throw "Khong tim thay Maven pom: $pom" }

New-Item -ItemType Directory -Force -Path $logDir | Out-Null
New-Item -ItemType Directory -Force -Path $OutDir | Out-Null

$runTime = Get-Date
$branch = (git -C $repoRoot branch --show-current 2>$null)
$commit = (git -C $repoRoot rev-parse HEAD 2>$null)
$javaVer = 'unknown'
try {
    $prevEapJava = $ErrorActionPreference
    $ErrorActionPreference = 'Continue'
    $javaVer = (java -version 2>&1 | Select-Object -First 1)
    $ErrorActionPreference = $prevEapJava
} catch {}
$mavenVer = 'unknown'
$mvnwCmd = Join-Path $backendDir 'mvnw.cmd'

# ============================================================
# 1. RUN SPOTBUGS THROUGH MAVEN
# ============================================================
$mavenExit = 0
if ($SkipRun -ne 1) {
    Write-Host "Chay SpotBugs ($spotbugsGoal) ..."
    Push-Location $backendDir
    try {
        # PowerShell 5.1: stderr cua mvnw.cmd bi coi la NativeCommandError khi EAP='Stop'
        $prevEap = $ErrorActionPreference
        $ErrorActionPreference = 'Continue'
        try {
            & $mvnwCmd -B $spotbugsGoal *> $logFile
            $mavenExit = $LASTEXITCODE
        } finally {
            $ErrorActionPreference = $prevEap
        }
    } finally {
        Pop-Location
    }
    Write-Host "Maven exit code: $mavenExit"
    if ($mavenExit -ne 0) { exit $mavenExit }
} else {
    Write-Host "SkipRun=1 -> chi doc XML co san: $xmlFile"
}

if (-not (Test-Path $xmlFile)) {
    throw "Khong tim thay SpotBugs XML: $xmlFile"
}

# ============================================================
# 2. PARSE XML
# ============================================================
$xmlText = Get-Content $xmlFile -Raw
if ([string]::IsNullOrWhiteSpace($xmlText)) { throw "SpotBugs XML rong: $xmlFile" }

$reInst = [regex]::new('<BugInstance[^>]*type=[' + "'" + '\"' + ']([^' + "'" + '\"' + ']+)[' + "'" + '\"' + '][^>]*>[\s\S]*?<Class classname=[' + "'" + '\"' + ']([^' + "'" + '\"' + ']+)[' + "'" + '\"' + '][^>]*>')
$q = [string][char]39 + [string][char]34  # ' and "
$t = [regex]::Match($xmlText, 'analysisTimestamp=[' + $q + '](\d+)[' + $q + ']'); if ($t.Success -eq $false) { $t = [regex]::Match($xmlText, 'timestamp=[' + $q + '](\d+)[' + $q + ']') }
$rePri = 'priority=[' + $q + '](\d+)[' + $q + ']'
$reCat = 'category=[' + $q + ']([^' + $q + ']+)[' + $q + ']'
$analysisTs = 0
if ($t.Success) { $analysisTs = [int64]$t.Groups[1].Value }

$bugList = New-Object System.Collections.ArrayList
foreach ($m in $reInst.Matches($xmlText)) {
    $type = $m.Groups[1].Value
    $cls = $m.Groups[2].Value
    $tag = $m.Value.Substring(0, $m.Value.IndexOf('>') + 1)
    $pr = [regex]::Match($tag, $rePri); $priority = if ($pr.Success) { [int]$pr.Groups[1].Value } else { 0 }
    $ct = [regex]::Match($tag, $reCat); $category = if ($ct.Success) { $ct.Groups[1].Value } else { 'unknown' }
    [void]$bugList.Add([pscustomobject]@{ Type = $type; Class = $cls; Package = ($cls -replace '\.[^.]*$',''); Priority = $priority; Category = $category })
}

if ($bugList.Count -eq 0) { throw "SpotBugs XML khong co BugInstance nao (kiem tra lai file)." }

$total = $bugList.Count
$p1 = @($bugList | Where-Object { $_.Priority -eq 1 }).Count
$p2 = @($bugList | Where-Object { $_.Priority -eq 2 }).Count
$p3 = @($bugList | Where-Object { $_.Priority -eq 3 }).Count

$byType = @($bugList | Group-Object -Property Type | Sort-Object Count -Descending)
$byCategory = @($bugList | Group-Object -Property Category | Sort-Object Count -Descending)
$blocking = @($bugList | Where-Object { $_.Category -ne 'MALICIOUS_CODE' -or $_.Priority -eq 1 })
$blockingCount = $blocking.Count

# classes table
$classRows = @(
    $bugList | Group-Object -Property Class | ForEach-Object {
        $g = $_.Group
        [pscustomobject]@{
            Class = $_.Name
            EI = @($g | Where-Object { $_.Type -eq 'EI_EXPOSE_REP' }).Count
            EI2 = @($g | Where-Object { $_.Type -eq 'EI_EXPOSE_REP2' }).Count
            Total = $g.Count
            Package = $g[0].Package
        }
    } | Sort-Object @{ Expression = 'Total'; Descending = $true }, @{ Expression = 'Class'; Descending = $false }
)

# packages table
$packageRows = @(
    $bugList | Group-Object -Property Package | ForEach-Object {
        $g = $_.Group
        [pscustomobject]@{
            Package = $_.Name
            EI = @($g | Where-Object { $_.Type -eq 'EI_EXPOSE_REP' }).Count
            EI2 = @($g | Where-Object { $_.Type -eq 'EI_EXPOSE_REP2' }).Count
            Total = $g.Count
            Classes = @($g | Select-Object -ExpandProperty Class -Unique).Count
        }
    } | Sort-Object @{ Expression = 'Total'; Descending = $true }, @{ Expression = 'Package'; Descending = $false }
)

$classesAnalysed = $classRows.Count
$packagesAnalysed = $packageRows.Count

# ============================================================
# 3. WRITE CSV
# ============================================================
$csvFile = Join-Path $OutDir "$ReportName.csv"
$csvStamped = Join-Path $OutDir "$ReportName-$stamp.csv"
$bugList | Sort-Object Class, Type | Export-Csv -Path $csvStamped -NoTypeInformation -Encoding UTF8
Copy-Item $csvStamped $csvFile -Force

# ============================================================
# 4. WRITE MARKDOWN REPORT
# ============================================================
$mdFile = Join-Path $OutDir "$ReportName.md"
$analysisTimeText = if ($analysisTs -gt 0) { ([DateTimeOffset]::FromUnixTimeMilliseconds($analysisTs)).ToString('yyyy-MM-dd HH:mm:ss zzz') } else { $runTime.ToString('yyyy-MM-dd HH:mm:ss zzz') }
$rowsMd = @('', '| # | Class | EI_EXPOSE_REP | EI_EXPOSE_REP2 | Total |', '|---:|---|---:|---:|---:|')
$i = 0
foreach ($r in $classRows) {
    $i++
    $rowsMd += "| $i | ``$($r.Class)`` | $($r.EI) | $($r.EI2) | $($r.Total) |"
}
$pkgMd = @('', '| # | Package | Classes | EI_EXPOSE_REP2 | Total |', '|---:|---|---:|---:|---:|---:|')
$i = 0
foreach ($r in $packageRows) {
    $i++
    $pkgMd += "| $i | ``$($r.Package)`` | $($r.Classes) | $($r.EI) | $($r.EI2) | $($r.Total) |"
}
$typeMd = @('', '| # | Bug type | Category | Priority | Count |', '|---:|---|---|---|---:|')
$i = 0
foreach ($g in $byType) {
    $i++
    $first = $g.Group[0]
    $typeMd += "| $i | ``$($g.Name)`` | $($first.Category) | P$($first.Priority) | $($g.Count) |"
}
$blockingListMd = @('', '| # | Type | Category | Priority | Class |', '|---:|---|---|---:|---|')
$bi = 0
foreach ($b in $blocking) { $bi++; $blockingListMd += "| $bi | ``$($b.Type)`` | $($b.Category) | P$($b.Priority) | ``$($b.Class)`` |" }
if ($blockingCount -eq 0) { $blockingListMd = @('', '*Khong co phát hiện nào ngoài nhóm `MALICIOUS_CODE` (EI_EXPOSE_*) hoặc Priority 1.*') }

$logMd = if (Test-Path $logFile) { "``report/spotbugs/logs/spotbugs.log``" } else { '(không chạy Maven)' }

$md = @"
# SpotBugs Static Analysis Report

## 1. Thông tin lần chạy

| Thông tin | Giá trị |
|---|---|
| Thời gian chạy script | $($runTime.ToString('yyyy-MM-dd HH:mm:ss zzz')) |
| Thời gian phân tích (XML analysisTimestamp) | $analysisTimeText |
| Git branch | $branch |
| Git commit | $commit |
| Backend | $backendRel |
| Lệnh phân tích | `mvnw.cmd -B $spotbugsGoal` |
| Plugin / engine | SpotBugs Maven Plugin **4.8.6.6** (engine SpotBugs 4.8.6) |
| Java | $javaVer |
| SpotBugs XML | $xmlRel |
| SpotBugs HTML | $htmlRel |
| Chế độ | $(if ($SkipRun -eq 1) { 'SkipRun=1 (đọc XML có sẵn)' } else { 'Chạy Maven spotbugs mới' }) |
| Log Maven | $logMd |

## 2. Tổng hợp kết quả

| Chỉ số | Giá trị |
|---|---:|
| Tổng `BugInstance` | **$total** |
| Priority 1 (High) | **$p1** |
| Priority 2 (Normal) | **$p2** |
| Priority 3 (Low) | **$p3** |
| Blocking = non-`MALICIOUS_CODE` OR Priority 1 (giống CI) | **$blockingCount** |
| Số class có phát hiện | $classesAnalysed |
| Số package có phát hiện | $packagesAnalysed |

**Kết luận:** $(if ($blockingCount -eq 0) { "Đạt ngưỡng CI — **0 phát hiện blocking**, $total phát hiện toàn bộ nằm trong nhóm `MALICIOUS_CODE` / Priority 2 (cảnh báo `EI_EXPOSE_REP` + `EI_EXPOSE_REP2`)." } else { "**KHÔNG ĐẠT** — có $blockingCount phát hiện blocking (ngoài `MALICIOUS_CODE` hoặc Priority 1)." })

> Quy tắc CI (`.github/workflows/ci-quality.yml`, bước "Verify zero non-EI SpotBugs findings"): blocking = `category != MALICIOUS_CODE` OR `priority == 1`. bookstore_be/spotbugs-exclude.xml hiện loại EI_EXPOSE_REP, EI_EXPOSE_REP2 khỏi mục tiêu spotbugs:check.

## 3. Phân bố theo loại phát hiện

| # | Bug type | Category | Priority | Count |
|---:|---|---|---|---:|
$(@($typeMd | Select-Object -Skip 3) -join "`n")

- Tổng theo category: $(@($byCategory | ForEach-Object { "``$($_.Name)`` = $($_.Count)" }) -join ', ')
- Ghi chú: `EI_EXPOSE_REP` là cảnh báo lộ tham chiếu field khi trả ra ngoài (trả về trực tiếp object/collection mutable); `EI_EXPOSE_REP2` là gán tham chiếu object từ ngoài vào field. Cả hai đều thuộc nhóm `MALICIOUS_CODE` nhưng Priority 2 nên CI không chặn.

## 4. Phân bố theo package

| # | Package | Classes | EI_EXPOSE_REP | EI_EXPOSE_REP2 | Total |
|---:|---|---:|---:|---:|---:|
$(@($pkgMd | Select-Object -Skip 3) -join "`n")

## 5. Chi tiết theo class

| # | Class | EI_EXPOSE_REP | EI_EXPOSE_REP2 | Total |
|---:|---|---:|---:|---:|
$(@($rowsMd | Select-Object -Skip 3) -join "`n")

## 6. Danh sách phát hiện blocking (non-EI / Priority 1)

$(@($blockingListMd | Select-Object -Skip 2) -join "`n")

## 7. Tệp kết quả

| Tệp | Mô tả |
|---|---|
| ``report/spotbugs/results/$ReportName.md`` | Báo cáo Markdown này |
| ``report/spotbugs/results/$ReportName.csv`` | Toàn bộ BugInstance (Class, Type, Category, Priority, Package) |
| ``report/spotbugs/logs/spotbugs.log`` | Log Maven SpotBugs |
| ``$backendRel/$xmlRel`` | SpotBugs XML gốc (do plugin sinh) |
| ``$backendRel/$htmlRel`` | SpotBugs HTML do plugin sinh (nếu có) |

## 8. Cách chạy lại

```powershell
# Chạy SpotBugs qua Maven rồi sinh lại báo cáo (không cần MySQL)
.\report\spotbugs\scripts\run-spotbugs.ps1

# Chỉ đọc bookstore_be\target\spotbugsXml.xml có sẵn
.\report\spotbugs\scripts\run-spotbugs.ps1 -SkipRun 1
```

Hoặc trên CMD: ``report\spotbugs\scripts\run-spotbugs.cmd`` (thêm ``skip`` để chỉ đọc XML).
"@

Set-Content -Path $mdFile -Value $md -Encoding UTF8
Copy-Item $mdFile (Join-Path $OutDir "$ReportName-$stamp.md") -Force
if (Test-Path $htmlFile) { Copy-Item $htmlFile (Join-Path $OutDir "$ReportName.html") -Force; Copy-Item $htmlFile (Join-Path $OutDir "$ReportName-$stamp.html") -Force }

Write-Host "SpotBugs total=$total P1=$p1 P2=$p2 P3=$p3 blocking=$blockingCount classes=$classesAnalysed packages=$packagesAnalysed"
Write-Host "Markdown: $mdFile"
Write-Host "CSV     : $csvFile"

if ($blockingCount -gt 0) {
    Write-Host "[FAIL] Có $blockingCount phát hiện blocking (non-MALICIOUS_CODE hoặc Priority 1)."
    exit 1
}
Write-Host "[PASS] Không có phát hiện blocking."
exit 0