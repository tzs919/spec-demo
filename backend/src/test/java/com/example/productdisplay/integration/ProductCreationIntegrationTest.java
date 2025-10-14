package com.example.productdisplay.integration;

import com.example.productdisplay.dto.ProductCreateRequest;
import com.example.productdisplay.model.Product;
import com.example.productdisplay.model.StockStatus;
import com.example.productdisplay.repository.ProductRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class ProductCreationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProductRepository productRepository;

    @BeforeEach
    public void setUp() {
        productRepository.deleteAll();
    }

    @Test
    public void testCompleteProductCreationFlow() throws Exception {
        // Step 1: 验证产品名称可用性
        mockMvc.perform(get("/api/products/validate-name")
                        .param("name", "集成测试产品"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(true));

        // Step 2: 上传产品图片
        MockMultipartFile image = new MockMultipartFile(
                "image",
                "product.jpg",
                "image/jpeg",
                "test image content".getBytes()
        );

        MvcResult uploadResult = mockMvc.perform(multipart("/api/products/upload-image")
                        .file(image))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.imageUrl").exists())
                .andReturn();

        String responseContent = uploadResult.getResponse().getContentAsString();
        Map<String, String> uploadResponse = objectMapper.readValue(responseContent, Map.class);
        String imageUrl = uploadResponse.get("imageUrl");

        // Step 3: 创建产品
        ProductCreateRequest createRequest = new ProductCreateRequest();
        createRequest.setName("集成测试产品");
        createRequest.setCategory("测试类别");
        createRequest.setPrice(new BigDecimal("199.99"));
        createRequest.setDescription("集成测试产品描述");
        createRequest.setStockStatus(StockStatus.IN_STOCK);
        createRequest.setStockQuantity(50);
        createRequest.setSpecifications("{\"test\":\"value\"}");
        createRequest.setSupplierInfo("测试供应商");

        MvcResult createResult = mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest))
                        .param("imageUrl", imageUrl))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("集成测试产品"))
                .andExpect(jsonPath("$.category").value("测试类别"))
                .andExpect(jsonPath("$.price").value(199.99))
                .andExpect(jsonPath("$.imageUrl").value(imageUrl))
                .andReturn();

        String createResponseContent = createResult.getResponse().getContentAsString();
        Map<String, Object> createdProduct = objectMapper.readValue(createResponseContent, Map.class);
        Long productId = ((Number) createdProduct.get("id")).longValue();

        // Step 4: 验证产品已保存到数据库
        Product savedProduct = productRepository.findById(productId).orElse(null);
        assertThat(savedProduct).isNotNull();
        assertThat(savedProduct.getName()).isEqualTo("集成测试产品");
        assertThat(savedProduct.getCategory()).isEqualTo("测试类别");
        assertThat(savedProduct.getPrice()).isEqualByComparingTo(new BigDecimal("199.99"));
        assertThat(savedProduct.getImageUrl()).isEqualTo(imageUrl);

        // Step 5: 验证产品名称不再可用
        mockMvc.perform(get("/api/products/validate-name")
                        .param("name", "集成测试产品"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(false));

        // Step 6: 验证产品在列表中可见
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + productId + ")]").exists())
                .andExpect(jsonPath("$[?(@.name == '集成测试产品')]").exists());
    }

    @Test
    public void testDuplicateProductNamePrevention() throws Exception {
        // 创建第一个产品
        ProductCreateRequest firstProduct = new ProductCreateRequest();
        firstProduct.setName("唯一产品名");
        firstProduct.setCategory("测试");
        firstProduct.setPrice(new BigDecimal("99.99"));
        firstProduct.setStockStatus(StockStatus.IN_STOCK);
        firstProduct.setStockQuantity(10);

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(firstProduct)))
                .andExpect(status().isCreated());

        // 尝试创建同名产品
        ProductCreateRequest duplicateProduct = new ProductCreateRequest();
        duplicateProduct.setName("唯一产品名");
        duplicateProduct.setCategory("其他");
        duplicateProduct.setPrice(new BigDecimal("199.99"));
        duplicateProduct.setStockStatus(StockStatus.IN_STOCK);
        duplicateProduct.setStockQuantity(20);

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicateProduct)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("产品名称已存在"));
    }

    @Test
    public void testProductCreationWithMinimalData() throws Exception {
        ProductCreateRequest minimalProduct = new ProductCreateRequest();
        minimalProduct.setName("最小数据产品");
        minimalProduct.setCategory("基础");
        minimalProduct.setPrice(new BigDecimal("0.01"));
        minimalProduct.setStockStatus(StockStatus.OUT_OF_STOCK);
        minimalProduct.setStockQuantity(0);

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(minimalProduct)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("最小数据产品"));

        // 验证可选字段为空
        Product savedProduct = productRepository.findAll().stream()
                .filter(p -> p.getName().equals("最小数据产品"))
                .findFirst()
                .orElse(null);

        assertThat(savedProduct).isNotNull();
        assertThat(savedProduct.getDescription()).isNullOrEmpty();
        assertThat(savedProduct.getImageUrl()).isNullOrEmpty();
        assertThat(savedProduct.getSpecifications()).isNullOrEmpty();
    }
}