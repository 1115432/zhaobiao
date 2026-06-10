@echo off
setlocal enabledelayedexpansion

:: ============================================================
:: RuoYi Restart Script - Frontend & Backend
:: Double-click this file in src\ to start all services.
:: ============================================================

cd /d "%~dp0"

set "BASE_DIR=%~dp0"
set "SERVER_DIR=%BASE_DIR%server"
set "FRONT_DIR=%BASE_DIR%front"
set "COLLAB_DIR=%SERVER_DIR%\collab-ws-server"
set "SERVER_JAR=%SERVER_DIR%\ruoyi-admin\target\ruoyi-admin.jar"
set "BACKEND_PORT=8081"
set "FRONTEND_PORT=8080"
set "COLLAB_PORT=1234"
set "UPLOAD_PATH=D:\ruoyi\uploadPath"

:: ---- Bootstrap PATH (Explorer double-click may miss dev tools) ----
if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"
if defined MAVEN_HOME set "PATH=%MAVEN_HOME%\bin;%PATH%"
if defined NODE_HOME set "PATH=%NODE_HOME%;%PATH%"
if exist "D:\DevEvn\JDK\jdk21\bin\java.exe" set "PATH=D:\DevEvn\JDK\jdk21\bin;%PATH%"
if exist "D:\DevEvn\apache-maven-3.9.15\bin\mvn.cmd" set "PATH=D:\DevEvn\apache-maven-3.9.15\bin;%PATH%"
if exist "D:\DevEvn\nodejs\npm.cmd" set "PATH=D:\DevEvn\nodejs;%PATH%"

echo.
echo ============================================================
echo  RuoYi Restart Script
echo ============================================================
echo.

:: ---- Check prerequisites ------------------------------------
echo [1/7] Checking prerequisites...

where java >nul 2>&1
if errorlevel 1 (
    echo   ERROR: java not found. Install JDK 17+ and add to PATH.
    goto :end
)

where mvn >nul 2>&1
if errorlevel 1 (
    echo   ERROR: mvn not found. Install Maven and add to PATH.
    goto :end
)

where npm >nul 2>&1
if errorlevel 1 (
    echo   ERROR: npm not found. Install Node.js and add to PATH.
    goto :end
)

echo   Java, Maven and npm are available.

:: ---- Stop existing processes --------------------------------
echo [2/7] Stopping existing processes...

call :kill_port %BACKEND_PORT%
call :kill_port %FRONTEND_PORT%
call :kill_port %COLLAB_PORT%

for /f "tokens=2" %%a in ('tasklist /FI "IMAGENAME eq java.exe" /FO LIST 2^>nul ^| findstr /I "PID:"') do (
    wmic process where "ProcessId=%%a" get CommandLine 2>nul | findstr /I "ruoyi-admin.jar" >nul 2>&1
    if not errorlevel 1 (
        echo   Killing RuoYi backend PID: %%a
        taskkill /F /PID %%a >nul 2>&1
    )
)

call :sleep 2

:: ---- Check MySQL / Redis --------------------------------------
echo [3/7] Checking MySQL and Redis...

call :check_port 3306 "MySQL"
if errorlevel 1 (
    echo   Starting MySQL80 service
    net start MySQL80 >nul 2>&1
    if errorlevel 1 (
        echo   WARNING: MySQL is not running - please start MySQL manually
    ) else (
        echo   MySQL80 started
    )
)

call :check_port 6379 "Redis"
if errorlevel 1 (
    echo   Starting Redis service
    net start Redis >nul 2>&1
    if errorlevel 1 (
        echo   WARNING: Redis is not running - please start Redis manually
    ) else (
        echo   Redis started
    )
)

:: ---- Prepare runtime directories ---------------------------
echo [4/7] Preparing runtime directories...

if not exist "%UPLOAD_PATH%" (
    mkdir "%UPLOAD_PATH%" >nul 2>&1
    if exist "%UPLOAD_PATH%" (
        echo   Created upload path: %UPLOAD_PATH%
    ) else (
        echo   WARNING: Failed to create upload path: %UPLOAD_PATH%
    )
) else (
    echo   Upload path exists: %UPLOAD_PATH%
)

:: ---- Build backend if needed --------------------------------
echo [5/7] Preparing backend (port %BACKEND_PORT%)...

if not exist "%SERVER_JAR%" (
    echo   JAR not found, building backend - may take a few minutes
    pushd "%SERVER_DIR%"
    call mvn clean package -DskipTests -f pom.xml
    if errorlevel 1 (
        echo   ERROR: Backend build failed
        popd
        goto :start_front
    )
    popd
)

if not exist "%SERVER_JAR%" (
    echo   ERROR: JAR still not found at %SERVER_JAR%
    goto :start_front
)

