#!/bin/bash
# ============================================================
# 前端自动部署脚本 - AI智能招投标成本核控综合管理平台
# 用法: bash deploy.sh
# ============================================================

set -e

# ---- 配置区 ----
GIT_REPO="http://Xinn_y:20031020Xxy%3F@182.150.117.139:18080/product/bid_cost.git"
GIT_BRANCH="master"
DEPLOY_DIR="/root/demo/xiaoxinyue/repo"
FRONT_DIR="${DEPLOY_DIR}/front"
DIST_DIR="${FRONT_DIR}/dist"
NGINX_CONF="/etc/nginx/conf.d/bid-cost.conf"
NGINX_PORT=51000
BACKEND_PORT=56000
NODE_VERSION="22"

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

cd "${FRONT_DIR}"
info "  当前版本: $(cd ${DEPLOY_DIR} && git log --oneline -1 2>/dev/null || echo 'unknown')"

# ---- Step 2: 安装依赖 ----
info "Step 2: 安装 npm 依赖..."
if [ ! -d "node_modules" ]; then
    npm install --legacy-peer-deps
else
    info "  node_modules 已存在，跳过安装 (如需更新请手动删除 node_modules)"
fi

# ---- Step 3: 构建生产包 ----
info "Step 3: 构建生产包..."
npm run build:prod

if [ ! -d "${DIST_DIR}" ]; then
    error "构建失败: dist 目录不存在"
fi
info "  构建完成: ${DIST_DIR}"

# ---- Step 4: 配置 Nginx ----
info "Step 4: 配置 Nginx..."
cat > "${NGINX_CONF}" << EOF
server {
    listen       ${NGINX_PORT};
    server_name  _;

    location / {
        root   ${DIST_DIR};
        index  index.html index.htm;
        try_files \$uri \$uri/ /index.html;
    }

    location /prod-api/ {
        proxy_set_header Host \$http_host;
        proxy_set_header X-Real-IP \$remote_addr;
        proxy_set_header REMOTE-HOST \$remote_addr;
        proxy_set_header X-Forwarded-For \$proxy_add_x_forwarded_for;
        proxy_pass http://127.0.0.1:${BACKEND_PORT}/;
    }

    location /prod-api/websocket {
        proxy_pass http://127.0.0.1:${BACKEND_PORT}/websocket;
        proxy_http_version 1.1;
        proxy_set_header Upgrade \$http_upgrade;
        proxy_set_header Connection "upgrade";
        proxy_set_header X-Forwarded-For \$proxy_add_x_forwarded_for;
        proxy_read_timeout 86400;
    }
}
EOF
info "  Nginx 配置已写入: ${NGINX_CONF}"

# ---- Step 5: 重启 Nginx ----
info "Step 5: 重启 Nginx..."
nginx -t && nginx -s reload
info "  Nginx 已重启"

# ---- 完成 ----
echo ""
info "============================================"
info " 前端部署完成!"
info " 访问地址: http://$(hostname -I | awk '{print $1}'):${NGINX_PORT}"
info "============================================"
