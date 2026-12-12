#!/bin/bash
# ============================================================================
# openGauss 容器首次初始化脚本
# 由镜像 entrypoint 在临时服务启动后 source 执行:
#   - 此 shell 环境中 PATH 已包含 /usr/local/opengauss/bin, LD_LIBRARY_PATH 已配置
# 职责:
#   1) 确保业务数据库存在 (镜像自带的 GS_DBNAME 变量不会被 entrypoint 使用)
#   2) 执行业务建表脚本 db/init.sql (幂等, 可重复执行)
# ============================================================================
set -e

DB_NAME="${GS_DBNAME:-campus_market}"
DB_USER="${GS_USERNAME:-market}"
DB_PASS="${GS_PASSWORD:-Market@2024}"

echo "[init] 等待 openGauss 服务就绪..."
READY=0
for i in $(seq 1 60); do
    if gsql -U "$DB_USER" -W "$DB_PASS" -d postgres -c "select 1" >/dev/null 2>&1; then
        READY=1
        echo "[init] 服务已就绪"
        break
    fi
    sleep 2
done
if [ "$READY" != "1" ]; then
    echo "[init] 错误: 等待服务就绪超时"
    exit 1
fi

# 业务库不存在则创建
EXIST=$(gsql -U "$DB_USER" -W "$DB_PASS" -d postgres -t -A \
        -c "SELECT 1 FROM pg_database WHERE datname='${DB_NAME}'" 2>/dev/null || true)
if [ -z "$EXIST" ]; then
    echo "[init] 创建数据库 ${DB_NAME}"
    gsql -U "$DB_USER" -W "$DB_PASS" -d postgres \
         -c "CREATE DATABASE ${DB_NAME} OWNER ${DB_USER};"
else
    echo "[init] 数据库 ${DB_NAME} 已存在"
fi

# 执行建表/视图/触发器/存储过程/函数脚本
echo "[init] 执行业务建表脚本 init.sql"
gsql -U "$DB_USER" -W "$DB_PASS" -d "$DB_NAME" -f /db-init/init.sql
echo "[init] 数据库初始化完成"
