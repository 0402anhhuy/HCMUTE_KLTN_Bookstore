# =====================================================================
#  Doi chieu bang chung muc 4.6: 215 kich ban thu cong / 24 loi
#  - Kiem tra git history cua 2 file bao cao
#  - Kiem tra ton tai execution record / defect tracker / anh / log
#  - Kiem tra cac commit sua defect (co ma TC) con ton tai khong
#
#  Cach dung:  .\report\manual_test\scripts\check-manual-test-evidence.ps1
# =====================================================================
$ErrorActionPreference = 'Stop'

$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$manualDir = Split-Path -Parent $scriptDir
$reportRoot = Split-Path -Parent $manualDir
$repoRoot = Split-Path -Parent $reportRoot

Push-Location $repoRoot
try {
    Write-Host "== 1. Git history cua 2 file bao cao =="
    $history = git log --all --oneline -- '*MANUAL_TEST_DEFECT_REPORT.md' '*BANG_6_3_KET_QUA_KIEM_THU.md'
    if ($LASTEXITCODE -ne 0) { Write-Host "git log loi" }
    if ($history) {
        Write-Host "Co commit lich su:"; $history | ForEach-Object { Write-Host "  $_" }
    } else {
        Write-Host "KHONG co commit nao trong git history (2 file chua tung duoc commit)."
    }

    Write-Host "`n== 2. Kiem tra file dang ton tai tren dia =="
    $candidates = @(
        'bookstore_be/docs/MANUAL_TEST_DEFECT_REPORT.md',
        'docs/BANG_6_3_KET_QUA_KIEM_THU.md'
    )
    foreach ($c in $candidates) {
        if (Test-Path $c) {
            $tracked = git ls-files -- $c
            $state = if ($tracked) { 'tracked' } else { 'untracked' }
            Write-Host ("  {0} -> ton tai ({1})" -f $c, $state)
        } else {
            Write-Host ("  {0} -> KHONG ton tai" -f $c)
        }
    }

    Write-Host "`n== 3. Tim execution record / defect tracker / anh / log goc =="
    $patterns = @('*TC01*', '*TC215*', '*execution*', '*defect*tracker*', '*test-case*', '*testcase*')
    $found = @()
    foreach ($p in $patterns) {
        $hits = Get-ChildItem -Recurse -File -Filter $p -ErrorAction SilentlyContinue |
            Where-Object { $_.FullName -notmatch '\\node_modules\\|\\\.git\\|\\target\\|\\dist\\' }
        $found += $hits
    }
    if ($found.Count -gt 0) {
        $found | Select-Object -Unique FullName | ForEach-Object { Write-Host "  $_" }
    } else {
        Write-Host "  KHONG tim thay file execution record / defect tracker / test-case nao."
    }

    $shots = Get-ChildItem -Recurse -Include '*.png','*.jpg','*.jpeg' -File -ErrorAction SilentlyContinue |
        Where-Object { $_.FullName -notmatch '\\node_modules\\|\\\.git\\|\\src\\|\\dist\\|\\uploads\\' }
    if ($shots.Count -gt 0) {
        Write-Host "  Anh khong thuoc src/dist/uploads:"
        $shots | ForEach-Object { Write-Host "    $($_.FullName)" }
    } else {
        Write-Host "  KHONG co anh chup thuc thi thu cong nao trong repo."
    }

    Write-Host "`n== 4. Kiem tra cac commit sua defect (co ma TC) =="
    $defectCommits = @(
        @('DF-001','TC129','f614063'), @('DF-002','TC131','65fbf20'), @('DF-003','TC133','eca250a'),
        @('DF-004','TC142','711341b'), @('DF-005','TC143','ee58626'), @('DF-006','TC144','20cae6c'),
        @('DF-007','TC145','d6e13d0'), @('DF-008','TC146','96d3ec5'), @('DF-009','TC152','474c755'),
        @('DF-010','TC163','aa3b97a'), @('DF-011','TC164','3a613fd'), @('DF-012','TC165','6a4f3bc'),
        @('DF-013','TC166','ea31831'), @('DF-014','TC167','bf4026d'), @('DF-015','TC168','92993bd'),
        @('DF-016','TC182','a2a72e8'), @('DF-017','TC183','aaeba3d')
    )
    $ok = 0; $missing = 0
    foreach ($d in $defectCommits) {
        git cat-file -t $d[2] *> $null
        if ($LASTEXITCODE -eq 0) {
            $ok++
            Write-Host ("  {0} ({1}) {2} -> OK" -f $d[0], $d[1], $d[2])
        } else {
            $missing++
            Write-Host ("  {0} ({1}) {2} -> THIEU" -f $d[0], $d[1], $d[2])
        }
    }
    Write-Host ("  Ket qua: {0}/17 commit sua defect ton tai; {1} thieu." -f $ok, $missing)
    Write-Host "  Luu y: bao cao ghi 24/24 defect, chi 17 defect co commit sua + ma TC."

    Write-Host "`n== 5. Commit hien tai =="
    git rev-parse HEAD
    git log -1 --format='%ci %s'
} finally {
    Pop-Location
}

Write-Host "`nHoan tat doi chieu."