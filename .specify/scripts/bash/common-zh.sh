#!/usr/bin/env bash
# 所有脚本的通用函数和变量

# 获取仓库根目录，为非git仓库提供回退方案
get_repo_root() {
    if git rev-parse --show-toplevel >/dev/null 2>&1; then
        git rev-parse --show-toplevel
    else
        # 为非git仓库回退到脚本位置
        local script_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
        (cd "$script_dir/../../.." && pwd)
    fi
}

# 获取当前分支，为非git仓库提供回退方案
get_current_branch() {
    # 首先检查是否设置了 SPECIFY_FEATURE 环境变量
    if [[ -n "${SPECIFY_FEATURE:-}" ]]; then
        echo "$SPECIFY_FEATURE"
        return
    fi

    # 然后检查git（如果可用）
    if git rev-parse --abbrev-ref HEAD >/dev/null 2>&1; then
        git rev-parse --abbrev-ref HEAD
        return
    fi

    # 对于非git仓库，尝试找到最新的功能目录
    local repo_root=$(get_repo_root)
    local specs_dir="$repo_root/specs"

    if [[ -d "$specs_dir" ]]; then
        local latest_feature=""
        local highest=0

        for dir in "$specs_dir"/*; do
            if [[ -d "$dir" ]]; then
                local dirname=$(basename "$dir")
                if [[ "$dirname" =~ ^([0-9]{3})- ]]; then
                    local number=${BASH_REMATCH[1]}
                    number=$((10#$number))
                    if [[ "$number" -gt "$highest" ]]; then
                        highest=$number
                        latest_feature=$dirname
                    fi
                fi
            fi
        done

        if [[ -n "$latest_feature" ]]; then
            echo "$latest_feature"
            return
        fi
    fi

    # 最后的回退方案
    echo "no-git"
}

# 检查是否在有效的功能分支上
check_feature_branch() {
    local branch=$1
    local has_git=$2

    if [[ "$branch" == "master" || "$branch" == "main" ]]; then
        echo "错误：不能在主分支上工作。请切换到功能分支。" >&2
        echo "提示：运行 'git checkout -b <feature-branch>' 创建新功能分支" >&2
        return 1
    fi

    if [[ "$branch" == "no-git" ]]; then
        echo "警告：非git环境。使用目录回退模式。" >&2
    fi

    return 0
}

# 获取所有功能相关路径
get_feature_paths() {
    local repo_root=$(get_repo_root)
    local current_branch=$(get_current_branch)
    local has_git=true

    if [[ "$current_branch" == "no-git" ]]; then
        has_git=false
    fi

    # 确定功能目录
    local feature_dir
    if [[ "$current_branch" =~ ^[0-9]{3}- ]]; then
        # 分支名以数字开头（正确格式）
        feature_dir="$repo_root/specs/$current_branch"
    else
        # 其他分支名：在specs目录中查找匹配
        local specs_dir="$repo_root/specs"
        if [[ -d "$specs_dir" ]]; then
            # 寻找包含分支名的目录
            for dir in "$specs_dir"/*; do
                if [[ -d "$dir" ]] && [[ "$(basename "$dir")" == *"$current_branch"* ]]; then
                    feature_dir="$dir"
                    break
                fi
            done
        fi

        # 如果没有找到，使用回退方案
        if [[ -z "$feature_dir" ]]; then
            feature_dir="$repo_root/specs/$current_branch"
        fi
    fi

    # 构建所有路径
    local feature_spec="$feature_dir/spec.md"
    local impl_plan="$feature_dir/plan.md"
    local research="$feature_dir/research.md"
    local data_model="$feature_dir/data-model.md"
    local contracts_dir="$feature_dir/contracts"
    local quickstart="$feature_dir/quickstart.md"
    local tasks="$feature_dir/tasks.md"

    # 输出所有变量（供eval使用）
    cat << EOF
REPO_ROOT="$repo_root"
CURRENT_BRANCH="$current_branch"
HAS_GIT=$has_git
FEATURE_DIR="$feature_dir"
FEATURE_SPEC="$feature_spec"
IMPL_PLAN="$impl_plan"
RESEARCH="$research"
DATA_MODEL="$data_model"
CONTRACTS_DIR="$contracts_dir"
QUICKSTART="$quickstart"
TASKS="$tasks"
EOF
}

# 验证必需文件是否存在
validate_required_files() {
    local files=("$@")
    local missing=()

    for file in "${files[@]}"; do
        if [[ ! -f "$file" ]]; then
            missing+=("$file")
        fi
    done

    if [[ ${#missing[@]} -gt 0 ]]; then
        echo "错误：缺少必需文件：" >&2
        printf '  %s\n' "${missing[@]}" >&2
        return 1
    fi

    return 0
}

# 安全地创建目录
safe_mkdir() {
    local dir=$1

    if [[ -z "$dir" ]]; then
        echo "错误：未提供目录路径" >&2
        return 1
    fi

    if [[ ! -d "$dir" ]]; then
        mkdir -p "$dir"
        echo "创建目录：$dir" >&2
    fi
}