# =====================================================================
#  Gitleaks secret scan -> Markdown + CSV report
#  Chay:  .\report\gitleaks\scripts\run-gitleaks.ps1
#  Tuy chon:
#    -Mode head|history|worktree
#         head     = quet snapshot code tai commit HEAD (mac dinh, giong muc 54 Word
#                    "Secret phat hien tai HEAD") -> gitleaks dir tren ban extract HEAD
#         history  = quet toan bo lich su git (gitleaks git --log-opts=--all)
#         worktree = quet working tree hien tai (gitleaks dir .) - gom ca file chua commit
#    -RepoDir   thu muc repo (mac dinh: goc repo)
#    -OutDir    thu muc ket qua (mac dinh: report\gitleaks\results)
#    -ReportName ten file ket qua (mac dinh: gitleaks-report)
# =====================================================================
param(
    [string]$Mode = '',
    [string]$RepoDir = '',
    [string]$OutDir = '',
    [string]$ReportName = ''
)

$ErrorActionPreference = 'Stop'

# ============================================================
# 0. PATHS / CONFIG
# ============================================================
$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$gitleaksDir = Split-Path -Parent $scriptDir
$reportRootDir = Split-Path -Parent $gitleaksDir
$repoRoot = Split-Path -Parent $reportRootDir

$configFile = Join-Path $gitleaksDir 'config\gitleaks.config'
if (-not (Test-Path $configFile)) { throw "Khong tim thay config: $configFile" }
$cfg = @{}
foreach ($line in Get-Content $configFile) {
    $t = $line.Trim()
    if ($t -eq '' -or $t.StartsWith('#')) { continue }
    $i = $t.IndexOf('=')
    if ($i -gt 0) { $cfg[$t.Substring(0, $i).Trim()] = $t.Substring($i + 1).Trim() }
}

$binName = if ($cfg.ContainsKey('GITLEAKS_BIN')) { $cfg['GITLEAKS_BIN'] } else { 'gitleaks' }
if (-not $Mode) { $Mode = if ($cfg.ContainsKey('MODE')) { $cfg['MODE'] } else { 'head' } }
if (-not $ReportName) { $ReportName = if ($cfg.ContainsKey('REPORT_NAME')) { $cfg['REPORT_NAME'] } else { 'gitleaks-report' } }
if (-not $RepoDir) { $RepoDir = $repoRoot }
if (-not $OutDir) { $OutDir = Join-Path $gitleaksDir 'results' }

$Mode = $Mode.ToLower()
if ($Mode -notin @('head', 'history', 'worktree')) {
    throw "Mode chi nhan 'head', 'history' hoac 'worktree'; gia tri hien tai: $Mode"
}
if (-not (Test-Path $RepoDir)) { throw "Khong tim thay repo: $RepoDir" }
$RepoDir = (Resolve-Path $RepoDir).Path

$logDir = Join-Path $gitleaksDir 'logs'
New-Item -ItemType Directory -Force -Path $logDir | Out-Null
New-Item -ItemType Directory -Force -Path $OutDir | Out-Null

$jsonFile = Join-Path $OutDir "$ReportName.json"
$mdFile = Join-Path $OutDir "$ReportName.md"
$csvFile = Join-Path $OutDir "$ReportName.csv"
$logFile = Join-Path $logDir 'gitleaks.log'
$stamp = (Get-Date).ToString('yyyyMMdd_HHmmss')

# Tim gitleaks
$gitleaksExe = $null
$cmd = Get-Command $binName -ErrorAction SilentlyContinue
if ($cmd) { $gitleaksExe = $cmd.Source }
elseif (Test-Path $binName) { $gitleaksExe = (Resolve-Path $binName).Path }
if (-not $gitleaksExe) {
    throw "Khong tim thay gitleaks. Cai: winget install zricethezav.gitleaks (hoac scoop install gitleaks)"
}

$prevEap = $ErrorActionPreference
$ErrorActionPreference = 'Continue'
$gitleaksVersion = (& $gitleaksExe version 2>&1 | Select-Object -First 1)
$branch = (& git -C $RepoDir branch --show-current 2>$null | Select-Object -First 1)
$commit = (& git -C $RepoDir rev-parse HEAD 2>$null | Select-Object -First 1)
$commitInfo = (& git -C $RepoDir log -1 --format="%h %ci %s" 2>$null | Select-Object -First 1)
$ErrorActionPreference = $prevEap

