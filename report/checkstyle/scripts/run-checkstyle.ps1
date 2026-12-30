# =====================================================================
#  Checkstyle (Google Checks 9.3) -> Markdown + CSV report
#  Chay:  .\report\checkstyle\scripts\run-checkstyle.ps1
#  Tuy chon:
#    -SkipRun 1   chi doc bookstore_be\target\checkstyle-result.xml san co
#    -RepoDir     thu muc repo (mac dinh: goc repo)
#    -OutDir      thu muc ket qua (mac dinh: report\checkstyle\results)
#    -ReportName  ten file ket qua (mac dinh: checkstyle-report)
# =====================================================================
param(
    [int]$SkipRun = -1,
    [string]$RepoDir = '',
    [string]$OutDir = '',
    [string]$ReportName = ''
)

$ErrorActionPreference = 'Stop'

# ============================================================
# 0. PATHS / CONFIG
# ============================================================
$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$csDir = Split-Path -Parent $scriptDir
$reportRootDir = Split-Path -Parent $csDir
$repoRoot = Split-Path -Parent $reportRootDir

$configFile = Join-Path $csDir 'config\checkstyle.config'
if (-not (Test-Path $configFile)) { throw "Khong tim thay config: $configFile" }
$cfg = @{}
foreach ($line in Get-Content $configFile) {
    $t = $line.Trim()
    if ($t -eq '' -or $t.StartsWith('#')) { continue }
    $i = $t.IndexOf('=')
    if ($i -gt 0) { $cfg[$t.Substring(0, $i).Trim()] = $t.Substring($i + 1).Trim() }
}

$backendRel = if ($cfg.ContainsKey('BACKEND_DIR')) { $cfg['BACKEND_DIR'] } else { 'bookstore_be' }
$csGoal = if ($cfg.ContainsKey('CHECKSTYLE_GOAL')) { $cfg['CHECKSTYLE_GOAL'] } else { 'org.apache.maven.plugins:maven-checkstyle-plugin:3.6.0:check' }
$csConfigRel = if ($cfg.ContainsKey('CHECKSTYLE_CONFIG')) { $cfg['CHECKSTYLE_CONFIG'] } else { 'config/google_checks.xml' }
$sourceDirsRel = if ($cfg.ContainsKey('SOURCE_DIRS')) { $cfg['SOURCE_DIRS'] } else { 'src/main/java,src/test/java' }
$resultXmlRel = if ($cfg.ContainsKey('RESULT_XML')) { $cfg['RESULT_XML'] } else { 'target/checkstyle-result.xml' }
if (-not $ReportName) { $ReportName = if ($cfg.ContainsKey('REPORT_NAME')) { $cfg['REPORT_NAME'] } else { 'checkstyle-report' } }
if ($SkipRun -eq -1) { $SkipRun = if ($cfg.ContainsKey('SKIP_RUN')) { [int]$cfg['SKIP_RUN'] } else { 0 } }
if (-not $RepoDir) { $RepoDir = $repoRoot }
if (-not $OutDir) { $OutDir = Join-Path $csDir 'results' }

if ($SkipRun -notin @(0, 1)) { throw "SkipRun chi nhan 0 hoac 1; gia tri hien tai: $SkipRun" }
if (-not (Test-Path $RepoDir)) { throw "Khong tim thay repo: $RepoDir" }
$RepoDir = (Resolve-Path $RepoDir).Path

$backendDir = Join-Path $RepoDir $backendRel
$pom = Join-Path $backendDir 'pom.xml'
if (-not (Test-Path $pom)) { throw "Khong tim thay pom.xml: $pom" }

