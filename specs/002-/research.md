# Research: 产品添加功能

**Date**: 2025-09-29
**Phase**: 0 - Outline & Research
**Feature**: 产品添加功能

## 技术决策研究

### 1. 文件上传处理（Spring Boot）

**决策**: 使用Spring Boot MultipartFile + 本地文件存储
**原因**:
- 开发环境简单性，无需外部存储服务
- Spring Boot内置支持，配置简单
- 与现有H2内存数据库架构一致

**考虑的替代方案**:
- 云存储（AWS S3, Azure Blob）- 复杂度过高，开发环境不需要
- 数据库BLOB存储 - 性能问题，2MB限制使其不可行

**实施要点**:
- 配置文件大小限制：spring.servlet.multipart.max-file-size=2MB
- 文件类型验证：检查Content-Type和文件扩展名
- 存储路径：项目内uploads/目录

### 2. 前端图片上传（Vue 3 + Vuetify）

**决策**: 使用Vuetify v-file-input组件 + axios multipart上传
**原因**:
- Vuetify内置组件，UI一致性
- 支持文件预览和验证
- axios multipart支持进度显示

**考虑的替代方案**:
- 原生HTML input - 缺少UI一致性和高级功能
- 第三方上传组件 - 不必要的复杂性

**实施要点**:
- 客户端文件类型验证
- 文件大小检查
- 上传进度显示
- 错误处理和重试机制

### 3. 产品唯一性验证

**决策**: 数据库约束 + Spring Validation
**原因**:
- 数据库级约束确保数据完整性
- Spring Validation提供用户友好的错误消息
- 双重验证防止竞态条件

**考虑的替代方案**:
- 仅客户端验证 - 不安全，可被绕过
- 仅数据库约束 - 错误消息不友好

**实施要点**:
- 数据库：Product表name字段添加UNIQUE约束
- 后端：自定义@UniqueProductName验证注解
- 前端：实时验证API调用

### 4. 价格验证和格式化

**决策**: BigDecimal + 自定义验证器
**原因**:
- BigDecimal避免浮点精度问题
- 金融计算标准做法
- 支持精确的小数控制

**考虑的替代方案**:
- Double/Float - 精度问题
- 整数分 - 对用户不友好

**实施要点**:
- 后端：BigDecimal with scale=2
- 验证：@Positive + @Digits(integer=10, fraction=2)
- 前端：数字输入组件with步长0.01

### 5. 测试策略

**决策**: 分层测试架构
**组件级测试**:
- 单元测试：Service层逻辑测试
- 集成测试：Controller + Repository测试
- 前端组件测试：Vue Test Utils + Vitest

**E2E测试**:
- Playwright：完整用户流程测试
- 包括文件上传、验证和错误处理场景

**原因**:
- 符合测试驱动开发原则
- 全面覆盖关键业务逻辑
- 自动化回归测试

## 依赖分析

### 后端新增依赖
- 无需新增，Spring Boot Web包含MultipartFile支持
- 使用现有的Spring Validation和JPA

### 前端新增依赖
- 无需新增，Vuetify和axios已包含所需功能
- 复用现有的状态管理和路由

## 集成点分析

### 与现有系统集成
1. **数据模型扩展**: 扩展现有Product实体，保持向后兼容
2. **API扩展**: 在现有ProductController添加POST端点
3. **前端路由**: 在现有路由器添加/products/add路由
4. **状态管理**: 扩展现有products store

### 潜在冲突点
1. **数据库迁移**: 需要H2数据库schema更新，重启时重置
2. **文件存储**: 需要创建uploads目录和权限配置
3. **路由冲突**: 确保/products/add不与现有路由冲突

## 性能考虑

### 文件上传优化
- 2MB限制防止内存溢出
- 异步上传避免阻塞UI
- 文件类型预验证减少网络传输

### 数据库性能
- Product name字段索引（UNIQUE约束自动创建）
- 批量查询优化（如需要分页）

## 安全考虑

### 文件上传安全
- MIME类型验证
- 文件扩展名白名单
- 文件内容扫描（基础检查）
- 上传目录权限限制

### 输入验证
- 所有用户输入服务端验证
- XSS防护（Spring Boot自动）
- SQL注入防护（JPA参数化查询）

## 部署考虑

### 开发环境
- 本地文件存储，重启保持
- H2控制台调试数据库
- 热重载支持

### 生产环境准备
- 文件存储迁移计划（本地→云存储）
- 数据库迁移（H2→PostgreSQL等）
- 环境配置外部化

---
**研究完成**: 2025-09-29
**下一步**: Phase 1 - 设计和合约定义