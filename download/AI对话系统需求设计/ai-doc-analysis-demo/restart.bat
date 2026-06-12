@echo off
echo ==============================
echo  AI Doc Analysis - Restart
echo ==============================

REM --- Stop existing processes ---
echo [1/4] Stopping backend on port 8300...
for /f "tokens=5" %%a in ('netstat -aon ^| findstr :8300 ^| findstr LISTENING') do (
    taskkill /PID %%a /F >nul 2>&1
)

echo [2/4] Stopping frontend on port 5200...
for /f "tokens=5" %%a in ('netstat -aon ^| findstr :5200 ^| findstr LISTENING') do (
    taskkill /PID %%a /F >nul 2>&1
)

timeout /t 2 /nobreak >nul

REM --- Start backend ---
echo [3/4] Starting backend (port 8300)...
start "AI-Doc-Backend" /D "%~dp0server" cmd /c "mvn spring-boot:run -q"

timeout /t 3 /nobreak >nul

REM --- Start frontend ---
echo [4/4] Starting frontend (port 5200)...
start "AI-Doc-Frontend" /D "%~dp0front" cmd /c "npm run dev -- --port 5200"

echo.
echo ==============================
echo  All services started!
echo  Backend:  http://localhost:8300
echo  Frontend: http://localhost:5200
echo ==============================
pause
