#!/usr/bin/env bash

set -e

JSON_MODE=false
ARGS=()
for arg in "$@"; do
    case "$arg" in
        --json) JSON_MODE=true ;;
        --help|-h) echo "用法：$0 [--json] <功能描述>"; exit 0 ;;
        *) ARGS+=("$arg") ;;
    esac
done

FEATURE_DESCRIPTION="${ARGS[*]}"
if [ -z "$FEATURE_DESCRIPTION" ]; then
    echo "用法：$0 [--json] <功能描述>" >&2
    exit 1
fi

# 通过搜索现有项目标记来查找仓库根目录的函数
find_repo_root() {
    local dir="$1"
    while [ "$dir" != "/" ]; do
        if [ -d "$dir/.git" ] || [ -d "$dir/.specify" ]; then
            echo "$dir"
            return 0
        fi
        dir="$(dirname "$dir")"
    done
    return 1
}

# 解析仓库根目录。可用时优先使用git信息，但回退到
# 搜索仓库标记，这样工作流程仍能在使用 --no-git 初始化的仓库中正常工作。
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

if git rev-parse --show-toplevel >/dev/null 2>&1; then
    REPO_ROOT=$(git rev-parse --show-toplevel)
    HAS_GIT=true
else
    REPO_ROOT="$(find_repo_root "$SCRIPT_DIR")"
    if [ -z "$REPO_ROOT" ]; then
        echo "错误：无法确定仓库根目录。请从仓库内运行此脚本。" >&2
        exit 1
    fi
    HAS_GIT=false
fi

cd "$REPO_ROOT"

SPECS_DIR="$REPO_ROOT/specs"
mkdir -p "$SPECS_DIR"

HIGHEST=0
if [ -d "$SPECS_DIR" ]; then
    for dir in "$SPECS_DIR"/*; do
        [ -d "$dir" ] || continue
        dirname=$(basename "$dir")
        number=$(echo "$dirname" | grep -o '^[0-9]\+' || echo "0")
        number=$((10#$number))
        if [ "$number" -gt "$HIGHEST" ]; then HIGHEST=$number; fi
    done
fi

NEXT=$((HIGHEST + 1))
FEATURE_NUM=$(printf "%03d" "$NEXT")

BRANCH_NAME=$(echo "$FEATURE_DESCRIPTION" | tr '[:upper:]' '[:lower:]' | sed 's/[^a-z0-9]/-/g' | sed 's/-\+/-/g' | sed 's/^-//' | sed 's/-$//')
WORDS=$(echo "$BRANCH_NAME" | tr '-' '\n' | grep -v '^$' | head -3 | tr '\n' '-' | sed 's/-$//')
BRANCH_NAME="${FEATURE_NUM}-${WORDS}"

if [ "$HAS_GIT" = true ]; then
    git checkout -b "$BRANCH_NAME"
else
    >&2 echo "[specify] 警告：未检测到Git仓库；跳过为 $BRANCH_NAME 创建分支"
fi

FEATURE_DIR="$SPECS_DIR/$BRANCH_NAME"
mkdir -p "$FEATURE_DIR"

SPEC_FILE="$FEATURE_DIR/spec.md"

# 创建初始规格文件
cat > "$SPEC_FILE" << 'EOF'
# 功能规格：[待完成]

**功能分支**：`[分支名称]`
**创建时间**：[日期]
**状态**：草稿
**输入**：用户描述："[功能描述]"

## 用户场景和测试

### 主要用户故事
[待完成：描述主要用户旅程]

### 验收场景
1. **给定** [初始状态]，**当** [操作]，**则** [预期结果]

## 需求

### 功能需求
- **FR-001**：系统必须 [具体能力]

### 关键实体
- **[实体1]**：[它代表什么]

---

## 审查和验收清单

### 内容质量
- [ ] 没有实施细节（语言、框架、API）
- [ ] 专注于用户价值和业务需求
- [ ] 为非技术利益相关者编写
- [ ] 所有强制部分已完成

### 需求完整性
- [ ] 没有 [NEEDS CLARIFICATION] 标记保留
- [ ] 需求是可测试且明确的
- [ ] 成功标准是可测量的
- [ ] 范围明确界定
- [ ] 依赖和假设已识别
EOF

if [ "$JSON_MODE" = true ]; then
    printf '{"BRANCH_NAME":"%s","SPEC_FILE":"%s"}\n' "$BRANCH_NAME" "$SPEC_FILE"
else
    echo "✓ 创建了功能分支：$BRANCH_NAME"
    echo "✓ 创建了规格文件：$SPEC_FILE"
    echo ""
    echo "下一步："
    echo "1. 完成 $SPEC_FILE 中的功能规格"
    echo "2. 运行 /plan 创建实施计划"
fi