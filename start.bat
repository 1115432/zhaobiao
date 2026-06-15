@echo off
setlocal enabledelayedexpansion

REM bid_cost / RuoYi full restart - backend 8081 collab 1234 frontend 8080
REM double-click or run start.bat in project root

cd /d "%~dp0"

set "BASE_DIR=%~dp0"
set "SCRIPTS_DIR=%BASE_DIR%scripts\"
set "BACKEND_PORT=8081"
set "FRONTEND_PORT=8080"
set "COLLAB_PORT=1234"

call "%SCRIPTS_DIR%common.bat" :bootstrap_path

echo.
echo ============================================================
echo  bid_cost / RuoYi restart
echo ============================================================
echo.

echo [1/4] 检查并启动依赖服务 (MySQL / Redis)...
call "%SCRIPTS_DIR%common.bat" :ensure_dependencies
if errorlevel 1 (
    echo   警告: 部分依赖服务未就绪，后端可能启动失败
)

echo [2/4] stop existing services...
call "%SCRIPTS_DIR%common.bat" :stop_all_services %BACKEND_PORT% %FRONTEND_PORT% %COLLAB_PORT% "%BASE_DIR%"
call "%SCRIPTS_DIR%common.bat" :sleep 3

echo [3/4] start backend...
call "%BASE_DIR%start-backend.bat" nopause
set "BE_ERR=!ERRORLEVEL!"
if !BE_ERR! neq 0 (
    echo.
    echo   backend failed, still try frontend
    echo.
)

echo [4/4] start frontend...
call "%BASE_DIR%start-frontend.bat" nopause
set "FE_ERR=!ERRORLEVEL!"
if !FE_ERR! neq 0 (
    echo.
    echo   frontend failed
    echo.
)

echo.
echo ============================================================
echo  services started in separate windows
echo  frontend http://localhost:%FRONTEND_PORT%
echo  backend  http://localhost:%BACKEND_PORT%
echo  collab   ws://localhost:%COLLAB_PORT%
echo.
echo  run start-backend.bat or start-frontend.bat separately if needed
echo  if page keeps loading, wait compile done then press Ctrl+F5
echo ============================================================
echo.

if /I not "%~1"=="nopause" pause
exit /b 0
