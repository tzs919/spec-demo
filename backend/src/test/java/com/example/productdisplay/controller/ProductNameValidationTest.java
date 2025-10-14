package com.example.productdisplay.controller;

import com.example.productdisplay.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class ProductNameValidationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    @Test
    public void testValidateName_Available() throws Exception {
        when(productService.isProductNameAvailable(anyString())).thenReturn(true);

        mockMvc.perform(get("/api/products/validate-name")
                        .param("name", "新产品名称"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(true))
                .andExpect(jsonPath("$.message").value("产品名称可用"));
    }

    @Test
    public void testValidateName_NotAvailable() throws Exception {
        when(productService.isProductNameAvailable(anyString())).thenReturn(false);

        mockMvc.perform(get("/api/products/validate-name")
                        .param("name", "已存在的产品"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(false))
                .andExpect(jsonPath("$.message").value("产品名称已存在"));
    }

    @Test
    public void testValidateName_EmptyName() throws Exception {
        mockMvc.perform(get("/api/products/validate-name")
                        .param("name", ""))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void testValidateName_MissingParameter() throws Exception {
        mockMvc.perform(get("/api/products/validate-name"))
                .andExpect(status().isBadRequest());
    }
}