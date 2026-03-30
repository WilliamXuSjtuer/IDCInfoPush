#!/bin/bash

set -e

cd "$(dirname "$0")"

echo "========================================"
echo "  IDC信息管理系统 - Docker部署脚本"
echo "========================================"

if ! command -v docker &> /dev/null; then
    echo "错误: Docker未安装，请先安装Docker"
    exit 1
fi

if ! command -v docker &> /dev/null || ! docker compose version &> /dev/null; then
    echo "错误: Docker Compose未安装，请先安装Docker Compose"
    exit 1
fi

if [ ! -f .env ]; then
    echo "警告: .env文件不存在，使用默认配置"
    cp .env.example .env 2>/dev/null || true
fi

echo ""
echo "正在构建并启动服务..."
echo ""

docker compose up -d --build

echo ""
echo "========================================"
echo "  部署完成！"
echo "========================================"
echo ""
echo "服务访问地址:"
echo "  - 前端:     http://localhost"
echo "  - API网关:  http://localhost:9000"
echo "  - MinIO:    http://localhost:9001 (控制台)"
echo ""
echo "默认账号:"
echo "  - 用户名: admin"
echo "  - 密码:   123456"
echo ""
echo "常用命令:"
echo "  查看日志:   docker compose logs -f"
echo "  停止服务:   docker compose down"
echo "  重启服务:   docker compose restart"
echo ""
