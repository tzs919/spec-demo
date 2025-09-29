package integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 产品API性能测试
 * 验证API响应时间<200ms的性能要求
 */
@SpringBootTest(classes = com.example.productdisplay.ProductDisplayApplication.class)
@AutoConfigureMockMvc
public class ProductPerformanceTest {

    @Autowired
    private MockMvc mockMvc;

    private static final int RESPONSE_TIME_THRESHOLD_MS = 200;
    private static final int PERFORMANCE_TEST_ITERATIONS = 10;
    private static final int CONCURRENT_USERS = 5;

    @Test
    public void testProductListApi_ResponseTime_Under200ms() throws Exception {
        List<Long> responseTimes = new ArrayList<>();

        // 预热请求
        for (int i = 0; i < 3; i++) {
            mockMvc.perform(get("/api/products")).andExpect(status().isOk());
        }

        // 性能测试
        for (int i = 0; i < PERFORMANCE_TEST_ITERATIONS; i++) {
            long startTime = System.currentTimeMillis();

            mockMvc.perform(get("/api/products")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk());

            long responseTime = System.currentTimeMillis() - startTime;
            responseTimes.add(responseTime);

            System.out.println("第" + (i + 1) + "次请求响应时间: " + responseTime + "ms");
        }

        // 统计分析
        double averageTime = responseTimes.stream().mapToLong(Long::longValue).average().orElse(0.0);
        long maxTime = responseTimes.stream().mapToLong(Long::longValue).max().orElse(0);
        long minTime = responseTimes.stream().mapToLong(Long::longValue).min().orElse(0);

        // 计算95百分位响应时间
        List<Long> sortedTimes = new ArrayList<>(responseTimes);
        sortedTimes.sort(Long::compareTo);
        int p95Index = (int) Math.ceil(0.95 * sortedTimes.size()) - 1;
        long p95ResponseTime = sortedTimes.get(p95Index);

        System.out.println("=== 产品列表API性能统计 ===");
        System.out.println("平均响应时间: " + String.format("%.2f", averageTime) + "ms");
        System.out.println("最大响应时间: " + maxTime + "ms");
        System.out.println("最小响应时间: " + minTime + "ms");
        System.out.println("95百分位响应时间: " + p95ResponseTime + "ms");

        // 验证性能要求
        assert p95ResponseTime < RESPONSE_TIME_THRESHOLD_MS :
                "95百分位响应时间应小于" + RESPONSE_TIME_THRESHOLD_MS + "ms，实际: " + p95ResponseTime + "ms";

        // 额外验证：确保没有过长的响应时间
        long exceededCount = responseTimes.stream()
                .mapToLong(Long::longValue)
                .filter(time -> time >= RESPONSE_TIME_THRESHOLD_MS)
                .count();

        assert exceededCount <= 1 : // 允许最多1次超时
                "超过" + RESPONSE_TIME_THRESHOLD_MS + "ms的请求次数过多: " + exceededCount;
    }

    @Test
    public void testProductDetailApi_ResponseTime_Under200ms() throws Exception {
        List<Long> responseTimes = new ArrayList<>();

        // 预热请求
        for (int i = 0; i < 3; i++) {
            mockMvc.perform(get("/api/products/1")).andExpect(status().isOk());
        }

        // 性能测试
        for (int i = 0; i < PERFORMANCE_TEST_ITERATIONS; i++) {
            long startTime = System.currentTimeMillis();

            mockMvc.perform(get("/api/products/1")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk());

            long responseTime = System.currentTimeMillis() - startTime;
            responseTimes.add(responseTime);
        }

        // 计算95百分位响应时间
        List<Long> sortedTimes = new ArrayList<>(responseTimes);
        sortedTimes.sort(Long::compareTo);
        int p95Index = (int) Math.ceil(0.95 * sortedTimes.size()) - 1;
        long p95ResponseTime = sortedTimes.get(p95Index);

        System.out.println("产品详情API 95百分位响应时间: " + p95ResponseTime + "ms");

        assert p95ResponseTime < RESPONSE_TIME_THRESHOLD_MS :
                "产品详情API 95百分位响应时间应小于" + RESPONSE_TIME_THRESHOLD_MS + "ms，实际: " + p95ResponseTime + "ms";
    }

    @Test
    public void testProductCategoriesApi_ResponseTime_Under200ms() throws Exception {
        List<Long> responseTimes = new ArrayList<>();

        // 预热请求
        for (int i = 0; i < 3; i++) {
            mockMvc.perform(get("/api/products/categories")).andExpect(status().isOk());
        }

        // 性能测试
        for (int i = 0; i < PERFORMANCE_TEST_ITERATIONS; i++) {
            long startTime = System.currentTimeMillis();

            mockMvc.perform(get("/api/products/categories")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk());

            long responseTime = System.currentTimeMillis() - startTime;
            responseTimes.add(responseTime);
        }

        // 计算95百分位响应时间
        List<Long> sortedTimes = new ArrayList<>(responseTimes);
        sortedTimes.sort(Long::compareTo);
        int p95Index = (int) Math.ceil(0.95 * sortedTimes.size()) - 1;
        long p95ResponseTime = sortedTimes.get(p95Index);

        System.out.println("分类列表API 95百分位响应时间: " + p95ResponseTime + "ms");

        assert p95ResponseTime < RESPONSE_TIME_THRESHOLD_MS :
                "分类列表API 95百分位响应时间应小于" + RESPONSE_TIME_THRESHOLD_MS + "ms，实际: " + p95ResponseTime + "ms";
    }

    @Test
    public void testConcurrentRequests_PerformanceUnderLoad() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(CONCURRENT_USERS);
        List<CompletableFuture<Long>> futures = new ArrayList<>();

