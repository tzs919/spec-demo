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
 * 产品分页功能集成测试
 * 验证分页参数处理和分页结果的正确性
 */
@SpringBootTest(classes = com.example.productdisplay.ProductDisplayApplication.class)
@AutoConfigureMockMvc
public class ProductPaginationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    public void testPagination_FirstPage_ReturnsCorrectPageInfo() throws Exception {
        // 测试第一页
        MvcResult result = mockMvc.perform(get("/api/products")
                        .param("page", "0")
                        .param("size", "10")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.number").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.content").isArray())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        JsonNode jsonNode = objectMapper.readTree(content);

        // 验证第一页的内容数量
        JsonNode contentArray = jsonNode.get("content");
        int totalElements = jsonNode.get("totalElements").asInt();
        int expectedContentSize = Math.min(10, totalElements);

        assert contentArray.size() == expectedContentSize :
                "第一页内容数量应为: " + expectedContentSize + "，实际: " + contentArray.size();
    }

    @Test
    public void testPagination_MiddlePage_ReturnsCorrectPageInfo() throws Exception {
        // 先获取总页数
        MvcResult firstResult = mockMvc.perform(get("/api/products")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andReturn();

        String firstContent = firstResult.getResponse().getContentAsString();
        JsonNode firstNode = objectMapper.readTree(firstContent);
        int totalPages = firstNode.get("totalPages").asInt();

        if (totalPages > 2) {
            // 测试中间页
            int middlePage = totalPages / 2;
            MvcResult result = mockMvc.perform(get("/api/products")
                            .param("page", String.valueOf(middlePage))
                            .param("size", "10")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.number").value(middlePage))
                    .andExpect(jsonPath("$.size").value(10))
                    .andExpect(jsonPath("$.first").value(false))
                    .andExpect(jsonPath("$.last").value(false))
                    .andReturn();

            String content = result.getResponse().getContentAsString();
            JsonNode jsonNode = objectMapper.readTree(content);

            // 验证中间页的内容
            JsonNode contentArray = jsonNode.get("content");
            assert contentArray.size() <= 10 : "中间页内容数量不应超过页大小";
        }
    }

    @Test
    public void testPagination_LastPage_ReturnsCorrectPageInfo() throws Exception {
        // 先获取总页数
        MvcResult firstResult = mockMvc.perform(get("/api/products")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andReturn();

        String firstContent = firstResult.getResponse().getContentAsString();
        JsonNode firstNode = objectMapper.readTree(firstContent);
        int totalPages = firstNode.get("totalPages").asInt();

        if (totalPages > 1) {
            // 测试最后一页
            int lastPage = totalPages - 1;
            MvcResult result = mockMvc.perform(get("/api/products")
                            .param("page", String.valueOf(lastPage))
                            .param("size", "10")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.number").value(lastPage))
                    .andExpect(jsonPath("$.size").value(10))
                    .andExpect(jsonPath("$.first").value(false))
                    .andExpect(jsonPath("$.last").value(true))
                    .andReturn();

            String content = result.getResponse().getContentAsString();
            JsonNode jsonNode = objectMapper.readTree(content);

            // 验证最后一页的内容
            JsonNode contentArray = jsonNode.get("content");
            int totalElements = jsonNode.get("totalElements").asInt();
            int expectedLastPageSize = totalElements % 10;
            if (expectedLastPageSize == 0) {
                expectedLastPageSize = 10;
            }

            assert contentArray.size() == expectedLastPageSize :
                    "最后一页内容数量应为: " + expectedLastPageSize + "，实际: " + contentArray.size();
        }
    }

    @Test
    public void testPagination_DifferentPageSizes_ReturnsCorrectResults() throws Exception {
        int[] pageSizes = {5, 10, 20, 50};

        for (int size : pageSizes) {
            MvcResult result = mockMvc.perform(get("/api/products")
                            .param("page", "0")
                            .param("size", String.valueOf(size))
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.size").value(size))
                    .andReturn();

            String content = result.getResponse().getContentAsString();
            JsonNode jsonNode = objectMapper.readTree(content);

            JsonNode contentArray = jsonNode.get("content");
            int totalElements = jsonNode.get("totalElements").asInt();
            int expectedContentSize = Math.min(size, totalElements);

            assert contentArray.size() == expectedContentSize :
                    "页大小 " + size + " 的内容数量应为: " + expectedContentSize + "，实际: " + contentArray.size();
        }
    }

    @Test
    public void testPagination_TotalElementsConsistency() throws Exception {
        // 测试总元素数在不同页面间的一致性
        MvcResult result1 = mockMvc.perform(get("/api/products")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andReturn();

        MvcResult result2 = mockMvc.perform(get("/api/products")
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andReturn();

        String content1 = result1.getResponse().getContentAsString();
        String content2 = result2.getResponse().getContentAsString();

        JsonNode node1 = objectMapper.readTree(content1);
        JsonNode node2 = objectMapper.readTree(content2);

        int totalElements1 = node1.get("totalElements").asInt();
        int totalElements2 = node2.get("totalElements").asInt();

        assert totalElements1 == totalElements2 :
                "不同页大小的查询应返回相同的总元素数";
    }

    @Test
    public void testPagination_PageBoundaryValidation() throws Exception {
        // 测试超出范围的页码
        MvcResult firstResult = mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andReturn();

        String firstContent = firstResult.getResponse().getContentAsString();
        JsonNode firstNode = objectMapper.readTree(firstContent);
        int totalPages = firstNode.get("totalPages").asInt();

        // 测试超出最大页码
        mockMvc.perform(get("/api/products")
                        .param("page", String.valueOf(totalPages))
                        .param("size", "10")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content").isEmpty());
    }

    @Test
    public void testPagination_MaxPageSizeLimit() throws Exception {
        // 测试最大页大小限制（100）
        mockMvc.perform(get("/api/products")
                        .param("page", "0")
                        .param("size", "100")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(100));

        // 测试超过最大页大小
        mockMvc.perform(get("/api/products")
                        .param("page", "0")
                        .param("size", "101")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void testPagination_DefaultValues() throws Exception {
        // 测试默认分页参数
        MvcResult result = mockMvc.perform(get("/api/products")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.number").value(0))  // 默认页码0
                .andExpect(jsonPath("$.size").value(20))   // 默认页大小20
                .andReturn();

        String content = result.getResponse().getContentAsString();
        JsonNode jsonNode = objectMapper.readTree(content);

        // 验证默认值的正确性
        assert jsonNode.get("number").asInt() == 0 : "默认页码应为0";
        assert jsonNode.get("size").asInt() == 20 : "默认页大小应为20";
    }

    @Test
    public void testPagination_WithFiltersConsistency() throws Exception {
        // 测试分页与筛选条件结合的一致性
        MvcResult result1 = mockMvc.perform(get("/api/products")
                        .param("category", "电子产品")
                        .param("page", "0")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andReturn();

        MvcResult result2 = mockMvc.perform(get("/api/products")
                        .param("category", "电子产品")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andReturn();

        String content1 = result1.getResponse().getContentAsString();
        String content2 = result2.getResponse().getContentAsString();

        JsonNode node1 = objectMapper.readTree(content1);
        JsonNode node2 = objectMapper.readTree(content2);

        // 验证筛选条件下的总元素数一致性
        int totalElements1 = node1.get("totalElements").asInt();
        int totalElements2 = node2.get("totalElements").asInt();

        assert totalElements1 == totalElements2 :
                "相同筛选条件下不同页大小的查询应返回相同的总元素数";
    }
}