$runTime = (Get-Date).ToString('yyyy-MM-dd HH:mm:ss zzz')
$logOpts = if ($Mode -eq 'history') { '--all' } else { 'HEAD' }

# ============================================================
# 1. RUN GITLEAKS
# ============================================================
$scanDir = $RepoDir
$tmpDir = $null
if ($Mode -eq 'head') {
    # Snapshot code tai HEAD: git archive HEAD -> temp dir -> gitleaks dir
    $tmpDir = Join-Path $env:TEMP ("gitleaks-head-snap-" + [guid]::NewGuid().ToString('N').Substring(0, 8))
    $zipPath = "$tmpDir.zip"
    New-Item -ItemType Directory -Force -Path $tmpDir | Out-Null
    Push-Location $RepoDir
    try {
        $prevEap = $ErrorActionPreference
        $ErrorActionPreference = 'Continue'
        & git archive --format=zip -o $zipPath HEAD 2>$null | Out-Null
        $ErrorActionPreference = $prevEap
    } finally {
        Pop-Location
    }
    Expand-Archive -Path $zipPath -DestinationPath $tmpDir -Force
    Remove-Item $zipPath -Force -ErrorAction SilentlyContinue
    $scanDir = $tmpDir
    Write-Host "Mode head: da extract snapshot HEAD ra $tmpDir ($((Get-ChildItem $tmpDir -Recurse -File | Measure-Object).Count) files)"
}

Write-Host "Chay gitleaks (mode=$Mode) ..."
$prevEap = $ErrorActionPreference
$ErrorActionPreference = 'Continue'
try {
    if ($Mode -eq 'history') {
        Push-Location $RepoDir
        try {
            & $gitleaksExe git . --log-opts=$logOpts --report-format json --report-path $jsonFile --no-banner *> $logFile
            $gitleaksExit = $LASTEXITCODE
        } finally { Pop-Location }
    } else {
        & $gitleaksExe dir $scanDir --report-format json --report-path $jsonFile --no-banner *> $logFile
        $gitleaksExit = $LASTEXITCODE
    }
} finally {
    $ErrorActionPreference = $prevEap
    if ($tmpDir -and (Test-Path $tmpDir)) { Remove-Item $tmpDir -Recurse -Force -ErrorAction SilentlyContinue }
}
Write-Host "Gitleaks exit code: $gitleaksExit (0 = sach, 1 = co finding)"
# 0 = sach, 1 = co finding (van la ket qua hop le). Gia tri khac = loi that su.
if ($gitleaksExit -notin @(0, 1)) {
    Write-Host "[ERROR] gitleaks loi (exit $gitleaksExit). Xem log: $logFile"
    exit $gitleaksExit
}
if (-not (Test-Path $jsonFile)) { throw "Khong thay report JSON: $jsonFile" }

# ============================================================
# 2. BUILD MARKDOWN + CSV REPORT (qua Node de xu ly JSON chuan)
# ============================================================
$nodeExe = $null
$cmdNode = Get-Command node -ErrorAction SilentlyContinue
if ($cmdNode) { $nodeExe = $cmdNode.Source }
if (-not $nodeExe) { throw "Khong tim thay Node.js de sinh bao cao." }

$analyzer = Join-Path $scriptDir 'analyze-gitleaks.js'
$out = & $nodeExe $analyzer $jsonFile $mdFile $Mode $runTime $RepoDir $branch $commit $commitInfo $gitleaksVersion 2>&1
$nodeExit = $LASTEXITCODE
if ($out) { Write-Host ($out -join "`n") }
if ($nodeExit -ne 0) { exit $nodeExit }

# ban sao theo timestamp lan chay
Copy-Item $mdFile (Join-Path $OutDir "$ReportName-$stamp.md") -Force
Copy-Item $csvFile (Join-Path $OutDir "$ReportName-$stamp.csv") -Force
Copy-Item $jsonFile (Join-Path $OutDir "$ReportName-$stamp.json") -Force

$total = 0
if ($out -match 'TOTAL=(\d+)') { $total = [int]$Matches[1] }

Write-Host "Gitleaks findings: $total (mode=$Mode)"
Write-Host "Markdown: $mdFile"
Write-Host "CSV     : $csvFile"
Write-Host "JSON    : $jsonFile (local, khong commit)"
if ($total -gt 0) {
    Write-Host "[FINDING] Da phat hien $total secret -> xem bao cao de xu ly (rotate secret + purge history)."
} else {
    Write-Host "[CLEAN] Khong phat hien secret."
}
exit 0