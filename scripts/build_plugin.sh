#!/usr/bin/env bash
# goanno 插件构建脚本
#
# 直接使用本机 GoLand 自带的 JBR 与平台 jar 编译打包，无需联网下载 SDK 或依赖。
# 用法：bash scripts/build_plugin.sh
# 可覆盖的环境变量：
#   GOLAND   GoLand.app/Contents 的绝对路径（默认自动探测）
#   RELEASE  目标字节码版本，默认 21
set -euo pipefail

# 1. 定位 GoLand 安装目录（优先环境变量，其次探测常见位置）
if [ -z "${GOLAND:-}" ]; then
    for candidate in "$HOME/Applications/GoLand.app/Contents" "/Applications/GoLand.app/Contents"; do
        if [ -d "$candidate" ]; then
            GOLAND="$candidate"
            break
        fi
    done
fi

if [ -z "${GOLAND:-}" ] || [ ! -x "${GOLAND}/jbr/Contents/Home/bin/javac" ]; then
    echo "错误：未找到 GoLand 自带的 javac，请用 GOLAND 环境变量指定 GoLand.app/Contents 路径" >&2
    exit 1
fi

JBR_HOME="$GOLAND/jbr/Contents/Home"

# jar 打包工具：GoLand 自带的 JBR 不含 jdk.jartool，优先使用 PATH 中的 jar，缺失时回退到系统 zip
JAR_TOOL="$(command -v jar 2>/dev/null || true)"
ZIP_TOOL="$(command -v zip 2>/dev/null || true)"
if [ -z "$JAR_TOOL" ] && [ -z "$ZIP_TOOL" ]; then
    echo "错误：未找到打包工具（jar 或 zip），请安装 JDK 或确认系统自带 zip" >&2
    exit 1
fi
REPO_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

SRC_DIR="$REPO_ROOT/src"
RES_DIR="$REPO_ROOT/resources"
CLASSES_DIR="$REPO_ROOT/build/classes"
DIST_DIR="$REPO_ROOT/dist"
PLUGIN_JAR="$DIST_DIR/goanno.jar"
RELEASE="${RELEASE:-21}"

# 2. 清理并准备输出目录
rm -rf "$CLASSES_DIR"
mkdir -p "$CLASSES_DIR" "$DIST_DIR"

# 3. 收集源文件，排除仅用于本地调试的 test 包（其依赖 Java 8 时代 API）
SOURCES=$(find "$SRC_DIR" -name '*.java' -not -path '*/test/*' | sort)
if [ -z "$SOURCES" ]; then
    echo "错误：未找到任何 Java 源文件" >&2
    exit 1
fi

# 4. 编译：平台类全部位于 GoLand 的 lib 目录，javac 的 -cp 支持 lib/* 通配
#    注意 SOURCES 需保持不加引号展开（源码路径不含空格）
echo "编译中（目标字节码版本 Java ${RELEASE}）..."
"$JBR_HOME/bin/javac" --release "$RELEASE" -encoding UTF-8 -cp "$GOLAND/lib/*" -d "$CLASSES_DIR" $SOURCES

# 5. 打包：只纳入 META-INF（resources 下的 .go 样例文件仅供开发调试，运行时不需要）
echo "打包中..."
rm -f "$PLUGIN_JAR"
if [ -n "$JAR_TOOL" ]; then
    "$JAR_TOOL" cf "$PLUGIN_JAR" -C "$CLASSES_DIR" . -C "$RES_DIR" META-INF
else
    # zip 回退路径不会自动生成清单文件，这里手工写入标准 MANIFEST.MF
    rm -rf "$CLASSES_DIR/META-INF"
    cp -R "$RES_DIR/META-INF" "$CLASSES_DIR/META-INF"
    printf 'Manifest-Version: 1.0\nCreated-By: goanno build script\n\n' >"$CLASSES_DIR/META-INF/MANIFEST.MF"
    (cd "$CLASSES_DIR" && "$ZIP_TOOL" -q -r "$PLUGIN_JAR" .)
fi

# 6. 产物自检：插件描述符必须存在，且不得夹带本应由平台提供的 commons-lang
LIST_JAR=""
if [ -n "$JAR_TOOL" ]; then
    LIST_JAR="$JAR_TOOL tf"
elif command -v unzip >/dev/null 2>&1; then
    LIST_JAR="unzip -Z1"
fi
if [ -n "$LIST_JAR" ]; then
    if ! $LIST_JAR "$PLUGIN_JAR" | grep -q 'META-INF/plugin\.xml'; then
        echo "错误：产物缺少 META-INF/plugin.xml" >&2
        exit 1
    fi
    if $LIST_JAR "$PLUGIN_JAR" | grep -q 'org/apache/commons/lang/'; then
        echo "错误：产物夹带了 commons-lang，应改由平台 content module 提供" >&2
        exit 1
    fi
fi

echo "构建完成：$PLUGIN_JAR"
