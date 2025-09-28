# 数据模型设计：产品展示系统

**项目**: 产品展示系统
**日期**: 2025-09-28
**版本**: 1.0

## 核心实体

### Product (产品)

基于功能规格中的Key Entities定义，Product是系统的核心数据实体。

#### 实体属性

| 字段名 | 类型 | 必填 | 描述 | 验证规则 |
|--------|------|------|------|----------|
| id | Long | 是 | 产品唯一标识 | 自动生成，主键 |
| name | String | 是 | 产品名称 | 长度1-100字符 |
| category | String | 是 | 产品类别 | 长度1-50字符 |
| price | BigDecimal | 是 | 产品价格 | 大于0，精度到分 |
| stockStatus | StockStatus | 是 | 库存状态 | 枚举：IN_STOCK, OUT_OF_STOCK |
| description | String | 否 | 产品描述 | 最大1000字符 |
| specifications | String | 否 | 详细规格 | 最大2000字符，JSON格式 |
| imageUrl | String | 否 | 产品图片URL | 有效URL格式 |
| stockQuantity | Integer | 是 | 库存数量 | 大于等于0 |
| supplierInfo | String | 否 | 供应商信息 | 最大500字符 |
| createdAt | LocalDateTime | 是 | 创建时间 | 自动生成 |
| updatedAt | LocalDateTime | 是 | 更新时间 | 自动更新 |

#### 枚举类型

```java
public enum StockStatus {
    IN_STOCK("有货"),
    OUT_OF_STOCK("缺货");

    private final String displayName;
}
```

#### 业务规则

1. **库存状态自动更新**: 当stockQuantity > 0时，stockStatus自动设为IN_STOCK；否则设为OUT_OF_STOCK
2. **价格精度**: 价格字段保留2位小数
3. **图片URL**: 如果未提供，使用默认占位图片
4. **分类标准化**: 产品类别使用预定义的分类体系

## 数据传输对象 (DTOs)

### ProductListDTO

用于产品列表页面显示：

```json
{
  "id": 1,
  "name": "产品名称",
  "category": "电子产品",
  "price": 999.99,
  "stockStatus": "IN_STOCK",
  "imageUrl": "https://example.com/image.jpg"
}
```

### ProductDetailDTO

用于产品详情页面显示：

```json
{
  "id": 1,
  "name": "产品名称",
  "category": "电子产品",
  "price": 999.99,
  "stockStatus": "IN_STOCK",
  "description": "产品详细描述",
  "specifications": {
    "brand": "品牌名",
    "model": "型号",
    "warranty": "1年保修"
  },
  "imageUrl": "https://example.com/image.jpg",
  "stockQuantity": 50,
  "supplierInfo": "供应商联系信息",
  "createdAt": "2025-09-28T10:00:00",
  "updatedAt": "2025-09-28T10:00:00"
}
```

## 数据关系

### 当前版本 (V1.0)
- **单一实体**: 系统目前只包含Product实体
- **无关联关系**: 符合YAGNI原则，避免过度设计

### 未来扩展考虑
- **Category实体**: 如需要分类管理功能
- **Supplier实体**: 如需要供应商管理功能
- **ProductImage实体**: 如需要多图片支持

## 数据验证规则

### 输入验证
- 所有必填字段不能为空
- 字符串长度验证
- 数值范围验证
- URL格式验证
- JSON格式验证（specifications字段）

### 业务验证
- 价格必须大于0
- 库存数量不能为负数
- 产品名称在同一分类下不能重复（可选业务规则）

## 数据初始化

### 示例数据结构

系统启动时自动初始化100条产品数据，分布在以下类别：

- **电子产品** (30条): 手机、电脑、配件等
- **服装** (25条): 男装、女装、鞋类等
- **家居用品** (20条): 家具、装饰、厨具等
- **图书** (15条): 技术书籍、小说、教育等
- **体育用品** (10条): 运动器材、户外用品等

### 价格分布
- 低价位 (0-100元): 40%
- 中价位 (100-1000元): 45%
- 高价位 (1000元以上): 15%

### 库存状态分布
- 有货: 85%
- 缺货: 15%

## 性能考虑

### 数据库索引
- 主键索引: id (自动)
- 业务索引: category (分类查询)
- 复合索引: category + stockStatus (分类库存查询)

### 分页策略
- 默认页大小: 20条记录
- 最大页大小: 100条记录
- 使用offset-limit分页（数据量小，性能足够）

## 数据迁移策略

### 版本控制
- 使用Flyway进行数据库版本管理
- SQL脚本版本命名: V1__Initial_schema.sql
- 数据脚本版本命名: V1.1__Initial_data.sql

### 向后兼容
- API版本控制策略
- 数据字段只新增，不删除
- 废弃字段标记为@Deprecated

## 安全考虑

### 数据保护
- 敏感信息脱敏（供应商联系方式）
- 输入数据清理防止XSS
- SQL注入防护（JPA自动处理）

### 访问控制
- 当前版本：完全公开读取访问
- 未来扩展：基于角色的访问控制

## 测试数据

### 单元测试
- 正常产品数据
- 边界值测试数据
- 异常输入数据

### 集成测试
- 完整产品数据集
- 分页查询测试数据
- 筛选排序测试数据

## 监控指标

### 数据质量指标
- 必填字段完整性
- 数据格式正确性
- 业务规则符合性

### 性能指标
- 查询响应时间
- 数据库连接池使用率
- 缓存命中率（如启用）