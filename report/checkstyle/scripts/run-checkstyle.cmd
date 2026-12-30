@echo off
REM =====================================================================
REM  Checkstyle Google Checks 9.3 (bookstore_be)
REM
REM  Cach dung (Windows CMD):
REM    report\checkstyle\scripts\run-checkstyle.cmd        (chay Maven checkstyle)
REM    report\checkstyle\scripts\run-checkstyle.cmd skip   (chi doc XML co san)
REM =====================================================================
setlocal
set SCRIPT=%~dp0run-checkstyle.ps1
if /I "%~1"=="skip" (
  powershell -NoProfile -ExecutionPolicy Bypass -File "%SCRIPT%" -SkipRun 1
) else (
  powershell -NoProfile -ExecutionPolicy Bypass -File "%SCRIPT%" -SkipRun 0
)
exit /b %ERRORLEVEL%