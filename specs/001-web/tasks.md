# 任务清单：产品展示系统

**输入**: 来自 `/specs/001-web/` 的设计文档
**前置条件**: plan.md, research.md, data-model.md, contracts/product-api.yaml, quickstart.md

## 执行流程 (主流程)
```
1. 从功能目录加载 plan.md ✓
   → 技术栈: Java 21, Vue 3 + TypeScript, Spring Boot 3, Vuetify 3
   → 结构: backend/, frontend/, scripts/
2. 加载设计文档 ✓:
   → data-model.md: Product实体和DTO
   → contracts/product-api.yaml: 3个端点 + 错误处理
   → research.md: 技术决策和最佳实践
3. 按类别生成任务 ✓:
   → 设置: Spring Boot + Vue 3 项目初始化
   → 测试: 3个API端点的契约测试 (TDD)
   → 核心: Product模型、服务、控制器、Vue组件
   → 集成: 数据库、API客户端、路由
   → 完善: 单元测试、E2E测试、性能优化
4. 应用任务规则 ✓:
   → 不同文件 = [P] 并行标记
   → 测试优先于实现 (TDD)
   → 依赖关系明确标记
```

## 格式: `[ID] [P?] 描述`
- **[P]**: 可以并行运行（不同文件，无依赖）
- 描述中包含具体文件路径

## 路径约定
- **Web应用**: `backend/src/`, `frontend/src/`
- **开发脚本**: `scripts/`
- **测试**: 后端测试在 `backend/src/test/`, 前端测试在 `frontend/tests/`

## 阶段 3.1: 环境设置
- [x] T001 在 backend/ 目录创建后端Spring Boot项目结构
- [x] T002 在 frontend/ 目录创建前端Vue 3项目结构
- [x] T003 [P] 在 backend/src/main/resources/ 配置H2数据库和application.yml
- [x] T004 [P] 在 scripts/ 目录设置开发脚本
- [x] T005 为前后端配置测试环境

## 阶段 3.2: 测试优先 (TDD) ⚠️ 必须在3.3之前完成
**关键：这些测试必须编写完成并且必须失败，然后才能进行任何实现**
- [x] T006 [P] 在 backend/src/test/java/integration/ProductApiTest.java 中编写GET /products的契约测试
- [x] T007 [P] 在 backend/src/test/java/integration/ProductDetailApiTest.java 中编写GET /products/{id}的契约测试
- [x] T008 [P] 在 backend/src/test/java/integration/ProductCategoriesApiTest.java 中编写GET /products/categories的契约测试
- [x] T009 [P] 在 backend/src/test/java/integration/ProductPaginationTest.java 中编写分页功能集成测试
- [x] T010 [P] 在 backend/src/test/java/integration/ProductFilterTest.java 中编写筛选功能集成测试
- [x] T011 [P] 在 backend/src/test/java/integration/ProductErrorHandlingTest.java 中编写错误处理集成测试
- [x] T011a [P] 在 backend/src/test/java/integration/ProductPerformanceTest.java 中编写API响应时间测试(200ms要求)
- [x] T011b [P] 在 backend/src/test/java/integration/ProductBoundaryTest.java 中编写边界条件测试(空数据、连接失败等)

## 阶段 3.3: 后端核心实现（仅在测试失败后）
- [ ] T012 [P] 在 backend/src/main/java/com/example/productdisplay/model/Product.java 中创建Product实体模型
- [ ] T013 [P] 在 backend/src/main/java/com/example/productdisplay/repository/ProductRepository.java 中创建ProductRepository接口
- [ ] T014 [P] 在 backend/src/main/java/com/example/productdisplay/config/DataInitializer.java 中创建100个产品的数据初始化器
- [ ] T015 [P] 在 backend/src/main/java/com/example/productdisplay/service/ProductService.java 中实现ProductService业务逻辑
- [ ] T016 在 backend/src/main/java/com/example/productdisplay/controller/ProductController.java 中实现ProductController REST API
- [ ] T017 在 backend/src/main/java/com/example/productdisplay/exception/ 中实现异常处理
- [ ] T017a [P] 在 backend/src/main/java/com/example/productdisplay/validation/ 中实现输入验证
- [ ] T018 在 backend/src/main/java/com/example/productdisplay/ProductDisplayApplication.java 中配置Spring Boot
- [ ] T019 [P] 在 backend/src/main/resources/logback-spring.xml 中配置日志
- [ ] T020 [P] 在 backend/pom.xml 中使用Springdoc设置API文档
- [ ] T021 在 backend/src/test/java/unit/ 中编写后端单元测试

