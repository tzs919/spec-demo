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
 * 产品API边界条件测试
 * 验证空数据、边界值、异常情况的处理
 */
@SpringBootTest(classes = com.example.productdisplay.ProductDisplayApplication.class)
@AutoConfigureMockMvc
public class ProductBoundaryTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    public void testEmptyDatabase_ProductList_ReturnsEmptyResults() throws Exception {
        // 注意：这个测试假设在特定测试场景下数据库为空
        // 在实际的100条数据初始化场景下，可以通过特殊的测试配置来模拟

        // 测试超出数据范围的页码，应返回空结果
        MvcResult result = mockMvc.perform(get("/api/products")
                        .param("page", "1000") // 远超出实际页数
                        .param("size", "20")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content").isEmpty())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        JsonNode jsonNode = objectMapper.readTree(content);

        assert jsonNode.get("content").size() == 0 : "超出范围的页码应返回空内容";
        assert jsonNode.get("totalElements").asInt() >= 0 : "总元素数应为非负数";
        assert jsonNode.get("totalPages").asInt() >= 0 : "总页数应为非负数";
    }

    @Test
    public void testMaxIntegerValues_PaginationParameters() throws Exception {
        // 测试分页参数的边界值

        // 测试最大整数值作为page参数
        mockMvc.perform(get("/api/products")
                        .param("page", String.valueOf(Integer.MAX_VALUE))
                        .param("size", "20")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty());

        // 测试最大允许的size参数
        mockMvc.perform(get("/api/products")
                        .param("page", "0")
                        .param("size", "100") // 最大允许值
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(100));
    }

    @Test
    public void testMinimumValidValues_PaginationParameters() throws Exception {
        // 测试最小有效值

        // 最小页码
        mockMvc.perform(get("/api/products")
                        .param("page", "0")
                        .param("size", "1") // 最小页大小
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(1))
                .andExpect(jsonPath("$.number").value(0));
    }

