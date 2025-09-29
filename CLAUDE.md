# CLAUDE.md

这个文件为 Claude Code (claude.ai/code) 在此代码库中工作时提供指导。

## 项目概述

产品展示系统 - 一个全栈Web应用，包含Spring Boot后端和Vue 3前端，实现产品信息的展示和管理。

## 技术栈

### 后端 (backend/)
- **Java 21** + **Spring Boot 3.4.0**
- **Maven** 构建工具
- **Spring Data JPA** + **H2数据库**（开发环境）
- **Springdoc OpenAPI** (Swagger文档)
- **Spring Boot Test** + **TestContainers**

### 前端 (frontend/)
- **Vue 3** + **TypeScript**
- **Vuetify 3** 组件库
- **Pinia** 状态管理
- **Vue Router 4** 路由
- **Vite** 构建工具
- **pnpm** 包管理器
- **Vitest** 单元测试 + **Playwright** E2E测试

## 开发命令

### 启动开发环境
```bash
# 完整开发环境（后端+前端）
./scripts/dev.sh

# 仅启动后端
./scripts/run-backend.sh

# 仅启动前端
./scripts/run-frontend.sh
```

### 测试
```bash
# 运行所有测试（后端+前端）
./scripts/run-tests.sh

# 后端测试
cd backend && mvn test

# 前端单元测试
cd frontend && pnpm test --run

# 前端E2E测试
cd frontend && pnpm test:e2e

# 前端类型检查
cd frontend && pnpm type-check
```

### 代码质量
```bash
# 前端Lint
cd frontend && pnpm lint
```

### 停止服务
```bash
./scripts/stop.sh
```

## 项目架构

### 后端架构 (backend/src/main/java/com/example/productdisplay/)
```
├── ProductDisplayApplication.java          # 应用入口
├── controller/
│   └── ProductController.java             # REST API控制器
├── config/
│   └── DataInitializer.java              # 数据初始化
└── exception/
    ├── GlobalExceptionHandler.java        # 全局异常处理
    └── ErrorResponse.java                 # 错误响应格式
```

### 前端架构 (frontend/src/)
```
├── main.ts                               # 应用入口
├── views/                                # 页面组件
│   ├── HomeView.vue                      # 首页
│   ├── ProductsView.vue                  # 产品列表页
│   ├── ProductDetailView.vue             # 产品详情页
│   ├── AboutView.vue                     # 关于页面
│   └── NotFoundView.vue                  # 404页面
└── stores/                               # Pinia状态管理
    ├── index.ts                          # Store入口
    ├── app.ts                            # 应用状态
    ├── products.ts                       # 产品数据状态
    └── toast.ts                          # 消息提示状态
```

## 服务地址

开发环境运行后可访问：
- **前端应用**: http://localhost:5173
- **后端API**: http://localhost:8080
- **API文档**: http://localhost:8080/swagger-ui.html
- **健康检查**: http://localhost:8080/actuator/health
- **H2控制台**: http://localhost:8080/h2-console

## 日志文件

运行时日志存储在：
- **后端日志**: `logs/backend.log`
- **前端日志**: `logs/frontend.log`

## 重要说明

1. **依赖管理**: 前端使用pnpm，后端使用Maven
2. **数据库**: 开发环境使用H2内存数据库，数据在重启后重置
3. **端口配置**: 后端8080，前端5173
4. **脚本执行**: 所有运行和调试操作必须使用`scripts/`目录下的.sh脚本
5. **日志输出**: 所有服务都配置了文件日志输出到`logs/`目录

## 开发规范

- 后端遵循Spring Boot标准约定
- 前端使用Vue 3 Composition API + TypeScript
- 代码必须通过相应的测试和类型检查
- 所有API都有OpenAPI文档描述
