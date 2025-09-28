# 快速启动指南：产品展示系统

**项目**: 产品展示系统
**更新时间**: 2025-09-28

## 系统概述

产品展示系统是一个前后端分离的Web应用，用户可以浏览产品列表并查看产品详情。后端使用Spring Boot + H2数据库，前端使用Vue 3 + Vuetify 3。

## 系统要求

### 开发环境
- **Java**: 21+
- **Node.js**: 18+
- **Maven**: 3.8+
- **pnpm**: 8+

### 生产环境
- **操作系统**: Linux/Windows/macOS
- **内存**: 2GB+
- **硬盘**: 1GB可用空间

## 快速开始

### 1. 克隆项目（将来）
```bash
git clone <repository-url>
cd product-display-system
```

### 2. 后端启动

```bash
# 进入后端目录
cd backend

# 安装依赖并启动
./scripts/run-backend.sh

# 或手动启动
mvn clean spring-boot:run
```

**启动成功标识**:
- 控制台输出: `Started ProductDisplayApplication in X.X seconds`
- 访问: http://localhost:8080/actuator/health 返回 `{"status":"UP"}`

### 3. 前端启动

```bash
# 新开终端，进入前端目录
cd frontend

# 安装依赖并启动
./scripts/run-frontend.sh

# 或手动启动
pnpm install
pnpm dev
```

**启动成功标识**:
- 控制台输出: `Local: http://localhost:5173/`
- 浏览器自动打开并显示产品列表页面

### 4. 验证系统

访问以下URL验证系统正常运行：

1. **前端应用**: http://localhost:5173
2. **API健康检查**: http://localhost:8080/actuator/health
3. **API文档**: http://localhost:8080/swagger-ui.html
4. **产品列表API**: http://localhost:8080/products

## 功能验证清单

### 核心功能测试

#### ✅ 产品列表页面
- [ ] 访问首页显示产品列表
- [ ] 产品卡片显示：名称、分类、价格、库存状态
- [ ] 分页功能正常（每页20条记录）
- [ ] 分类筛选功能工作
- [ ] 库存状态筛选功能工作
- [ ] 响应式设计适配不同屏幕尺寸

#### ✅ 产品详情页面
- [ ] 点击"详细"按钮跳转到详情页
- [ ] 详情页显示完整产品信息
- [ ] 产品图片正常显示（或显示占位图）
- [ ] 规格信息格式化显示
- [ ] 返回列表功能正常

#### ✅ API接口测试
- [ ] GET /products 返回产品列表
- [ ] GET /products/{id} 返回产品详情
- [ ] GET /products/categories 返回分类列表
- [ ] 分页参数正确处理
- [ ] 错误情况返回适当的HTTP状态码

### 性能验证

#### ✅ 响应时间
- [ ] API响应时间 < 200ms (95百分位)
- [ ] 页面首次加载时间 < 3秒
- [ ] 页面切换响应流畅

#### ✅ 并发测试
- [ ] 支持5个并发用户同时访问
- [ ] 支持20个并发用户同时访问
- [ ] 支持50个并发用户同时访问

### 数据验证

#### ✅ 初始数据
- [ ] 数据库包含100条产品记录
- [ ] 数据分布在5个主要分类中
- [ ] 价格数据格式正确（精确到分）
- [ ] 库存状态数据一致性

## 开发工作流

### 日常开发

```bash
# 启动开发环境
./scripts/setup-dev.sh

# 运行测试
./scripts/run-tests.sh

# 代码质量检查
./scripts/run-lint.sh
```

### 测试执行

```bash
# 后端测试
cd backend
mvn test

# 前端单元测试
cd frontend
pnpm test

# E2E测试
cd frontend
pnpm test:e2e
```

### 构建部署

```bash
# 后端构建
cd backend
mvn clean package

# 前端构建
cd frontend
pnpm build

# Docker构建（可选）
docker build -t product-display-backend ./backend
docker build -t product-display-frontend ./frontend
```

## 故障排除

### 常见问题

#### 后端启动失败
```bash
# 检查Java版本
java -version  # 应该是21+

# 检查端口占用
lsof -i :8080

# 清理并重新构建
mvn clean compile
```

#### 前端启动失败
```bash
# 检查Node.js版本
node -v  # 应该是18+

# 清理依赖重新安装
rm -rf node_modules
pnpm install

# 检查端口占用
lsof -i :5173
```

#### 数据库问题
```bash
# H2数据库控制台（开发模式）
# 访问: http://localhost:8080/h2-console
# JDBC URL: jdbc:h2:mem:testdb
# 用户名: sa
# 密码: (空)
```

### 日志查看

#### 后端日志
```bash
# 应用日志
tail -f logs/application.log

# Spring Boot控制台输出
# 查看启动终端输出
```

#### 前端日志
```bash
# 开发服务器日志
# 查看Vite终端输出

# 浏览器控制台
# F12 -> Console查看前端错误
```

## 开发工具配置

### IDE推荐设置

#### IntelliJ IDEA (后端)
- 安装Spring Boot插件
- 配置Java 21 SDK
- 启用自动导入和格式化

#### VS Code (前端)
- 安装Vue官方插件
- 配置TypeScript支持
- 启用ESLint和Prettier

### API测试工具

#### Postman集合
导入后端API测试集合：
```bash
# 导入contracts/product-api.yaml到Postman
# 或使用curl命令测试API
curl http://localhost:8080/products
```

## 下一步开发

### 即将实现的功能
1. 用户认证授权系统
2. 产品搜索功能
3. 购物车功能
4. 订单管理系统

### 架构扩展计划
1. 微服务架构迁移
2. 缓存层集成（Redis）
3. 消息队列集成（RabbitMQ）
4. 监控和日志系统

## 技术支持

### 文档资源
- [API文档](./contracts/product-api.yaml)
- [数据模型](./data-model.md)
- [技术研究](./research.md)

### 问题反馈
如遇到问题，请提供以下信息：
1. 操作系统和版本
2. Java/Node.js版本
3. 错误信息和日志
4. 复现步骤

## 版本历史

- **v1.0.0** (2025-09-28): 初始版本，基础产品展示功能
- **v1.1.0** (计划): 搜索和筛选增强
- **v2.0.0** (计划): 用户系统和购物功能