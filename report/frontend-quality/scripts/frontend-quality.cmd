@echo off
REM =====================================================================
REM  Frontend Quality Report (port cua 17_frontend_ai_lint_logout.sh)
REM  ESLint + react-hooks rules + logout test detection + frontend tests + git
REM
REM  Cach dung (Windows CMD):
REM    report\frontend-quality\scripts\frontend-quality.cmd
REM =====================================================================
setlocal
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0frontend-quality.ps1" %*
exit /b %ERRORLEVEL%