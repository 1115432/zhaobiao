@echo off
REM ============================================================
REM bid_cost / RuoYi startup helpers
REM Usage: call "scripts\common.bat" :label [args]
REM ============================================================

if /I "%~1"==":bootstrap_path" goto :bootstrap_path
if /I "%~1"==":sleep" goto :sleep
if /I "%~1"==":check_port" goto :check_port
if /I "%~1"==":kill_port" goto :kill_port
if /I "%~1"==":ensure_mysql" goto :ensure_mysql
if /I "%~1"==":ensure_redis" goto :ensure_redis
if /I "%~1"==":ensure_dependencies" goto :ensure_dependencies
if /I "%~1"==":is_frontend_ready" goto :is_frontend_ready
if /I "%~1"==":stop_all_services" goto :stop_all_services
if /I "%~1"==":wait_frontend_ready" goto :wait_frontend_ready
if /I "%~1"==":is_backend_jar_valid" goto :is_backend_jar_valid
exit /b 0

:bootstrap_path
if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"
if defined MAVEN_HOME set "PATH=%MAVEN_HOME%\bin;%PATH%"
if defined NODE_HOME set "PATH=%NODE_HOME%;%PATH%"
if exist "D:\DevEvn\JDK\jdk21\bin\java.exe" set "PATH=D:\DevEvn\JDK\jdk21\bin;%PATH%"
if exist "D:\JDK21\bin\java.exe" set "PATH=D:\JDK21\bin;%PATH%"
if exist "D:\DevEvn\apache-maven-3.9.15\bin\mvn.cmd" set "PATH=D:\DevEvn\apache-maven-3.9.15\bin;%PATH%"
if exist "D:\Maven\apache-maven-3.9.16\apache-maven-3.9.16\bin" set "PATH=D:\Maven\apache-maven-3.9.16\apache-maven-3.9.16\bin;%PATH%"
if exist "D:\DevEvn\nodejs\npm.cmd" set "PATH=D:\DevEvn\nodejs;%PATH%"
if exist "D:\node.js\npm.cmd" set "PATH=D:\node.js;%PATH%"
exit /b 0

:sleep
setlocal
set /a "_SEC=%~2"
if not defined _SEC set /a "_SEC=1"
set /a "_PING=_SEC+1"
ping 127.0.0.1 -n %_PING% >nul
endlocal
exit /b 0

:check_port
set "TARGET_PORT=%~2"
set "PORT_LABEL=%~3"
netstat -ano 2>nul | findstr ":%TARGET_PORT% " | findstr "LISTENING" >nul 2>&1
if errorlevel 1 exit /b 1
if defined PORT_LABEL echo   %PORT_LABEL% port %TARGET_PORT% is listening
exit /b 0

:kill_port
setlocal enabledelayedexpansion
set "TARGET_PORT=%~2"
if not defined TARGET_PORT exit /b 0
if "%TARGET_PORT%"=="0" exit /b 0
for /L %%r in (1,1,3) do (
    powershell -NoProfile -ExecutionPolicy Bypass -Command "$p=%TARGET_PORT%; Get-NetTCPConnection -LocalPort $p -State Listen -ErrorAction SilentlyContinue | Select-Object -ExpandProperty OwningProcess -Unique | ForEach-Object { Write-Host ('  free port ' + $p + ' kill PID ' + $_); Stop-Process -Id $_ -Force -ErrorAction SilentlyContinue; taskkill /F /T /PID $_ >$null 2>&1 }"
    call "%~dp0common.bat" :sleep 1
    netstat -ano 2>nul | findstr ":%TARGET_PORT% " | findstr "LISTENING" >nul 2>&1
    if errorlevel 1 (
        endlocal & exit /b 0
    )
)
endlocal
exit /b 0

:ensure_mysql
setlocal
set "MYSQL_PORT=%~2"
if not defined MYSQL_PORT set "MYSQL_PORT=3306"
call "%~dp0common.bat" :check_port %MYSQL_PORT% "MySQL"
if not errorlevel 1 (
    endlocal & exit /b 0
)
echo   MySQL 未运行，正在尝试启动...
for %%S in (MySQL80 MySQL MariaDB) do (
    net start %%S >nul 2>&1
    if not errorlevel 1 (
        echo   已启动 Windows 服务: %%S
        goto :ensure_mysql_wait
    )
)
echo   警告: 未能自动启动 MySQL，请手动启动服务 MySQL80
endlocal & exit /b 1
:ensure_mysql_wait
call "%~dp0common.bat" :sleep 3
call "%~dp0common.bat" :check_port %MYSQL_PORT% "MySQL"
if errorlevel 1 (
    echo   警告: MySQL 端口 %MYSQL_PORT% 仍未就绪
    endlocal & exit /b 1
)
endlocal & exit /b 0

