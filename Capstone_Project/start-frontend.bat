@echo off
title UPMS Frontend Server (http://localhost:3000)
echo =====================================================================
echo   University Placement Management System - Frontend Launcher
echo =====================================================================
echo.

set "FRONTEND_DIR=%~dp0Frontend"

if not exist "%FRONTEND_DIR%\index.html" (
    echo ERROR: Frontend\index.html not found in "%FRONTEND_DIR%"
    pause
    exit /b 1
)

netstat -aon | findstr ":8888" | findstr "LISTENING" >nul 2>&1
if errorlevel 1 (
    echo WARNING: API Gateway is not running on port 8888.
    echo Run start-all.bat first to start the backend microservices.
    echo.
)

netstat -aon | findstr ":3000" | findstr "LISTENING" >nul 2>&1
if errorlevel 1 (
    echo Starting frontend server on http://localhost:3000 ...
    start "" "http://localhost:3000"
    cd /d "%FRONTEND_DIR%"
    python -m http.server 3000
) else (
    echo Frontend server is already running on http://localhost:3000
    start "" "http://localhost:3000"
)
pause
