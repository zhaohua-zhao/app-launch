#!/bin/bash
# 编译 release 版本并签名，每次自动递增版本号
set -e

PROJECT_DIR="$(cd "$(dirname "$0")" && pwd)"
GRADLE_FILE="$PROJECT_DIR/app/build.gradle.kts"
OUTPUT_DIR="$PROJECT_DIR/app/build/outputs/apk/release"

# 读取当前 versionCode
CURRENT_CODE=$(grep 'versionCode =' "$GRADLE_FILE" | head -1 | grep -o '[0-9]*')
NEW_CODE=$((CURRENT_CODE + 1))
echo "版本号：$CURRENT_CODE -> $NEW_CODE"

# 更新 build.gradle.kts 中的 versionCode 和 versionName
sed -i "s/versionCode = $CURRENT_CODE/versionCode = $NEW_CODE/" "$GRADLE_FILE"
sed -i "s/versionName = \"[^\"]*\"/versionName = \"1.0.$NEW_CODE\"/" "$GRADLE_FILE"

# 编译
cd "$PROJECT_DIR"
./gradlew assembleRelease

# 复制 APK 到项目根目录，带版本号命名
APK_FILE="$OUTPUT_DIR/app-release.apk"
if [ -f "$APK_FILE" ]; then
    cp "$APK_FILE" "$PROJECT_DIR/app-launcher-v1.0.$NEW_CODE.apk"
    echo "完成：app-launcher-v1.0.$NEW_CODE.apk"
else
    echo "错误：未找到 APK 文件"
    exit 1
fi
