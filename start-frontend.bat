@echo off
setlocal enabledelayedexpansion

:: ============================================================
:: bid_cost 前端启动脚本
:: 启动 Vue 开发服务器 (默认端口 8080)
:: 双击运行，或在项目根目录执行: start-frontend.bat
:: ============================================================

cd /d "%~dp0"

set "BASE_DIR=%~dp0"
set "FRONT_DIR=%BASE_DIR%src\front"
set "FRONTEND_PORT=8080"

call :bootstrap_path

echo.
echo ============================================================
echo  bid_cost 前端启动
echo ============================================================
echo.

:: ---- 检查依赖工具 ----
echo [1/3] 检查 Node.js...

where npm >nul 2>&1
if errorlevel 1 (
    echo   错误: 未找到 npm，请安装 Node.js 并配置 PATH 或 NODE_HOME
    goto :fail
)

echo   npm 可用

:: ---- 检查前端项目 ----
echo [2/3] 检查前端工程...

if not exist "%FRONT_DIR%\package.json" (
    echo   错误: 未找到前端项目: %FRONT_DIR%
    goto :fail
)

echo   前端目录: %FRONT_DIR%

call :kill_port %FRONTEND_PORT%

:: ---- 启动前端 ----
echo [3/3] 启动前端开发服务器 (端口 %FRONTEND_PORT%)...

if not exist "%FRONT_DIR%\node_modules" (
    echo   未找到 node_modules，将先执行 npm install
    start "bid_cost-Frontend" cmd /k "cd /d %FRONT_DIR% && npm install --legacy-peer-deps && npm run dev -- --port %FRONTEND_PORT%"
) else (
    start "bid_cost-Frontend" cmd /k "cd /d %FRONT_DIR% && npm run dev -- --port %FRONTEND_PORT%"
)

echo   前端已在新窗口启动

echo   等待前端就绪...
set FE_READY=0
for /L %%i in (1,1,90) do (
    if !FE_READY! equ 0 (
        call :check_port %FRONTEND_PORT%
        if not errorlevel 1 (
            set FE_READY=1
            echo   前端已就绪: http://localhost:%FRONTEND_PORT%
        ) else (
            call :sleep 2
        )
    )
)
if !FE_READY! equ 0 (
    echo   警告: 前端 180 秒内未就绪，请查看 bid_cost-Frontend 窗口日志
)

echo.
echo ============================================================
echo  前端启动完成
echo  访问地址: http://localhost:%FRONTEND_PORT%
echo  后端代理: http://localhost:8081
echo ============================================================
echo.

if !FE_READY! equ 1 (
    start "" "http://localhost:%FRONTEND_PORT%"
)

goto :end

:bootstrap_path
if defined NODE_HOME set "PATH=%NODE_HOME%;%PATH%"
exit /b 0

:sleep
set /a "_SEC=%~1"
if not defined _SEC set /a "_SEC=1"
set /a "_PING=_SEC+1"
ping 127.0.0.1 -n !_PING! >nul
exit /b 0

:check_port
set "TARGET_PORT=%~1"
netstat -ano | findstr ":%TARGET_PORT% " | findstr "LISTENING" >nul 2>&1
if errorlevel 1 exit /b 1
exit /b 0

:kill_port
set "TARGET_PORT=%~1"
set "KILLED_PIDS="
for /f "tokens=5" %%a in ('netstat -ano 2^>nul ^| findstr ":%TARGET_PORT% " ^| findstr "LISTENING"') do (
    set "CUR_PID=%%a"
    echo !KILLED_PIDS! | findstr /C:" !CUR_PID! " >nul 2>&1
    if errorlevel 1 (
        echo   释放端口 %TARGET_PORT%，结束 PID: %%a
        taskkill /F /PID %%a >nul 2>&1
        set "KILLED_PIDS=!KILLED_PIDS! !CUR_PID! "
    )
)
exit /b 0

:fail
echo.
if /I "%~1"=="nopause" exit /b 1
pause
exit /b 1

:end
if /I "%~1"=="nopause" exit /b 0
pause
exit /b 0
