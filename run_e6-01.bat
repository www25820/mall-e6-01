@echo off
setlocal

REM ============================================================
REM  E6-01 category delete restriction - one-click runner
REM  Runs unit test + integration test + coverage
REM ============================================================

set "MVN=C:\Program Files\JetBrains\IntelliJ IDEA 2024.2.2\plugins\maven\lib\maven3\bin\mvn.cmd"
set "PROJECT=C:\Users\root\Downloads\mall-master\mall-master"

if not exist "%MVN%" set "MVN=mvn"

cd /d "%PROJECT%"
if errorlevel 1 (
    echo [ERROR] project dir not found: %PROJECT%
    pause
    exit /b 1
)

set "EV=%PROJECT%\evidence-e6"
if exist "%EV%" rmdir /s /q "%EV%"
mkdir "%EV%"

echo ============================================================
echo  [1/3] Run unit test (expect 3 passed)
echo ============================================================
call "%MVN%" -B -pl mall-admin -am -DskipTests=false -Dtest=PmsProductCategoryDeleteTest -Dsurefire.failIfNoSpecifiedTests=false test > "%EV%\1_unit_test.log" 2>&1
set "UNIT_RC=%errorlevel%"
echo unit test exit code: %UNIT_RC%

echo.
echo ============================================================
echo  [2/3] Run integration test (expect 2 passed, real MySQL)
echo ============================================================
call "%MVN%" -B -pl mall-admin -am -DskipTests=false -Dtest=PmsProductCategoryDeleteIntegrationTest -Dsurefire.failIfNoSpecifiedTests=false test > "%EV%\2_integration_test.log" 2>&1
set "INT_RC=%errorlevel%"
echo integration test exit code: %INT_RC%

echo.
echo ============================================================
echo  [3/3] Generate coverage report
echo ============================================================
call "%MVN%" -B -pl mall-admin -am -DskipTests=false -Dtest=PmsProductCategoryDeleteTest -Dsurefire.failIfNoSpecifiedTests=false org.jacoco:jacoco-maven-plugin:0.8.13:prepare-agent test org.jacoco:jacoco-maven-plugin:0.8.13:report > "%EV%\3_coverage.log" 2>&1
set "COV_RC=%errorlevel%"
echo coverage exit code: %COV_RC%

echo.
echo ============================================================
echo  Summary
echo ============================================================
echo  unit test exit code:        %UNIT_RC%   (0 = 3 passed)
echo  integration test exit code: %INT_RC%   (0 = 2 passed)
echo  coverage exit code:         %COV_RC%
echo.
echo  Evidence files in: %EV%
echo    1_unit_test.log
echo    2_integration_test.log
echo    3_coverage.log
echo.
echo  Coverage report (open in browser):
echo    %PROJECT%\mall-admin\target\site\jacoco\index.html
echo ============================================================

pause
endlocal
