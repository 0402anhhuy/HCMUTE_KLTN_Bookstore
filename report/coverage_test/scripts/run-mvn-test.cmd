@echo off
REM =====================================================================
REM  Chay lai toan bo kiem thu backend voi MySQL local (bookstore_test)
REM
REM  Cach dung (Windows CMD):
REM    set TEST_DB_PASSWORD=<mat khau MySQL cua ban>
REM    report\coverage_test\scripts\run-mvn-clean-test.cmd
REM
REM  Hoac tren PowerShell/CMD: set bien moi truong TEST_DB_PASSWORD truoc,
REM  sau do chay script. Neu chua set, mac dinh:
REM    TEST_DB_USERNAME=root
REM    TEST_DB_PASSWORD=placeholder (thay bang mat khau that cua ban)
REM =====================================================================
setlocal
if not defined TEST_DB_URL set "TEST_DB_URL=jdbc:mysql://localhost:3306/bookstore_test?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true"
if not defined TEST_DB_USERNAME set "TEST_DB_USERNAME=root"
if not defined TEST_DB_PASSWORD set "TEST_DB_PASSWORD=CHANGE_ME_MYSQL_PASSWORD"
if not defined TEST_DB_DRIVER set "TEST_DB_DRIVER=com.mysql.cj.jdbc.Driver"
"%~dp0..\..\..\bookstore_be\mvnw.cmd" -f "%~dp0..\..\..\bookstore_be\pom.xml" clean test > "%~dp0..\..\logs\mvn-clean-test.log" 2>&1
echo Maven exit code: %ERRORLEVEL%
endlocal