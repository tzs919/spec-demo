package integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * GET /products API契约测试
 * 根据OpenAPI规范验证产品列表接口
 */
@SpringBootTest(classes = com.example.productdisplay.ProductDisplayApplication.class)
@AutoConfigureMockMvc
public class ProductApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    public void testGetProducts_DefaultParameters_ReturnsPagedResults() throws Exception {
        // 测试默认参数的产品列表查询
        MvcResult result = mockMvc.perform(get("/api/products")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.totalElements").isNumber())
                .andExpect(jsonPath("$.totalPages").isNumber())
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.number").value(0))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").isBoolean())
                .andReturn();

        // 验证响应结构符合OpenAPI规范
        String content = result.getResponse().getContentAsString();
        JsonNode jsonNode = objectMapper.readTree(content);

        // 验证content数组中的产品项结构
        JsonNode contentArray = jsonNode.get("content");
        if (contentArray.size() > 0) {
            JsonNode firstProduct = contentArray.get(0);
            assert firstProduct.has("id");
            assert firstProduct.has("name");
            assert firstProduct.has("category");
            assert firstProduct.has("price");
            assert firstProduct.has("stockStatus");
            // imageUrl可以为null
        }
    }

    @Test
    public void testGetProducts_WithPagination_ReturnsCorrectPage() throws Exception {
        // 测试分页参数
        mockMvc.perform(get("/api/products")
                        .param("page", "1")
                        .param("size", "5")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(5))
                .andExpect(jsonPath("$.number").value(1))
                .andExpect(jsonPath("$.first").value(false));
    }

    @Test
    public void testGetProducts_WithCategoryFilter_ReturnsFilteredResults() throws Exception {
        // 测试分类筛选
        mockMvc.perform(get("/api/products")
                        .param("category", "电子产品")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());

        // 如果有结果，验证分类字段
        MvcResult result = mockMvc.perform(get("/api/products")
                        .param("category", "电子产品"))
                .andReturn();

        String content = result.getResponse().getContentAsString();
        JsonNode jsonNode = objectMapper.readTree(content);
        JsonNode contentArray = jsonNode.get("content");

        for (JsonNode product : contentArray) {
            assert product.get("category").asText().equals("电子产品");
        }
    }

    @Test
    public void testGetProducts_WithStockStatusFilter_ReturnsFilteredResults() throws Exception {
        // 测试库存状态筛选
        mockMvc.perform(get("/api/products")
                        .param("stockStatus", "IN_STOCK")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    public void testGetProducts_InvalidPageParameter_ReturnsBadRequest() throws Exception {
        // 测试无效的page参数
        mockMvc.perform(get("/api/products")
                        .param("page", "-1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").exists())
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.path").value("/api/products"));
    }

    @Test
    public void testGetProducts_InvalidSizeParameter_ReturnsBadRequest() throws Exception {
        // 测试无效的size参数
        mockMvc.perform(get("/api/products")
                        .param("size", "0")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/products")
                        .param("size", "101")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void testGetProducts_InvalidStockStatus_ReturnsBadRequest() throws Exception {
        // 测试无效的stockStatus参数
        mockMvc.perform(get("/api/products")
                        .param("stockStatus", "INVALID_STATUS")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void testGetProducts_ResponseTimeRequirement() throws Exception {
        // 测试响应时间要求（<200ms）
        long startTime = System.currentTimeMillis();

        mockMvc.perform(get("/api/products")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        long responseTime = System.currentTimeMillis() - startTime;
        assert responseTime < 200 : "API响应时间应小于200ms，实际: " + responseTime + "ms";
    }
}