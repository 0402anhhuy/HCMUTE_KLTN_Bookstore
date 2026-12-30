@echo off
REM =====================================================================
REM  Chay lai PerformanceSlaBenchmarkTest (79 CN) voi MySQL local
REM
REM  Cach dung (Windows CMD):
REM    set TEST_DB_PASSWORD=<mat khau MySQL cua ban>
REM    report\benchmark_sla\scripts\run-sla-benchmark.cmd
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
"%~dp0..\..\..\bookstore_be\mvnw.cmd" -B -f "%~dp0..\..\..\bookstore_be\pom.xml" test -Dtest=PerformanceSlaBenchmarkTest > "%~dp0..\logs\sla-benchmark-test.log" 2>&1
if not "%ERRORLEVEL%"=="0" (
  echo Maven exit code: %ERRORLEVEL%
  exit /b %ERRORLEVEL%
)
copy /Y "%~dp0..\..\..\bookstore_be\docs\benchmark_sla_data.csv" "%~dp0..\results\benchmark_sla_data.csv" >nul
copy /Y "%~dp0..\..\..\bookstore_be\docs\BENCHMARK_SLA_REPORT.md" "%~dp0..\results\BENCHMARK_SLA_REPORT.md" >nul
copy /Y "%~dp0..\..\..\bookstore_be\target\surefire-reports\TEST-com.kltn.bookstore_be.PerformanceSlaBenchmarkTest.xml" "%~dp0..\results\" >nul
echo Xong. Xem: report\benchmark_sla\results\
endlocal