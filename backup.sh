#!/bin/bash
# HomeStock 自动备份脚本
# 用法: ./backup.sh [local|nas]
# 示例: ./backup.sh nas

set -e

BACKUP_SRC="/vol1/1000/projects/home-stock"
TIMESTAMP=$(date +%Y%m%d_%H%M%S)
BACKUP_DIR="${BACKUP_DIR:-/tmp/homestock_backup}"
NAS_TARGET="${NAS_TARGET:-}"
RSYNC="rsync"
RSYNC_OPTS="-avz --delete"

# 确保目录存在
mkdir -p "$BACKUP_DIR"

case "${1:-local}" in
    nas)
        if [ -z "$NAS_TARGET" ]; then
            # 尝试常见的挂载点
            for mp in /mnt/fnOS /mnt/nas /mnt/share /media/nas; do
                if [ -d "$mp" ]; then
                    NAS_TARGET="$mp"
                    break
                fi
            done
        fi
        if [ -z "$NAS_TARGET" ] || [ ! -d "$NAS_TARGET" ]; then
            echo "错误: 未找到NAS挂载点，请设置 NAS_TARGET 环境变量"
            exit 1
        fi
        echo "备份到 NAS: $NAS_TARGET"
        $RSYNC $RSYNC_OPTS "$BACKUP_SRC" "$NAS_TARGET/"
        ;;
    local)
        echo "备份到本地: $BACKUP_DIR"
        $RSYNC $RSYNC_OPTS "$BACKUP_SRC" "$BACKUP_DIR/homestock_$TIMESTAMP"
        # 清理7天前的旧备份
        find "$BACKUP_DIR" -maxdepth 1 -type d -name "homestock_*" -mtime +7 -exec rm -rf {} \; 2>/dev/null || true
        ;;
    *)
        echo "用法: $0 [local|nas]"
        exit 1
esac

echo "备份完成: $(date)"