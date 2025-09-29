#!/bin/bash

# 产品展示系统前端启动脚本
set -e

echo "🎨 启动产品展示系统前端..."

# 检查Node.js版本
node_version=$(node -v)
echo "🔍 Node.js版本: $node_version"

if ! [[ "$node_version" =~ v1[89]\. ]] && ! [[ "$node_version" =~ v2[0-9]\. ]]; then
    echo "❌ 需要Node.js 18或更高版本"
    echo "当前版本: $node_version"
    exit 1
fi

# 检查pnpm
if ! command -v pnpm &> /dev/null; then
    echo "❌ pnpm未安装，正在安装..."
    npm install -g pnpm
fi

pnpm_version=$(pnpm -v)
echo "📦 pnpm版本: $pnpm_version"

# 进入前端目录
cd "$(dirname "$0")/../frontend" || exit 1

echo "📂 当前目录: $(pwd)"

# 安装依赖
if [ ! -d "node_modules" ]; then
    echo "📥 安装依赖..."
    pnpm install
else
    echo "✅ 依赖已安装"
fi

# 启动开发服务器
echo "🎯 启动Vite开发服务器..."
echo "🌐 前端地址: http://localhost:5173"
echo "🔗 后端代理: /api -> http://localhost:8080"
echo ""

pnpm dev