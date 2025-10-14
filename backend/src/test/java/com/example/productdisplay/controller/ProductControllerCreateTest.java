package com.example.productdisplay.controller;

import com.example.productdisplay.dto.ProductCreateRequest;
import com.example.productdisplay.model.Product;
import com.example.productdisplay.model.StockStatus;
import com.example.productdisplay.service.ProductService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class ProductControllerCreateTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ProductService productService;

    private ProductCreateRequest validRequest;
    private Product createdProduct;

    @BeforeEach
    public void setUp() {
        validRequest = new ProductCreateRequest();
        validRequest.setName("测试产品");
        validRequest.setCategory("电子产品");
        validRequest.setPrice(new BigDecimal("99.99"));
        validRequest.setDescription("测试产品描述");
        validRequest.setStockStatus(StockStatus.IN_STOCK);
        validRequest.setStockQuantity(100);
        validRequest.setSpecifications("{\"brand\":\"测试品牌\"}");
        validRequest.setSupplierInfo("测试供应商");

        createdProduct = new Product();
        createdProduct.setId(1L);
        createdProduct.setName(validRequest.getName());
        createdProduct.setCategory(validRequest.getCategory());
        createdProduct.setPrice(validRequest.getPrice());
        createdProduct.setDescription(validRequest.getDescription());
        createdProduct.setStockStatus(validRequest.getStockStatus());
        createdProduct.setStockQuantity(validRequest.getStockQuantity());
        createdProduct.setSpecifications(validRequest.getSpecifications());
        createdProduct.setSupplierInfo(validRequest.getSupplierInfo());
        createdProduct.setCreatedAt(LocalDateTime.now());
        createdProduct.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    public void testCreateProduct_Success() throws Exception {
        when(productService.createProduct(any(ProductCreateRequest.class), any()))
                .thenReturn(createdProduct);

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("测试产品"))
                .andExpect(jsonPath("$.category").value("电子产品"))
                .andExpect(jsonPath("$.price").value(99.99));
    }

    @Test
    public void testCreateProduct_ValidationError() throws Exception {
        ProductCreateRequest invalidRequest = new ProductCreateRequest();

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void testCreateProduct_DuplicateName() throws Exception {
        when(productService.createProduct(any(ProductCreateRequest.class), any()))
                .thenThrow(new IllegalArgumentException("产品名称已存在"));

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isConflict());
    }

    @Test
    public void testCreateProduct_InvalidPrice() throws Exception {
        validRequest.setPrice(new BigDecimal("-1"));

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isBadRequest());
    }
}