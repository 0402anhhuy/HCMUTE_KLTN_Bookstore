# =====================================================================
#  FRONTEND QUALITY REPORT (ban port PowerShell cua 17_frontend_ai_lint_logout.sh)
#    1. ESLint
#    2. React Hooks / rules of interest
#    3. Logout test detection
#    4. Frontend automated tests (node --test)
#    5. Git information
#    6. Markdown / JSON / CSV reports
#
#  Chay:  .\report\frontend-quality\scripts\frontend-quality.ps1
#  Tham so:
#    -FrontendDir        thu muc frontend (mac dinh ..\..\..\bookstore_fe)
#    -LintCmd            lenh lint (mac dinh 'npm run lint')
#    -RulesOfInterest    '|' phan cach, mac dinh tu config
#    -ReportRoot         thu muc goc ket qua (mac dinh report\frontend-quality\results)
# =====================================================================
param(
    [string]$FrontendDir = '',
    [string]$LintCmd = 'npm run lint',
    [string]$RulesOfInterest = 'react-hooks/set-state-in-effect|react-hooks/exhaustive-deps|no-use-before-define|no-undef|react-hooks/immutability',
    [string]$ReportRoot = ''
)

$ErrorActionPreference = 'Stop'

# ------------------------------------------------------------
# 1. Validate configuration
# ------------------------------------------------------------
$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$fqDir = Split-Path -Parent $scriptDir
$reportRootDir = Split-Path -Parent $fqDir
$repoRoot = Split-Path -Parent $reportRootDir

if (-not $FrontendDir) { $FrontendDir = Join-Path $repoRoot 'bookstore_fe' }
elseif ($FrontendDir -notmatch '^[A-Za-z]:|^\\\\|^/' ) { $FrontendDir = Join-Path $repoRoot $FrontendDir }
if (-not $ReportRoot) { $ReportRoot = Join-Path $fqDir 'results' }

if (-not (Test-Path $FrontendDir)) { throw "Frontend directory khong ton tai: $FrontendDir" }
$FrontendDir = (Resolve-Path $FrontendDir).Path
if (-not (Test-Path (Join-Path $FrontendDir 'package.json'))) { throw "Khong tim thay package.json trong $FrontendDir" }
if (-not (Get-Command node -ErrorAction SilentlyContinue)) { throw "Khong tim thay Node.js." }
if (-not (Get-Command npm -ErrorAction SilentlyContinue)) { throw "Khong tim thay npm." }
if (-not $LintCmd) { throw "LINT_CMD chua duoc cau hinh." }

$runTimestamp = Get-Date -Format 'yyyyMMdd_HHmmss'
$runDisplayTime = Get-Date -Format 'yyyy-MM-dd HH:mm:ss zzz'
$reportDir = Join-Path $ReportRoot $runTimestamp
New-Item -ItemType Directory -Force -Path $reportDir | Out-Null

$lintJson       = Join-Path $reportDir 'eslint-report.json'
$lintLog        = Join-Path $reportDir 'eslint.log'
$lintCsv        = Join-Path $reportDir 'eslint-summary.csv'
$lintSummaryJson= Join-Path $reportDir 'eslint-summary.json'
$logoutReport   = Join-Path $reportDir 'logout-test-report.md'
$logoutFilesTxt = Join-Path $reportDir 'logout-test-files.txt'
$feTestLog      = Join-Path $reportDir 'frontend-test.log'
$feTestTap      = Join-Path $reportDir 'frontend-test.tap'
$gitReport      = Join-Path $reportDir 'git-info.txt'
$reportMd       = Join-Path $reportDir 'frontend-quality-report.md'

Write-Host '============================================================'
Write-Host ' FRONTEND QUALITY REPORT'
Write-Host '============================================================'
Write-Host "Thoi gian : $runDisplayTime"
Write-Host "Frontend  : $FrontendDir"
Write-Host "Report    : $reportDir"
Write-Host '============================================================'