## 阶段 3.4: 前端核心实现
- [ ] T022 [P] 在 frontend/src/types/product.ts 中定义TypeScript类型
- [ ] T023 [P] 在 frontend/src/services/productService.ts 中实现ProductService API客户端
- [ ] T024 [P] 在 frontend/src/router/index.ts 中配置路由
- [ ] T025 [P] 在 frontend/src/plugins/vuetify.ts 中设置和配置Vuetify
- [ ] T026 [P] 在 frontend/src/components/ProductList.vue 中创建ProductList组件
- [ ] T027 [P] 在 frontend/src/components/ProductDetail.vue 中创建ProductDetail组件
- [ ] T028 在 frontend/src/pages/HomePage.vue 中实现主页
- [ ] T029 在 frontend/src/pages/ProductDetailPage.vue 中实现产品详情页
- [ ] T030 [P] 在 frontend/src/components/common/LoadingSpinner.vue 中创建加载指示器组件
- [ ] T030a [P] 在 frontend/src/components/common/ErrorBoundary.vue 中创建错误边界组件
- [ ] T030b [P] 在 frontend/src/components/common/NetworkError.vue 中创建网络错误提示组件
- [ ] T030c [P] 在 frontend/src/components/common/EmptyState.vue 中创建空状态组件
- [ ] T031 [P] 在 frontend/src/components/common/Pagination.vue 中创建分页组件
- [ ] T032 [P] 在 frontend/src/components/common/ProductFilter.vue 中创建筛选组件
- [ ] T033 在 frontend/tests/unit/ 中编写前端单元测试

## 阶段 3.5: 集成
- [ ] T034 验证前后端API集成
- [ ] T035 前端路由和导航流程
- [ ] T036 数据流验证（API → Service → Components）
- [ ] T037 错误处理集成（API错误 → UI反馈）
- [ ] T038 加载状态集成
- [ ] T039 在 backend/src/main/java/com/example/productdisplay/config/WebConfig.java 中配置CORS

## 阶段 3.6: E2E测试和验证
- [ ] T040 [P] 在 frontend/tests/e2e/product-display.spec.ts 中编写E2E测试场景
- [ ] T041 [P] 在 frontend/tests/e2e/product-list.spec.ts 中编写产品列表浏览E2E测试
- [ ] T042 [P] 在 frontend/tests/e2e/product-detail.spec.ts 中编写产品详情查看E2E测试
- [ ] T043 [P] 在 frontend/tests/e2e/product-filter.spec.ts 中编写筛选和分页E2E测试
- [ ] T043a [P] 在 frontend/tests/e2e/error-handling.spec.ts 中编写错误处理E2E测试
- [ ] T043b [P] 在 frontend/tests/e2e/performance.spec.ts 中编写页面加载性能测试(3秒要求)

## 阶段 3.7: 完善和性能优化
- [ ] T044 性能优化：确保API响应时间<200ms(95百分位)和页面加载时间<3秒
- [ ] T045 开发脚本验证和测试
- [ ] T046 [P] 更新 README.md 和 docs/ 中的文档
- [ ] T047 代码质量检查（lint、格式化、类型检查）
- [ ] T048 按照 quickstart.md 场景进行最终手动测试
- [ ] T049 [P] 使用Spring Actuator设置性能监控
- [ ] T050 生产就绪配置和部署准备

## 依赖关系
- 设置阶段（T001-T005）必须在其他阶段之前完成
- 测试阶段（T006-T011b）必须完成并失败，然后才能实现（T012-T033）
- 后端核心（T012-T021）为前端实现（T022-T033）提供支持
- 错误处理组件（T030-T030c）必须在集成阶段之前完成
- 核心实现（T012-T033）在集成（T034-T039）之前
- 集成（T034-T039）在E2E测试（T040-T043b）之前
- 实现完成后才能进行完善（T044-T050）

## 并行执行示例

### 设置阶段（T001-T005）
```
任务: "在 backend/ 目录创建后端Spring Boot项目结构"
任务: "在 frontend/ 目录创建前端Vue 3项目结构"
任务: "在 backend/src/main/resources/ 配置H2数据库和application.yml"
任务: "在 scripts/ 目录设置开发脚本"
```

### 契约测试阶段（T006-T011b）
```
任务: "在 backend/src/test/java/integration/ProductApiTest.java 中编写GET /products的契约测试"
任务: "在 backend/src/test/java/integration/ProductDetailApiTest.java 中编写GET /products/{id}的契约测试"
任务: "在 backend/src/test/java/integration/ProductCategoriesApiTest.java 中编写GET /products/categories的契约测试"
任务: "在 backend/src/test/java/integration/ProductPaginationTest.java 中编写分页功能集成测试"
任务: "在 backend/src/test/java/integration/ProductFilterTest.java 中编写筛选功能集成测试"
任务: "在 backend/src/test/java/integration/ProductErrorHandlingTest.java 中编写错误处理集成测试"
任务: "在 backend/src/test/java/integration/ProductPerformanceTest.java 中编写API响应时间测试(200ms要求)"
任务: "在 backend/src/test/java/integration/ProductBoundaryTest.java 中编写边界条件测试(空数据、连接失败等)"
```

