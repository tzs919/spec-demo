# Tasks: 产品创建功能

**Input**: Design documents from `/home/taozs/codeai/spec-demo/specs/002-/`
**Prerequisites**: plan.md (required), research.md, data-model.md, contracts/

## Execution Flow (main)
```
1. Load plan.md from feature directory
   → Found: Spring Boot 3.4.0 + Vue 3 + TypeScript web架构
   → Structure: backend/src/, frontend/src/
2. Load optional design documents:
   → data-model.md: Product实体扩展 → model tasks
   → contracts/: product-api.yaml → contract test tasks
   → research.md: 文件上传、验证策略 → setup tasks
3. Generate tasks by category:
   → Setup: Maven配置、依赖、目录结构
   → Tests: API合约测试、集成测试、E2E测试
   → Core: Product实体、DTO、Service、Controller扩展
   → Integration: 文件上传、验证、路由集成
   → Polish: 单元测试、性能测试、文档更新
4. Apply task rules:
   → 不同文件标记[P]并行执行
   → 相同文件顺序执行（无[P]）
   → 测试优先（TDD原则）
5. 任务编号T001-T027
6. 生成依赖关系图
7. 创建并行执行示例
8. 验证任务完整性：所有合约有测试、所有实体有模型、所有端点已实现
9. 返回：成功（任务准备执行）
```

## Format: `[ID] [P?] Description`
- **[P]**: 可并行运行（不同文件，无依赖关系）
- 描述中包含准确的文件路径

## Path Conventions
- **Web应用**: `backend/src/`, `frontend/src/`
- 基于plan.md的项目结构调整路径

## Phase 3.1: Setup
- [ ] T001 创建uploads目录和配置文件权限设置
- [ ] T002 [P] 配置Maven multipart文件上传依赖（已存在，验证配置）
- [ ] T003 [P] 配置前端图片上传相关依赖（已存在，验证配置）

## Phase 3.2: Tests First (TDD) ⚠️ 必须在3.3阶段前完成
**关键：这些测试必须先编写且必须失败，才能进行任何实现**

### 后端合约测试 [P]
- [ ] T004 [P] API合约测试 POST /api/products 在 backend/src/test/java/com/example/productdisplay/controller/ProductControllerCreateTest.java
- [ ] T005 [P] API合约测试 GET /api/products/validate-name 在 backend/src/test/java/com/example/productdisplay/controller/ProductNameValidationTest.java
- [ ] T006 [P] 文件上传合约测试 在 backend/src/test/java/com/example/productdisplay/controller/ProductImageUploadTest.java

### 前端组件测试 [P]
- [ ] T007 [P] ProductForm.vue组件测试 在 frontend/tests/unit/components/ProductForm.spec.ts
- [ ] T008 [P] ProductCreateView.vue页面测试 在 frontend/tests/unit/views/ProductCreateView.spec.ts
- [ ] T009 [P] 产品状态管理测试 在 frontend/tests/unit/stores/products.spec.ts

### 集成测试 [P]
- [ ] T010 [P] 完整产品创建流程集成测试 在 backend/src/test/java/com/example/productdisplay/integration/ProductCreationIntegrationTest.java
- [ ] T011 [P] E2E产品创建测试 在 frontend/tests/e2e/product-create.spec.ts
- [ ] T012 [P] 文件上传E2E测试 在 frontend/tests/e2e/image-upload.spec.ts

## Phase 3.3: Core Implementation (仅在测试失败后执行)

### 后端数据层 [P]
- [ ] T013 [P] 扩展Product实体添加新字段（包含创建时间、创建者信息） 在 backend/src/main/java/com/example/productdisplay/entity/Product.java
- [ ] T014 [P] 创建ProductCreateRequest DTO 在 backend/src/main/java/com/example/productdisplay/dto/ProductCreateRequest.java
- [ ] T015 [P] 创建ProductResponse DTO 在 backend/src/main/java/com/example/productdisplay/dto/ProductResponse.java
- [ ] T015a [P] 创建AuditLog实体记录操作日志 在 backend/src/main/java/com/example/productdisplay/entity/AuditLog.java

