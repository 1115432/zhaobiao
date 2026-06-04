#!/bin/bash
# ============================================================
# 后端自动部署脚本 - AI智能招投标成本核控综合管理平台
# 用法: bash deploy.sh
# ============================================================

set -e

# ---- 配置区 ----
GIT_REPO="http://Xinn_y:20031020Xxy%3F@182.150.117.139:18080/product/bid_cost.git"
GIT_BRANCH="master"
DEPLOY_DIR="/root/demo/xiaoxinyue/repo"
SERVER_DIR="${DEPLOY_DIR}/server"
JAR_NAME="ruoyi-admin.jar"
JAR_PATH="${SERVER_DIR}/ruoyi-admin/target/${JAR_NAME}"
JAVA17_HOME="/usr/lib/jvm/java-17-openjdk-17.0.1.0.12-2.el8_5.x86_64"
MAVEN_HOME="/opt/maven"
SERVER_PORT=56000
LOG_FILE="${DEPLOY_DIR}/server.log"

# 数据库配置 (部署时自动修改 application-druid.yml)
DB_URL="jdbc:mysql://localhost:3306/bid-cost?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8"
DB_USERNAME="zbgl"
DB_PASSWORD="zbgl"

# ---- 颜色输出 ----
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'
info()  { echo -e "${GREEN}[INFO]${NC} $1"; }
warn()  { echo -e "${YELLOW}[WARN]${NC} $1"; }
error() { echo -e "${RED}[ERROR]${NC} $1"; exit 1; }

# ---- Step 1: 拉取代码 ----
info "Step 1: 拉取代码..."
mkdir -p "${DEPLOY_DIR}"
if [ -d "${DEPLOY_DIR}/.git" ]; then
    cd "${DEPLOY_DIR}"
    info "  代码已存在，执行 git pull..."
    git fetch origin
    git reset --hard "origin/${GIT_BRANCH}"
else
    info "  首次部署，执行 git clone..."
    cd "$(dirname ${DEPLOY_DIR})"
    git clone -b "${GIT_BRANCH}" "${GIT_REPO}" "$(basename ${DEPLOY_DIR})"
fi

cd "${SERVER_DIR}"
info "  当前版本: $(cd ${DEPLOY_DIR} && git log --oneline -1 2>/dev/null || echo 'unknown')"

# ---- Step 2: 修改数据库配置 ----
info "Step 2: 修改数据库配置..."
DRUID_FILE="${SERVER_DIR}/ruoyi-admin/src/main/resources/application-druid.yml"
if [ -f "${DRUID_FILE}" ]; then
    sed -i "s|url: jdbc:mysql://.*|url: ${DB_URL}|" "${DRUID_FILE}"
    sed -i "/master/,/username/s|username: .*|username: ${DB_USERNAME}|" "${DRUID_FILE}"
    sed -i "/master/,/password/s|password: .*|password: ${DB_PASSWORD}|" "${DRUID_FILE}"
    # 修改上传路径为Linux
    APP_FILE="${SERVER_DIR}/ruoyi-admin/src/main/resources/application.yml"
    if [ -f "${APP_FILE}" ]; then
        sed -i "s|profile: .*|profile: /home/ruoyi/uploadPath|" "${APP_FILE}"
    fi
    info "  数据库配置已更新 -> bid-cost / zbgl"
else
    warn "  未找到 application-druid.yml，跳过数据库配置修改"
fi

# ---- Step 3: Maven 构建 ----
info "Step 3: Maven 构建..."
export JAVA_HOME="${JAVA17_HOME}"
export PATH="${JAVA_HOME}/bin:${MAVEN_HOME}/bin:${PATH}"

java -version 2>&1 | head -1
info "  使用 JAVA_HOME=${JAVA_HOME}"

cd "${SERVER_DIR}"
mvn clean package -DskipTests -T 4

if [ ! -f "${JAR_PATH}" ]; then
    error "构建失败: JAR 文件不存在 ${JAR_PATH}"
fi
info "  构建完成: ${JAR_PATH}"

# ---- Step 4: 停止旧服务 ----
info "Step 4: 停止旧服务..."
OLD_PID=$(lsof -ti:${SERVER_PORT} 2>/dev/null || true)
if [ -n "${OLD_PID}" ]; then
    kill -9 ${OLD_PID} 2>/dev/null || true
    info "  已停止旧进程 PID: ${OLD_PID}"
    sleep 2
else
    info "  无旧进程运行"
fi

# ---- Step 5: 启动服务 ----
info "Step 5: 启动后端服务..."
mkdir -p /home/ruoyi/uploadPath

nohup "${JAVA_HOME}/bin/java" -jar \
    -Xms256m -Xmx512m \
    "${JAR_PATH}" \
    > "${LOG_FILE}" 2>&1 &

NEW_PID=$!
info "  后端服务已启动 PID: ${NEW_PID}"

# 等待启动
info "  等待服务启动..."
for i in $(seq 1 30); do
    if curl -s -o /dev/null -w "%{http_code}" "http://localhost:${SERVER_PORT}" 2>/dev/null | grep -qE "200|401|302"; then
        info "  服务启动成功!"
        break
    fi
    if [ $i -eq 30 ]; then
        warn "  服务启动超时，请检查日志: ${LOG_FILE}"
    fi
    sleep 2
done

# ---- 完成 ----
echo ""
info "============================================"
info " 后端部署完成!"
info " 服务端口: ${SERVER_PORT}"
info " 日志文件: ${LOG_FILE}"
info " 停止命令: kill ${NEW_PID}"
info "============================================"
