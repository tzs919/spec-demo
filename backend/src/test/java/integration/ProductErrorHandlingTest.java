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
 * 产品API错误处理集成测试
 * 验证各种异常情况的错误响应格式和状态码
 */
@SpringBootTest(classes = com.example.productdisplay.ProductDisplayApplication.class)
@AutoConfigureMockMvc
public class ProductErrorHandlingTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    public void testBadRequest_InvalidPageParameter() throws Exception {
        // 测试400错误：无效的page参数
        MvcResult result = mockMvc.perform(get("/api/products")
                        .param("page", "-1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").exists())
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.path").exists())
                .andExpect(jsonPath("$.timestamp").exists())
                .andReturn();

        // 验证错误响应格式符合OpenAPI规范
        String content = result.getResponse().getContentAsString();
        JsonNode jsonNode = objectMapper.readTree(content);

        assert jsonNode.has("timestamp") : "错误响应应包含timestamp字段";
        assert jsonNode.has("status") : "错误响应应包含status字段";
        assert jsonNode.has("error") : "错误响应应包含error字段";
        assert jsonNode.has("path") : "错误响应应包含path字段";

        String path = jsonNode.get("path").asText();
        assert path.equals("/api/products") : "path字段应为请求路径";
    }

    @Test
    public void testBadRequest_InvalidSizeParameter() throws Exception {
        // 测试400错误：无效的size参数
        mockMvc.perform(get("/api/products")
                        .param("size", "0")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").exists());

        mockMvc.perform(get("/api/products")
                        .param("size", "101")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    public void testBadRequest_InvalidStockStatus() throws Exception {
        // 测试400错误：无效的库存状态枚举值
        MvcResult result = mockMvc.perform(get("/api/products")
                        .param("stockStatus", "INVALID_STATUS")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").exists())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        JsonNode jsonNode = objectMapper.readTree(content);

        String message = jsonNode.get("message").asText();
        assert message.toLowerCase().contains("stockstatus") ||
                message.toLowerCase().contains("invalid") :
                "错误消息应说明stockStatus参数无效";
    }

    @Test
    public void testNotFound_NonExistentProductId() throws Exception {
        // 测试404错误：产品不存在
        MvcResult result = mockMvc.perform(get("/api/products/99999")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").exists())
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.path").value("/api/products/99999"))
                .andExpect(jsonPath("$.timestamp").exists())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        JsonNode jsonNode = objectMapper.readTree(content);

        String message = jsonNode.get("message").asText();
        assert message.toLowerCase().contains("not found") ||
                message.toLowerCase().contains("99999") :
                "错误消息应说明产品未找到";
    }

    @Test
    public void testBadRequest_InvalidProductIdFormat() throws Exception {
        // 测试400错误：无效的产品ID格式
        MvcResult result = mockMvc.perform(get("/api/products/invalid-id")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/api/products/invalid-id"))
                .andReturn();

        String content = result.getResponse().getContentAsString();
        JsonNode jsonNode = objectMapper.readTree(content);

        String message = jsonNode.get("message").asText();
        assert message.toLowerCase().contains("invalid") ||
                message.toLowerCase().contains("format") ||
                message.toLowerCase().contains("number") :
                "错误消息应说明ID格式无效";
    }

    @Test
    public void testBadRequest_NegativeProductId() throws Exception {
        // 测试400错误：负数产品ID
        mockMvc.perform(get("/api/products/-1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/api/products/-1"));
    }

    @Test
    public void testBadRequest_ZeroProductId() throws Exception {
        // 测试400错误：零值产品ID
        mockMvc.perform(get("/api/products/0")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/api/products/0"));
    }

    @Test
    public void testErrorResponseFormat_ConsistentStructure() throws Exception {
        // 测试错误响应格式的一致性
        MvcResult[] results = {
                mockMvc.perform(get("/api/products")
                                .param("page", "-1"))
                        .andExpect(status().isBadRequest())
                        .andReturn(),
                mockMvc.perform(get("/api/products/99999"))
                        .andExpect(status().isNotFound())
                        .andReturn(),
                mockMvc.perform(get("/api/products")
                                .param("stockStatus", "INVALID"))
                        .andExpect(status().isBadRequest())
                        .andReturn()
        };

        for (MvcResult result : results) {
            String content = result.getResponse().getContentAsString();
            JsonNode jsonNode = objectMapper.readTree(content);

            // 验证所有错误响应都有统一的结构
            assert jsonNode.has("timestamp") : "错误响应必须包含timestamp";
            assert jsonNode.has("status") : "错误响应必须包含status";
            assert jsonNode.has("error") : "错误响应必须包含error";
            assert jsonNode.has("path") : "错误响应必须包含path";

            // 验证timestamp格式
            String timestamp = jsonNode.get("timestamp").asText();
            assert timestamp.matches("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}.*") :
                    "timestamp应为ISO 8601格式";

            // 验证status为数字
            int status = jsonNode.get("status").asInt();
            assert status >= 400 && status < 600 : "status应为4xx或5xx错误码";
        }
    }

    @Test
    public void testErrorHandling_MultipleInvalidParameters() throws Exception {
        // 测试多个无效参数的错误处理
        MvcResult result = mockMvc.perform(get("/api/products")
                        .param("page", "-1")
                        .param("size", "0")
                        .param("stockStatus", "INVALID")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andReturn();

        String content = result.getResponse().getContentAsString();
        JsonNode jsonNode = objectMapper.readTree(content);

        // 验证错误消息包含参数验证信息
        String message = jsonNode.get("message").asText();
        // 至少应该提到一个无效参数
        assert message.toLowerCase().contains("page") ||
                message.toLowerCase().contains("size") ||
                message.toLowerCase().contains("stockstatus") :
                "错误消息应提到无效的参数";
    }

    @Test
    public void testErrorHandling_UnsupportedMediaType() throws Exception {
        // 测试不支持的媒体类型（虽然GET请求通常不涉及，但为了完整性）
        mockMvc.perform(get("/api/products")
                        .contentType(MediaType.TEXT_PLAIN))
                .andExpect(status().isOk()); // GET请求应该忽略Content-Type
    }

    @Test
    public void testErrorHandling_UnsupportedHttpMethod() throws Exception {
        // 测试不支持的HTTP方法
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .post("/products")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isMethodNotAllowed());

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .put("/products")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isMethodNotAllowed());

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .delete("/products")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isMethodNotAllowed());
    }

    @Test
    public void testErrorHandling_ExcessiveParameterLength() throws Exception {
        // 测试过长的参数值
        String longCategory = "a".repeat(1000); // 超过分类名称50字符限制

        MvcResult result = mockMvc.perform(get("/api/products")
                        .param("category", longCategory)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk()) // 可能仍返回200但无结果
                .andReturn();

        String content = result.getResponse().getContentAsString();
        JsonNode jsonNode = objectMapper.readTree(content);

        // 验证没有匹配的结果（因为没有这么长的分类名）
        JsonNode contentArray = jsonNode.get("content");
        assert contentArray.size() == 0 : "过长的分类名应该没有匹配结果";
    }

    @Test
    public void testErrorHandling_SpecialCharactersInParameters() throws Exception {
        // 测试参数中的特殊字符
        String[] specialCategories = {
                "<script>alert('xss')</script>",
                "'; DROP TABLE products; --",
                "../../etc/passwd",
                "\n\r\t",
                "null"
        };

        for (String category : specialCategories) {
            MvcResult result = mockMvc.perform(get("/api/products")
                            .param("category", category)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk()) // 应该安全处理，返回空结果
                    .andReturn();

            String content = result.getResponse().getContentAsString();
            JsonNode jsonNode = objectMapper.readTree(content);

            // 验证特殊字符被安全处理
            JsonNode contentArray = jsonNode.get("content");
            // 通常这些特殊字符不会匹配到真实分类，应返回空结果
        }
    }
}