### 后端验证层 [P]
- [ ] T016 [P] 自定义@UniqueProductName验证注解 在 backend/src/main/java/com/example/productdisplay/validation/UniqueProductName.java
- [ ] T017 [P] UniqueProductNameValidator实现 在 backend/src/main/java/com/example/productdisplay/validation/UniqueProductNameValidator.java
- [ ] T017a [P] JSON格式验证器（specifications字段） 在 backend/src/main/java/com/example/productdisplay/validation/JsonFormatValidator.java

### 后端业务层
- [ ] T018 扩展ProductService添加创建方法（包含操作日志记录） 在 backend/src/main/java/com/example/productdisplay/service/ProductService.java
- [ ] T019 图片文件处理服务 在 backend/src/main/java/com/example/productdisplay/service/FileUploadService.java
- [ ] T019a 创建AuditLogService操作日志服务 在 backend/src/main/java/com/example/productdisplay/service/AuditLogService.java

### 后端控制器层
- [ ] T020 扩展ProductController添加POST端点 在 backend/src/main/java/com/example/productdisplay/controller/ProductController.java
- [ ] T021 添加产品名称验证端点 在 backend/src/main/java/com/example/productdisplay/controller/ProductController.java

### 前端组件层 [P]
- [ ] T022 [P] ProductForm.vue表单组件 在 frontend/src/components/ProductForm.vue
- [ ] T023 [P] ProductCreateView.vue页面组件 在 frontend/src/views/ProductCreateView.vue
- [ ] T024 [P] 扩展产品API服务 在 frontend/src/services/productService.ts

## Phase 3.4: Integration
- [ ] T025 前端路由集成（添加产品创建路由） 在 frontend/src/router/index.ts
- [ ] T026 扩展产品状态管理集成 在 frontend/src/stores/products.ts
- [ ] T027 主导航集成（添加产品创建入口） 在 frontend/src/components/AppNavigation.vue

## Phase 3.5: Polish
- [ ] T028 [P] 产品创建单元测试 在 backend/src/test/java/com/example/productdisplay/service/ProductServiceTest.java
- [ ] T029 [P] 文件上传单元测试 在 backend/src/test/java/com/example/productdisplay/service/FileUploadServiceTest.java
- [ ] T030 [P] 验证器单元测试 在 backend/src/test/java/com/example/productdisplay/validation/UniqueProductNameValidatorTest.java
- [ ] T030a [P] 操作日志服务单元测试 在 backend/src/test/java/com/example/productdisplay/service/AuditLogServiceTest.java
- [ ] T030b [P] JSON格式验证器单元测试 在 backend/src/test/java/com/example/productdisplay/validation/JsonFormatValidatorTest.java
- [ ] T031 性能测试（API响应时间<200ms） 在 backend/src/test/java/com/example/productdisplay/performance/ProductCreationPerformanceTest.java
- [ ] T032 [P] 更新OpenAPI文档 在 backend/src/main/java/com/example/productdisplay/config/OpenApiConfig.java
- [ ] T033 [P] 更新README.md添加新功能说明 在 README.md
- [ ] T034 执行quickstart.md验证测试 运行 specs/002-/quickstart.md

## Dependencies
```
Setup (T001-T003) → Tests (T004-T012) → Implementation (T013-T027) → Polish (T028-T034)

具体依赖关系：
- T004-T012 必须在 T013-T027 之前完成（TDD原则）
- T013 Product实体 → T014,T015 DTO创建
- T016,T017 验证器 → T018 ProductService
- T018 ProductService → T020 ProductController
- T019 FileUploadService → T020 ProductController
- T022 ProductForm → T023 ProductCreateView
- T024 API服务 → T026 状态管理
- T025,T026,T027 必须在前端组件（T022-T024）完成后执行
```

