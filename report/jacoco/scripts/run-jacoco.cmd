@echo off
REM =====================================================================
REM  Chay lai do JaCoCo coverage cho backend bookstore_be (MySQL local)
REM
REM  Cach dung (Windows CMD):
REM    set TEST_DB_PASSWORD=<mat khau MySQL cua ban>
REM    report\jacoco\scripts\run-jacoco.cmd
REM
REM  Yeu cau: MySQL 8.0 dang chay voi database bookstore_test.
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
"%~dp0..\..\..\bookstore_be\mvnw.cmd" -f "%~dp0..\..\..\bookstore_be\pom.xml" ^
  org.jacoco:jacoco-maven-plugin:0.8.12:prepare-agent ^
  test ^
  org.jacoco:jacoco-maven-plugin:0.8.12:report ^
  > "%~dp0..\logs\jacoco-test.log" 2>&1
if not "%ERRORLEVEL%"=="0" (
  echo Maven exit code: %ERRORLEVEL%
  exit /b %ERRORLEVEL%
)
copy /Y "%~dp0..\..\..\bookstore_be\target\site\jacoco\jacoco.csv" "%~dp0..\results\jacoco.csv" >nul
copy /Y "%~dp0..\..\..\bookstore_be\target\site\jacoco\jacoco.xml" "%~dp0..\results\jacoco.xml" >nul
copy /Y "%~dp0..\..\..\bookstore_be\target\site\jacoco\index.html" "%~dp0..\results\index.html" >nul
echo Xong. JaCoCo report: bookstore_be\target\site\jacoco\index.html
endlocal