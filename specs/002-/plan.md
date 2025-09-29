
# Implementation Plan: 产品创建功能

**Branch**: `002-` | **Date**: 2025-09-29 | **Spec**: [spec.md](./spec.md)
**Input**: Feature specification from `/home/taozs/codeai/spec-demo/specs/002-/spec.md`

## Execution Flow (/plan command scope)
```
1. Load feature spec from Input path
   → If not found: ERROR "No feature spec at {path}"
2. Fill Technical Context (scan for NEEDS CLARIFICATION)
   → Detect Project Type from file system structure or context (web=frontend+backend, mobile=app+api)
   → Set Structure Decision based on project type
3. Fill the Constitution Check section based on the content of the constitution document.
4. Evaluate Constitution Check section below
   → If violations exist: Document in Complexity Tracking
   → If no justification possible: ERROR "Simplify approach first"
   → Update Progress Tracking: Initial Constitution Check
5. Execute Phase 0 → research.md
   → If NEEDS CLARIFICATION remain: ERROR "Resolve unknowns"
6. Execute Phase 1 → contracts, data-model.md, quickstart.md, agent-specific template file (e.g., `CLAUDE.md` for Claude Code, `.github/copilot-instructions.md` for GitHub Copilot, `GEMINI.md` for Gemini CLI, `QWEN.md` for Qwen Code or `AGENTS.md` for opencode).
7. Re-evaluate Constitution Check section
   → If new violations: Refactor design, return to Phase 1
   → Update Progress Tracking: Post-Design Constitution Check
8. Plan Phase 2 → Describe task generation approach (DO NOT create tasks.md)
9. STOP - Ready for /tasks command
```

**IMPORTANT**: The /plan command STOPS at step 7. Phases 2-4 are executed by other commands:
- Phase 2: /tasks command creates tasks.md
- Phase 3-4: Implementation execution (manual or via tools)

## Summary
产品创建功能允许任何用户通过Web界面创建新产品信息，包括名称、类别、价格、描述和图片等。功能需要集成到现有的Spring Boot + Vue 3产品展示系统中，使用相同的技术栈和数据模型。

## Technical Context
**Language/Version**: Java 21 (后端), TypeScript (前端Vue 3)
**Primary Dependencies**: Spring Boot 3.4.0, Vue 3, Vuetify 3, Spring Data JPA, H2数据库
**Storage**: H2内存数据库（开发环境），扩展现有Product实体
**Testing**: Maven Surefire（后端），Vitest（前端单元测试），Playwright（E2E测试）
**Target Platform**: Web浏览器，Linux开发服务器
**Project Type**: web - 前后端分离架构
**Performance Goals**: API响应时间<200ms（95百分位），页面加载时间<3秒
**Constraints**: 图片上传最大2MB，仅支持JPG/PNG格式，产品名称唯一性约束，价格验证参考spec.md FR-002
**Scale/Scope**: 1-50并发用户，少于100个产品，与现有系统完全兼容

## Constitution Check
*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

**测试驱动开发（TDD）**: ✅ 计划包含完整的测试策略（合约测试、单元测试、E2E测试），所有测试将在实现之前编写
**规格驱动设计**: ✅ 基于完整的功能规格说明，包含明确的用户场景、验收标准和功能需求
**模块化架构**: ✅ 采用前后端分离架构，通过明确定义的REST API进行通信
**代码质量标准**: ✅ 使用Maven和pnpm的代码质量检查工具，遵循Spring Boot和Vue 3最佳实践
**持续集成/部署**: ✅ 集成到现有的CI/CD流程中，使用现有的测试和构建脚本

**性能要求**: ✅ API响应时间<200ms（95百分位）符合要求
**安全标准**: ✅ 遵循OWASP安全最佳实践：输入验证防止SQL注入和XSS攻击、文件上传安全检查（文件类型、大小、内容验证）、数据净化和输出编码、安全的错误处理不暴露敏感信息
**文档要求**: ✅ 将更新OpenAPI文档，添加代码注释和架构决策记录

**初始评估**: PASS - 无宪法违规

## Project Structure

### Documentation (this feature)
```
specs/002-/
├── plan.md              # This file (/plan command output)
├── research.md          # Phase 0 output (/plan command)
├── data-model.md        # Phase 1 output (/plan command)
├── quickstart.md        # Phase 1 output (/plan command)
├── contracts/           # Phase 1 output (/plan command)
└── tasks.md             # Phase 2 output (/tasks command - NOT created by /plan)
```

