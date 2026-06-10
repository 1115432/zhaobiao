@echo off
setlocal enabledelayedexpansion

:: ============================================================
:: bid_cost 后端启动脚本
:: 启动 RuoYi 后端 (8081) 与协同编辑 WebSocket (1234)
:: 双击运行，或在项目根目录执行: start-backend.bat
:: ============================================================

cd /d "%~dp0"

set "BASE_DIR=%~dp0"
set "SERVER_DIR=%BASE_DIR%src\server"
set "COLLAB_DIR=%SERVER_DIR%\collab-ws-server"
set "SERVER_JAR=%SERVER_DIR%\ruoyi-admin\target\ruoyi-admin.jar"
set "BACKEND_PORT=8081"
set "COLLAB_PORT=1234"
set "UPLOAD_PATH=D:\ruoyi\uploadPath"
:: RAG 远程服务（Ollama / Milvus 不在本机时在此修改）
set "MILVUS_HOST=182.150.117.139"
set "MILVUS_PORT=19530"
set "OLLAMA_BASE_URL=http://182.150.117.139:11434"

call :bootstrap_path

echo.
echo ============================================================
echo  bid_cost 后端启动
echo ============================================================
echo.

:: ---- 检查依赖工具 ----
echo [1/5] 检查 Java 与 Maven...

where java >nul 2>&1
if errorlevel 1 (
    echo   错误: 未找到 java，请安装 JDK 17+ 并配置 PATH 或 JAVA_HOME
    goto :fail
)

where mvn >nul 2>&1
if errorlevel 1 (
    echo   错误: 未找到 mvn，请安装 Maven 并配置 PATH 或 MAVEN_HOME
    goto :fail
)

where npm >nul 2>&1
if errorlevel 1 (
    echo   错误: 未找到 npm，协同 WebSocket 服务需要 Node.js
    goto :fail
)

echo   Java、Maven、npm 可用

:: ---- 检查 MySQL / Redis ----
echo [2/5] 检查 MySQL 与 Redis...

call :check_port 3306 "MySQL"
if errorlevel 1 (
    echo   正在尝试启动 MySQL80 服务...
    net start MySQL80 >nul 2>&1
    if errorlevel 1 (
        echo   警告: MySQL 未运行，请手动启动后再试
    ) else (
        echo   MySQL80 已启动
    )
)

call :check_port 6379 "Redis"
if errorlevel 1 (
    echo   正在尝试启动 Redis 服务...
    net start Redis >nul 2>&1
    if errorlevel 1 (
        echo   警告: Redis 未运行，请手动启动后再试
    ) else (
        echo   Redis 已启动
    )
)

:: ---- 准备上传目录 ----
echo [3/5] 准备运行时目录...

if not exist "%UPLOAD_PATH%" (
    mkdir "%UPLOAD_PATH%" >nul 2>&1
    if exist "%UPLOAD_PATH%" (
        echo   已创建上传目录: %UPLOAD_PATH%
    ) else (
        echo   警告: 无法创建上传目录: %UPLOAD_PATH%
    )
) else (
    echo   上传目录已存在: %UPLOAD_PATH%
)

:: ---- 构建后端 JAR ----
echo [4/5] 准备后端 JAR (端口 %BACKEND_PORT%)...

if not exist "%SERVER_JAR%" (
    echo   未找到 JAR，正在编译后端（首次可能需要数分钟）...
    pushd "%SERVER_DIR%"
    call mvn clean package -DskipTests -f pom.xml
    if errorlevel 1 (
        echo   错误: 后端编译失败
        popd
        goto :fail
    )
    popd
)

if not exist "%SERVER_JAR%" (
    echo   错误: JAR 不存在: %SERVER_JAR%
    goto :fail
)

call :kill_port %BACKEND_PORT%
call :kill_port %COLLAB_PORT%

set "LOCAL_YML=%SERVER_DIR%\ruoyi-admin\src\main\resources\application-local.yml"
set "BACKEND_JAVA_OPTS=-Duser.timezone=Asia/Shanghai -Xms512m -Xmx1024m"
set "SPRING_BOOT_ARGS="
if exist "%LOCAL_YML%" (
    set "SPRING_BOOT_ARGS=--spring.config.additional-location=file:./ruoyi-admin/src/main/resources/application-local.yml"
    echo   已加载 application-local.yml，AI 对话将调用 DeepSeek 真实 API
) else if not defined DEEPSEEK_API_KEY (
    echo   警告: 未找到 application-local.yml 且未设置 DEEPSEEK_API_KEY，AI 对话将使用 Mock
)

start "bid_cost-Backend" cmd /k "cd /d %SERVER_DIR% && set MILVUS_HOST=%MILVUS_HOST% && set MILVUS_PORT=%MILVUS_PORT% && set OLLAMA_BASE_URL=%OLLAMA_BASE_URL% && set DEEPSEEK_API_KEY=%DEEPSEEK_API_KEY% && java !BACKEND_JAVA_OPTS! -jar ruoyi-admin\target\ruoyi-admin.jar !SPRING_BOOT_ARGS!"
echo   后端已在新窗口启动

echo   等待后端就绪...
set BE_READY=0
for /L %%i in (1,1,90) do (
    if !BE_READY! equ 0 (
        call :check_port %BACKEND_PORT%
        if not errorlevel 1 (
            set BE_READY=1
            echo   后端已就绪: http://localhost:%BACKEND_PORT%
        ) else (
            call :sleep 2
        )
    )
)
if !BE_READY! equ 0 (
    echo   警告: 后端 180 秒内未就绪，请查看 bid_cost-Backend 窗口日志
    echo   常见原因: MySQL 未启动、数据库 ry-vue 不存在、账号密码不匹配
    echo   配置文件: src\server\ruoyi-admin\src\main\resources\application-druid.yml
)

:: ---- 启动协同 WebSocket ----
echo [5/5] 启动协同 WebSocket (端口 %COLLAB_PORT%)...

if exist "%COLLAB_DIR%\package.json" (
    if not exist "%COLLAB_DIR%\node_modules" (
        start "bid_cost-Collab-WS" cmd /k "cd /d %COLLAB_DIR% && npm install && npm start"
    ) else (
        start "bid_cost-Collab-WS" cmd /k "cd /d %COLLAB_DIR% && npm start"
    )
    echo   协同 WebSocket 已在新窗口启动: ws://localhost:%COLLAB_PORT%
) else (
    echo   未找到协同服务，已跳过
)

echo.
echo ============================================================
echo  后端启动完成
echo  API     : http://localhost:%BACKEND_PORT%
echo  Collab  : ws://localhost:%COLLAB_PORT%
echo ============================================================
echo.
goto :end

:bootstrap_path
if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"
if defined MAVEN_HOME set "PATH=%MAVEN_HOME%\bin;%PATH%"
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
set "PORT_LABEL=%~2"
netstat -ano | findstr ":%TARGET_PORT% " | findstr "LISTENING" >nul 2>&1
if errorlevel 1 exit /b 1
if defined PORT_LABEL echo   %PORT_LABEL% 已在端口 %TARGET_PORT% 运行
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
