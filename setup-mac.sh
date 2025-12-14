#!/bin/bash

# Mac 上快速设置 Gitea 环境的脚本

set -e

echo "=========================================="
echo "Mac Gitea 环境快速设置"
echo "=========================================="
echo ""

# 颜色定义
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# 1. 检查 Docker
echo -e "${YELLOW}[1/5] 检查 Docker...${NC}"
if ! command -v docker &> /dev/null; then
    echo -e "${RED}错误: Docker 未安装！${NC}"
    echo "请访问 https://www.docker.com/products/docker-desktop/ 下载并安装 Docker Desktop"
    exit 1
fi

if ! docker info &> /dev/null; then
    echo -e "${RED}错误: Docker 未运行！${NC}"
    echo "请启动 Docker Desktop 应用程序"
    exit 1
fi

echo -e "${GREEN}✓ Docker 已安装并运行${NC}"
docker --version
docker compose version
echo ""

# 2. 检查 .env 文件
echo -e "${YELLOW}[2/5] 检查配置文件...${NC}"
if [ ! -f .env ]; then
    if [ -f .env.example ]; then
        echo -e "${YELLOW}.env 文件不存在，从 .env.example 创建...${NC}"
        cp .env.example .env
        echo -e "${GREEN}✓ .env 文件已创建${NC}"
        echo -e "${YELLOW}⚠️  请编辑 .env 文件，设置强密码！${NC}"
        echo "   运行: code .env 或 nano .env"
    else
        echo -e "${RED}错误: .env.example 文件不存在！${NC}"
        exit 1
    fi
else
    echo -e "${GREEN}✓ .env 文件已存在${NC}"
fi
echo ""

# 3. 检查端口占用
echo -e "${YELLOW}[3/5] 检查端口占用...${NC}"
source .env 2>/dev/null || true
PORT=${GITEA_HTTP_PORT:-3000}
SSH_PORT=${GITEA_SSH_PORT:-2222}

if lsof -Pi :$PORT -sTCP:LISTEN -t >/dev/null 2>&1; then
    echo -e "${YELLOW}警告: 端口 $PORT 已被占用${NC}"
    lsof -i :$PORT
    echo -e "${YELLOW}如果 Gitea 已经在运行，这是正常的${NC}"
else
    echo -e "${GREEN}✓ 端口 $PORT 可用${NC}"
fi

if lsof -Pi :$SSH_PORT -sTCP:LISTEN -t >/dev/null 2>&1; then
    echo -e "${YELLOW}警告: 端口 $SSH_PORT 已被占用${NC}"
else
    echo -e "${GREEN}✓ 端口 $SSH_PORT 可用${NC}"
fi
echo ""

# 4. 启动服务
echo -e "${YELLOW}[4/5] 启动 Gitea 服务...${NC}"
read -p "是否现在启动服务？(y/N): " -n 1 -r
echo
if [[ $REPLY =~ ^[Yy]$ ]]; then
    docker compose up -d
    echo -e "${GREEN}✓ 服务启动中...${NC}"
    echo ""
    echo -e "${YELLOW}等待服务启动（60秒）...${NC}"
    sleep 60
    
    # 检查服务状态
    if docker compose ps | grep -q "Up"; then
        echo -e "${GREEN}✓ 服务已启动${NC}"
    else
        echo -e "${RED}✗ 服务启动可能有问题，请检查日志${NC}"
        echo "运行: docker compose logs"
    fi
else
    echo -e "${YELLOW}跳过启动，稍后运行: docker compose up -d${NC}"
fi
echo ""

# 5. 显示访问信息
echo -e "${YELLOW}[5/5] 访问信息${NC}"
echo "=========================================="
source .env 2>/dev/null || true
PORT=${GITEA_HTTP_PORT:-3000}
ROOT_URL=${GITEA_ROOT_URL:-http://localhost:3000/}

echo -e "${GREEN}访问地址:${NC} $ROOT_URL"
echo ""
echo -e "${YELLOW}下一步:${NC}"
echo "1. 在浏览器中打开 $ROOT_URL"
echo "2. 完成安装向导"
echo "3. 确保 'Disable Self-Registration' 选项未选中"
echo ""
echo -e "${YELLOW}常用命令:${NC}"
echo "  查看日志: docker compose logs -f gitea"
echo "  查看状态: docker compose ps"
echo "  停止服务: docker compose down"
echo "  重启服务: docker compose restart"
echo ""

