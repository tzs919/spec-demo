#!/bin/bash

# 产品展示系统开发环境启动脚本

set -e

echo "🚀 启动产品展示系统开发环境..."

# 检查是否安装了所需的工具
check_requirements() {
    echo "📋 检查系统要求..."

    # 检查Java
    if ! command -v java &> /dev/null; then
        echo "❌ Java 未安装或未在PATH中"
        echo "请安装 Java 21 或更高版本"
        exit 1
    fi

    # 检查Maven
    if ! command -v mvn &> /dev/null; then
        echo "❌ Maven 未安装或未在PATH中"
        echo "请安装 Maven 3.6+ 版本"
        exit 1
    fi

    # 检查Node.js
    if ! command -v node &> /dev/null; then
        echo "❌ Node.js 未安装或未在PATH中"
        echo "请安装 Node.js 18+ 版本"
        exit 1
    fi

    # 检查pnpm
    if ! command -v pnpm &> /dev/null; then
        echo "❌ pnpm 未安装或未在PATH中"
        echo "请运行: npm install -g pnpm"
        exit 1
    fi

    echo "✅ 所有要求满足"
}

# 安装依赖
install_dependencies() {
    echo "📦 安装依赖..."

    # 安装前端依赖
    echo "安装前端依赖..."
    cd frontend
    pnpm install
    cd ..

    # 后端依赖由Maven管理，启动时自动下载
    echo "✅ 依赖安装完成"
}

# 启动后端服务
start_backend() {
    echo "🔧 启动后端服务..."
    cd backend

    # 在后台启动Spring Boot应用
    nohup mvn spring-boot:run > ../logs/backend.log 2>&1 &
    BACKEND_PID=$!
    echo $BACKEND_PID > ../logs/backend.pid

    echo "⏳ 等待后端服务启动..."

    # 等待后端服务启动
    for i in {1..60}; do
        if curl -s http://localhost:8080/actuator/health > /dev/null 2>&1; then
            echo "✅ 后端服务已启动 (PID: $BACKEND_PID)"
            break
        fi

        if [ $i -eq 60 ]; then
            echo "❌ 后端服务启动超时"
            cat ../logs/backend.log
            exit 1
        fi

        sleep 2
        echo "等待中... ($i/60)"
    done

    cd ..
}

# 启动前端服务
start_frontend() {
    echo "🎨 启动前端服务..."
    cd frontend

    # 在后台启动Vite开发服务器
    nohup pnpm dev > ../logs/frontend.log 2>&1 &
    FRONTEND_PID=$!
    echo $FRONTEND_PID > ../logs/frontend.pid

    echo "⏳ 等待前端服务启动..."

    # 等待前端服务启动
    for i in {1..30}; do
        if curl -s http://localhost:5173 > /dev/null 2>&1; then
            echo "✅ 前端服务已启动 (PID: $FRONTEND_PID)"
            break
        fi

        if [ $i -eq 30 ]; then
            echo "❌ 前端服务启动超时"
            cat ../logs/frontend.log
            exit 1
        fi

        sleep 2
        echo "等待中... ($i/30)"
    done

    cd ..
}

# 显示服务信息
show_info() {
    echo ""
    echo "🎉 开发环境启动成功！"
    echo ""
    echo "📍 服务地址:"
    echo "  前端应用: http://localhost:5173"
    echo "  后端API:  http://localhost:8080"
    echo "  API文档:  http://localhost:8080/swagger-ui.html"
    echo "  健康检查: http://localhost:8080/actuator/health"
    echo "  H2控制台: http://localhost:8080/h2-console"
    echo ""
    echo "📁 日志文件:"
    echo "  后端日志: logs/backend.log"
    echo "  前端日志: logs/frontend.log"
    echo ""
    echo "🛑 停止服务:"
    echo "  运行: ./scripts/stop.sh"
    echo ""
    echo "⌨️  按 Ctrl+C 查看日志输出"
}

# 监控日志
monitor_logs() {
    echo "📊 监控服务日志..."
    echo "按 Ctrl+C 退出监控"
    echo ""

    # 使用trap捕获中断信号
    trap 'echo ""; echo "💡 服务仍在后台运行，使用 ./scripts/stop.sh 停止"; exit 0' INT

    # 监控后端和前端日志
    tail -f logs/backend.log logs/frontend.log 2>/dev/null || true
}

# 主函数
main() {
    # 确保在项目根目录
    if [ ! -f "backend/pom.xml" ] || [ ! -f "frontend/package.json" ]; then
        echo "❌ 请在项目根目录运行此脚本"
        exit 1
    fi

    # 创建日志目录
    mkdir -p logs

    # 执行启动流程
    check_requirements
    install_dependencies
    start_backend
    start_frontend
    show_info
    monitor_logs
}

# 运行主函数
main "$@"