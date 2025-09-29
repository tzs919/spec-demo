#!/bin/bash

# 产品展示系统测试脚本
set -e

echo "🧪 运行产品展示系统测试..."

# 后端测试
echo "📱 运行后端测试..."
cd "$(dirname "$0")/../backend" || exit 1

if [ -f "pom.xml" ]; then
    echo "🔍 运行Maven测试..."
    mvn test
    echo "✅ 后端测试完成"
else
    echo "⚠️ 后端项目未找到，跳过后端测试"
fi

# 前端测试
echo "🎨 运行前端测试..."
cd "$(dirname "$0")/../frontend" || exit 1

if [ -f "package.json" ]; then
    echo "🔍 运行前端单元测试..."
    pnpm test --run

    echo "🔍 运行E2E测试..."
    pnpm test:e2e
    echo "✅ 前端测试完成"
else
    echo "⚠️ 前端项目未找到，跳过前端测试"
fi

echo "🎉 所有测试完成！"