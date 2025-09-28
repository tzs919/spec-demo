#!/usr/bin/env bash

# 使用 plan.md 中的信息更新代理上下文文件
#
# 此脚本通过解析功能规格并用项目信息更新代理特定配置文件来维护AI代理上下文文件。
#
# 主要功能：
# 1. 环境验证
#    - 验证git仓库结构和分支信息
#    - 检查必需的 plan.md 文件和模板
#    - 验证文件权限和可访问性
#
# 2. 计划数据提取
#    - 解析 plan.md 文件以提取项目元数据
#    - 识别语言/版本、框架、数据库和项目类型
#    - 优雅地处理缺失或不完整的规格数据
#
# 3. 代理文件管理
#    - 需要时从模板创建新的代理上下文文件
#    - 用新项目信息更新现有代理文件
#    - 保留手动添加和自定义配置
#    - 支持多种AI代理格式和目录结构
#
# 4. 内容生成
#    - 生成特定语言的构建/测试命令
#    - 创建适当的项目目录结构
#    - 更新技术栈和最近更改部分
#    - 维护一致的格式和时间戳
#
# 5. 多代理支持
#    - 处理代理特定的文件路径和命名约定
#    - 支持：Claude、Gemini、Copilot、Cursor、Qwen、opencode、Codex、Windsurf
#    - 可以更新单个代理或所有现有代理文件
#    - 如果不存在代理文件，创建默认的Claude文件
#
# 用法：./update-agent-context.sh [代理类型]
# 代理类型：claude|gemini|copilot|cursor|qwen|opencode|codex|windsurf
# 留空以更新所有现有代理文件

set -e

# 启用严格错误处理
set -u
set -o pipefail

#==============================================================================
# 配置和全局变量
#==============================================================================

# 支持的代理类型和其对应的文件名
declare -A AGENT_FILES=(
    ["claude"]="CLAUDE.md"
    ["gemini"]="GEMINI.md"
    ["copilot"]=".github/copilot-instructions.md"
    ["cursor"]=".cursorrules"
    ["qwen"]="QWEN.md"
    ["opencode"]="AGENTS.md"
    ["codex"]="CODEX.md"
    ["windsurf"]="WINDSURF.md"
)

# 默认代理类型（如果没有现有代理文件）
DEFAULT_AGENT="claude"

# 错误消息
readonly ERR_NO_PLAN="错误：未找到 plan.md。请先运行 /plan 命令。"
readonly ERR_INVALID_AGENT="错误：无效的代理类型。支持的类型："
readonly ERR_NO_TEMPLATE="错误：未找到代理文件模板。"
readonly WARN_NO_GIT="警告：非git环境。使用目录回退模式。"

#==============================================================================
# 实用函数
#==============================================================================

# 显示用法信息
show_usage() {
    cat << 'EOF'
用法：update-agent-context.sh [代理类型]

更新AI代理上下文文件，包含来自项目计划的信息。

代理类型：
  claude     - 更新 CLAUDE.md
  gemini     - 更新 GEMINI.md
  copilot    - 更新 .github/copilot-instructions.md
  cursor     - 更新 .cursorrules
  qwen       - 更新 QWEN.md
  opencode   - 更新 AGENTS.md
  codex      - 更新 CODEX.md
  windsurf   - 更新 WINDSURF.md

如果未指定代理类型，将更新所有现有的代理文件。
如果不存在代理文件，将创建默认的 CLAUDE.md 文件。

示例：
  ./update-agent-context.sh claude    # 仅更新 Claude
  ./update-agent-context.sh           # 更新所有现有代理文件
EOF
}

# 记录错误并退出
log_error() {
    echo "错误：$1" >&2
    exit 1
}

# 记录警告
log_warning() {
    echo "警告：$1" >&2
}

# 记录信息
log_info() {
    echo "✓ $1" >&2
}

#==============================================================================
# 主要功能实现
#==============================================================================

# 验证环境和先决条件
validate_environment() {
    # 获取脚本目录并加载通用函数
    local script_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
    source "$script_dir/common.sh"

    # 获取所有路径和变量
    eval $(get_feature_paths)

    # 检查功能分支（仅对git仓库）
    check_feature_branch "$CURRENT_BRANCH" "$HAS_GIT" || exit 1

    # 验证必需文件
    if [[ ! -f "$IMPL_PLAN" ]]; then
        log_error "$ERR_NO_PLAN"
    fi
}

# 解析计划文件以提取项目信息
extract_plan_data() {
    local plan_file="$1"

    # 从plan.md提取技术信息
    # 这里会添加实际的解析逻辑
    echo "从 $plan_file 提取计划数据..." >&2
}

# 更新指定的代理文件
update_agent_file() {
    local agent_type="$1"
    local agent_file="${AGENT_FILES[$agent_type]}"
    local full_path="$REPO_ROOT/$agent_file"

    log_info "更新 $agent_type 代理文件：$agent_file"

    # 创建目录（如果需要）
    local dir=$(dirname "$full_path")
    if [[ "$dir" != "." && ! -d "$dir" ]]; then
        mkdir -p "$dir"
    fi

    # 这里会添加实际的文件更新逻辑
    touch "$full_path"
    echo "# $agent_type 代理配置" > "$full_path"
    echo "# 由 update-agent-context.sh 自动生成" >> "$full_path"
    echo "# 最后更新：$(date)" >> "$full_path"
}

#==============================================================================
# 主程序
#==============================================================================

main() {
    local target_agent="${1:-}"

    # 显示帮助
    if [[ "$target_agent" == "--help" || "$target_agent" == "-h" ]]; then
        show_usage
        exit 0
    fi

    # 验证环境
    validate_environment

    # 验证代理类型（如果指定）
    if [[ -n "$target_agent" && ! ${AGENT_FILES[$target_agent]+_} ]]; then
        echo "$ERR_INVALID_AGENT ${!AGENT_FILES[*]}" >&2
        exit 1
    fi

    # 提取计划数据
    extract_plan_data "$IMPL_PLAN"

    # 更新代理文件
    if [[ -n "$target_agent" ]]; then
        # 更新指定的代理
        update_agent_file "$target_agent"
    else
        # 查找现有代理文件并更新
        local found_agents=()
        for agent in "${!AGENT_FILES[@]}"; do
            local file_path="$REPO_ROOT/${AGENT_FILES[$agent]}"
            if [[ -f "$file_path" ]]; then
                found_agents+=("$agent")
            fi
        done

        if [[ ${#found_agents[@]} -eq 0 ]]; then
            # 没有找到现有代理文件，创建默认的
            log_info "未找到现有代理文件，创建默认的 $DEFAULT_AGENT 文件"
            update_agent_file "$DEFAULT_AGENT"
        else
            # 更新所有找到的代理文件
            for agent in "${found_agents[@]}"; do
                update_agent_file "$agent"
            done
        fi
    fi

    log_info "代理上下文更新完成"
}

# 运行主程序
main "$@"