# ------------------------------------------------------------
# 2. Read package versions
# ------------------------------------------------------------
$pkg = Get-Content (Join-Path $FrontendDir 'package.json') -Raw -Encoding UTF8 | ConvertFrom-Json
$deps = @{}
foreach ($sec in @('dependencies','devDependencies')) {
    $d = $pkg.$sec
    if ($d) { $d.PSObject.Properties | ForEach-Object { $deps[$_.Name] = $_.Value } }
}
function Get-DepVer([string]$name) { if ($deps.ContainsKey($name)) { return $deps[$name] } return 'Not declared' }
$packageInfo = @(
    "React=$(Get-DepVer 'react')",
    "ReactDOM=$(Get-DepVer 'react-dom')",
    "ESLint=$(Get-DepVer 'eslint')",
    "ReactHooks=$(Get-DepVer 'eslint-plugin-react-hooks')"
) -join "`n"
Write-Host ''
Write-Host '[PACKAGE VERSIONS]'
Write-Host $packageInfo

# ------------------------------------------------------------
# 3. Run ESLint
# ------------------------------------------------------------
Write-Host ''
Write-Host '============================================================'
Write-Host '[1/4] RUN ESLINT'
Write-Host '============================================================'

$lintStatus = 0
$lintArgs = @($LintCmd.Trim() -split '\s+') + @('--', '--format', 'json', '--output-file', $lintJson)
Write-Host "Command: $LintCmd -- --format json --output-file $lintJson"

Push-Location $FrontendDir
try {
    $prevPref = $ErrorActionPreference
    $ErrorActionPreference = 'Continue'
    $lintOut = & cmd.exe /c ($LintCmd + ' -- --format json --output-file "' + $lintJson + '"') 2>&1
    $lintStatus = $LASTEXITCODE
    $ErrorActionPreference = $prevPref
    $lintOut | Out-File -FilePath $lintLog -Encoding UTF8
} finally { Pop-Location }

Write-Host ''
Write-Host '[ESLint output]'
if ((Test-Path $lintLog) -and ((Get-Item $lintLog).Length -gt 0)) {
    Get-Content $lintLog -Encoding UTF8 | Select-Object -Last 30 | ForEach-Object { Write-Host $_ }
} else {
    Write-Host 'Khong co noi dung log.'
}
Write-Host ''
Write-Host "ESLint exit code: $lintStatus"

# ------------------------------------------------------------
# 4. Analyze ESLint JSON (port Node analyzer)
# ------------------------------------------------------------
Write-Host ''
Write-Host '============================================================'
Write-Host '[2/4] ANALYZE ESLINT RESULTS'
Write-Host '============================================================'
if (-not (Test-Path $lintJson)) {
    Set-Content -Path $lintJson -Value '[]' -Encoding UTF8
}
try {
    $results = Get-Content $lintJson -Raw -Encoding UTF8 | ConvertFrom-Json
} catch {
    Write-Host '[ERROR] Khong the phan tich ESLint JSON.'
    $lintStatus = 1
    $results = @()
}
if ($null -eq $results) { $results = @() }
if ($results -isnot [array]) { $results = @($results) }

$rulesInterestList = @($RulesOfInterest -split '\|' | ForEach-Object { $_.Trim() } | Where-Object { $_ })
$errors = 0; $warnings = 0; $fatalErrors = 0; $filesWithIssues = 0
$ruleStats = [ordered]@{}
$selectedMessages = New-Object System.Collections.Generic.List[object]
$allMessages = New-Object System.Collections.Generic.List[object]

foreach ($file in $results) {
    $msgs = @($file.messages)
    if ($msgs.Count -gt 0) { $filesWithIssues++ }
    foreach ($m in $msgs) {
        $sev = if ($m.severity -eq 2) { 'error' } else { 'warning' }
        $ruleId = if ($m.ruleId) { $m.ruleId } else { 'fatal-error' }
        if ($sev -eq 'error') { $errors++ } else { $warnings++ }
        if ($m.fatal) { $fatalErrors++ }
        if (-not $ruleStats.Contains($ruleId)) { $ruleStats[$ruleId] = @{ error = 0; warning = 0 } }
        $ruleStats[$ruleId][$sev]++
        $item = [pscustomobject]@{
            filePath = $file.filePath; line = $m.line; column = $m.column
            endLine = $m.endLine; endColumn = $m.endColumn
            ruleId = $ruleId; severity = $sev; message = $m.message; fatal = [bool]$m.fatal
        }
        $allMessages.Add($item)
        if ($rulesInterestList -contains $ruleId) { $selectedMessages.Add($item) }
    }
}
$totalFiles = @($results).Count
$totalIssues = $errors + $warnings
$summary = [ordered]@{
    generatedAt = (Get-Date).ToUniversalTime().ToString('yyyy-MM-ddTHH:mm:ss.fffZ')
    totalFiles = $totalFiles; filesWithIssues = $filesWithIssues; totalIssues = $totalIssues
    errors = $errors; warnings = $warnings; fatalErrors = $fatalErrors
    rulesOfInterest = $rulesInterestList; ruleStats = $ruleStats
    selectedMessages = $selectedMessages; allMessages = $allMessages
}
($summary | ConvertTo-Json -Depth 8) | Set-Content -Path $lintSummaryJson -Encoding UTF8

