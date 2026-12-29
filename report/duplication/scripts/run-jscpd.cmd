@echo off
REM =====================================================================
REM  Chay lai phan tich trung lap ma nguon (jscpd) cho BookStore
REM
REM  Cach dung (Windows CMD):
REM    report\duplication\scripts\run-jscpd.cmd
REM
REM  Yeu cau: node/npm (npx) hoac jscpd cai local trong bookstore_fe
REM =====================================================================
setlocal
set ROOT=%~dp0..\..\..
set BACKEND_SRC=%ROOT%\bookstore_be\src\main\java
set FRONTEND_SRC=%ROOT%\bookstore_fe\src
set OUT_DIR=%~dp0..\results
set LOG_FILE=%~dp0..\logs\jscpd.log
set IGNORE=**/node_modules/**,**/target/**,**/build/**,**/dist/**,**/coverage/**,**/*.css,**/*.md,**/*.min.js,**/*.test.js

if exist "%ROOT%\bookstore_fe\node_modules\.bin\jscpd.cmd" (
  set JSCPD="%ROOT%\bookstore_fe\node_modules\.bin\jscpd.cmd"
) else (
  set JSCPD=npx jscpd
)

call %JSCPD% "%BACKEND_SRC%" "%FRONTEND_SRC%" ^
  --min-tokens 50 --min-lines 5 ^
  --reporters json,html,console ^
  --output "%OUT_DIR%" ^
  --ignore "%IGNORE%" ^
  --format java,javascript,jsx,typescript,tsx ^
  --absolute > "%LOG_FILE%" 2>&1
echo jscpd exit code: %ERRORLEVEL%
echo Log: %LOG_FILE%
echo Ket qua: %OUT_DIR%\jscpd-report.json
endlocal