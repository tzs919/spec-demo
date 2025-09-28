<!--
Sync Impact Report:
- Version change: [TEMPLATE] → 1.0.0
- Modified principles:
  * PRINCIPLE_1_NAME → I. 测试驱动开发（Test-Driven Development）
  * PRINCIPLE_2_NAME → II. 规格驱动设计（Specification-Driven Design）
  * PRINCIPLE_3_NAME → III. 模块化架构（Modular Architecture）
  * PRINCIPLE_4_NAME → IV. 代码质量标准（Code Quality Standards）
  * PRINCIPLE_5_NAME → V. 持续集成/部署（Continuous Integration/Deployment）
- Added sections:
  * Technical Standards (technology and performance requirements)
  * Development Workflow (process and review requirements)
- Templates requiring updates:
  ✅ .specify/templates/plan-template.md (Constitution Check section aligns)
  ✅ .specify/templates/spec-template.md (testable requirements align with TDD principle)
  ✅ .specify/templates/tasks-template.md (TDD task ordering aligns)
- Follow-up TODOs: None - all placeholders replaced
-->

# Spec-Demo Development Constitution

## Core Principles

### I. 测试驱动开发（Test-Driven Development）
所有功能开发必须遵循测试驱动开发方法论。测试必须在实现之前编写，确保失败状态，然后编写最小代码使测试通过。严格执行红-绿-重构循环，测试覆盖率必须达到80%以上。任何代码变更都必须通过完整的测试套件验证。

### II. 规格驱动设计（Specification-Driven Design）
每个功能必须从完整、明确的规格开始。规格必须包含用户场景、功能需求、验收标准和边界条件。规格必须是可测试的、明确的，不含实现细节。所有规格必须经过审查和批准才能进入实施阶段。规格变更必须通过正式流程进行版本控制。

### III. 模块化架构（Modular Architecture）
系统必须采用模块化设计，确保高内聚、低耦合。每个模块必须有清晰的接口定义、完整的文档和独立的测试套件。前后端必须严格分离，通过明确定义的API进行通信。模块间的依赖关系必须明确记录和管理。

### IV. 代码质量标准（Code Quality Standards）
所有代码必须通过强制性代码审查流程。必须遵循语言特定的编码规范和最佳实践。自动化代码质量检查（代码检查、格式化、静态分析）必须集成到开发流程中。代码必须具有良好的可读性、适当的注释和文档。

### V. 持续集成/部署（Continuous Integration/Deployment）
所有代码变更必须通过自动化CI/CD管道。自动化测试必须通过才能合并代码。采用分阶段部署策略，确保生产环境的稳定性。构建和部署过程必须可重复、可追溯。

## Technical Standards

**Performance Requirements**: API响应时间必须保持在200ms以下（95百分位）。前端页面加载时间不得超过3秒。数据库查询必须优化，避免N+1查询问题。

**Security Standards**: 必须遵循OWASP安全最佳实践。所有用户输入必须验证和净化。敏感数据必须加密存储和传输。必须实施适当的身份验证和授权机制。

**Technology Flexibility**: 根据项目需求选择合适的技术栈，但必须考虑团队技能、维护成本和长期可持续性。新技术引入必须经过评估和批准流程。

**Documentation Requirements**: 所有API必须有完整的文档。代码必须有适当的注释。架构决策必须记录并说明理由。

## Development Workflow

**Branch Strategy**: 采用功能分支工作流程。每个功能在独立分支开发，通过Pull Request合并到主分支。主分支必须始终保持可部署状态。

**Review Process**: 所有代码变更必须经过同行审查。审查者必须检查代码质量、测试覆盖率、文档完整性和安全性。审查必须在24小时内完成。

**Release Management**: 采用语义化版本控制。每个版本必须有变更日志。生产部署必须经过暂存环境验证。

**Quality Gates**: 每个功能必须经过完整的开发流程：规格 → 澄清 → 计划 → 任务 → 实施 → 验证。每个阶段都有明确的准入和准出标准。

## Governance

本章程优先于所有其他开发实践和流程。章程的修改必须经过正式提案、讨论、批准和迁移计划。

所有Pull Request和代码审查必须验证对章程的合规性。违反章程的复杂性必须有充分的理由和缓解计划。

团队必须每季度审查章程的合规性和有效性。使用CLAUDE.md作为运行时开发指导，但章程始终具有最高优先级。

章程违规必须立即报告和解决。持续违规将触发流程改进措施。

**Version**: 1.0.0 | **Ratified**: 2025-09-28 | **Last Amended**: 2025-09-28