:ensure_redis
setlocal enabledelayedexpansion
set "REDIS_PORT=%~2"
if not defined REDIS_PORT set "REDIS_PORT=6379"
call "%~dp0common.bat" :check_port %REDIS_PORT% "Redis"
if not errorlevel 1 (
    endlocal & exit /b 0
)
echo   Redis 未运行，正在尝试启动...
for %%S in (Redis Memurai) do (
    net start %%S >nul 2>&1
    if not errorlevel 1 (
        echo   已启动 Windows 服务: %%S
        goto :ensure_redis_wait
    )
)
set "REDIS_EXE="
if defined REDIS_SERVER_PATH if exist "%REDIS_SERVER_PATH%" set "REDIS_EXE=%REDIS_SERVER_PATH%"
if not defined REDIS_EXE if exist "C:\Redis\redis-server.exe" set "REDIS_EXE=C:\Redis\redis-server.exe"
if not defined REDIS_EXE if exist "D:\Redis\redis-server.exe" set "REDIS_EXE=D:\Redis\redis-server.exe"
if not defined REDIS_EXE (
    for /f "delims=" %%F in ('where redis-server 2^>nul') do (
        if not defined REDIS_EXE set "REDIS_EXE=%%F"
    )
)
if defined REDIS_EXE (
    echo   正在启动 Redis 进程: !REDIS_EXE!
    start "Redis" /MIN "!REDIS_EXE!"
    goto :ensure_redis_wait
)
echo   警告: 未找到 Redis，请安装 Redis 或设置 REDIS_SERVER_PATH 环境变量
endlocal & exit /b 1
:ensure_redis_wait
call "%~dp0common.bat" :sleep 2
for /L %%i in (1,1,15) do (
    call "%~dp0common.bat" :check_port %REDIS_PORT% "Redis"
    if not errorlevel 1 (
        endlocal & exit /b 0
    )
    call "%~dp0common.bat" :sleep 1
)
echo   警告: Redis 端口 %REDIS_PORT% 在 15 秒内未就绪
endlocal & exit /b 1

:ensure_dependencies
call "%~dp0common.bat" :ensure_mysql %~2
set "MYSQL_ERR=%ERRORLEVEL%"
call "%~dp0common.bat" :ensure_redis %~3
set "REDIS_ERR=%ERRORLEVEL%"
if %MYSQL_ERR% neq 0 exit /b 1
if %REDIS_ERR% neq 0 exit /b 1
exit /b 0

:is_frontend_ready
setlocal
set "IFR_PORT=%~2"
if not defined IFR_PORT set "IFR_PORT=8080"
call "%~dp0common.bat" :check_port %IFR_PORT%
if errorlevel 1 (
    endlocal & exit /b 1
)
powershell -NoProfile -ExecutionPolicy Bypass -Command "try { $a=Invoke-WebRequest -Uri 'http://localhost:%IFR_PORT%/static/js/app.js' -UseBasicParsing -TimeoutSec 10; $v=Invoke-WebRequest -Uri 'http://localhost:%IFR_PORT%/static/js/chunk-vendors.js' -UseBasicParsing -TimeoutSec 10; if ($a.StatusCode -eq 200 -and $v.StatusCode -eq 200 -and $a.Content.Length -gt 5000 -and $v.Content.Length -gt 5000) { exit 0 } else { exit 1 } } catch { exit 1 }"
endlocal & exit /b %ERRORLEVEL%

:stop_all_services
setlocal enabledelayedexpansion
set "SVC_BACKEND_PORT=%~2"
set "SVC_FRONTEND_PORT=%~3"
set "SVC_COLLAB_PORT=%~4"
set "SVC_PROJECT_DIR=%~5"
if not defined SVC_BACKEND_PORT set "SVC_BACKEND_PORT=8081"
if not defined SVC_FRONTEND_PORT set "SVC_FRONTEND_PORT=8080"
if not defined SVC_COLLAB_PORT set "SVC_COLLAB_PORT=1234"

echo   close service windows...
for %%T in ("bid_cost-Backend" "bid_cost-Frontend" "bid_cost-Collab-WS" "RuoYi-Backend" "RuoYi-Frontend" "Collab-WS") do (
    taskkill /FI "WINDOWTITLE eq %%~T" /F >nul 2>&1
    taskkill /FI "WINDOWTITLE eq %%~T *" /F >nul 2>&1
)

