#!/bin/bash

cd "$(dirname "$0")"

echo "停止并移除所有容器..."
docker compose down

echo ""
echo "是否删除数据卷? (y/N)"
read -r answer
if [ "$answer" = "y" ] || [ "$answer" = "Y" ]; then
    echo "删除数据卷..."
    docker compose down -v
    echo "数据卷已删除"
fi

echo "服务已停止"
