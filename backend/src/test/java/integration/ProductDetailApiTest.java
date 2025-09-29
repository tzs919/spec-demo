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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * GET /products/{id} API契约测试
 * 根据OpenAPI规范验证产品详情接口
 */
@SpringBootTest(classes = com.example.productdisplay.ProductDisplayApplication.class)
@AutoConfigureMockMvc
public class ProductDetailApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    public void testGetProductById_ValidId_ReturnsProductDetail() throws Exception {
        // 测试有效ID的产品详情查询
        MvcResult result = mockMvc.perform(get("/api/products/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").isString())
                .andExpect(jsonPath("$.category").isString())
                .andExpect(jsonPath("$.price").isNumber())
                .andExpect(jsonPath("$.stockStatus").isString())
                .andExpect(jsonPath("$.stockQuantity").isNumber())
                .andExpect(jsonPath("$.createdAt").isString())
                .andExpect(jsonPath("$.updatedAt").isString())
                .andReturn();

        // 验证响应结构符合OpenAPI规范
        String content = result.getResponse().getContentAsString();
        JsonNode jsonNode = objectMapper.readTree(content);

        // 验证必填字段
        assert jsonNode.has("id");
        assert jsonNode.has("name");
        assert jsonNode.has("category");
        assert jsonNode.has("price");
        assert jsonNode.has("stockStatus");
        assert jsonNode.has("stockQuantity");
        assert jsonNode.has("createdAt");
        assert jsonNode.has("updatedAt");

        // 验证stockStatus枚举值
        String stockStatus = jsonNode.get("stockStatus").asText();
        assert stockStatus.equals("IN_STOCK") || stockStatus.equals("OUT_OF_STOCK");

        // 验证价格为正数
        double price = jsonNode.get("price").asDouble();
        assert price >= 0 : "价格应为非负数";

        // 验证库存数量为非负整数
        int stockQuantity = jsonNode.get("stockQuantity").asInt();
        assert stockQuantity >= 0 : "库存数量应为非负数";
    }

    @Test
    public void testGetProductById_ValidIdWithOptionalFields_ReturnsCompleteDetail() throws Exception {
        // 测试包含可选字段的产品详情
        MvcResult result = mockMvc.perform(get("/api/products/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        JsonNode jsonNode = objectMapper.readTree(content);

        // 验证可选字段（可以为null）
        if (jsonNode.has("description") && !jsonNode.get("description").isNull()) {
            String description = jsonNode.get("description").asText();
            assert description.length() <= 1000 : "描述长度应不超过1000字符";
        }

        if (jsonNode.has("specifications") && !jsonNode.get("specifications").isNull()) {
            JsonNode specifications = jsonNode.get("specifications");
            assert specifications.isObject() : "规格应为JSON对象";
        }

        if (jsonNode.has("imageUrl") && !jsonNode.get("imageUrl").isNull()) {
            String imageUrl = jsonNode.get("imageUrl").asText();
            assert imageUrl.startsWith("http") : "图片URL应为有效URL格式";
        }

        if (jsonNode.has("supplierInfo") && !jsonNode.get("supplierInfo").isNull()) {
            String supplierInfo = jsonNode.get("supplierInfo").asText();
            assert supplierInfo.length() <= 500 : "供应商信息长度应不超过500字符";
        }
    }

    @Test
    public void testGetProductById_NonExistentId_ReturnsNotFound() throws Exception {
        // 测试不存在的产品ID
        mockMvc.perform(get("/api/products/999")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").exists())
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.path").value("/api/products/999"));
    }

    @Test
    public void testGetProductById_InvalidIdFormat_ReturnsBadRequest() throws Exception {
        // 测试无效的ID格式
        mockMvc.perform(get("/api/products/invalid")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    public void testGetProductById_ZeroId_ReturnsBadRequest() throws Exception {
        // 测试ID为0的情况
        mockMvc.perform(get("/api/products/0")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void testGetProductById_NegativeId_ReturnsBadRequest() throws Exception {
        // 测试负数ID
        mockMvc.perform(get("/api/products/-1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void testGetProductById_ResponseTimeRequirement() throws Exception {
        // 测试响应时间要求（<200ms）
        long startTime = System.currentTimeMillis();

        mockMvc.perform(get("/api/products/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        long responseTime = System.currentTimeMillis() - startTime;
        assert responseTime < 200 : "API响应时间应小于200ms，实际: " + responseTime + "ms";
    }

    @Test
    public void testGetProductById_DataConsistency_ValidatesBusinessRules() throws Exception {
        // 测试业务规则一致性
        MvcResult result = mockMvc.perform(get("/api/products/1"))
                .andExpect(status().isOk())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        JsonNode jsonNode = objectMapper.readTree(content);

        // 验证库存状态与库存数量的一致性
        String stockStatus = jsonNode.get("stockStatus").asText();
        int stockQuantity = jsonNode.get("stockQuantity").asInt();

        if (stockQuantity > 0) {
            assert stockStatus.equals("IN_STOCK") : "库存数量>0时状态应为IN_STOCK";
        } else {
            assert stockStatus.equals("OUT_OF_STOCK") : "库存数量=0时状态应为OUT_OF_STOCK";
        }

        // 验证字段长度限制
        String name = jsonNode.get("name").asText();
        assert name.length() >= 1 && name.length() <= 100 : "产品名称长度应在1-100字符";

        String category = jsonNode.get("category").asText();
        assert category.length() >= 1 && category.length() <= 50 : "分类长度应在1-50字符";
    }
}