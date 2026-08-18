#!/usr/bin/env bash
# DeepSeek Chan GAL 一键启动脚本（macOS / Linux）
set -e

echo "================================================"
echo "  DeepSeek Chan GAL  一键启动"
echo "================================================"

if ! command -v java >/dev/null 2>&1; then
    echo "[错误] 没有检测到 Java。"
    echo "       请先安装 JDK 21 (LTS)：https://adoptium.net/"
    echo "       macOS 也可用: brew install --cask temurin@21"
    exit 1
fi

echo "正在启动，首次运行会自动下载 Gradle（约 130MB），请耐心等待..."
exec ./gradlew run
