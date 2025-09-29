# 数据模型: 产品创建功能

**Date**: 2025-09-29
**Phase**: 1 - 设计和合约
**Feature**: 产品创建功能

## 实体定义

### Product（产品实体）- 扩展现有

**表名**: `products`

| 字段名 | 类型 | 约束 | 描述 | 新增/现有 |
|--------|------|------|------|----------|
| id | Long | PRIMARY KEY, AUTO_INCREMENT | 产品唯一标识 | 现有 |
| name | String(255) | NOT NULL | 产品名称 | 现有 |
| category | String(100) | NOT NULL | 产品类别 | 现有 |
| price | DECIMAL(12,2) | NOT NULL, CHECK (price > 0) | 产品价格，必须大于0 | 现有 |
| description | TEXT | NULL | 产品详细描述 | 现有 |
| stockStatus | StockStatus | NOT NULL | 库存状态 (IN_STOCK, OUT_OF_STOCK) | 现有 |
| imageUrl | String(500) | NULL | 产品图片URL | **新增** |
| createdAt | LocalDateTime | NOT NULL | 创建时间 | **新增** |
| updatedAt | LocalDateTime | NOT NULL | 更新时间 | **新增** |
| stockQuantity | Integer | NOT NULL | 库存数量 | **新增** |
| specifications | String | NULL | 详细规格（JSON格式） | **新增** |
| supplierInfo | String(500) | NULL | 供应商信息 | **新增** |

### 验证规则

1. **产品名称唯一性**
   - 应用层验证: @UniqueProductName注解（业务需求）
   - 错误处理: 返回409 Conflict状态码
   - 注：基础实体本身不强制唯一，但业务层面要求唯一

2. **价格验证**
   - 范围: 0.01 <= price <= 999999999.99
   - 精度: 最多2位小数
   - 验证注解: @Positive @Digits(integer=10, fraction=2)

3. **图片验证**
   - 文件类型: JPG, PNG (MIME类型验证)
   - 文件大小: <= 2MB
   - URL格式: 有效URL格式验证
   - 存储: imageUrl字段存储访问路径

4. **必填字段验证**
   - name: @NotBlank @Size(min=1, max=100)
   - category: @NotBlank @Size(min=1, max=50)
   - price: @NotNull @Positive @Digits(integer=10, fraction=2)
   - stockStatus: @NotNull
   - stockQuantity: @NotNull @Min(0)

## 状态转换

### 产品生命周期
```
[创建] → [有效] → [可更新] → [可删除]
   ↓        ↓         ↓          ↓
[验证] → [保存] → [展示] → [归档]
```

**状态说明**:
1. **创建**: 用户输入基本信息，客户端验证
2. **验证**: 服务端验证所有字段和业务规则
3. **保存**: 持久化到数据库，生成创建时间戳
4. **展示**: 立即在产品列表中可见
5. **后续操作**: 支持更新和删除（未来功能）

## 关系模型

### 当前关系
```
Product (独立实体)
  - 无外键关系
  - 自包含所有产品信息
```

### 未来扩展关系
```
Product
  ├── ProductImage (1:n) - 多图片支持
  ├── ProductCategory (n:1) - 类别表规范化
  ├── ProductReview (1:n) - 产品评价
  └── ProductInventory (1:1) - 库存详情
```

## DTO设计

### ProductCreateRequest
```java
public class ProductCreateRequest {
    @NotBlank @Size(min=1, max=100)
    private String name;

    @NotBlank @Size(min=1, max=50)
    private String category;

    @NotNull @Positive @Digits(integer=10, fraction=2)
    private BigDecimal price;

    @Size(max=1000)
    private String description;

    @Size(max=2000)
    private String specifications;

    @NotNull
    private StockStatus stockStatus;

    @NotNull @Min(0)
    private Integer stockQuantity;

    @Size(max=500)
    private String supplierInfo;

    // 图片通过MultipartFile单独处理，生成imageUrl
}
```

### ProductResponse
```java
public class ProductResponse {
    private Long id;
    private String name;
    private String category;
    private BigDecimal price;
    private String description;
    private String specifications;
    private StockStatus stockStatus;
    private Integer stockQuantity;
    private String supplierInfo;
    private String imageUrl;  // 访问URL，非存储路径
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

## 数据访问模式

### Repository接口扩展
```java
public interface ProductRepository extends JpaRepository<Product, Long> {
    // 现有方法
    List<Product> findAll();
    Optional<Product> findById(Long id);

    // 新增方法
    boolean existsByName(String name);
    @Query("SELECT COUNT(p) > 0 FROM Product p WHERE p.name = :name AND p.id != :id")
    boolean existsByNameAndIdNot(@Param("name") String name, @Param("id") Long id);
}
```

### 查询优化
1. **唯一性检查优化**: existsByName比findByName效率更高
2. **索引策略**: name字段UNIQUE索引自动优化查询
3. **分页支持**: 为未来产品列表分页做准备

## 数据迁移策略

### 开发环境（H2）
```sql
-- 扩展现有products表，添加新字段
ALTER TABLE products ADD COLUMN image_url VARCHAR(500);
ALTER TABLE products ADD COLUMN specifications TEXT;
ALTER TABLE products ADD COLUMN supplier_info VARCHAR(500);
ALTER TABLE products ADD COLUMN stock_quantity INTEGER DEFAULT 0;

-- 注：created_at, updated_at 已存在于基础结构中
-- 产品名称唯一性通过业务层验证，不添加数据库约束
```

### 数据完整性
1. **现有数据兼容**: 新字段允许NULL，现有数据不受影响
2. **默认值策略**: created_at/updated_at使用当前时间戳
3. **回滚计划**: DROP COLUMN操作可回滚新增字段

## 测试数据策略

### 测试用例数据
```java
// 有效产品数据
Product validProduct = Product.builder()
    .name("测试产品-" + UUID.randomUUID())
    .category("电子产品")
    .price(new BigDecimal("99.99"))
    .description("测试产品描述")
    .specifications("{\"brand\":\"测试品牌\",\"model\":\"T001\"}")
    .stockStatus(StockStatus.IN_STOCK)
    .stockQuantity(50)
    .supplierInfo("测试供应商")
    .imageUrl("https://example.com/test-image.jpg")
    .build();

// 边界值测试
Product boundaryProduct = Product.builder()
    .name("A") // 最小长度
    .category("B") // 最小长度
    .price(new BigDecimal("0.01")) // 最小价格
    .stockStatus(StockStatus.OUT_OF_STOCK)
    .stockQuantity(0)
    .build();
```

### 数据清理
- 测试后删除测试数据
- 图片文件清理
- H2重启自动清理

---
**设计完成**: 2025-09-29
**下一步**: API合约定义