function CsvEsc([string]$v) { if ($null -eq $v) { $v = '' }; return '"' + ($v -replace '"','""') + '"' }
$csvLines = New-Object System.Collections.Generic.List[string]
$csvLines.Add('file,line,column,rule,severity,message')
foreach ($it in $allMessages) {
    $csvLines.Add((@($it.filePath, $it.line, $it.column, $it.ruleId, $it.severity, $it.message) | ForEach-Object { CsvEsc $_ }) -join ',')
}
($csvLines -join "`n") | Set-Content -Path $lintCsv -Encoding UTF8

Write-Host ''
Write-Host 'ESLint summary'
Write-Host '--------------'
Write-Host "Files analyzed   : $totalFiles"
Write-Host "Files with issues: $filesWithIssues"
Write-Host "Total issues     : $totalIssues"
Write-Host "Errors           : $errors"
Write-Host "Warnings         : $warnings"
Write-Host "Fatal errors     : $fatalErrors"
Write-Host ''
Write-Host 'Top ESLint rules'
$sortedRules = $ruleStats.GetEnumerator() | Sort-Object { -($_.Value.error + $_.Value.warning) }
foreach ($kv in ($sortedRules | Select-Object -First 15)) {
    Write-Host ("{0}: {1} error(s), {2} warning(s)" -f $kv.Key, $kv.Value.error, $kv.Value.warning)
}
Write-Host ''
Write-Host 'Selected rule details'
if ($selectedMessages.Count -eq 0) { Write-Host 'Khong phat hien issue thuoc RULES_OF_INTEREST.' }
else {
    foreach ($it in $selectedMessages) {
        Write-Host ("[{0}] {1} | {2}:{3}:{4}" -f $it.severity.ToUpper(), $it.ruleId, $it.filePath, $it.line, $it.column)
        Write-Host ("  {0}" -f $it.message)
    }
}
Write-Host ''
Write-Host "JSON summary: $lintSummaryJson"
Write-Host "CSV summary : $lintCsv"

