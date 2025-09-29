package com.example.productdisplay.controller;

import com.example.productdisplay.model.Product;
import com.example.productdisplay.model.StockStatus;
import com.example.productdisplay.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 产品控制器
 * 提供产品相关的REST API端点
 */
@RestController
@RequestMapping("/api")
@Validated
@Tag(name = "产品管理", description = "产品展示系统API")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ProductController {

    private static final Logger logger = LoggerFactory.getLogger(ProductController.class);

    @Autowired
    private ProductService productService;

    /**
     * 获取产品列表
     * 支持分页、分类筛选和库存状态筛选
     */
    @GetMapping("/products")
    @Operation(summary = "获取产品列表", description = "获取所有产品的分页列表，支持按分类筛选")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "成功获取产品列表",
                    content = @Content(mediaType = "application/json",
                                     schema = @Schema(implementation = Page.class))),
        @ApiResponse(responseCode = "400", description = "请求参数错误",
                    content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "500", description = "服务器内部错误",
                    content = @Content(mediaType = "application/json"))
    })
    public ResponseEntity<Page<Product>> getProducts(
            @Parameter(description = "页码（从0开始）", example = "0")
            @RequestParam(defaultValue = "0") @Min(0) Integer page,

            @Parameter(description = "每页大小", example = "20")
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) Integer size,

            @Parameter(description = "产品分类筛选", example = "电子产品")
            @RequestParam(required = false) String category,

            @Parameter(description = "库存状态筛选", example = "IN_STOCK")
            @RequestParam(required = false) String stockStatus) {

        logger.info("获取产品列表请求 - page: {}, size: {}, category: {}, stockStatus: {}",
                   page, size, category, stockStatus);

        try {
            // 验证和转换库存状态
            StockStatus stockStatusEnum = productService.validateStockStatus(stockStatus);

            // 创建分页参数，按ID升序排序确保结果一致性
            Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());

            // 验证分页参数
            productService.validatePageable(pageable);

            // 获取产品列表
            Page<Product> products = productService.getProducts(category, stockStatusEnum, pageable);

            logger.info("返回产品列表 - 总数: {}, 当前页: {}/{}, 内容数量: {}",
                       products.getTotalElements(),
                       products.getNumber() + 1,
                       products.getTotalPages(),
                       products.getContent().size());

            return ResponseEntity.ok(products);

        } catch (IllegalArgumentException e) {
            logger.warn("产品列表查询参数错误: {}", e.getMessage());
            throw e; // 让全局异常处理器处理
        } catch (Exception e) {
            logger.error("获取产品列表时发生错误", e);
            throw new RuntimeException("获取产品列表失败", e);
        }
    }

    /**
     * 根据ID获取产品详情
     */
    @GetMapping("/products/{id}")
    @Operation(summary = "获取产品详情", description = "根据产品ID获取完整的产品详细信息")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "成功获取产品详情",
                    content = @Content(mediaType = "application/json",
                                     schema = @Schema(implementation = Product.class))),
        @ApiResponse(responseCode = "400", description = "请求参数错误",
                    content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "404", description = "产品不存在",
                    content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "500", description = "服务器内部错误",
                    content = @Content(mediaType = "application/json"))
    })
    public ResponseEntity<Product> getProductById(
            @Parameter(description = "产品ID", example = "1", required = true)
            @PathVariable @Min(1) Long id) {

        logger.info("获取产品详情请求 - ID: {}", id);

        try {
            Product product = productService.getProductById(id);

            logger.info("返回产品详情 - ID: {}, 名称: {}", product.getId(), product.getName());
            return ResponseEntity.ok(product);

        } catch (IllegalArgumentException e) {
            logger.warn("产品详情查询参数错误: {}", e.getMessage());
            throw e;
        } catch (ProductService.ProductNotFoundException e) {
            logger.warn("产品不存在 - ID: {}", id);
            throw e;
        } catch (Exception e) {
            logger.error("获取产品详情时发生错误 - ID: {}", id, e);
            throw new RuntimeException("获取产品详情失败", e);
        }
    }

    /**
     * 获取产品分类列表
     */
    @GetMapping("/products/categories")
    @Operation(summary = "获取产品分类列表", description = "获取所有可用的产品分类")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "成功获取分类列表",
                    content = @Content(mediaType = "application/json",
                                     schema = @Schema(type = "array", implementation = String.class))),
        @ApiResponse(responseCode = "500", description = "服务器内部错误",
                    content = @Content(mediaType = "application/json"))
    })
    public ResponseEntity<List<String>> getCategories() {
        logger.info("获取产品分类列表请求");

        try {
            List<String> categories = productService.getCategories();

            logger.info("返回产品分类 - 数量: {}, 分类: {}", categories.size(), categories);
            return ResponseEntity.ok(categories);

        } catch (Exception e) {
            logger.error("获取产品分类时发生错误", e);
            throw new RuntimeException("获取产品分类失败", e);
        }
    }

    /**
     * 获取统计信息（可选接口）
     */
    @GetMapping("/products/stats")
    @Operation(summary = "获取产品统计信息", description = "获取产品的统计数据")
    @ApiResponse(responseCode = "200", description = "成功获取统计信息")
    public ResponseEntity<ProductStats> getProductStats() {
        logger.info("获取产品统计信息请求");

        try {
            long totalCount = productService.getTotalCount();
            long inStockCount = productService.countByStockStatus(StockStatus.IN_STOCK);
            long outOfStockCount = productService.countByStockStatus(StockStatus.OUT_OF_STOCK);
            List<String> categories = productService.getCategories();

            ProductStats stats = new ProductStats();
            stats.setTotalProducts(totalCount);
            stats.setInStockProducts(inStockCount);
            stats.setOutOfStockProducts(outOfStockCount);
            stats.setCategoriesCount(categories.size());
            stats.setCategories(categories);

            logger.info("返回统计信息 - 总数: {}, 有货: {}, 缺货: {}, 分类数: {}",
                       totalCount, inStockCount, outOfStockCount, categories.size());

            return ResponseEntity.ok(stats);

        } catch (Exception e) {
            logger.error("获取产品统计信息时发生错误", e);
            throw new RuntimeException("获取产品统计信息失败", e);
        }
    }

    /**
     * 产品统计信息DTO
     */
    public static class ProductStats {
        private long totalProducts;
        private long inStockProducts;
        private long outOfStockProducts;
        private int categoriesCount;
        private List<String> categories;

        // Getters and Setters
        public long getTotalProducts() {
            return totalProducts;
        }

        public void setTotalProducts(long totalProducts) {
            this.totalProducts = totalProducts;
        }

        public long getInStockProducts() {
            return inStockProducts;
        }

        public void setInStockProducts(long inStockProducts) {
            this.inStockProducts = inStockProducts;
        }

        public long getOutOfStockProducts() {
            return outOfStockProducts;
        }

        public void setOutOfStockProducts(long outOfStockProducts) {
            this.outOfStockProducts = outOfStockProducts;
        }

        public int getCategoriesCount() {
            return categoriesCount;
        }

        public void setCategoriesCount(int categoriesCount) {
            this.categoriesCount = categoriesCount;
        }

        public List<String> getCategories() {
            return categories;
        }

        public void setCategories(List<String> categories) {
            this.categories = categories;
        }
    }
}