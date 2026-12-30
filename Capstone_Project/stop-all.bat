@echo off
echo Stopping University Placement Management System services...
for /f "tokens=5" %%a in ('netstat -aon ^| findstr ":8761 :8888 :8081 :8082 :8083 :8084 :8085 :8086 :8087 :3000" ^| findstr "LISTENING"') do (
    taskkill /F /PID %%a >nul 2>&1
)
echo All UPMS ports stopped.
pause
