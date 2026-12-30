@echo off
setlocal EnableDelayedExpansion
REM =====================================================================
REM Run backend Maven tests using the database settings supplied through
REM TEST_DB_URL, TEST_DB_USERNAME, TEST_DB_PASSWORD and TEST_DB_DRIVER.
REM No localhost database fallback is used.
REM =====================================================================

for %%I in ("%~dp0..\..\..") do set "PROJECT_ROOT=%%~fI"
set "BACKEND_DIR=%PROJECT_ROOT%\bookstore_be"
set "MVNW=%BACKEND_DIR%\mvnw.cmd"
set "POM=%BACKEND_DIR%\pom.xml"
set "LOG_DIR=%~dp0..\logs"
set "LOG_FILE=%LOG_DIR%\mvn-clean-test.log"

REM Load shared local DB settings (TEST_DB_URL/USERNAME/PASSWORD/DRIVER) if not set
if not "%TEST_DB_URL%%TEST_DB_USERNAME%%TEST_DB_PASSWORD%"=="" goto :db_env_loaded
if exist "%USERPROFILE%\.bookstore\profile.env" (
    for /f "usebackq eol=# tokens=1,* delims==" %%A in ("%USERPROFILE%\.bookstore\profile.env") do (
        if not defined %%A (
            set "%%A=%%B"
            REM protect '&' from being treated as a command operator when echoed/used
            set "%%A=!%%A!"
        )
    )
)
:db_env_loaded

if not exist "%MVNW%" (
    echo [ERROR] Cannot find Maven wrapper: "%MVNW%"
    echo [INFO] Check that the backend folder is named bookstore_be.
    exit /b 1
)

if not exist "%POM%" (
    echo [ERROR] Cannot find pom.xml: "%POM%"
    exit /b 1
)

if not defined TEST_DB_URL (
    echo [ERROR] TEST_DB_URL is not set.
    echo [INFO] Set TEST_DB_URL to your intended test database before running.
    exit /b 1
)

if not defined TEST_DB_USERNAME (
    echo [ERROR] TEST_DB_USERNAME is not set.
    exit /b 1
)

if not defined TEST_DB_PASSWORD (
    echo [ERROR] TEST_DB_PASSWORD is not set.
    echo [INFO] Set the TEST_DB_PASSWORD environment variable or create %USERPROFILE%\.bookstore\profile.env
    exit /b 1
)

if not defined TEST_DB_DRIVER set "TEST_DB_DRIVER=com.mysql.cj.jdbc.Driver"

if not exist "%LOG_DIR%" mkdir "%LOG_DIR%"
if errorlevel 1 (
    echo [ERROR] Cannot create log directory: "%LOG_DIR%"
    exit /b 1
)

echo ============================================================
echo Backend Maven tests
echo Project : %PROJECT_ROOT%
echo Backend : %BACKEND_DIR%
echo DB URL  : !TEST_DB_URL!
echo DB user : %TEST_DB_USERNAME%
echo Log file: %LOG_FILE%
echo ============================================================

pushd "%BACKEND_DIR%"
call "%MVNW%" -Dspring.profiles.active=test -f "%POM%" clean test > "%LOG_FILE%" 2>&1
set "MAVEN_EXIT=%ERRORLEVEL%"
popd

echo Maven exit code: %MAVEN_EXIT%
echo Log: "%LOG_FILE%"

if not "%MAVEN_EXIT%"=="0" (
    echo [ERROR] Maven tests failed. Review the log file above.
) else (
    echo [SUCCESS] Maven tests completed successfully.
)

exit /b %MAVEN_EXIT%
