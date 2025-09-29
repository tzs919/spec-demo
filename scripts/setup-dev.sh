#!/bin/bash

# 产品展示系统开发环境配置脚本
set -e

echo "⚙️ 配置产品展示系统开发环境..."

# 检查系统要求
echo "🔍 检查系统要求..."

# 检查Java 21
if command -v java &> /dev/null; then
    java_version=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}')
    echo "✅ Java版本: $java_version"
    if ! [[ "$java_version" =~ ^21\. ]]; then
        echo "⚠️ 建议使用Java 21"
    fi
else
    echo "❌ 未检测到Java，请安装Java 21"
fi

# 检查Maven
if command -v mvn &> /dev/null; then
    mvn_version=$(mvn -v | head -n 1)
    echo "✅ $mvn_version"
else
    echo "❌ 未检测到Maven，请安装Maven 3.8+"
fi

# 检查Node.js
if command -v node &> /dev/null; then
    node_version=$(node -v)
    echo "✅ Node.js版本: $node_version"
    if ! [[ "$node_version" =~ v1[89]\. ]] && ! [[ "$node_version" =~ v2[0-9]\. ]]; then
        echo "⚠️ 建议使用Node.js 18+"
    fi
else
    echo "❌ 未检测到Node.js，请安装Node.js 18+"
fi

# 检查pnpm
if command -v pnpm &> /dev/null; then
    pnpm_version=$(pnpm -v)
    echo "✅ pnpm版本: $pnpm_version"
else
    echo "📦 安装pnpm..."
    npm install -g pnpm
fi

# 项目根目录
PROJECT_ROOT="$(dirname "$0")/.."

# 后端设置
echo "🏗️ 配置后端环境..."
cd "$PROJECT_ROOT/backend" || exit 1

if [ -f "pom.xml" ]; then
    echo "📥 下载Maven依赖..."
    mvn dependency:resolve -q
    echo "✅ 后端依赖就绪"
else
    echo "⚠️ 后端pom.xml未找到"
fi

# 前端设置
echo "🎨 配置前端环境..."
cd "$PROJECT_ROOT/frontend" || exit 1

if [ -f "package.json" ]; then
    echo "📥 安装前端依赖..."
    pnpm install
    echo "✅ 前端依赖就绪"
else
    echo "⚠️ 前端package.json未找到"
fi

# 创建日志目录
echo "📁 创建日志目录..."
mkdir -p "$PROJECT_ROOT/backend/logs"
mkdir -p "$PROJECT_ROOT/frontend/logs"

# 设置脚本执行权限
echo "🔐 设置脚本执行权限..."
chmod +x "$PROJECT_ROOT/scripts"/*.sh

echo "✅ 开发环境配置完成！"
echo ""
echo "🚀 启动命令："
echo "  后端: ./scripts/run-backend.sh"
echo "  前端: ./scripts/run-frontend.sh"
echo "  测试: ./scripts/run-tests.sh"
echo ""
echo "📖 访问地址："
echo "  前端: http://localhost:5173"
echo "  后端API: http://localhost:8080/products"
echo "  API文档: http://localhost:8080/swagger-ui.html"