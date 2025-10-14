package com.example.productdisplay.repository;

import com.example.productdisplay.model.Product;
import com.example.productdisplay.model.StockStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 产品数据访问接口
 * 提供产品的CRUD操作和查询方法
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * 根据分类查询产品（分页）
     * @param category 产品分类
     * @param pageable 分页参数
     * @return 分页的产品列表
     */
    Page<Product> findByCategory(String category, Pageable pageable);

    /**
     * 根据库存状态查询产品（分页）
     * @param stockStatus 库存状态
     * @param pageable 分页参数
     * @return 分页的产品列表
     */
    Page<Product> findByStockStatus(StockStatus stockStatus, Pageable pageable);

    /**
     * 根据分类和库存状态查询产品（分页）
     * @param category 产品分类
     * @param stockStatus 库存状态
     * @param pageable 分页参数
     * @return 分页的产品列表
     */
    Page<Product> findByCategoryAndStockStatus(String category, StockStatus stockStatus, Pageable pageable);

    /**
     * 查询所有不同的产品分类
     * @return 分类列表
     */
    @Query("SELECT DISTINCT p.category FROM Product p ORDER BY p.category")
    List<String> findDistinctCategories();

    /**
     * 根据分类名称查询产品数量
     * @param category 分类名称
     * @return 产品数量
     */
    long countByCategory(String category);

    /**
     * 根据库存状态查询产品数量
     * @param stockStatus 库存状态
     * @return 产品数量
     */
    long countByStockStatus(StockStatus stockStatus);

    /**
     * 根据分类和库存状态查询产品数量
     * @param category 分类名称
     * @param stockStatus 库存状态
     * @return 产品数量
     */
    long countByCategoryAndStockStatus(String category, StockStatus stockStatus);

    /**
     * 根据产品名称模糊查询（分页）
     * @param name 产品名称关键字
     * @param pageable 分页参数
     * @return 分页的产品列表
     */
    Page<Product> findByNameContainingIgnoreCase(String name, Pageable pageable);

    /**
     * 查询指定价格范围内的产品（分页）
     * @param minPrice 最低价格
     * @param maxPrice 最高价格
     * @param pageable 分页参数
     * @return 分页的产品列表
     */
    @Query("SELECT p FROM Product p WHERE p.price BETWEEN :minPrice AND :maxPrice")
    Page<Product> findByPriceRange(@Param("minPrice") java.math.BigDecimal minPrice,
                                  @Param("maxPrice") java.math.BigDecimal maxPrice,
                                  Pageable pageable);

    /**
     * 查询有库存的产品（分页）
     * @param pageable 分页参数
     * @return 分页的产品列表
     */
    @Query("SELECT p FROM Product p WHERE p.stockQuantity > 0")
    Page<Product> findAvailableProducts(Pageable pageable);

    /**
     * 查询指定分类下库存不足的产品
     * @param category 产品分类
     * @param threshold 库存阈值
     * @return 库存不足的产品列表
     */
    @Query("SELECT p FROM Product p WHERE p.category = :category AND p.stockQuantity <= :threshold")
    List<Product> findLowStockProductsByCategory(@Param("category") String category,
                                               @Param("threshold") int threshold);

    /**
     * 查询最新添加的产品（分页）
     * @param pageable 分页参数
     * @return 按创建时间倒序的产品列表
     */
    @Query("SELECT p FROM Product p ORDER BY p.createdAt DESC")
    Page<Product> findNewestProducts(Pageable pageable);

    /**
     * 查询热门产品（按分类统计，可扩展为实际销量）
     * @param pageable 分页参数
     * @return 热门产品列表
     */
    @Query("SELECT p FROM Product p WHERE p.stockStatus = 'IN_STOCK' ORDER BY p.updatedAt DESC")
    Page<Product> findPopularProducts(Pageable pageable);

    /**
     * 检查产品名称是否已存在
     * @param name 产品名称
     * @return 如果存在返回true
     */
    boolean existsByName(String name);

    /**
     * 检查产品名称是否已存在（排除指定ID）
     * @param name 产品名称
     * @param id 要排除的产品ID
     * @return 如果存在返回true
     */
    @Query("SELECT COUNT(p) > 0 FROM Product p WHERE p.name = :name AND p.id != :id")
    boolean existsByNameAndIdNot(@Param("name") String name, @Param("id") Long id);
}