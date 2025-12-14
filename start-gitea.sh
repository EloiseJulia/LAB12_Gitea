#!/bin/bash

# Lab 12 Gitea 快速启动脚本
# 用于在虚拟机中启动 Docker 和 Gitea 服务

set -e

echo "=========================================="
echo "Lab 12 Gitea 启动脚本"
echo "=========================================="
echo ""

# 颜色定义
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# 1. 检查 Docker
echo -e "${YELLOW}[1/6] 检查 Docker 服务...${NC}"
if ! command -v docker &> /dev/null; then
    echo -e "${RED}错误: Docker 未安装！${NC}"
    exit 1
fi

if ! docker info &> /dev/null; then
    echo -e "${YELLOW}Docker 服务未运行，尝试启动...${NC}"
    if command -v systemctl &> /dev/null; then
        sudo systemctl start docker
        echo -e "${GREEN}Docker 服务已启动${NC}"
    else
        echo -e "${RED}无法自动启动 Docker，请手动启动${NC}"
        exit 1
    fi
else
    echo -e "${GREEN}Docker 服务运行正常${NC}"
fi

# 2. 检查 docker compose
echo -e "${YELLOW}[2/6] 检查 docker compose...${NC}"
if ! docker compose version &> /dev/null; then
    echo -e "${RED}错误: docker compose 不可用！${NC}"
    exit 1
fi
echo -e "${GREEN}docker compose 可用${NC}"

# 3. 检查 .env 文件
echo -e "${YELLOW}[3/6] 检查配置文件...${NC}"
if [ ! -f .env ]; then
    if [ -f .env.example ]; then
        echo -e "${YELLOW}.env 文件不存在，从 .env.example 复制...${NC}"
        cp .env.example .env
        echo -e "${GREEN}.env 文件已创建，请检查配置${NC}"
    else
        echo -e "${RED}错误: .env 和 .env.example 都不存在！${NC}"
        exit 1
    fi
else
    echo -e "${GREEN}.env 文件存在${NC}"
fi

# 4. 检查端口占用
echo -e "${YELLOW}[4/6] 检查端口占用...${NC}"
source .env 2>/dev/null || true
PORT=${GITEA_HTTP_PORT:-3000}
if lsof -Pi :$PORT -sTCP:LISTEN -t >/dev/null 2>&1 || netstat -tuln 2>/dev/null | grep -q ":$PORT "; then
    echo -e "${YELLOW}警告: 端口 $PORT 已被占用${NC}"
    echo -e "${YELLOW}如果 Gitea 已经在运行，这是正常的${NC}"
else
    echo -e "${GREEN}端口 $PORT 可用${NC}"
fi

# 5. 启动 Gitea 服务
echo -e "${YELLOW}[5/6] 启动 Gitea 服务...${NC}"
if command -v make &> /dev/null && [ -f Makefile ]; then
    make up
else
    docker compose up -d
fi

# 等待服务启动
echo -e "${YELLOW}等待服务启动（10秒）...${NC}"
sleep 10

# 6. 检查服务状态
echo -e "${YELLOW}[6/6] 检查服务状态...${NC}"
if docker compose ps | grep -q "Up"; then
    echo -e "${GREEN}✓ Gitea 服务已启动${NC}"
else
    echo -e "${RED}✗ 服务启动可能有问题，请检查日志${NC}"
    echo "运行 'docker compose logs' 查看日志"
    exit 1
fi

# 7. 跳过管理员创建（使用默认设置，允许用户注册）
echo ""
echo -e "${YELLOW}注意: 未创建管理员账号，请在安装向导中配置${NC}"

# 显示访问信息
echo ""
echo "=========================================="
echo -e "${GREEN}✓ 启动完成！${NC}"
echo "=========================================="
echo ""
source .env 2>/dev/null || true
PORT=${GITEA_HTTP_PORT:-3000}
ROOT_URL=${GITEA_ROOT_URL:-http://localhost:3000/}

echo "访问地址: $ROOT_URL"
echo "请在安装向导中完成配置，用户注册已启用"
echo ""
echo "查看日志: docker compose logs -f gitea"
echo "查看状态: docker compose ps"
echo "停止服务: docker compose down"
echo ""

