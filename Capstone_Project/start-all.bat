@echo off
title UPMS Launcher
echo =====================================================================
echo   University Placement Management System - Starting All Services
echo =====================================================================
echo.

set "ROOT=%~dp0"
set "BACKEND=%ROOT%Backend\"
set "FRONTEND=%ROOT%Frontend\"

set "DB_HOST=localhost"
set "DB_PORT=3306"
if "%DB_USERNAME%"=="" set "DB_USERNAME=root"
:: Set your MySQL password via env var DB_PASSWORD or replace root below locally
if "%DB_PASSWORD%"=="" set "DB_PASSWORD=root"

echo [1/4] Starting Eureka Server (port 8761)...
start "UPMS - Eureka Server (8761)" /min cmd /c "cd /d "%BACKEND%eureka-server" && java -jar target\eureka-server-1.0.0.jar"
timeout /t 12 /nobreak >nul

echo [2/4] Starting 7 Microservices (ports 8081-8087)...
start "UPMS - Auth Service (8081)" /min cmd /c "cd /d "%BACKEND%auth-service" && java -jar target\auth-service-1.0.0.jar"
start "UPMS - Student Service (8082)" /min cmd /c "cd /d "%BACKEND%student-service" && java -jar target\student-service-1.0.0.jar"
start "UPMS - Company Service (8083)" /min cmd /c "cd /d "%BACKEND%company-service" && java -jar target\company-service-1.0.0.jar"
start "UPMS - Placement Service (8084)" /min cmd /c "cd /d "%BACKEND%placement-service" && java -jar target\placement-service-1.0.0.jar"
start "UPMS - Eligibility Service (8085)" /min cmd /c "cd /d "%BACKEND%eligibility-service" && java -jar target\eligibility-service-1.0.0.jar"
start "UPMS - Application Service (8086)" /min cmd /c "cd /d "%BACKEND%application-service" && java -jar target\application-service-1.0.0.jar"
start "UPMS - Notification Service (8087)" /min cmd /c "cd /d "%BACKEND%notification-service" && java -jar target\notification-service-1.0.0.jar"
timeout /t 18 /nobreak >nul

echo [3/4] Starting API Gateway (port 8888)...
start "UPMS - API Gateway (8888)" /min cmd /c "cd /d "%BACKEND%api-gateway" && java -jar target\api-gateway-1.0.0.jar"
timeout /t 8 /nobreak >nul

echo [4/4] Starting Web Frontend (port 3000)...
start "UPMS - Frontend (3000)" /min cmd /c "cd /d "%FRONTEND%" && python -m http.server 3000"
timeout /t 2 /nobreak >nul

echo.
echo =====================================================================
echo   ALL SERVICES STARTED!
echo   Frontend UI:      http://localhost:3000
echo   API Gateway:      http://localhost:8888
echo   Eureka Dashboard: http://localhost:8761
echo   Default Admin:    admin@university.edu / Admin@123
echo =====================================================================
start "" "http://localhost:3000"
pause
