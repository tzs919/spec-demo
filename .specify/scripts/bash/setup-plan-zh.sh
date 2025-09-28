#!/usr/bin/env bash

set -e

# 解析命令行参数
JSON_MODE=false
ARGS=()

for arg in "$@"; do
    case "$arg" in
        --json)
            JSON_MODE=true
            ;;
        --help|-h)
            echo "用法：$0 [--json]"
            echo "  --json    JSON 格式输出结果"
            echo "  --help    显示此帮助信息"
            exit 0
            ;;
        *)
            ARGS+=("$arg")
            ;;
    esac
done

# 获取脚本目录并加载通用函数
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
source "$SCRIPT_DIR/common.sh"

# 从通用函数获取所有路径和变量
eval $(get_feature_paths)

# 检查是否在正确的功能分支上（仅对git仓库）
check_feature_branch "$CURRENT_BRANCH" "$HAS_GIT" || exit 1

# 确保功能目录存在
mkdir -p "$FEATURE_DIR"

# 如果存在，复制计划模板
TEMPLATE="$REPO_ROOT/.specify/templates/plan-template.md"
if [[ -f "$TEMPLATE" ]]; then
    cp "$TEMPLATE" "$IMPL_PLAN"
    echo "已将计划模板复制到 $IMPL_PLAN"
else
    echo "警告：在 $TEMPLATE 未找到计划模板"
    # 如果模板不存在，创建基本计划文件
    touch "$IMPL_PLAN"
fi

# 输出结果
if $JSON_MODE; then
    printf '{"FEATURE_SPEC":"%s","IMPL_PLAN":"%s","SPECS_DIR":"%s","BRANCH":"%s"}\n' \
        "$FEATURE_SPEC" "$IMPL_PLAN" "$FEATURE_DIR" "$CURRENT_BRANCH"
else
    echo "✓ 功能规格：$FEATURE_SPEC"
    echo "✓ 实施计划：$IMPL_PLAN"
    echo "✓ 规格目录：$FEATURE_DIR"
    echo "✓ 分支：$CURRENT_BRANCH"
    echo ""
    echo "计划设置完成。准备好执行 /plan 命令。"
fi