### Source Code (repository root)
```
backend/
├── src/main/java/com/example/productdisplay/
│   ├── entity/Product.java           # 扩展产品实体（添加imageUrl字段、审计字段）
│   ├── dto/ProductCreateRequest.java # 产品创建请求DTO
│   ├── controller/ProductController.java # 扩展现有控制器（添加POST端点）
│   ├── service/ProductService.java   # 产品业务逻辑服务
│   ├── repository/ProductRepository.java # 数据访问层
│   └── validation/                   # 自定义验证器
└── src/test/java/                    # 对应的测试文件

frontend/
├── src/
│   ├── views/ProductCreateView.vue    # 产品创建页面
│   ├── components/ProductForm.vue    # 产品表单组件
│   ├── stores/products.ts           # 扩展产品状态管理
│   └── services/productService.ts   # API调用服务
└── tests/                           # 单元测试和E2E测试
```

**Structure Decision**: Web应用架构，扩展现有的Spring Boot后端和Vue 3前端。复用现有的产品实体和控制器，添加新的创建功能。前端添加新的产品创建页面和表单组件。

## Phase 0: Outline & Research
1. **Extract unknowns from Technical Context** above:
   - For each NEEDS CLARIFICATION → research task
   - For each dependency → best practices task
   - For each integration → patterns task

2. **Generate and dispatch research agents**:
   ```
   For each unknown in Technical Context:
     Task: "Research {unknown} for {feature context}"
   For each technology choice:
     Task: "Find best practices for {tech} in {domain}"
   ```

3. **Consolidate findings** in `research.md` using format:
   - Decision: [what was chosen]
   - Rationale: [why chosen]
   - Alternatives considered: [what else evaluated]

**Output**: research.md with all NEEDS CLARIFICATION resolved

## Phase 1: Design & Contracts
*Prerequisites: research.md complete*

1. **Extract entities from feature spec** → `data-model.md`:
   - Entity name, fields, relationships
   - Validation rules from requirements
   - State transitions if applicable

2. **Generate API contracts** from functional requirements:
   - For each user action → endpoint
   - Use standard REST/GraphQL patterns
   - Output OpenAPI/GraphQL schema to `/contracts/`

3. **Generate contract tests** from contracts:
   - One test file per endpoint
   - Assert request/response schemas
   - Tests must fail (no implementation yet)

4. **Extract test scenarios** from user stories:
   - Each story → integration test scenario
   - Quickstart test = story validation steps

5. **Update agent file incrementally** (O(1) operation):
   - Run `.specify/scripts/bash/update-agent-context.sh claude`
     **IMPORTANT**: Execute it exactly as specified above. Do not add or remove any arguments.
   - If exists: Add only NEW tech from current plan
   - Preserve manual additions between markers
   - Update recent changes (keep last 3)
   - Keep under 150 lines for token efficiency
   - Output to repository root

**Output**: data-model.md, /contracts/*, failing tests, quickstart.md, agent-specific file

## Phase 2: Task Planning Approach
*This section describes what the /tasks command will do - DO NOT execute during /plan*

**Task Generation Strategy**:
- Load `.specify/templates/tasks-template.md` as base
- Generate tasks from Phase 1 design docs (contracts, data model, quickstart)
- Each contract → contract test task [P]
- Each entity → model creation task [P] 
- Each user story → integration test task
- Implementation tasks to make tests pass

**Ordering Strategy**:
- TDD order: Tests before implementation 
- Dependency order: Models before services before UI
- Mark [P] for parallel execution (independent files)

**Estimated Output**: 25-30 numbered, ordered tasks in tasks.md

**IMPORTANT**: This phase is executed by the /tasks command, NOT by /plan

## Phase 3+: Future Implementation
*These phases are beyond the scope of the /plan command*

**Phase 3**: Task execution (/tasks command creates tasks.md)  
**Phase 4**: Implementation (execute tasks.md following constitutional principles)  
**Phase 5**: Validation (run tests, execute quickstart.md, performance validation)

## Complexity Tracking
*Fill ONLY if Constitution Check has violations that must be justified*

| Violation | Why Needed | Simpler Alternative Rejected Because |
|-----------|------------|-------------------------------------|
| [e.g., 4th project] | [current need] | [why 3 projects insufficient] |
| [e.g., Repository pattern] | [specific problem] | [why direct DB access insufficient] |


## Progress Tracking
*This checklist is updated during execution flow*

**Phase Status**:
- [x] Phase 0: Research complete (/plan command)
- [x] Phase 1: Design complete (/plan command)
- [x] Phase 2: Task planning complete (/plan command - describe approach only)
- [ ] Phase 3: Tasks generated (/tasks command)
- [ ] Phase 4: Implementation complete
- [ ] Phase 5: Validation passed

**Gate Status**:
- [x] Initial Constitution Check: PASS
- [x] Post-Design Constitution Check: PASS
- [x] All NEEDS CLARIFICATION resolved
- [x] Complexity deviations documented (无违规需要记录)

---
*Based on Constitution v2.1.1 - See `/memory/constitution.md`*