    @Test
    public void testProductId_BoundaryValues() throws Exception {
        // 测试产品ID的边界值

        // 测试ID = 1（最小有效ID）
        mockMvc.perform(get("/api/products/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        // 测试超大ID值
        mockMvc.perform(get("/api/products/" + Long.MAX_VALUE)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    public void testSpecialCharacters_CategoryFilter() throws Exception {
        // 测试分类筛选的特殊字符处理

        String[] specialCharacters = {
                "",              // 空字符串
                " ",             // 单个空格
                "   ",           // 多个空格
                "\t",            // 制表符
                "\n",            // 换行符
                "\r\n",          // 回车换行
                "null",          // 字符串"null"
                "undefined",     // 字符串"undefined"
                "%20",           // URL编码的空格
                "%00",           // NULL字符的URL编码
        };

        for (String specialChar : specialCharacters) {
            MvcResult result = mockMvc.perform(get("/api/products")
                            .param("category", specialChar)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray())
                    .andReturn();

            String content = result.getResponse().getContentAsString();
            JsonNode jsonNode = objectMapper.readTree(content);

            // 特殊字符应该被安全处理，通常返回空结果或全部结果
            JsonNode contentArray = jsonNode.get("content");
            // 验证返回结果的合理性，不应该导致错误
            assert contentArray.isArray() : "特殊字符应被安全处理，返回数组格式";
        }
    }

    @Test
    public void testVeryLongStrings_ParameterValues() throws Exception {
        // 测试非常长的字符串参数

        String veryLongCategory = "a".repeat(10000); // 10KB的字符串

        MvcResult result = mockMvc.perform(get("/api/products")
                        .param("category", veryLongCategory)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk()) // 应该安全处理，不崩溃
                .andReturn();

        String content = result.getResponse().getContentAsString();
        JsonNode jsonNode = objectMapper.readTree(content);

        // 超长分类名不应匹配任何产品
        JsonNode contentArray = jsonNode.get("content");
        assert contentArray.size() == 0 : "超长分类名应该没有匹配结果";
    }

    @Test
    public void testUnicodeCharacters_CategoryFilter() throws Exception {
        // 测试Unicode字符的处理

        String[] unicodeTests = {
                "电子产品",          // 中文（正常情况）
                "🎮电子游戏",        // 包含emoji
                "Électronique",    // 带重音符号
                "Электроника",     // 西里尔字母
                "エレクトロニクス",     // 日文片假名
                "𝕰𝖑𝖊𝖈𝖙𝖗𝖔𝖓𝖎𝖈𝖘",     // 数学字母符号
        };

        for (String unicodeCategory : unicodeTests) {
            MvcResult result = mockMvc.perform(get("/api/products")
                            .param("category", unicodeCategory)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray())
                    .andReturn();

            // 验证Unicode字符被正确处理，不会导致编码错误
            String content = result.getResponse().getContentAsString();
            JsonNode jsonNode = objectMapper.readTree(content);
            assert jsonNode.has("content") : "Unicode字符应被正确处理";
        }
    }

    @Test
    public void testNumericEdgeCases_ProductId() throws Exception {
        // 测试数字边界情况

        // 测试非常大的数字（但仍在Long范围内）
        long[] testIds = {
                Long.MAX_VALUE,
                Long.MAX_VALUE - 1,
                Integer.MAX_VALUE,
                Integer.MAX_VALUE + 1L,
        };

        for (long testId : testIds) {
            mockMvc.perform(get("/api/products/" + testId)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound()) // 这些ID不存在
                    .andExpect(jsonPath("$.status").value(404));
        }
    }

    @Test
    public void testMalformedRequests_ErrorHandling() throws Exception {
        // 测试格式错误的请求

        // URL中包含特殊字符
        mockMvc.perform(get("/api/products/%2E%2E%2F%2E%2E%2Fetc%2Fpasswd") // "../../../etc/passwd"
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());

        // 包含SQL注入尝试的参数
        mockMvc.perform(get("/api/products")
                        .param("category", "'; DROP TABLE products; --")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk()) // 应该安全处理
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    public void testConcurrentBoundaryRequests() throws Exception {
        // 测试并发边界情况请求

        java.util.concurrent.ExecutorService executor =
            java.util.concurrent.Executors.newFixedThreadPool(10);
        java.util.List<java.util.concurrent.Future<Boolean>> futures =
            new java.util.ArrayList<>();

        // 创建多个并发的边界情况请求
        for (int i = 0; i < 20; i++) {
            final int index = i;
            java.util.concurrent.Future<Boolean> future = executor.submit(() -> {
                try {
                    // 每个线程测试不同的边界情况
                    if (index % 4 == 0) {
                        // 测试超大页码
                        mockMvc.perform(get("/api/products")
                                .param("page", String.valueOf(Integer.MAX_VALUE)))
                                .andExpect(status().isOk());
                    } else if (index % 4 == 1) {
                        // 测试不存在的产品ID
                        mockMvc.perform(get("/api/products/99999"))
                                .andExpect(status().isNotFound());
                    } else if (index % 4 == 2) {
                        // 测试无效参数
                        mockMvc.perform(get("/api/products")
                                .param("size", "0"))
                                .andExpect(status().isBadRequest());
                    } else {
                        // 测试特殊字符
                        mockMvc.perform(get("/api/products")
                                .param("category", "<script>alert('test')</script>"))
                                .andExpect(status().isOk());
                    }
                    return true;
                } catch (Exception e) {
                    System.err.println("并发边界测试失败: " + e.getMessage());
                    return false;
                }
            });
            futures.add(future);
        }

        // 等待所有请求完成
        int successCount = 0;
        for (java.util.concurrent.Future<Boolean> future : futures) {
            if (future.get()) {
                successCount++;
            }
        }

        executor.shutdown();

        // 验证大部分请求都成功处理了边界情况
        assert successCount >= 18 : // 允许少量失败
                "并发边界情况测试成功率过低: " + successCount + "/20";
    }

    @Test
    public void testEmptyQueryResults_Consistency() throws Exception {
        // 测试空查询结果的一致性

        // 查询不存在的分类
        MvcResult result1 = mockMvc.perform(get("/api/products")
                        .param("category", "不存在的分类123"))
                .andExpect(status().isOk())
                .andReturn();

        // 查询不存在的库存状态（无效枚举值会返回400，这里测试有效但无结果的情况）
        MvcResult result2 = mockMvc.perform(get("/api/products")
                        .param("category", "不存在的分类456"))
                .andExpect(status().isOk())
                .andReturn();

        String content1 = result1.getResponse().getContentAsString();
        String content2 = result2.getResponse().getContentAsString();

        JsonNode node1 = objectMapper.readTree(content1);
        JsonNode node2 = objectMapper.readTree(content2);

        // 验证空结果的结构一致性
        assert node1.get("content").size() == 0 : "空查询应返回空内容数组";
        assert node2.get("content").size() == 0 : "空查询应返回空内容数组";
        assert node1.get("totalElements").asInt() == 0 : "空查询总元素数应为0";
        assert node2.get("totalElements").asInt() == 0 : "空查询总元素数应为0";
        assert node1.get("totalPages").asInt() == 0 : "空查询总页数应为0";
        assert node2.get("totalPages").asInt() == 0 : "空查询总页数应为0";
    }

    @Test
    public void testSystemLimits_MaxRequestsPerSecond() throws Exception {
        // 测试系统在高频请求下的稳定性
        int requestCount = 50;
        long startTime = System.currentTimeMillis();
        int successCount = 0;

        for (int i = 0; i < requestCount; i++) {
            try {
                mockMvc.perform(get("/api/products")
                                .contentType(MediaType.APPLICATION_JSON))
                        .andExpect(status().isOk());
                successCount++;
            } catch (Exception e) {
                // 记录失败但继续测试
                System.err.println("高频请求第" + i + "次失败: " + e.getMessage());
            }
        }

        long duration = System.currentTimeMillis() - startTime;
        double requestsPerSecond = (double) successCount / duration * 1000;

        System.out.println("高频测试: " + successCount + "/" + requestCount +
                " 请求成功，" + String.format("%.2f", requestsPerSecond) + " 请求/秒");

        // 验证系统能够处理合理的请求频率
        assert successCount >= requestCount * 0.9 : // 允许10%的失败率
                "高频请求成功率过低: " + successCount + "/" + requestCount;
    }
}