@echo off
setlocal enabledelayedexpansion

:: ============================================================
:: bid_cost 前端启动脚本
:: 启动 Vue 开发服务器 (默认端口 8080)
:: 双击运行，或在项目根目录执行: start-frontend.bat
:: ============================================================

cd /d "%~dp0"

set "BASE_DIR=%~dp0"
set "SCRIPTS_DIR=%BASE_DIR%scripts\"
set "FRONT_DIR=%BASE_DIR%src\front"
set "FRONTEND_PORT=8080"

call "%SCRIPTS_DIR%common.bat" :bootstrap_path

echo.
echo ============================================================
echo  bid_cost 前端启动
echo ============================================================
echo.

echo [1/3] 检查 Node.js...

where npm >nul 2>&1
if errorlevel 1 (
    echo   错误: 未找到 npm，请安装 Node.js 并配置 PATH 或 NODE_HOME
    goto :fail
)

echo   npm 可用

echo [2/3] 检查前端工程...

if not exist "%FRONT_DIR%\package.json" (
    echo   错误: 未找到前端项目: %FRONT_DIR%
    goto :fail
)

echo   前端目录: %FRONT_DIR%

call "%SCRIPTS_DIR%common.bat" :is_frontend_ready %FRONTEND_PORT%
if not errorlevel 1 (
    echo   前端已在运行: http://localhost:%FRONTEND_PORT%
    echo.
    echo ============================================================
    echo  前端启动完成 (复用已有实例))
    echo  访问地址: http://localhost:%FRONTEND_PORT%
    echo  后端代理: http://localhost:8081
    echo ============================================================
    echo.
    if /I not "%~1"=="nopause" (
        start "" "http://localhost:%FRONTEND_PORT%"
        pause
    )
    exit /b 0
)

taskkill /FI "WINDOWTITLE eq bid_cost-Frontend*" /F /T >nul 2>&1
taskkill /FI "WINDOWTITLE eq RuoYi-Frontend*" /F /T >nul 2>&1
call "%SCRIPTS_DIR%common.bat" :kill_port %FRONTEND_PORT%
call "%SCRIPTS_DIR%common.bat" :sleep 2

netstat -ano 2>nul | findstr ":%FRONTEND_PORT% " | findstr "LISTENING" >nul 2>&1
if not errorlevel 1 (
    echo   警告: 端口 %FRONTEND_PORT% 仍被占用，再次尝试释放...
    call "%SCRIPTS_DIR%common.bat" :kill_port %FRONTEND_PORT%
    call "%SCRIPTS_DIR%common.bat" :sleep 2
    netstat -ano 2>nul | findstr ":%FRONTEND_PORT% " | findstr "LISTENING" >nul 2>&1
    if not errorlevel 1 (
        echo   错误: 端口 %FRONTEND_PORT% 无法释放，请手动结束占用进程或以管理员运行
        goto :fail
    )
)

echo [3/3] 启动前端开发服务器 (端口 %FRONTEND_PORT%)...

if not exist "%FRONT_DIR%\node_modules" (
    echo   未找到 node_modules，将先执行 npm install
    start "bid_cost-Frontend" cmd /k "cd /d %FRONT_DIR% && npm install --legacy-peer-deps && npm run dev -- --port %FRONTEND_PORT%"
) else (
    start "bid_cost-Frontend" cmd /k "cd /d %FRONT_DIR% && npm run dev -- --port %FRONTEND_PORT%"
)

echo   前端已在新窗口启动

echo   等待前端编译完成...
call "%SCRIPTS_DIR%common.bat" :wait_frontend_ready %FRONTEND_PORT%
set FE_READY=0
if not errorlevel 1 set FE_READY=1
if !FE_READY! equ 0 (
    echo   警告: 前端未在预期时间内编译完成，请查看 bid_cost-Frontend 窗口日志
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

:fail
echo.
if /I "%~1"=="nopause" exit /b 1
pause
exit /b 1

:end
if /I "%~1"=="nopause" exit /b 0
pause
exit /b 0
