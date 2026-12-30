@echo off
REM =====================================================================
REM  Chay lai kiem thu tu dong lien quan muc 4.6 (backend + frontend)
REM  Backend: Maven clean test voi MySQL local bookstore_test
REM  Frontend: node --test src/**/*.test.js
REM
REM  Cach dung (Windows CMD):
REM    set TEST_DB_PASSWORD=<mat khau MySQL cua ban>
REM    report\manual_test\scripts\run-all-tests.cmd
REM =====================================================================
setlocal
REM Load shared local DB settings (TEST_DB_URL/USERNAME/PASSWORD/DRIVER) if not set
if not "%TEST_DB_URL%%TEST_DB_USERNAME%%TEST_DB_PASSWORD%"=="" goto :db_env_loaded
for /f "usebackq eol=# tokens=1,* delims==" %%A in (`powershell -NoProfile -Command "Get-Content -LiteralPath (Join-Path $env:USERPROFILE '.bookstore\profile.env') -ErrorAction SilentlyContinue"`) do (
    if not defined %%A set "%%A=%%B"
)
:db_env_loaded
if not defined TEST_DB_URL set "TEST_DB_URL=jdbc:mysql://localhost:3306/bookstore_test?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true"
if not defined TEST_DB_USERNAME set "TEST_DB_USERNAME=root"
if not defined TEST_DB_PASSWORD set "TEST_DB_PASSWORD=CHANGE_ME_MYSQL_PASSWORD"
if not defined TEST_DB_DRIVER set "TEST_DB_DRIVER=com.mysql.cj.jdbc.Driver"

echo === Backend: mvnw clean test ===
"%~dp0..\..\..\bookstore_be\mvnw.cmd" -f "%~dp0..\..\..\bookstore_be\pom.xml" -B clean test > "%~dp0..\logs\backend-mvn-test.log" 2>&1
set BACKEND_EXIT=%ERRORLEVEL%
echo Backend exit code: %BACKEND_EXIT%

echo === Frontend: node --test src/**/*.test.js ===
cd /d "%~dp0..\..\..\bookstore_fe"
node --test src/**/*.test.js > "%~dp0..\logs\frontend-node-test.log" 2>&1
set FRONTEND_EXIT=%ERRORLEVEL%
echo Frontend exit code: %FRONTEND_EXIT%

echo === Xong. Log tai report\manual_test\logs\ ===
if not "%BACKEND_EXIT%"=="0" exit /b %BACKEND_EXIT%
if not "%FRONTEND_EXIT%"=="0" exit /b %FRONTEND_EXIT%
endlocal