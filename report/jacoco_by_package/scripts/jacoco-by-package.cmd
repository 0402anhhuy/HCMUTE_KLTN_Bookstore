@echo off
REM =====================================================================
REM  JaCoCo coverage by package (port cua 11_jacoco_by_package.sh)
REM  Chay Maven verify + JaCoCo report, tong hop theo package, xuat MD + CSV
REM
REM  Cach dung (Windows CMD):
REM    set TEST_DB_PASSWORD=<mat khau MySQL cua ban>
REM    report\jacoco_by_package\scripts\jacoco-by-package.cmd
REM
REM  Chi doc jacoco.csv san co (khong chay lai test):
REM    report\jacoco_by_package\scripts\jacoco-by-package.cmd skip
REM =====================================================================
setlocal
set SCRIPT=%~dp0jacoco-by-package.ps1
if /I "%~1"=="skip" (
  powershell -NoProfile -ExecutionPolicy Bypass -File "%SCRIPT%" -SkipTests 1
) else (
  powershell -NoProfile -ExecutionPolicy Bypass -File "%SCRIPT%" -SkipTests 0
)
exit /b %ERRORLEVEL%