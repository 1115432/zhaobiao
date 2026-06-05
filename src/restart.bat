@echo off
setlocal enabledelayedexpansion

:: ============================================================
:: RuoYi Restart Script - Frontend & Backend
:: ============================================================

:: Check admin privileges, re-launch elevated if needed
net session >nul 2>&1
if %errorLevel% neq 0 (
    echo Requesting administrator privileges...
    powershell -Command "Start-Process '%~f0' -Verb RunAs"
    exit /b
)

set "BASE_DIR=%~dp0"
set "SERVER_JAR=%~dp0server\ruoyi-admin\target\ruoyi-admin.jar"
set "FRONT_DIR=%~dp0front"

echo.
echo ============================================================
echo  RuoYi Restart Script
echo ============================================================
echo.

:: ---- Stop existing processes --------------------------------
echo [1/5] Stopping existing processes...

for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":8081" ^| findstr "LISTENING"') do (
    echo   Killing backend process PID: %%a
    taskkill /F /PID %%a >nul 2>&1
)

for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":80" ^| findstr "LISTENING"') do (
    echo   Killing frontend process PID: %%a
    taskkill /F /PID %%a >nul 2>&1
)

timeout /t 2 /nobreak >nul

:: ---- Start MySQL --------------------------------------------
echo [2/5] Starting MySQL service...
net start MySQL80 >nul 2>&1
if %errorLevel% equ 0 (
    echo   MySQL80 started.
) else (
    echo   MySQL80 already running or failed.
)

:: Wait for MySQL to be ready (max 30 seconds)
echo   Waiting for MySQL to be ready...
set MYSQL_READY=0
for /L %%i in (1,1,15) do (
    if !MYSQL_READY! equ 0 (
        netstat -ano | findstr ":3306 " | findstr "LISTENING" >nul 2>&1
        if !errorLevel! equ 0 (
            set MYSQL_READY=1
            echo   MySQL is ready.
        ) else (
            timeout /t 2 /nobreak >nul
        )
    )
)
if !MYSQL_READY! equ 0 (
    echo   WARNING: MySQL did not start within 30 seconds!
)

:: ---- Start Redis --------------------------------------------
echo [3/5] Starting Redis service...
net start Redis >nul 2>&1
if %errorLevel% equ 0 (
    echo   Redis started.
) else (
    echo   Redis already running or failed.
)

timeout /t 2 /nobreak >nul

:: ---- Start Backend ------------------------------------------
echo [4/5] Starting backend (port 8081)...
if not exist "%SERVER_JAR%" (
    echo   ERROR: JAR not found at %SERVER_JAR%
    echo   Please run: mvn clean package -DskipTests -f server\pom.xml
    goto :start_front
)
start "RuoYi-Backend" cmd /c "cd /d %~dp0server && java -jar ruoyi-admin/target/ruoyi-admin.jar"
echo   Backend starting in new window...

:: Wait for backend to be ready (max 60 seconds)
echo   Waiting for backend to be ready...
set BE_READY=0
for /L %%i in (1,1,30) do (
    if !BE_READY! equ 0 (
        netstat -ano | findstr ":8081" | findstr "LISTENING" >nul 2>&1
        if !errorLevel! equ 0 (
            set BE_READY=1
            echo   Backend is ready.
        ) else (
            timeout /t 2 /nobreak >nul
        )
    )
)
if !BE_READY! equ 0 (
    echo   WARNING: Backend did not start within 60 seconds!
)

:start_front
:: ---- Start Frontend -----------------------------------------
echo [5/5] Starting frontend (port 80)...
if not exist "%FRONT_DIR%\node_modules" (
    echo   node_modules not found, running npm install...
    start "RuoYi-Frontend" cmd /c "cd /d %~dp0front && npm install --legacy-peer-deps && npm run dev"
) else (
    start "RuoYi-Frontend" cmd /c "cd /d %~dp0front && npm run dev"
)
echo   Frontend starting in new window...

echo.
echo ============================================================
echo  Done. Services starting in separate windows.
echo  Backend : http://localhost:8081
echo  Frontend: http://localhost:80
echo ============================================================
echo.
pause
