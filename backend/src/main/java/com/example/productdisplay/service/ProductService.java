package com.example.productdisplay.service;

import com.example.productdisplay.model.Product;
import com.example.productdisplay.model.StockStatus;
import com.example.productdisplay.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * 产品业务逻辑服务
 * 实现产品相关的业务操作
 */
@Service
@Transactional(readOnly = true)
public class ProductService {

    private static final Logger logger = LoggerFactory.getLogger(ProductService.class);

    @Autowired
    private ProductRepository productRepository;

    /**
     * 获取产品列表（分页）
     * 支持分类和库存状态筛选
     *
     * @param category 产品分类（可选）
     * @param stockStatus 库存状态（可选）
     * @param pageable 分页参数
     * @return 分页的产品列表
     */
    public Page<Product> getProducts(String category, StockStatus stockStatus, Pageable pageable) {
        logger.debug("查询产品列表 - 分类: {}, 库存状态: {}, 分页: {}", category, stockStatus, pageable);

        Page<Product> result;

        if (category != null && !category.trim().isEmpty() && stockStatus != null) {
            // 同时按分类和库存状态筛选
            result = productRepository.findByCategoryAndStockStatus(category.trim(), stockStatus, pageable);
        } else if (category != null && !category.trim().isEmpty()) {
            // 仅按分类筛选
            result = productRepository.findByCategory(category.trim(), pageable);
        } else if (stockStatus != null) {
            // 仅按库存状态筛选
            result = productRepository.findByStockStatus(stockStatus, pageable);
        } else {
            // 无筛选条件，返回所有产品
            result = productRepository.findAll(pageable);
        }

        logger.debug("查询结果 - 总数: {}, 当前页数量: {}", result.getTotalElements(), result.getContent().size());
        return result;
    }

    /**
     * 根据ID获取产品详情
     *
     * @param id 产品ID
     * @return 产品详情
     * @throws ProductNotFoundException 产品不存在时抛出异常
     */
    public Product getProductById(Long id) {
        logger.debug("查询产品详情 - ID: {}", id);

        if (id == null || id <= 0) {
            logger.warn("无效的产品ID: {}", id);
            throw new IllegalArgumentException("产品ID必须为正整数");
        }

        Optional<Product> product = productRepository.findById(id);
        if (product.isEmpty()) {
            logger.warn("产品不存在 - ID: {}", id);
            throw new ProductNotFoundException("产品不存在: ID = " + id);
        }

        logger.debug("查询到产品: {}", product.get().getName());
        return product.get();
    }

    /**
     * 获取所有产品分类
     *
     * @return 分类列表
     */
    public List<String> getCategories() {
        logger.debug("查询所有产品分类");

        List<String> categories = productRepository.findDistinctCategories();
        logger.debug("查询到 {} 个分类", categories.size());

        return categories;
    }

    /**
     * 根据分类统计产品数量
     *
     * @param category 产品分类
     * @return 产品数量
     */
    public long countByCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            return productRepository.count();
        }
        return productRepository.countByCategory(category.trim());
    }

    /**
     * 根据库存状态统计产品数量
     *
     * @param stockStatus 库存状态
     * @return 产品数量
     */
    public long countByStockStatus(StockStatus stockStatus) {
        if (stockStatus == null) {
            return productRepository.count();
        }
        return productRepository.countByStockStatus(stockStatus);
    }

    /**
     * 根据分类和库存状态统计产品数量
     *
     * @param category 产品分类
     * @param stockStatus 库存状态
     * @return 产品数量
     */
    public long countByCategoryAndStockStatus(String category, StockStatus stockStatus) {
        if ((category == null || category.trim().isEmpty()) && stockStatus == null) {
            return productRepository.count();
        } else if (category == null || category.trim().isEmpty()) {
            return countByStockStatus(stockStatus);
        } else if (stockStatus == null) {
            return countByCategory(category);
        } else {
            return productRepository.countByCategoryAndStockStatus(category.trim(), stockStatus);
        }
    }

    /**
     * 获取有库存的产品列表
     *
     * @param pageable 分页参数
     * @return 有库存的产品列表
     */
    public Page<Product> getAvailableProducts(Pageable pageable) {
        logger.debug("查询有库存的产品");
        return productRepository.findAvailableProducts(pageable);
    }

    /**
     * 获取最新产品列表
     *
     * @param pageable 分页参数
     * @return 最新产品列表
     */
    public Page<Product> getNewestProducts(Pageable pageable) {
        logger.debug("查询最新产品");
        return productRepository.findNewestProducts(pageable);
    }

    /**
     * 获取热门产品列表
     *
     * @param pageable 分页参数
     * @return 热门产品列表
     */
    public Page<Product> getPopularProducts(Pageable pageable) {
        logger.debug("查询热门产品");
        return productRepository.findPopularProducts(pageable);
    }

    /**
     * 检查产品是否存在
     *
     * @param id 产品ID
     * @return 是否存在
     */
    public boolean existsById(Long id) {
        if (id == null || id <= 0) {
            return false;
        }
        return productRepository.existsById(id);
    }

    /**
     * 获取总产品数量
     *
     * @return 总数量
     */
    public long getTotalCount() {
        return productRepository.count();
    }

    /**
     * 验证分页参数
     *
     * @param pageable 分页参数
     * @throws IllegalArgumentException 分页参数无效时抛出
     */
    public void validatePageable(Pageable pageable) {
        if (pageable == null) {
            throw new IllegalArgumentException("分页参数不能为空");
        }

        if (pageable.getPageNumber() < 0) {
            throw new IllegalArgumentException("页码不能为负数");
        }

        if (pageable.getPageSize() <= 0) {
            throw new IllegalArgumentException("页大小必须大于0");
        }

        if (pageable.getPageSize() > 100) {
            throw new IllegalArgumentException("页大小不能超过100");
        }
    }

    /**
     * 验证库存状态枚举
     *
     * @param stockStatusString 库存状态字符串
     * @return 库存状态枚举
     * @throws IllegalArgumentException 库存状态无效时抛出
     */
    public StockStatus validateStockStatus(String stockStatusString) {
        if (stockStatusString == null || stockStatusString.trim().isEmpty()) {
            return null;
        }

        try {
            return StockStatus.valueOf(stockStatusString.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            logger.warn("无效的库存状态: {}", stockStatusString);
            throw new IllegalArgumentException("无效的库存状态: " + stockStatusString +
                    "。有效值为: IN_STOCK, OUT_OF_STOCK");
        }
    }

    /**
     * 产品不存在异常
     */
    public static class ProductNotFoundException extends RuntimeException {
        public ProductNotFoundException(String message) {
            super(message);
        }
    }
}