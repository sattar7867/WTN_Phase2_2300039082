@echo off
title UPMS - Build All Microservices
echo Building all 9 microservices inside Backend\...
setlocal

set "BACKEND=%~dp0Backend"
set SERVICES=eureka-server api-gateway auth-service student-service company-service placement-service eligibility-service application-service notification-service

for %%S in (%SERVICES%) do (
    echo.
    echo ==========================================
    echo Building Backend\%%S...
    echo ==========================================
    pushd "%BACKEND%\%%S"
    call mvn clean package -DskipTests
    if errorlevel 1 (
        echo FAILED building %%S
        popd
        exit /b 1
    )
    popd
)

echo.
echo All 9 microservices built successfully!
pause