set "LOCAL_YML=%SERVER_DIR%\ruoyi-admin\src\main\resources\application-local.yml"
set "BACKEND_JAVA_OPTS=-Duser.timezone=Asia/Shanghai -Xms512m -Xmx1024m"
set "SPRING_BOOT_ARGS="
if exist "%LOCAL_YML%" (
    set "SPRING_BOOT_ARGS=--spring.config.additional-location=file:./ruoyi-admin/src/main/resources/application-local.yml"
    echo   Loaded application-local.yml for DeepSeek API
) else if not defined DEEPSEEK_API_KEY (
    echo   WARNING: No application-local.yml or DEEPSEEK_API_KEY, AI chat will use Mock
)

start "RuoYi-Backend" cmd /k "cd /d %SERVER_DIR% && java !BACKEND_JAVA_OPTS! -jar ruoyi-admin\target\ruoyi-admin.jar !SPRING_BOOT_ARGS!"
echo   Backend starting in new window...

echo   Waiting for backend to be ready...
set BE_READY=0
for /L %%i in (1,1,90) do (
    if !BE_READY! equ 0 (
        call :check_port %BACKEND_PORT%
        if not errorlevel 1 (
            set BE_READY=1
            echo   Backend is ready on port %BACKEND_PORT%
        ) else (
            call :sleep 2
        )
    )
)
if !BE_READY! equ 0 (
    echo   WARNING: Backend did not start within 180 seconds
    echo   Check the RuoYi-Backend window for errors - often MySQL password or database
)

:start_front
:: ---- Start Frontend -----------------------------------------
echo [6/7] Starting frontend (port %FRONTEND_PORT%)...

if not exist "%FRONT_DIR%\package.json" (
    echo   ERROR: Frontend project not found at %FRONT_DIR%
    goto :start_collab
)

if not exist "%FRONT_DIR%\node_modules" (
    echo   node_modules not found, running npm install first
    start "RuoYi-Frontend" cmd /k "cd /d %FRONT_DIR% && npm install --legacy-peer-deps && npm run dev -- --port %FRONTEND_PORT%"
) else (
    start "RuoYi-Frontend" cmd /k "cd /d %FRONT_DIR% && npm run dev -- --port %FRONTEND_PORT%"
)
echo   Frontend starting in new window...

echo   Waiting for frontend dev server...
set FE_READY=0
for /L %%i in (1,1,90) do (
    if !FE_READY! equ 0 (
        call :check_port %FRONTEND_PORT%
        if not errorlevel 1 (
            set FE_READY=1
            echo   Frontend is ready on port %FRONTEND_PORT%
        ) else (
            call :sleep 2
        )
    )
)
if !FE_READY! equ 0 (
    echo   WARNING: Frontend did not start within 180 seconds
    echo   Check the RuoYi-Frontend window for errors
)

:start_collab
:: ---- Start Collab WebSocket server --------------------------
echo [7/7] Starting collab WebSocket server (port %COLLAB_PORT%)...

if exist "%COLLAB_DIR%\package.json" (
    if not exist "%COLLAB_DIR%\node_modules" (
        start "Collab-WS" cmd /k "cd /d %COLLAB_DIR% && npm install && npm start"
    ) else (
        start "Collab-WS" cmd /k "cd /d %COLLAB_DIR% && npm start"
    )
    echo   Collab WebSocket starting in new window
) else (
    echo   Collab server not found, skipped
)

:done
echo.
echo ============================================================
echo  Done. Services run in separate windows (cmd /k keeps logs).
echo  Backend : http://localhost:%BACKEND_PORT%
echo  Frontend: http://localhost:%FRONTEND_PORT%
echo  Collab  : ws://localhost:%COLLAB_PORT%
echo.
echo  Notes:
echo  - Frontend uses port %FRONTEND_PORT% (no admin rights needed).
echo  - If backend fails, verify MySQL database ry-vue and credentials in
echo    server\ruoyi-admin\src\main\resources\application-druid.yml
echo ============================================================
echo.

if !FE_READY! equ 1 (
    start "" "http://localhost:%FRONTEND_PORT%"
)

:end
pause
exit /b 0

:: ---- Helpers ------------------------------------------------

:sleep
set /a "_SEC=%~1"
if not defined _SEC set /a "_SEC=1"
set /a "_PING=_SEC+1"
ping 127.0.0.1 -n !_PING! >nul
exit /b 0

:check_port
set "TARGET_PORT=%~1"
set "PORT_LABEL=%~2"
netstat -ano | findstr ":%TARGET_PORT% " | findstr "LISTENING" >nul 2>&1
if errorlevel 1 exit /b 1
    if defined PORT_LABEL echo   %PORT_LABEL% is already running on port %TARGET_PORT%
exit /b 0

:kill_port
set "TARGET_PORT=%~1"
set "KILLED_PIDS="
for /f "tokens=5" %%a in ('netstat -ano 2^>nul ^| findstr ":%TARGET_PORT% " ^| findstr "LISTENING"') do (
    set "CUR_PID=%%a"
    echo !KILLED_PIDS! | findstr /C:" !CUR_PID! " >nul 2>&1
    if errorlevel 1 (
        echo   Killing process on port %TARGET_PORT%, PID: %%a
        taskkill /F /PID %%a >nul 2>&1
        set "KILLED_PIDS=!KILLED_PIDS! !CUR_PID! "
    )
)
exit /b 0
