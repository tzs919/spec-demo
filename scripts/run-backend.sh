#!/bin/bash

# 产品展示系统后端启动脚本
set -e

echo "🚀 启动产品展示系统后端..."

# 检查Java版本
java_version=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}')
echo "🔍 Java版本: $java_version"

if ! [[ "$java_version" =~ ^21\. ]]; then
    echo "❌ 需要Java 21或更高版本"
    echo "当前版本: $java_version"
    exit 1
fi

# 进入后端目录
cd "$(dirname "$0")/../backend" || exit 1

echo "📂 当前目录: $(pwd)"

# 检查Maven
if ! command -v mvn &> /dev/null; then
    echo "❌ Maven未安装或不在PATH中"
    exit 1
fi

# 清理并编译
echo "🧹 清理并编译项目..."
mvn clean compile -q

# 启动应用
echo "🎯 启动Spring Boot应用..."
echo "📊 健康检查: http://localhost:8080/actuator/health"
echo "📖 API文档: http://localhost:8080/swagger-ui.html"
echo "🗄️ H2控制台: http://localhost:8080/h2-console"
echo "🔗 产品API: http://localhost:8080/products"
echo ""

mvn spring-boot:run