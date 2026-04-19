#!/bin/bash
# HomeStock 后端重启脚本
# 用法: ./scripts/restart.sh [端口号] [日志文件]

set -euo pipefail

# 配置
DEFAULT_PORT=8084
PORT="${1:-$DEFAULT_PORT}"
LOG_FILE="${2:-/tmp/homestock.log}"
PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
BACKEND_DIR="${PROJECT_DIR}/backend"
BINARY="${BACKEND_DIR}/home-stock"
HEALTH_URL="http://localhost:${PORT}/api/v1/health"
MAX_WAIT=30  # 最大等待秒数

echo "🚀 开始重启 HomeStock 后端 (端口: ${PORT})"

# 检查二进制文件是否存在
if [[ ! -f "${BINARY}" ]]; then
    echo "❌ 错误: 可执行文件不存在: ${BINARY}"
    echo "请先编译项目: cd ${BACKEND_DIR} && go build"
    exit 1
fi

# 停止现有进程
echo "🛑 停止现有进程..."
pkill -f "home-stock" 2>/dev/null || true

# 等待进程完全退出
for i in {1..5}; do
    if ! pgrep -f "home-stock" >/dev/null; then
        break
    fi
    sleep 1
done

# 强制杀死残留进程
if pgrep -f "home-stock" >/dev/null; then
    echo "⚠️  仍有进程残留，强制杀死..."
    pkill -9 -f "home-stock" 2>/dev/null || true
    sleep 2
fi

# 检查端口是否被占用
if command -v lsof >/dev/null; then
    if lsof -ti:${PORT} >/dev/null; then
        echo "⚠️  端口 ${PORT} 被占用，尝试释放..."
        lsof -ti:${PORT} | xargs kill -9 2>/dev/null || true
        sleep 2
    fi
fi

# 创建日志目录
mkdir -p "$(dirname "${LOG_FILE}")"

# 启动服务
echo "▶️  启动服务 (日志: ${LOG_FILE})..."
cd "${BACKEND_DIR}"
export PORT="${PORT}"
nohup ./home-stock > "${LOG_FILE}" 2>&1 &
PID=$!
echo "📝 进程 PID: ${PID}"

# 等待服务就绪
echo "⏳ 等待服务就绪 (最长 ${MAX_WAIT} 秒)..."
for i in $(seq 1 ${MAX_WAIT}); do
    if curl -s --max-time 2 "${HEALTH_URL}" >/dev/null; then
        echo "✅ 服务已就绪 (${i} 秒)"
        
        # 显示健康检查结果
        RESPONSE=$(curl -s "${HEALTH_URL}")
        echo "📊 健康检查: ${RESPONSE}"
        
        # 显示日志最后几行
        echo "📋 最后日志:"
        tail -5 "${LOG_FILE}" | sed 's/^/  | /'
        
        exit 0
    fi
    
    # 检查进程是否存活
    if ! kill -0 ${PID} 2>/dev/null; then
        echo "❌ 进程已退出，检查日志:"
        tail -20 "${LOG_FILE}" | sed 's/^/  | /'
        exit 1
    fi
    
    echo -n "."
    sleep 1
done

echo "❌ 等待超时，服务未就绪"
echo "📋 最后日志:"
tail -20 "${LOG_FILE}" | sed 's/^/  | /'
echo "💡 尝试手动检查: curl ${HEALTH_URL}"
exit 1