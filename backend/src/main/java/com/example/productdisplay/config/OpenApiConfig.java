package com.example.productdisplay.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.examples.Example;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI配置类
 * 配置Swagger UI和API文档的详细信息
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("产品展示系统 API")
                .description("""
                    基于数据库的Web产品展示系统RESTful API规范

                    ## 功能特性
                    - ✅ 产品列表查询（支持分页、筛选）
                    - ✅ 产品详情查看
                    - ✅ 产品分类管理
                    - ✅ 错误处理和验证
                    - ✅ 性能监控

                    ## 技术栈
                    - Java 21
                    - Spring Boot 3.4.0
                    - Spring Data JPA
                    - H2 内存数据库
                    - Springdoc OpenAPI 3

                    ## 性能指标
                    - API响应时间: < 200ms (95百分位)
                    - 并发支持: 1-50用户
                    - 数据规模: 100条产品记录
                    """)
                .version("1.0.0")
                .contact(new Contact()
                    .name("产品展示系统团队")
                    .email("support@productdisplay.com")
                    .url("https://github.com/example/product-display"))
                .license(new License()
                    .name("MIT License")
                    .url("https://opensource.org/licenses/MIT")))
            .servers(List.of(
                new Server().url("http://localhost:8080").description("本地开发服务器"),
                new Server().url("http://localhost:8080/api/v1").description("API v1端点")
            ))
            .components(new Components()
                .addResponses("BadRequest", new ApiResponse()
                    .description("请求参数错误")
                    .content(new Content()
                        .addMediaType("application/json", new MediaType()
                            .schema(new Schema<>().$ref("#/components/schemas/ErrorResponse"))
                            .addExamples("InvalidPage", new Example()
                                .summary("无效页码")
                                .description("页码参数小于0")
                                .value("""
                                    {
                                      "timestamp": "2025-09-28T10:00:00",
                                      "status": 400,
                                      "error": "Bad Request",
                                      "message": "Invalid parameter: page must be >= 0",
                                      "path": "/products"
                                    }"""))
                            .addExamples("InvalidSize", new Example()
                                .summary("无效页大小")
                                .description("页大小参数超出范围")
                                .value("""
                                    {
                                      "timestamp": "2025-09-28T10:00:00",
                                      "status": 400,
                                      "error": "Bad Request",
                                      "message": "Invalid parameter: size must be between 1 and 100",
                                      "path": "/products"
                                    }"""))
                            .addExamples("InvalidStockStatus", new Example()
                                .summary("无效库存状态")
                                .description("库存状态枚举值错误")
                                .value("""
                                    {
                                      "timestamp": "2025-09-28T10:00:00",
                                      "status": 400,
                                      "error": "Bad Request",
                                      "message": "Invalid parameter: stockStatus must be IN_STOCK or OUT_OF_STOCK",
                                      "path": "/products"
                                    }""")))))
                .addResponses("NotFound", new ApiResponse()
                    .description("资源未找到")
                    .content(new Content()
                        .addMediaType("application/json", new MediaType()
                            .schema(new Schema<>().$ref("#/components/schemas/ErrorResponse"))
                            .addExamples("ProductNotFound", new Example()
                                .summary("产品不存在")
                                .description("指定ID的产品不存在")
                                .value("""
                                    {
                                      "timestamp": "2025-09-28T10:00:00",
                                      "status": 404,
                                      "error": "Not Found",
                                      "message": "Product with id 999 not found",
                                      "path": "/products/999"
                                    }""")))))
                .addResponses("InternalServerError", new ApiResponse()
                    .description("服务器内部错误")
                    .content(new Content()
                        .addMediaType("application/json", new MediaType()
                            .schema(new Schema<>().$ref("#/components/schemas/ErrorResponse"))
                            .addExamples("DatabaseError", new Example()
                                .summary("数据库连接失败")
                                .description("数据库连接或查询异常")
                                .value("""
                                    {
                                      "timestamp": "2025-09-28T10:00:00",
                                      "status": 500,
                                      "error": "Internal Server Error",
                                      "message": "Database connection failed",
                                      "path": "/products"
                                    }""")))))
                .addExamples("ProductListResponse", new Example()
                    .summary("产品列表响应")
                    .description("分页产品列表的典型响应")
                    .value("""
                        {
                          "content": [
                            {
                              "id": 1,
                              "name": "iPhone 15 Pro",
                              "category": "电子产品",
                              "price": 8999.00,
                              "stockStatus": "IN_STOCK",
                              "imageUrl": "https://example.com/iphone15.jpg"
                            },
                            {
                              "id": 2,
                              "name": "MacBook Pro M3",
                              "category": "电子产品",
                              "price": 15999.00,
                              "stockStatus": "OUT_OF_STOCK",
                              "imageUrl": "https://example.com/macbook.jpg"
                            }
                          ],
                          "totalElements": 100,
                          "totalPages": 5,
                          "size": 20,
                          "number": 0,
                          "first": true,
                          "last": false
                        }"""))
                .addExamples("ProductDetailResponse", new Example()
                    .summary("产品详情响应")
                    .description("单个产品的完整信息")
                    .value("""
                        {
                          "id": 1,
                          "name": "iPhone 15 Pro",
                          "category": "电子产品",
                          "price": 8999.00,
                          "stockStatus": "IN_STOCK",
                          "description": "最新款iPhone，配备A17 Pro芯片，钛金属机身，支持Action Button",
                          "specifications": {
                            "brand": "Apple",
                            "model": "iPhone 15 Pro",
                            "storage": "256GB",
                            "color": "钛金属原色",
                            "warranty": "1年保修"
                          },
                          "imageUrl": "https://example.com/iphone15.jpg",
                          "stockQuantity": 50,
                          "supplierInfo": "Apple官方授权经销商",
                          "createdAt": "2025-09-28T10:00:00",
                          "updatedAt": "2025-09-28T10:00:00"
                        }"""))
                .addExamples("CategoriesResponse", new Example()
                    .summary("分类列表响应")
                    .description("所有可用产品分类")
                    .value("""
                        [
                          "电子产品",
                          "服装",
                          "家居用品",
                          "图书",
                          "体育用品"
                        ]""")));
    }
}