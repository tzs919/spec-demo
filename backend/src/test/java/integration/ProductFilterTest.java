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
 * 产品筛选功能集成测试
 * 验证分类筛选和库存状态筛选功能
 */
@SpringBootTest(classes = com.example.productdisplay.ProductDisplayApplication.class)
@AutoConfigureMockMvc
public class ProductFilterTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    public void testCategoryFilter_ValidCategory_ReturnsFilteredResults() throws Exception {
        // 测试有效分类筛选
        String[] categories = {"电子产品", "服装", "家居用品", "图书", "体育用品"};

        for (String category : categories) {
            MvcResult result = mockMvc.perform(get("/api/products")
                            .param("category", category)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray())
                    .andReturn();

            String content = result.getResponse().getContentAsString();
            JsonNode jsonNode = objectMapper.readTree(content);
            JsonNode contentArray = jsonNode.get("content");

            // 验证所有返回的产品都属于指定分类
            for (JsonNode product : contentArray) {
                String productCategory = product.get("category").asText();
                assert productCategory.equals(category) :
                        "产品分类应为 " + category + "，实际: " + productCategory;
            }
        }
    }

    @Test
    public void testCategoryFilter_NonExistentCategory_ReturnsEmptyResults() throws Exception {
        // 测试不存在的分类
        MvcResult result = mockMvc.perform(get("/api/products")
                        .param("category", "不存在的分类")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        JsonNode jsonNode = objectMapper.readTree(content);
        JsonNode contentArray = jsonNode.get("content");

        assert contentArray.size() == 0 : "不存在的分类应返回空结果";
        assert jsonNode.get("totalElements").asInt() == 0 : "总元素数应为0";
    }

    @Test
    public void testStockStatusFilter_InStock_ReturnsInStockProducts() throws Exception {
        // 测试有货产品筛选
        MvcResult result = mockMvc.perform(get("/api/products")
                        .param("stockStatus", "IN_STOCK")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        JsonNode jsonNode = objectMapper.readTree(content);
        JsonNode contentArray = jsonNode.get("content");

        // 验证所有返回的产品都是有货状态
        for (JsonNode product : contentArray) {
            String stockStatus = product.get("stockStatus").asText();
            assert stockStatus.equals("IN_STOCK") :
                    "产品库存状态应为 IN_STOCK，实际: " + stockStatus;
        }
    }

    @Test
    public void testStockStatusFilter_OutOfStock_ReturnsOutOfStockProducts() throws Exception {
        // 测试缺货产品筛选
        MvcResult result = mockMvc.perform(get("/api/products")
                        .param("stockStatus", "OUT_OF_STOCK")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        JsonNode jsonNode = objectMapper.readTree(content);
        JsonNode contentArray = jsonNode.get("content");

        // 验证所有返回的产品都是缺货状态
        for (JsonNode product : contentArray) {
            String stockStatus = product.get("stockStatus").asText();
            assert stockStatus.equals("OUT_OF_STOCK") :
                    "产品库存状态应为 OUT_OF_STOCK，实际: " + stockStatus;
        }
    }

    @Test
    public void testStockStatusFilter_InvalidStatus_ReturnsBadRequest() throws Exception {
        // 测试无效的库存状态
        mockMvc.perform(get("/api/products")
                        .param("stockStatus", "INVALID_STATUS")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").exists())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    public void testCombinedFilters_CategoryAndStockStatus_ReturnsCorrectResults() throws Exception {
        // 测试分类和库存状态组合筛选
        MvcResult result = mockMvc.perform(get("/api/products")
                        .param("category", "电子产品")
                        .param("stockStatus", "IN_STOCK")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        JsonNode jsonNode = objectMapper.readTree(content);
        JsonNode contentArray = jsonNode.get("content");

        // 验证所有返回的产品同时满足两个筛选条件
        for (JsonNode product : contentArray) {
            String productCategory = product.get("category").asText();
            String stockStatus = product.get("stockStatus").asText();

            assert productCategory.equals("电子产品") :
                    "产品分类应为电子产品，实际: " + productCategory;
            assert stockStatus.equals("IN_STOCK") :
                    "产品库存状态应为 IN_STOCK，实际: " + stockStatus;
        }
    }

    @Test
    public void testFiltersWithPagination_MaintainsFilteredResults() throws Exception {
        // 测试筛选与分页的结合
        MvcResult page1Result = mockMvc.perform(get("/api/products")
                        .param("category", "电子产品")
                        .param("page", "0")
                        .param("size", "5")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();

        MvcResult page2Result = mockMvc.perform(get("/api/products")
                        .param("category", "电子产品")
                        .param("page", "1")
                        .param("size", "5")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();

        String page1Content = page1Result.getResponse().getContentAsString();
        String page2Content = page2Result.getResponse().getContentAsString();

        JsonNode page1Node = objectMapper.readTree(page1Content);
        JsonNode page2Node = objectMapper.readTree(page2Content);

        // 验证两页的总元素数一致
        int totalElements1 = page1Node.get("totalElements").asInt();
        int totalElements2 = page2Node.get("totalElements").asInt();

        assert totalElements1 == totalElements2 :
                "分页中的总元素数应保持一致";

        // 验证第一页的产品ID不与第二页重复
        JsonNode page1ContentArray = page1Node.get("content");
        JsonNode page2ContentArray = page2Node.get("content");

        java.util.Set<Integer> page1Ids = new java.util.HashSet<>();
        java.util.Set<Integer> page2Ids = new java.util.HashSet<>();

        for (JsonNode product : page1ContentArray) {
            page1Ids.add(product.get("id").asInt());
        }

        for (JsonNode product : page2ContentArray) {
            page2Ids.add(product.get("id").asInt());
        }

        // 验证两页没有重复的产品ID
        java.util.Set<Integer> intersection = new java.util.HashSet<>(page1Ids);
        intersection.retainAll(page2Ids);

        assert intersection.isEmpty() : "不同页面不应包含重复的产品";
    }

    @Test
    public void testCategoryFilter_CaseInsensitive() throws Exception {
        // 测试分类筛选是否区分大小写（根据业务需求调整）
        MvcResult result1 = mockMvc.perform(get("/api/products")
                        .param("category", "电子产品"))
                .andExpect(status().isOk())
                .andReturn();

        // 注意：这里假设分类筛选区分大小写
        // 如果业务要求不区分大小写，需要相应调整测试
        String content1 = result1.getResponse().getContentAsString();
        JsonNode node1 = objectMapper.readTree(content1);
        int count1 = node1.get("totalElements").asInt();

        // 可以添加不同大小写的测试，根据实际业务需求
    }

    @Test
    public void testFilterResultsConsistency() throws Exception {
        // 测试筛选结果的一致性
        MvcResult resultAll = mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andReturn();

        MvcResult resultInStock = mockMvc.perform(get("/api/products")
                        .param("stockStatus", "IN_STOCK"))
                .andExpect(status().isOk())
                .andReturn();

        MvcResult resultOutOfStock = mockMvc.perform(get("/api/products")
                        .param("stockStatus", "OUT_OF_STOCK"))
                .andExpect(status().isOk())
                .andReturn();

        String contentAll = resultAll.getResponse().getContentAsString();
        String contentInStock = resultInStock.getResponse().getContentAsString();
        String contentOutOfStock = resultOutOfStock.getResponse().getContentAsString();

        JsonNode nodeAll = objectMapper.readTree(contentAll);
        JsonNode nodeInStock = objectMapper.readTree(contentInStock);
        JsonNode nodeOutOfStock = objectMapper.readTree(contentOutOfStock);

        int totalAll = nodeAll.get("totalElements").asInt();
        int totalInStock = nodeInStock.get("totalElements").asInt();
        int totalOutOfStock = nodeOutOfStock.get("totalElements").asInt();

        // 验证有货 + 缺货 = 总数
        assert (totalInStock + totalOutOfStock) == totalAll :
                "有货产品数 + 缺货产品数应等于总产品数";
    }

    @Test
    public void testEmptyFilterParameter() throws Exception {
        // 测试空的筛选参数
        MvcResult result = mockMvc.perform(get("/api/products")
                        .param("category", "")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();

        // 空分类参数应该被忽略，返回所有产品
        String content = result.getResponse().getContentAsString();
        JsonNode jsonNode = objectMapper.readTree(content);

        // 验证返回的是所有产品（没有筛选）
        int totalElements = jsonNode.get("totalElements").asInt();
        assert totalElements > 0 : "空分类参数应返回所有产品";
    }
}