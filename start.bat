@echo off
setlocal enabledelayedexpansion

:: ============================================================
:: bid_cost 整体启动脚本
:: 依次启动后端、前端及协同 WebSocket 服务
:: 双击运行，或在项目根目录执行: start.bat
:: ============================================================

cd /d "%~dp0"

set "BASE_DIR=%~dp0"
set "BACKEND_PORT=8081"
set "FRONTEND_PORT=8080"
set "COLLAB_PORT=1234"

echo.
echo ============================================================
echo  bid_cost 项目整体启动
echo ============================================================
echo.

:: ---- 停止已有进程 ----
echo [1/3] 停止已有服务进程...

call :kill_port %BACKEND_PORT%
call :kill_port %FRONTEND_PORT%
call :kill_port %COLLAB_PORT%

for /f "tokens=2" %%a in ('tasklist /FI "IMAGENAME eq java.exe" /FO LIST 2^>nul ^| findstr /I "PID:"') do (
    wmic process where "ProcessId=%%a" get CommandLine 2>nul | findstr /I "ruoyi-admin.jar" >nul 2>&1
    if not errorlevel 1 (
        echo   结束 RuoYi 后端进程 PID: %%a
        taskkill /F /PID %%a >nul 2>&1
    )
)

call :sleep 2

:: ---- 启动后端 ----
echo [2/3] 启动后端服务...
call "%BASE_DIR%start-backend.bat" nopause
if errorlevel 1 (
    echo.
    echo   后端启动失败，仍将继续尝试启动前端
    echo.
)

:: ---- 启动前端 ----
echo [3/3] 启动前端服务...
call "%BASE_DIR%start-frontend.bat" nopause
if errorlevel 1 (
    echo.
    echo   前端启动失败
    echo.
    goto :summary
)

:summary
echo.
echo ============================================================
echo  全部服务已尝试启动（各服务在独立窗口中运行）
echo  前端    : http://localhost:%FRONTEND_PORT%
echo  后端 API: http://localhost:%BACKEND_PORT%
echo  协同 WS : ws://localhost:%COLLAB_PORT%
echo.
echo  单独启动:
echo    start-backend.bat  - 仅后端 + 协同 WebSocket
echo    start-frontend.bat - 仅前端
echo.
echo  若后端启动失败，请检查:
echo    - MySQL 是否运行，数据库 ry-vue 是否存在
echo    - src\server\ruoyi-admin\src\main\resources\application-druid.yml
echo ============================================================
echo.

pause
exit /b 0

:sleep
set /a "_SEC=%~1"
if not defined _SEC set /a "_SEC=1"
set /a "_PING=_SEC+1"
ping 127.0.0.1 -n !_PING! >nul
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
