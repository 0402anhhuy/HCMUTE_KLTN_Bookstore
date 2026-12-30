@echo off
REM =====================================================================
REM  Gitleaks secret scan (buoc "Secret Scan" trong ci-quality.yml)
REM
REM  Cach dung (Windows CMD):
REM    report\gitleaks\scripts\run-gitleaks.cmd             (mode head: snapshot code tai HEAD)
REM    report\gitleaks\scripts\run-gitleaks.cmd history     (scan toan bo lich su git)
REM    report\gitleaks\scripts\run-gitleaks.cmd worktree    (scan working tree hien tai)
REM =====================================================================
setlocal
set SCRIPT=%~dp0run-gitleaks.ps1
if /I "%~1"=="history" (
  powershell -NoProfile -ExecutionPolicy Bypass -File "%SCRIPT%" -Mode history
) else if /I "%~1"=="worktree" (
  powershell -NoProfile -ExecutionPolicy Bypass -File "%SCRIPT%" -Mode worktree
) else (
  powershell -NoProfile -ExecutionPolicy Bypass -File "%SCRIPT%" -Mode head
)
exit /b %ERRORLEVEL%