        System.out.println("开始并发性能测试: " + CONCURRENT_USERS + "个并发用户");

        // 创建并发请求
        for (int i = 0; i < CONCURRENT_USERS; i++) {
            CompletableFuture<Long> future = CompletableFuture.supplyAsync(() -> {
                try {
                    long startTime = System.currentTimeMillis();

                    mockMvc.perform(get("/api/products")
                                    .contentType(MediaType.APPLICATION_JSON))
                            .andExpect(status().isOk());

                    return System.currentTimeMillis() - startTime;
                } catch (Exception e) {
                    System.err.println("并发请求失败: " + e.getMessage());
                    return -1L;
                }
            }, executor);

            futures.add(future);
        }

        // 等待所有请求完成并收集结果
        List<Long> responseTimes = new ArrayList<>();
        for (CompletableFuture<Long> future : futures) {
            Long responseTime = future.get();
            if (responseTime > 0) {
                responseTimes.add(responseTime);
            }
        }

        executor.shutdown();

        // 验证并发情况下的性能
        double averageTime = responseTimes.stream().mapToLong(Long::longValue).average().orElse(0.0);
        long maxTime = responseTimes.stream().mapToLong(Long::longValue).max().orElse(0);

        System.out.println("并发测试平均响应时间: " + String.format("%.2f", averageTime) + "ms");
        System.out.println("并发测试最大响应时间: " + maxTime + "ms");

        // 并发情况下的性能要求可以适当放宽
        assert averageTime < RESPONSE_TIME_THRESHOLD_MS * 1.5 :
                "并发情况下平均响应时间应小于" + (RESPONSE_TIME_THRESHOLD_MS * 1.5) + "ms，实际: " + averageTime + "ms";

        assert maxTime < RESPONSE_TIME_THRESHOLD_MS * 2 :
                "并发情况下最大响应时间应小于" + (RESPONSE_TIME_THRESHOLD_MS * 2) + "ms，实际: " + maxTime + "ms";
    }

    @Test
    public void testPaginationPerformance_LargePageSizes() throws Exception {
        // 测试不同页大小的性能影响
        int[] pageSizes = {10, 20, 50, 100};

        for (int pageSize : pageSizes) {
            List<Long> responseTimes = new ArrayList<>();

            // 测试每个页大小
            for (int i = 0; i < 5; i++) {
                long startTime = System.currentTimeMillis();

                mockMvc.perform(get("/api/products")
                                .param("size", String.valueOf(pageSize))
                                .contentType(MediaType.APPLICATION_JSON))
                        .andExpect(status().isOk());

                long responseTime = System.currentTimeMillis() - startTime;
                responseTimes.add(responseTime);
            }

            double averageTime = responseTimes.stream().mapToLong(Long::longValue).average().orElse(0.0);
            System.out.println("页大小 " + pageSize + " 平均响应时间: " + String.format("%.2f", averageTime) + "ms");

            // 即使是最大页大小也应满足性能要求
            assert averageTime < RESPONSE_TIME_THRESHOLD_MS :
                    "页大小 " + pageSize + " 的平均响应时间应小于" + RESPONSE_TIME_THRESHOLD_MS + "ms，实际: " + averageTime + "ms";
        }
    }

    @Test
    public void testFilteredQueryPerformance() throws Exception {
        // 测试带筛选条件的查询性能
        String[] testCases = {
                "/products?category=电子产品",
                "/products?stockStatus=IN_STOCK",
                "/products?category=电子产品&stockStatus=IN_STOCK",
                "/products?category=电子产品&page=0&size=50"
        };

        for (String testCase : testCases) {
            List<Long> responseTimes = new ArrayList<>();

            for (int i = 0; i < 5; i++) {
                long startTime = System.currentTimeMillis();

                mockMvc.perform(get(testCase)
                                .contentType(MediaType.APPLICATION_JSON))
                        .andExpect(status().isOk());

                long responseTime = System.currentTimeMillis() - startTime;
                responseTimes.add(responseTime);
            }

            double averageTime = responseTimes.stream().mapToLong(Long::longValue).average().orElse(0.0);
            System.out.println("筛选查询 " + testCase + " 平均响应时间: " + String.format("%.2f", averageTime) + "ms");

            assert averageTime < RESPONSE_TIME_THRESHOLD_MS :
                    "筛选查询的平均响应时间应小于" + RESPONSE_TIME_THRESHOLD_MS + "ms，实际: " + averageTime + "ms";
        }
    }

    @Test
    public void testMemoryUsage_RepeatedRequests() throws Exception {
        // 测试重复请求是否导致内存泄漏（简单检查）
        Runtime runtime = Runtime.getRuntime();
        long initialMemory = runtime.totalMemory() - runtime.freeMemory();

        // 执行大量请求
        for (int i = 0; i < 100; i++) {
            mockMvc.perform(get("/api/products")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk());

            // 每20次请求检查一次内存
            if (i % 20 == 0) {
                runtime.gc(); // 建议垃圾回收
                long currentMemory = runtime.totalMemory() - runtime.freeMemory();
                long memoryIncrease = currentMemory - initialMemory;

                System.out.println("第" + i + "次请求后内存使用: " + (currentMemory / 1024 / 1024) + "MB " +
                        "(增长: " + (memoryIncrease / 1024 / 1024) + "MB)");

                // 检查内存增长是否在合理范围内（不超过50MB）
                assert memoryIncrease < 50 * 1024 * 1024 :
                        "内存增长过多，可能存在内存泄漏: " + (memoryIncrease / 1024 / 1024) + "MB";
            }
        }
    }
}