### 后端核心实现（T012-T021）
```
任务: "在 backend/src/main/java/com/example/productdisplay/model/Product.java 中创建Product实体模型"
任务: "在 backend/src/main/java/com/example/productdisplay/repository/ProductRepository.java 中创建ProductRepository接口"
任务: "在 backend/src/main/java/com/example/productdisplay/config/DataInitializer.java 中创建100个产品的数据初始化器"
任务: "在 backend/src/main/java/com/example/productdisplay/service/ProductService.java 中实现ProductService业务逻辑"
任务: "在 backend/src/main/resources/logback-spring.xml 中配置日志"
任务: "在 backend/pom.xml 中使用Springdoc设置API文档"
```

### 前端核心实现（T022-T033）
```
任务: "在 frontend/src/types/product.ts 中定义TypeScript类型"
任务: "在 frontend/src/services/productService.ts 中实现ProductService API客户端"
任务: "在 frontend/src/router/index.ts 中配置路由"
任务: "在 frontend/src/plugins/vuetify.ts 中设置和配置Vuetify"
任务: "在 frontend/src/components/ProductList.vue 中创建ProductList组件"
任务: "在 frontend/src/components/ProductDetail.vue 中创建ProductDetail组件"
任务: "在 frontend/src/components/common/LoadingSpinner.vue 中创建加载指示器组件"
任务: "在 frontend/src/components/common/ErrorBoundary.vue 中创建错误边界组件"
任务: "在 frontend/src/components/common/NetworkError.vue 中创建网络错误提示组件"
任务: "在 frontend/src/components/common/EmptyState.vue 中创建空状态组件"
任务: "在 frontend/src/components/common/Pagination.vue 中创建分页组件"
任务: "在 frontend/src/components/common/ProductFilter.vue 中创建筛选组件"
```

## 说明
- [P] 任务 = 不同文件，组内无依赖
- 在实现任何后端逻辑之前，验证所有契约测试都失败
- 前端实现可以在后端实体和基本API可用后开始
- 完成每个阶段后提交
- 遵循TDD原则：红色（失败测试）→ 绿色（通过实现）→ 重构

## 应用的任务生成规则

1. **来自契约（product-api.yaml）**：
   - 3个端点 → 8个契约测试任务 [P]（T006-T011b，包含性能和边界条件测试）
   - 每个端点 → 对应的实现任务（T015-T016）

2. **来自数据模型（data-model.md）**：
   - Product实体 → 模型创建任务 [P]（T012）
   - DTO → 类型定义任务 [P]（T022）
   - Repository模式 → 存储库任务 [P]（T013）
   - 业务逻辑 → 服务任务 [P]（T015）

3. **来自用户故事（quickstart.md）**：
   - 产品列表浏览 → 组件和E2E测试（T026, T041）
   - 产品详情查看 → 组件和E2E测试（T027, T042）
   - 分类筛选 → 筛选组件和测试（T032, T043）

4. **应用的排序**：
   - 设置 → 测试 → 模型 → 服务 → 控制器 → UI → 集成 → 完善
   - 后端模型在前端类型之前
   - API测试在API实现之前
   - 组件在集成之前

## 验证清单 ✓

- [x] 所有契约都有对应的测试（T006-T011b涵盖所有3个端点+性能+边界条件）
- [x] 所有实体都有模型任务（T012创建Product实体）
- [x] 所有测试都在实现之前（阶段3.2在3.3之前）
- [x] 并行任务真正独立（不同文件，无共享状态）
- [x] 每个任务都指定了确切的文件路径
- [x] 没有任务修改与另一个[P]任务相同的文件
- [x] 遵循TDD原则（测试优先，然后实现）
- [x] 依赖关系清楚记录
- [x] 正确应用plan.md中的技术栈（Java 21, Vue 3, Spring Boot 3, Vuetify 3）
- [x] 错误处理需求有充分的任务覆盖（T030-T030c, T043a）
- [x] 性能要求有明确的测试任务（T011a, T043b, T044）
- [x] 输入验证和安全要求有对应任务（T017a, T039）

## 实施监控和验证

### 任务估算验证
- **预估任务数**: 58个任务（包含8个新增的错误处理和性能测试任务）
- **监控指标**: 实际完成时间 vs 预估时间，任务复杂度评估准确性
- **调整机制**: 每完成一个阶段后评估下一阶段的任务估算

### 性能要求跟踪
- **API响应时间**: 目标<200ms(95百分位) - 通过T011a验证
- **页面加载时间**: 目标<3秒 - 通过T043b验证
- **并发用户支持**: 目标1-50用户 - 通过负载测试验证
- **监控工具**: Spring Actuator (T049) + 前端性能监控

### 质量门禁验证
- **TDD执行**: 确保所有测试(T006-T011b)先于实现(T012+)
- **错误处理完整性**: 验证5种边界条件的处理效果
- **文档同步**: 确保实施过程中文档与代码保持一致