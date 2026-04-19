#!/bin/bash
# HomeStock 重启脚本 - 根目录包装器
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/scripts" && pwd)"

if [[ -f "${SCRIPT_DIR}/restart.sh" ]]; then
    exec "${SCRIPT_DIR}/restart.sh" "$@"
else
    echo "❌ 找不到脚本: ${SCRIPT_DIR}/restart.sh"
    echo "请直接运行: scripts/restart.sh"
    exit 1
fi