$csConfigFile = Join-Path $csDir ($csConfigRel -replace '/', '\')
if (-not (Test-Path $csConfigFile)) { throw "Khong tim thay Checkstyle config: $csConfigFile" }

$resultXml = Join-Path $backendDir ($resultXmlRel -replace '/', '\')
$logDir = Join-Path $csDir 'logs'
New-Item -ItemType Directory -Force -Path $logDir | Out-Null
New-Item -ItemType Directory -Force -Path $OutDir | Out-Null

$logFile = Join-Path $logDir 'checkstyle.log'
$mdFile = Join-Path $OutDir "$ReportName.md"
$csvFile = Join-Path $OutDir "$ReportName.csv"
$checkCsvFile = Join-Path $OutDir "$ReportName-by-check.csv"
$stamp = (Get-Date).ToString('yyyyMMdd_HHmmss')

$prevEap = $ErrorActionPreference
$ErrorActionPreference = 'Continue'
$branch = (& git -C $RepoDir branch --show-current 2>$null | Select-Object -First 1)
$commit = (& git -C $RepoDir rev-parse HEAD 2>$null | Select-Object -First 1)
$commitInfo = (& git -C $RepoDir log -1 --format="%h %ci %s" 2>$null | Select-Object -First 1)
$ErrorActionPreference = $prevEap
$runTime = (Get-Date).ToString('yyyy-MM-dd HH:mm:ss zzz')

# ============================================================
# 1. RUN MAVEN CHECKSTYLE
# ============================================================
if ($SkipRun -ne 1) {
    Write-Host "Chay Maven Checkstyle ($csGoal) ..."
    # Maven plugin 3.6.0 khong bind duoc property CLI cho outputFile/consoleOutput/
    # includeTestSourceDirectory (chi co configLocation la doc tu -D). Vi vay tao
    # POM tam (copy pom goc + plugin checkstyle co <configuration>) de chay.
    $pomXml = Get-Content $pom -Raw
    $cfgForXml = ($csConfigFile -replace '\\', '/')
    $outForXml = ($resultXml -replace '\\', '/')
    $includeTest = if ($cfg.ContainsKey('INCLUDE_TEST_SOURCE') -and $cfg['INCLUDE_TEST_SOURCE'] -eq '1') { 'true' } else { 'false' }
    $pluginXml = @"
<plugin>
  <groupId>org.apache.maven.plugins</groupId>
  <artifactId>maven-checkstyle-plugin</artifactId>
  <version>3.6.0</version>
  <configuration>
    <configLocation>$cfgForXml</configLocation>
    <consoleOutput>false</consoleOutput>
    <outputFile>$outForXml</outputFile>
    <includeTestSourceDirectory>$includeTest</includeTestSourceDirectory>
    <failOnViolation>false</failOnViolation>
    <violationSeverity>error</violationSeverity>
  </configuration>
</plugin>
</plugins>
"@
    $pomTmp = Join-Path $backendDir 'pom-checkstyle-tmp.xml'
    Set-Content -Path $pomTmp -Value ($pomXml -replace '</plugins>', $pluginXml.TrimEnd()) -Encoding UTF8
    $mvnArgs = @('-B', '-f', 'pom-checkstyle-tmp.xml', $csGoal)
    Push-Location $backendDir
    try {
        $prevEap = $ErrorActionPreference
        $ErrorActionPreference = 'Continue'
        try {
            & .\mvnw.cmd @mvnArgs *> $logFile
            $mvnExit = $LASTEXITCODE
        } finally {
            $ErrorActionPreference = $prevEap
        }
    } finally {
        Pop-Location
        Remove-Item $pomTmp -Force -ErrorAction SilentlyContinue
    }
    Write-Host "Maven exit code: $mvnExit"
    if ($mvnExit -ne 0) { exit $mvnExit }
} else {
    Write-Host "SkipRun=1 -> chi doc XML co san: $resultXml"
}

if (-not (Test-Path $resultXml)) {
    throw "Khong tim thay Checkstyle XML: $resultXml"
}

# ============================================================
# 2. BUILD MARKDOWN + CSV REPORT (qua Node de xu ly XML chuan)
# ============================================================
$nodeExe = $null
$cmdNode = Get-Command node -ErrorAction SilentlyContinue
if ($cmdNode) { $nodeExe = $cmdNode.Source }
if (-not $nodeExe) { throw "Khong tim thay Node.js de sinh bao cao." }

$analyzer = Join-Path $scriptDir 'analyze-checkstyle.js'
$csConfigLabel = "report/checkstyle/$csConfigRel"
$includeTestFlag = if ($cfg.ContainsKey('INCLUDE_TEST_SOURCE')) { $cfg['INCLUDE_TEST_SOURCE'] } else { '0' }
$out = & $nodeExe $analyzer $resultXml $mdFile $runTime $RepoDir $branch $commit $commitInfo $csConfigLabel $includeTestFlag 2>&1
$nodeExit = $LASTEXITCODE
if ($out) { Write-Host ($out -join "`n") }
if ($nodeExit -ne 0) { exit $nodeExit }

# ban sao theo timestamp lan chay
Copy-Item $mdFile (Join-Path $OutDir "$ReportName-$stamp.md") -Force
Copy-Item $csvFile (Join-Path $OutDir "$ReportName-$stamp.csv") -Force
Copy-Item $checkCsvFile (Join-Path $OutDir "$ReportName-by-check-$stamp.csv") -Force

$total = 0
if ($out -match 'TOTAL=(\d+)') { $total = [int]$Matches[1] }

Write-Host "Checkstyle warnings: $total"
Write-Host "Markdown: $mdFile"
Write-Host "CSV     : $csvFile"
Write-Host "By-check: $checkCsvFile"
exit 0