## Parallel Example
```bash
# 阶段3.2: 同时启动所有测试任务（T004-T012）
Task: "API合约测试 POST /api/products 在 backend/src/test/java/com/example/productdisplay/controller/ProductControllerCreateTest.java"
Task: "API合约测试 GET /api/products/validate-name 在 backend/src/test/java/com/example/productdisplay/controller/ProductNameValidationTest.java"
Task: "文件上传合约测试 在 backend/src/test/java/com/example/productdisplay/controller/ProductImageUploadTest.java"
Task: "ProductForm.vue组件测试 在 frontend/tests/unit/components/ProductForm.spec.ts"
Task: "ProductCreateView.vue页面测试 在 frontend/tests/unit/views/ProductCreateView.spec.ts"
Task: "产品状态管理测试 在 frontend/tests/unit/stores/products.spec.ts"
Task: "完整产品创建流程集成测试 在 backend/src/test/java/com/example/productdisplay/integration/ProductCreationIntegrationTest.java"
Task: "E2E产品创建测试 在 frontend/tests/e2e/product-create.spec.ts"
Task: "文件上传E2E测试 在 frontend/tests/e2e/image-upload.spec.ts"

# 阶段3.3: 同时启动数据层任务（T013-T017）
Task: "扩展Product实体添加新字段 在 backend/src/main/java/com/example/productdisplay/entity/Product.java"
Task: "创建ProductCreateRequest DTO 在 backend/src/main/java/com/example/productdisplay/dto/ProductCreateRequest.java"
Task: "创建ProductResponse DTO 在 backend/src/main/java/com/example/productdisplay/dto/ProductResponse.java"
Task: "自定义@UniqueProductName验证注解 在 backend/src/main/java/com/example/productdisplay/validation/UniqueProductName.java"
Task: "UniqueProductNameValidator实现 在 backend/src/main/java/com/example/productdisplay/validation/UniqueProductNameValidator.java"

# 阶段3.3: 同时启动前端组件任务（T022-T024）
Task: "ProductForm.vue表单组件 在 frontend/src/components/ProductForm.vue"
Task: "ProductCreateView.vue页面组件 在 frontend/src/views/ProductCreateView.vue"
Task: "扩展产品API服务 在 frontend/src/services/productService.ts"
```

## Notes
- [P] 任务 = 不同文件，无依赖关系
- 在实现前验证测试失败
- 每个任务完成后提交
- 避免：模糊任务、相同文件冲突

## Task Generation Rules
*在main()执行期间应用*

1. **来自Contracts**:
   - product-api.yaml → 3个合约测试任务 [P]
   - 每个端点 → 实现任务

2. **来自Data Model**:
   - Product实体 → 模型扩展任务 [P]
   - DTO设计 → DTO创建任务 [P]

3. **来自User Stories**:
   - 产品创建流程 → 集成测试 [P]
   - Quickstart场景 → 验证任务

4. **排序**:
   - Setup → Tests → Models → Services → Controllers → Integration → Polish
   - 依赖关系阻止并行执行

## Validation Checklist
*由main()在返回前检查*

- [x] 所有合约都有对应测试（3个API端点 → 3个合约测试）
- [x] 所有实体都有模型任务（Product实体扩展 → T013）
- [x] 所有测试都在实现之前（T004-T012 → T013-T027）
- [x] 并行任务确实独立（不同文件路径）
- [x] 每个任务指定确切文件路径
- [x] 没有任务与其他[P]任务修改相同文件

## 总任务数: 38
**估计时间**:
- 设置和测试: 4-6小时
- 核心实现: 8-12小时
- 集成和完善: 4-6小时
- **总计**: 16-24小时

**关键里程碑**:
1. 所有测试编写完成并失败（T004-T012）
2. 后端Product实体和API完成（T013-T021）
3. 前端组件和集成完成（T022-T027）
4. 所有测试通过且性能达标（T028-T034）