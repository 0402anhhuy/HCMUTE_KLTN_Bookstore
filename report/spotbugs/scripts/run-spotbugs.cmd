@echo off
REM =====================================================================
REM  SpotBugs static analysis (port cua buoc "Run SpotBugs static analysis"
REM  trong .github/workflows/ci-quality.yml)
REM
REM  Cach dung (Windows CMD):
REM    report\spotbugs\scripts\run-spotbugs.cmd
REM    report\spotbugs\scripts\run-spotbugs.cmd skip    (chi doc XML co san)
REM =====================================================================
setlocal
set SCRIPT=%~dp0run-spotbugs.ps1
if /I "%~1"=="skip" (
  powershell -NoProfile -ExecutionPolicy Bypass -File "%SCRIPT%" -SkipRun 1
) else (
  powershell -NoProfile -ExecutionPolicy Bypass -File "%SCRIPT%" -SkipRun 0 2>&1
)
exit /b %ERRORLEVEL%