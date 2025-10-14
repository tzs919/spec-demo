package com.example.productdisplay.controller;

import com.example.productdisplay.dto.ProductCreateRequest;
import com.example.productdisplay.dto.ProductResponse;
import com.example.productdisplay.model.Product;
import com.example.productdisplay.model.StockStatus;
import com.example.productdisplay.service.FileUploadService;
import com.example.productdisplay.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

    @Autowired
    private FileUploadService fileUploadService;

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
     * 创建产品
     */
    @PostMapping(value = "/products", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "创建新产品", description = "创建一个新的产品记录")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "产品创建成功",
                    content = @Content(mediaType = "application/json",
                                     schema = @Schema(implementation = ProductResponse.class))),
        @ApiResponse(responseCode = "400", description = "请求参数错误",
                    content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "409", description = "产品名称已存在",
                    content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "500", description = "服务器内部错误",
                    content = @Content(mediaType = "application/json"))
    })
    public ResponseEntity<ProductResponse> createProduct(
            @Parameter(description = "产品信息", required = true)
            @Valid @ModelAttribute ProductCreateRequest request,

            @Parameter(description = "产品图片")
            @RequestPart(required = false) MultipartFile image) {

        logger.info("创建产品请求 - 名称: {}, 分类: {}", request.getName(), request.getCategory());

        try {
            Product createdProduct = productService.createProduct(request, image);
            ProductResponse response = ProductResponse.fromProduct(createdProduct);

            logger.info("产品创建成功 - ID: {}, 名称: {}", createdProduct.getId(), createdProduct.getName());
            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (IllegalArgumentException e) {
            logger.warn("产品创建参数错误: {}", e.getMessage());
            if (e.getMessage().contains("产品名称已存在")) {
                throw new ProductNameExistsException(e.getMessage());
            }
            throw e;
        } catch (Exception e) {
            logger.error("创建产品时发生错误", e);
            throw new RuntimeException("创建产品失败: " + e.getMessage(), e);
        }
    }

    /**
     * 验证产品名称是否可用
     */
    @GetMapping("/products/validate-name")
    @Operation(summary = "验证产品名称", description = "检查产品名称是否已被使用")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "返回验证结果",
                    content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "400", description = "请求参数错误",
                    content = @Content(mediaType = "application/json"))
    })
    public ResponseEntity<Map<String, Object>> validateProductName(
            @Parameter(description = "产品名称", required = true)
            @RequestParam @NotBlank(message = "产品名称不能为空") String name,

            @Parameter(description = "排除的产品ID（用于编辑时）")
            @RequestParam(required = false) Long excludeId) {

        logger.info("验证产品名称 - 名称: {}, 排除ID: {}", name, excludeId);

        Map<String, Object> result = new HashMap<>();

        boolean available = excludeId == null
            ? productService.isProductNameAvailable(name)
            : productService.isProductNameAvailable(name, excludeId);

        result.put("available", available);
        result.put("message", available ? "产品名称可用" : "产品名称已存在");

        return ResponseEntity.ok(result);
    }

    /**
     * 上传产品图片
     */
    @PostMapping("/products/upload-image")
    @Operation(summary = "上传产品图片", description = "上传产品图片文件")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "图片上传成功",
                    content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "400", description = "文件验证失败",
                    content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "500", description = "上传失败",
                    content = @Content(mediaType = "application/json"))
    })
    public ResponseEntity<Map<String, String>> uploadImage(
            @Parameter(description = "图片文件", required = true)
            @RequestParam("image") MultipartFile image) {

        logger.info("上传产品图片 - 文件名: {}, 大小: {} bytes",
                   image.getOriginalFilename(), image.getSize());

        try {
            // 验证文件大小
            if (image.getSize() > 2 * 1024 * 1024) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "文件大小超过限制(最大2MB)");
                return ResponseEntity.badRequest().body(error);
            }

            // 验证文件类型
            String contentType = image.getContentType();
            if (contentType == null || (!contentType.equals("image/jpeg") && !contentType.equals("image/png"))) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "不支持的文件类型");
                return ResponseEntity.badRequest().body(error);
            }

            String imageUrl = fileUploadService.uploadProductImage(image);

            Map<String, String> response = new HashMap<>();
            response.put("imageUrl", imageUrl);
            response.put("message", "图片上传成功");

            logger.info("图片上传成功 - URL: {}", imageUrl);
            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            logger.warn("图片上传验证失败: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        } catch (Exception e) {
            logger.error("图片上传失败", e);
            Map<String, String> error = new HashMap<>();
            error.put("error", "图片上传失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * 产品名称已存在异常
     */
    public static class ProductNameExistsException extends RuntimeException {
        public ProductNameExistsException(String message) {
            super(message);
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