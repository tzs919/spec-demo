package com.example.productdisplay.config;

import com.example.productdisplay.model.Product;
import com.example.productdisplay.model.StockStatus;
import com.example.productdisplay.repository.ProductRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * 数据初始化器
 * 根据data-model.md规范初始化100条产品数据
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    @Autowired
    private ProductRepository productRepository;

    @Value("${product-display.data.init-size:100}")
    private int initSize;

    private final Random random = new Random();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void run(String... args) throws Exception {
        if (productRepository.count() == 0) {
            logger.info("开始初始化产品数据，预计创建 {} 条记录", initSize);
            initializeProducts();
            logger.info("产品数据初始化完成，实际创建 {} 条记录", productRepository.count());
        } else {
            logger.info("产品数据已存在，跳过初始化。当前记录数：{}", productRepository.count());
        }
    }

    private void initializeProducts() {
        List<Product> products = new ArrayList<>();

        // 根据data-model.md的分布创建产品
        products.addAll(createElectronicsProducts(30));  // 电子产品 30条
        products.addAll(createClothingProducts(25));     // 服装 25条
        products.addAll(createHomeProducts(20));         // 家居用品 20条
        products.addAll(createBookProducts(15));         // 图书 15条
        products.addAll(createSportsProducts(10));       // 体育用品 10条

        // 批量保存
        productRepository.saveAll(products);
        logger.info("已保存 {} 条产品记录", products.size());
    }

    private List<Product> createElectronicsProducts(int count) {
        List<Product> products = new ArrayList<>();
        String[] names = {
            "iPhone 15 Pro", "MacBook Pro M3", "iPad Air", "Apple Watch", "AirPods Pro",
            "Samsung Galaxy S24", "华为Mate 60", "小米14 Ultra", "OPPO Find X7", "vivo X100",
            "ThinkPad X1", "Dell XPS 13", "华硕ROG", "联想拯救者", "惠普暗影精灵",
            "索尼WH-1000XM5", "Bose QuietComfort", "森海塞尔HD800", "铁三角ATH-M50x", "拜亚动力DT990",
            "罗技MX Master", "雷蛇DeathAdder", "赛睿Rival", "海盗船K95", "樱桃MX机械键盘",
            "尼康D850", "佳能EOS R5", "索尼A7R5", "富士X-T5", "松下GH6"
        };

        for (int i = 0; i < count; i++) {
            Product product = new Product();
            product.setName(names[i % names.length] + (i > names.length - 1 ? " " + (i / names.length + 1) : ""));
            product.setCategory("电子产品");
            product.setPrice(generatePrice(100, 20000));
            product.setStockQuantity(generateStock());
            product.setDescription("高品质电子产品，采用最新技术制造，性能卓越，外观精美。");
            product.setSpecifications(generateElectronicsSpecs());
            product.setImageUrl("https://example.com/electronics/" + (i + 1) + ".jpg");
            product.setSupplierInfo("知名品牌官方授权经销商");
            products.add(product);
        }

        return products;
    }

    private List<Product> createClothingProducts(int count) {
        List<Product> products = new ArrayList<>();
        String[] names = {
            "优雅连衣裙", "商务西装", "休闲T恤", "运动卫衣", "牛仔裤",
            "针织毛衣", "风衣外套", "羽绒服", "衬衫", "短裤",
            "运动鞋", "皮鞋", "帆布鞋", "靴子", "凉鞋",
            "手提包", "双肩包", "钱包", "腰带", "帽子",
            "围巾", "手套", "袜子", "内衣", "睡衣"
        };

        for (int i = 0; i < count; i++) {
            Product product = new Product();
            product.setName(names[i % names.length] + " " + generateClothingSize());
            product.setCategory("服装");
            product.setPrice(generatePrice(50, 2000));
            product.setStockQuantity(generateStock());
            product.setDescription("时尚舒适的服装，精选优质面料，工艺精湛，适合各种场合穿着。");
            product.setSpecifications(generateClothingSpecs());
            product.setImageUrl("https://example.com/clothing/" + (i + 1) + ".jpg");
            product.setSupplierInfo("知名服装品牌专柜");
            products.add(product);
        }

        return products;
    }

    private List<Product> createHomeProducts(int count) {
        List<Product> products = new ArrayList<>();
        String[] names = {
            "真皮沙发", "实木餐桌", "布艺床", "书桌", "衣柜",
            "台灯", "落地灯", "吊灯", "壁灯", "夜灯",
            "窗帘", "地毯", "抱枕", "花瓶", "装饰画",
            "咖啡机", "榨汁机", "电饭煲", "微波炉", "空气炸锅"
        };

        for (int i = 0; i < count; i++) {
            Product product = new Product();
            product.setName(names[i % names.length] + " " + generateHomeStyle());
            product.setCategory("家居用品");
            product.setPrice(generatePrice(100, 5000));
            product.setStockQuantity(generateStock());
            product.setDescription("精美实用的家居用品，为您的家增添温馨舒适的氛围。");
            product.setSpecifications(generateHomeSpecs());
            product.setImageUrl("https://example.com/home/" + (i + 1) + ".jpg");
            product.setSupplierInfo("家居用品专业供应商");
            products.add(product);
        }

        return products;
    }

    private List<Product> createBookProducts(int count) {
        List<Product> products = new ArrayList<>();
        String[] names = {
            "Java编程思想", "Spring Boot实战", "深入理解JVM", "算法导论", "设计模式",
            "百年孤独", "三体", "活着", "围城", "红楼梦",
            "管理学原理", "经济学基础", "心理学入门", "哲学概论", "历史通览"
        };

        for (int i = 0; i < count; i++) {
            Product product = new Product();
            product.setName(names[i % names.length] + (i > names.length - 1 ? " (第" + (i / names.length + 2) + "版)" : ""));
            product.setCategory("图书");
            product.setPrice(generatePrice(20, 200));
            product.setStockQuantity(generateStock());
            product.setDescription("精选优质图书，内容丰富，印刷清晰，是学习和娱乐的好选择。");
            product.setSpecifications(generateBookSpecs());
            product.setImageUrl("https://example.com/books/" + (i + 1) + ".jpg");
            product.setSupplierInfo("正版图书官方渠道");
            products.add(product);
        }

        return products;
    }

    private List<Product> createSportsProducts(int count) {
        List<Product> products = new ArrayList<>();
        String[] names = {
            "篮球", "足球", "网球", "羽毛球", "乒乓球",
            "瑜伽垫", "哑铃", "跑步机", "健身球", "拉力器"
        };

        for (int i = 0; i < count; i++) {
            Product product = new Product();
            product.setName(names[i % names.length] + " " + generateSportsBrand());
            product.setCategory("体育用品");
            product.setPrice(generatePrice(50, 3000));
            product.setStockQuantity(generateStock());
            product.setDescription("专业体育用品，质量可靠，适合运动健身使用。");
            product.setSpecifications(generateSportsSpecs());
            product.setImageUrl("https://example.com/sports/" + (i + 1) + ".jpg");
            product.setSupplierInfo("体育用品专业经销商");
            products.add(product);
        }

        return products;
    }

    private BigDecimal generatePrice(int min, int max) {
        // 根据data-model.md的价格分布生成
        double rand = random.nextDouble();
        int price;

        if (rand < 0.4) {
            // 低价位 (0-100元): 40%
            price = random.nextInt(100 - min + 1) + min;
        } else if (rand < 0.85) {
            // 中价位 (100-1000元): 45%
            price = random.nextInt(900) + 100;
        } else {
            // 高价位 (1000元以上): 15%
            int bound = Math.max(1, max - 1000 + 1);
            price = random.nextInt(bound) + 1000;
        }

        return new BigDecimal(price);
    }

    private int generateStock() {
        // 根据data-model.md的库存状态分布
        // 有货: 85%, 缺货: 15%
        if (random.nextDouble() < 0.15) {
            return 0; // 缺货
        } else {
            return random.nextInt(100) + 1; // 1-100件库存
        }
    }

    private String generateElectronicsSpecs() {
        Map<String, Object> specs = new HashMap<>();
        String[] brands = {"Apple", "Samsung", "华为", "小米", "Sony"};
        specs.put("brand", brands[random.nextInt(brands.length)]);
        specs.put("model", "Model-" + (random.nextInt(9000) + 1000));
        specs.put("warranty", random.nextInt(3) + 1 + "年保修");

        try {
            return objectMapper.writeValueAsString(specs);
        } catch (JsonProcessingException e) {
            return "{}";
        }
    }

    private String generateClothingSpecs() {
        Map<String, Object> specs = new HashMap<>();
        String[] materials = {"棉", "涤纶", "丝绸", "羊毛", "亚麻"};
        String[] colors = {"黑色", "白色", "蓝色", "红色", "灰色"};
        specs.put("material", materials[random.nextInt(materials.length)]);
        specs.put("color", colors[random.nextInt(colors.length)]);
        specs.put("care", "机洗或手洗");

        try {
            return objectMapper.writeValueAsString(specs);
        } catch (JsonProcessingException e) {
            return "{}";
        }
    }

    private String generateHomeSpecs() {
        Map<String, Object> specs = new HashMap<>();
        String[] materials = {"实木", "金属", "塑料", "玻璃", "布艺"};
        specs.put("material", materials[random.nextInt(materials.length)]);
        specs.put("dimensions", (random.nextInt(100) + 50) + "x" + (random.nextInt(100) + 50) + "cm");
        specs.put("weight", (random.nextInt(50) + 1) + "kg");

        try {
            return objectMapper.writeValueAsString(specs);
        } catch (JsonProcessingException e) {
            return "{}";
        }
    }

    private String generateBookSpecs() {
        Map<String, Object> specs = new HashMap<>();
        String[] publishers = {"人民邮电出版社", "机械工业出版社", "清华大学出版社", "电子工业出版社"};
        specs.put("publisher", publishers[random.nextInt(publishers.length)]);
        specs.put("pages", random.nextInt(800) + 200);
        specs.put("isbn", "978-7-" + String.format("%06d", random.nextInt(1000000)) + "-" + random.nextInt(10));

        try {
            return objectMapper.writeValueAsString(specs);
        } catch (JsonProcessingException e) {
            return "{}";
        }
    }

    private String generateSportsSpecs() {
        Map<String, Object> specs = new HashMap<>();
        String[] brands = {"Nike", "Adidas", "李宁", "安踏", "匹克"};
        specs.put("brand", brands[random.nextInt(brands.length)]);
        specs.put("suitable_for", "成人使用");
        specs.put("certification", "国际标准认证");

        try {
            return objectMapper.writeValueAsString(specs);
        } catch (JsonProcessingException e) {
            return "{}";
        }
    }

    private String generateClothingSize() {
        String[] sizes = {"S", "M", "L", "XL", "XXL"};
        return sizes[random.nextInt(sizes.length)];
    }

    private String generateHomeStyle() {
        String[] styles = {"现代简约", "欧式古典", "中式传统", "北欧风格", "美式乡村"};
        return styles[random.nextInt(styles.length)];
    }

    private String generateSportsBrand() {
        String[] brands = {"专业版", "标准版", "豪华版", "基础版", "训练版"};
        return brands[random.nextInt(brands.length)];
    }
}