if defined SVC_PROJECT_DIR (
    echo   kill project node processes...
    powershell -NoProfile -ExecutionPolicy Bypass -Command "$base='%SVC_PROJECT_DIR%'; Get-CimInstance Win32_Process -Filter \"Name='node.exe'\" -ErrorAction SilentlyContinue | Where-Object { $_.CommandLine -and ($_.CommandLine -like ('*' + $base + '*') -or $_.CommandLine -like '*vue-cli-service*' -or $_.CommandLine -like '*collab-ws-server*') } | ForEach-Object { Write-Host ('  kill Node PID ' + $_.ProcessId); Stop-Process -Id $_.ProcessId -Force -ErrorAction SilentlyContinue }"
)

echo   kill ruoyi java processes...
powershell -NoProfile -ExecutionPolicy Bypass -Command "Get-CimInstance Win32_Process -Filter \"Name='java.exe'\" -ErrorAction SilentlyContinue | Where-Object { $_.CommandLine -and ($_.CommandLine -like '*ruoyi-admin.jar*' -or $_.CommandLine -like '*ruoyi-admin\target*') } | ForEach-Object { Write-Host ('  kill RuoYi Java PID ' + $_.ProcessId); Stop-Process -Id $_.ProcessId -Force -ErrorAction SilentlyContinue }"

echo   free ports %SVC_BACKEND_PORT% %SVC_FRONTEND_PORT% %SVC_COLLAB_PORT% ...
call "%~dp0common.bat" :kill_port %SVC_BACKEND_PORT%
call "%~dp0common.bat" :kill_port %SVC_FRONTEND_PORT%
call "%~dp0common.bat" :kill_port %SVC_COLLAB_PORT%

for %%P in (%SVC_BACKEND_PORT% %SVC_FRONTEND_PORT% %SVC_COLLAB_PORT%) do (
    if not "%%P"=="0" (
        netstat -ano 2>nul | findstr ":%%P " | findstr "LISTENING" >nul 2>&1
        if not errorlevel 1 (
            echo   WARNING: port %%P still in use, may need admin rights
        )
    )
)

endlocal
exit /b 0

:wait_frontend_ready
setlocal enabledelayedexpansion
set "WFR_PORT=%~2"
if not defined WFR_PORT set "WFR_PORT=8080"
set "WFR_READY=0"
echo   wait frontend compile on port !WFR_PORT!...
for /L %%i in (1,1,120) do (
    if !WFR_READY! equ 0 (
        call "%~dp0common.bat" :check_port !WFR_PORT!
        if not errorlevel 1 (
            powershell -NoProfile -ExecutionPolicy Bypass -Command "try { $a=Invoke-WebRequest -Uri 'http://localhost:%WFR_PORT%/static/js/app.js' -UseBasicParsing -TimeoutSec 10; $v=Invoke-WebRequest -Uri 'http://localhost:%WFR_PORT%/static/js/chunk-vendors.js' -UseBasicParsing -TimeoutSec 10; if ($a.StatusCode -eq 200 -and $v.StatusCode -eq 200 -and $a.Content.Length -gt 5000 -and $v.Content.Length -gt 5000) { exit 0 } else { exit 1 } } catch { exit 1 }"
            if not errorlevel 1 (
                set "WFR_READY=1"
                echo   frontend ready: http://localhost:!WFR_PORT!
            ) else (
                call "%~dp0common.bat" :sleep 2
            )
        ) else (
            call "%~dp0common.bat" :sleep 2
        )
    )
)
if !WFR_READY! equ 0 (
    echo   WARNING: frontend not ready in 240s, check bid_cost-Frontend window
    endlocal & exit /b 1
)
endlocal & exit /b 0

:is_backend_jar_valid
set "JAR_FILE=%~2"
if not exist "%JAR_FILE%" exit /b 1
for %%F in ("%JAR_FILE%") do set "JAR_SIZE=%%~zF"
if %JAR_SIZE% LSS 50000000 exit /b 1
set "JAR_MANIFEST_DIR=%TEMP%\ruoyi_jar_check_%RANDOM%"
mkdir "%JAR_MANIFEST_DIR%" >nul 2>&1
pushd "%JAR_MANIFEST_DIR%"
jar xf "%JAR_FILE%" META-INF/MANIFEST.MF >nul 2>&1
findstr /C:"Start-Class" META-INF\MANIFEST.MF >nul 2>&1
set "JAR_VALID=%ERRORLEVEL%"
popd
rd /s /q "%JAR_MANIFEST_DIR%" >nul 2>&1
if %JAR_VALID% neq 0 exit /b 1
exit /b 0
