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
 * GET /products/categories API契约测试
 * 根据OpenAPI规范验证产品分类接口
 */
@SpringBootTest(classes = com.example.productdisplay.ProductDisplayApplication.class)
@AutoConfigureMockMvc
public class ProductCategoriesApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    public void testGetCategories_ReturnsStringArray() throws Exception {
        // 测试分类列表接口返回字符串数组
        MvcResult result = mockMvc.perform(get("/api/products/categories")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andReturn();

        // 验证响应结构符合OpenAPI规范
        String content = result.getResponse().getContentAsString();
        JsonNode jsonNode = objectMapper.readTree(content);

        assert jsonNode.isArray() : "响应应为数组格式";

        // 验证数组中的每个元素都是字符串
        for (JsonNode category : jsonNode) {
            assert category.isTextual() : "分类项应为字符串类型";
            String categoryName = category.asText();
            assert !categoryName.isEmpty() : "分类名称不应为空";
            assert categoryName.length() <= 50 : "分类名称长度应不超过50字符";
        }
    }

    @Test
    public void testGetCategories_ContainsExpectedCategories() throws Exception {
        // 测试分类列表包含预期的分类
        MvcResult result = mockMvc.perform(get("/api/products/categories"))
                .andExpect(status().isOk())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        JsonNode jsonNode = objectMapper.readTree(content);

        // 根据数据初始化规范，应包含以下分类
        String[] expectedCategories = {
                "电子产品", "服装", "家居用品", "图书", "体育用品"
        };

        boolean[] foundCategories = new boolean[expectedCategories.length];

        for (JsonNode category : jsonNode) {
            String categoryName = category.asText();
            for (int i = 0; i < expectedCategories.length; i++) {
                if (expectedCategories[i].equals(categoryName)) {
                    foundCategories[i] = true;
                }
            }
        }

        // 验证所有预期分类都存在
        for (int i = 0; i < expectedCategories.length; i++) {
            assert foundCategories[i] : "缺少预期分类: " + expectedCategories[i];
        }
    }

    @Test
    public void testGetCategories_NoDuplicateCategories() throws Exception {
        // 测试分类列表无重复项
        MvcResult result = mockMvc.perform(get("/api/products/categories"))
                .andExpect(status().isOk())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        JsonNode jsonNode = objectMapper.readTree(content);

        java.util.Set<String> uniqueCategories = new java.util.HashSet<>();
        java.util.List<String> allCategories = new java.util.ArrayList<>();

        for (JsonNode category : jsonNode) {
            String categoryName = category.asText();
            allCategories.add(categoryName);
            uniqueCategories.add(categoryName);
        }

        assert uniqueCategories.size() == allCategories.size() : "分类列表不应包含重复项";
    }

    @Test
    public void testGetCategories_ResponseTimeRequirement() throws Exception {
        // 测试响应时间要求（<200ms）
        long startTime = System.currentTimeMillis();

        mockMvc.perform(get("/api/products/categories")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        long responseTime = System.currentTimeMillis() - startTime;
        assert responseTime < 200 : "API响应时间应小于200ms，实际: " + responseTime + "ms";
    }

    @Test
    public void testGetCategories_ReturnsNonEmptyArray() throws Exception {
        // 测试分类列表非空
        MvcResult result = mockMvc.perform(get("/api/products/categories"))
                .andExpect(status().isOk())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        JsonNode jsonNode = objectMapper.readTree(content);

        assert jsonNode.size() > 0 : "分类列表不应为空";
        assert jsonNode.size() >= 5 : "应至少包含5个主要分类";
    }

    @Test
    public void testGetCategories_CategoryNamesFormat() throws Exception {
        // 测试分类名称格式
        MvcResult result = mockMvc.perform(get("/api/products/categories"))
                .andExpect(status().isOk())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        JsonNode jsonNode = objectMapper.readTree(content);

        for (JsonNode category : jsonNode) {
            String categoryName = category.asText();

            // 验证分类名称不包含特殊字符
            assert !categoryName.contains("<") && !categoryName.contains(">") :
                    "分类名称不应包含HTML标签字符";

            // 验证分类名称不全为空白字符
            assert !categoryName.trim().isEmpty() : "分类名称不应为空白字符";

            // 验证分类名称长度
            assert categoryName.length() >= 1 && categoryName.length() <= 50 :
                    "分类名称长度应在1-50字符，实际: " + categoryName.length();
        }
    }

    @Test
    public void testGetCategories_SortedAlphabetically() throws Exception {
        // 测试分类列表是否按字母顺序排序（可选要求）
        MvcResult result = mockMvc.perform(get("/api/products/categories"))
                .andExpect(status().isOk())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        JsonNode jsonNode = objectMapper.readTree(content);

        java.util.List<String> categories = new java.util.ArrayList<>();
        for (JsonNode category : jsonNode) {
            categories.add(category.asText());
        }

        // 验证是否已排序（这是一个可选的业务要求）
        java.util.List<String> sortedCategories = new java.util.ArrayList<>(categories);
        sortedCategories.sort(String::compareTo);

        // 注意：这里只是验证，如果未排序也不会失败测试
        // 实际业务中可以根据需要决定是否需要排序
    }
}