# ------------------------------------------------------------
# 5. Logout test detection
# ------------------------------------------------------------
Write-Host ''
Write-Host '============================================================'
Write-Host '[3/4] LOGOUT TEST DETECTION'
Write-Host '============================================================'
$srcDir = Join-Path $FrontendDir 'src'
$logoutFiles = New-Object System.Collections.Generic.List[string]
if (Test-Path $srcDir) {
    $testExts = @('*.test.js','*.test.jsx','*.test.mjs','*.test.cjs','*.spec.js','*.spec.jsx','*.spec.mjs','*.spec.cjs')
    $candidateFiles = foreach ($ext in $testExts) { Get-ChildItem -Path $srcDir -Recurse -File -Filter $ext -ErrorAction SilentlyContinue }
    $candidateFiles = $candidateFiles | Sort-Object FullName -Unique
    foreach ($f in $candidateFiles) {
        $text = Get-Content $f.FullName -Raw -Encoding UTF8
        if ($text -match '(?i)logout|log[ -]?out|sign[ -]?out|dang xuat|đăng xuất') {
            $rel = $f.FullName.Substring($FrontendDir.Length + 1).Replace('\','/')
            $logoutFiles.Add($rel)
        }
    }
}
Set-Content -Path $logoutFilesTxt -Value ($logoutFiles -join "`n") -Encoding UTF8
$logoutFileCount = $logoutFiles.Count
if ($logoutFileCount -gt 0) {
    $logoutStatus = 'POTENTIAL_TEST_FOUND'
    Write-Host "Phat hien $logoutFileCount file co tu khoa lien quan Logout."
    $logoutFiles | ForEach-Object { Write-Host $_ }
} else {
    $logoutStatus = 'NOT_FOUND'
    Write-Host '[WARNING] Khong tim thay test file co tu khoa Logout.'
}

$lr = @()
$lr += '# Logout Test Detection Report'
$lr += ''
$lr += "- Generated at: $runDisplayTime"
$lr += "- Frontend directory: $FrontendDir"
$lr += "- Detection status: $logoutStatus"
$lr += "- Files detected: $logoutFileCount"
$lr += ''
$lr += '## Detected files'
$lr += ''
if ($logoutFileCount -gt 0) { foreach ($f in $logoutFiles) { $lr += "- ``$f``" } }
else { $lr += 'Không tìm thấy test file phù hợp.' }
$lr += ''
$lr += '## Interpretation'
$lr += ''
$lr += 'Việc tìm thấy từ khóa Logout chỉ cho biết có file test tiềm năng.'
$lr += 'Điều này không chứng minh test đã thực thi hoặc xác nhận đầy đủ'
$lr += 'hành vi đăng xuất.'
$lr += ''
$lr += 'Cần kiểm tra nội dung test và assertion tương ứng, ví dụ:'
$lr += '- Token/session được xử lý đúng sau khi đăng xuất.'
$lr += '- Trạng thái đăng nhập được cập nhật.'
$lr += '- Điều hướng hoặc phản hồi UI phù hợp.'
$lr += '- Trường hợp lỗi khi đăng xuất được xử lý.'
Set-Content -Path $logoutReport -Value $lr -Encoding UTF8

# ------------------------------------------------------------
# 6. Run frontend automated tests
# ------------------------------------------------------------
Write-Host ''
Write-Host '============================================================'
Write-Host '[4/4] RUN FRONTEND AUTOMATED TESTS'
Write-Host '============================================================'
$feTestStatus = 0
Push-Location $FrontendDir
try {
    $prevPref = $ErrorActionPreference
    $ErrorActionPreference = 'Continue'
    $testOut = @()
    $testFiles = Get-ChildItem -Path (Join-Path $FrontendDir 'src') -Recurse -File -Include '*.test.js' -ErrorAction SilentlyContinue | Sort-Object FullName
    # Node test runner: node --test <files...>
    $relTestFiles = $testFiles | ForEach-Object { $_.FullName.Substring($FrontendDir.Length + 1) }
    $nodeArgs = @('--test') + $relTestFiles
    $testOut = & node @nodeArgs 2>&1
    $feTestStatus = $LASTEXITCODE
    $ErrorActionPreference = $prevPref
} finally { Pop-Location }
$testOut | Out-File -FilePath $feTestLog -Encoding UTF8
Get-Content $feTestLog -Encoding UTF8 | ForEach-Object { Write-Host $_ }

# TAP: node --test can output TAP; try coverage/node-test-results.tap or node-test-results.tap
$tapCandidate = @((Join-Path $FrontendDir 'coverage\node-test-results.tap'), (Join-Path $FrontendDir 'node-test-results.tap'))
foreach ($t in $tapCandidate) { if (Test-Path $t) { Copy-Item $t $feTestTap -Force; break } }

Write-Host ''
Write-Host "Frontend test exit code: $feTestStatus"

# ------------------------------------------------------------
# 7. Git information
# ------------------------------------------------------------
Write-Host ''
Write-Host '============================================================'
Write-Host 'GIT INFORMATION'
Write-Host '============================================================'
Push-Location $FrontendDir
try {
    $gitLines = @()
    $gitLines += "Generated at: $runDisplayTime"
    $gitLines += "Frontend directory: $FrontendDir"
    $gitLines += ''
    $inside = git rev-parse --is-inside-work-tree 2>$null
    if ($inside -eq 'true') {
        $gitLines += 'Repository root:'
        $gitLines += (git rev-parse --show-toplevel)
        $gitLines += ''
        $gitLines += 'Branch:'
        $gitLines += (git branch --show-current)
        $gitLines += ''
        $gitLines += 'Commit:'
        $gitLines += (git rev-parse HEAD)
        $gitLines += ''
        $gitLines += 'Commit short:'
        $gitLines += (git rev-parse --short HEAD)
        $gitLines += ''
        $gitLines += 'Commit date:'
        $gitLines += (git log -1 --format='%cI')
        $gitLines += ''
        $gitLines += 'Commit message:'
        $gitLines += (git log -1 --format='%s')
        $gitLines += ''
        $gitLines += 'Working tree:'
        $porcelain = git status --porcelain
        if (-not $porcelain) { $gitLines += 'CLEAN' }
        else { $gitLines += 'DIRTY'; $gitLines += (git status --short) }
    } else { $gitLines += 'Not inside a Git repository.' }
} finally { Pop-Location }
Set-Content -Path $gitReport -Value $gitLines -Encoding UTF8
$gitLines | ForEach-Object { Write-Host $_ }

# ------------------------------------------------------------
# 8. Generate Markdown report
# ------------------------------------------------------------
Write-Host ''
Write-Host '============================================================'
Write-Host 'GENERATE FINAL REPORT'
Write-Host '============================================================'
$md = New-Object System.Collections.Generic.List[string]
$md.Add('# Frontend Code Quality Report')
$md.Add('')
$md.Add("- Generated at: $($summary.generatedAt)")
$md.Add("- ESLint files analyzed: $totalFiles")
$md.Add("- Files with issues: $filesWithIssues")
$md.Add("- Total issues: $totalIssues")
$md.Add("- Errors: $errors")
$md.Add("- Warnings: $warnings")
$md.Add("- Fatal errors: $fatalErrors")
$md.Add('')
$md.Add('## ESLint Rule Summary')
$md.Add('')
$md.Add('| Rule | Errors | Warnings |')
$md.Add('|---|---:|---:|')
foreach ($kv in $ruleStats.GetEnumerator()) {
    $md.Add("| ``$($kv.Key)`` | $($kv.Value.error) | $($kv.Value.warning) |")
}
if ($ruleStats.Count -eq 0) { $md.Add('| None | 0 | 0 |') }
$md.Add('')
$md.Add('## Rules of Interest')
$md.Add('')
if ($selectedMessages.Count -eq 0) {
    $md.Add('Không phát hiện issue thuộc danh sách RULES_OF_INTEREST.')
} else {
    foreach ($it in $selectedMessages) {
        $md.Add("- **$($it.severity.ToUpper())** ``$($it.ruleId)`` — ``$($it.filePath):$($it.line):$($it.column)``")
        $md.Add("  - $($it.message)")
    }
}
$md.Add('')
$md.Add('## Interpretation')
$md.Add('')
$md.Add('- ESLint errors và warnings được thống kê riêng.')
$md.Add('- Exit code 0 không đồng nghĩa không có warning.')
$md.Add('- ESLint không thay thế automated tests hoặc code coverage.')
$md.Add('- Logout keyword detection không chứng minh Logout Test đã pass.')
$md.Add('')
$md.Add('## Generated Artifacts')
$md.Add('')
$md.Add('- `eslint-report.json`')
$md.Add('- `eslint-summary.json`')
$md.Add('- `eslint-summary.csv`')
$md.Add('- `eslint.log`')
$md.Add('- `logout-test-report.md`')
$md.Add('- `logout-test-files.txt`')
$md.Add('- `frontend-test.log`')
$md.Add('- `frontend-test.tap` (nếu tìm thấy)')
$md.Add('- `git-info.txt`')
Set-Content -Path $reportMd -Value $md -Encoding UTF8

# ------------------------------------------------------------
# 9. Final execution summary
# ------------------------------------------------------------
Write-Host ''
Write-Host '============================================================'
Write-Host 'FINAL EXECUTION SUMMARY'
Write-Host '============================================================'
Write-Host "ESLint status       : $lintStatus"
Write-Host "Logout detection    : $logoutStatus"
Write-Host "Frontend test status: $feTestStatus"
Write-Host ''
Write-Host 'Report directory:'
Write-Host $reportDir
Write-Host ''
Write-Host 'Generated files:'
Get-ChildItem -Path $reportDir -File | Sort-Object Name | ForEach-Object { Write-Host $_.Name }
Write-Host ''
Write-Host '============================================================'
if ($lintStatus -ne 0 -or $feTestStatus -ne 0) {
    Write-Host '[RESULT] FAILED - Co buoc thuc thi gap loi.'
    exit 1
}
Write-Host '[RESULT] COMPLETED - Cac lenh kiem tra da thuc thi thanh cong.'
Write-Host 'Luu y: COMPLETED khong dong nghia khong co ESLint warning.'
Write-Host '============================================================'
exit 0