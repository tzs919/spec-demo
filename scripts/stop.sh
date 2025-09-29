#!/bin/bash

# 产品展示系统停止脚本

set -e

echo "🛑 停止产品展示系统服务..."

# 停止后端服务
stop_backend() {
    if [ -f "logs/backend.pid" ]; then
        BACKEND_PID=$(cat logs/backend.pid)
        if ps -p $BACKEND_PID > /dev/null 2>&1; then
            echo "停止后端服务 (PID: $BACKEND_PID)..."
            kill $BACKEND_PID

            # 等待进程结束
            for i in {1..10}; do
                if ! ps -p $BACKEND_PID > /dev/null 2>&1; then
                    echo "✅ 后端服务已停止"
                    break
                fi
                if [ $i -eq 10 ]; then
                    echo "⚠️  强制停止后端服务..."
                    kill -9 $BACKEND_PID 2>/dev/null || true
                fi
                sleep 1
            done
        else
            echo "⚠️  后端服务进程不存在"
        fi
        rm -f logs/backend.pid
    else
        echo "⚠️  未找到后端服务PID文件"
    fi
}

# 停止前端服务
stop_frontend() {
    if [ -f "logs/frontend.pid" ]; then
        FRONTEND_PID=$(cat logs/frontend.pid)
        if ps -p $FRONTEND_PID > /dev/null 2>&1; then
            echo "停止前端服务 (PID: $FRONTEND_PID)..."
            kill $FRONTEND_PID

            # 等待进程结束
            for i in {1..10}; do
                if ! ps -p $FRONTEND_PID > /dev/null 2>&1; then
                    echo "✅ 前端服务已停止"
                    break
                fi
                if [ $i -eq 10 ]; then
                    echo "⚠️  强制停止前端服务..."
                    kill -9 $FRONTEND_PID 2>/dev/null || true
                fi
                sleep 1
            done
        else
            echo "⚠️  前端服务进程不存在"
        fi
        rm -f logs/frontend.pid
    else
        echo "⚠️  未找到前端服务PID文件"
    fi
}

# 清理相关进程
cleanup_processes() {
    echo "🧹 清理相关进程..."

    # 查找并停止可能的Maven进程
    MAVEN_PIDS=$(pgrep -f "maven" 2>/dev/null || true)
    if [ ! -z "$MAVEN_PIDS" ]; then
        echo "停止Maven进程: $MAVEN_PIDS"
        echo $MAVEN_PIDS | xargs kill 2>/dev/null || true
    fi

    # 查找并停止可能的Node进程（仅Vite相关）
    VITE_PIDS=$(pgrep -f "vite" 2>/dev/null || true)
    if [ ! -z "$VITE_PIDS" ]; then
        echo "停止Vite进程: $VITE_PIDS"
        echo $VITE_PIDS | xargs kill 2>/dev/null || true
    fi

    # 查找并停止Spring Boot进程
    SPRING_PIDS=$(pgrep -f "spring-boot" 2>/dev/null || true)
    if [ ! -z "$SPRING_PIDS" ]; then
        echo "停止Spring Boot进程: $SPRING_PIDS"
        echo $SPRING_PIDS | xargs kill 2>/dev/null || true
    fi
}

# 检查端口占用
check_ports() {
    echo "🔍 检查端口占用情况..."

    # 检查8080端口（后端）
    if lsof -ti:8080 >/dev/null 2>&1; then
        echo "⚠️  端口8080仍被占用"
        PIDS=$(lsof -ti:8080)
        echo "占用进程: $PIDS"
        read -p "是否强制停止这些进程? (y/N): " -n 1 -r
        echo
        if [[ $REPLY =~ ^[Yy]$ ]]; then
            echo $PIDS | xargs kill -9 2>/dev/null || true
            echo "✅ 端口8080已释放"
        fi
    else
        echo "✅ 端口8080已释放"
    fi

    # 检查5173端口（前端）
    if lsof -ti:5173 >/dev/null 2>&1; then
        echo "⚠️  端口5173仍被占用"
        PIDS=$(lsof -ti:5173)
        echo "占用进程: $PIDS"
        read -p "是否强制停止这些进程? (y/N): " -n 1 -r
        echo
        if [[ $REPLY =~ ^[Yy]$ ]]; then
            echo $PIDS | xargs kill -9 2>/dev/null || true
            echo "✅ 端口5173已释放"
        fi
    else
        echo "✅ 端口5173已释放"
    fi
}

# 显示停止信息
show_stop_info() {
    echo ""
    echo "✅ 所有服务已停止"
    echo ""
    echo "📁 日志文件保留在 logs/ 目录中"
    echo "🚀 重新启动服务: ./scripts/dev.sh"
    echo ""
}

# 主函数
main() {
    # 确保在项目根目录
    if [ ! -f "backend/pom.xml" ] || [ ! -f "frontend/package.json" ]; then
        echo "❌ 请在项目根目录运行此脚本"
        exit 1
    fi

    # 执行停止流程
    stop_backend
    stop_frontend
    cleanup_processes
    check_ports
    show_stop_info
}

# 运行主函数
main "$@"