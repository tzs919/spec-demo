-- 产品展示系统测试数据
-- 插入测试产品数据
INSERT INTO products (id, name, description, price, image_url, category, stock_status, created_at, updated_at) VALUES
(1, 'iPhone 15 Pro', '苹果最新旗舰手机，A17芯片，钛金属机身', 7999.00, 'https://example.com/images/iphone15pro.jpg', '电子产品', 'IN_STOCK', NOW(), NOW()),
(2, 'MacBook Pro 14英寸', '搭载M3芯片的专业笔记本，14英寸Liquid Retina XDR显示屏', 12999.00, 'https://example.com/images/macbookpro14.jpg', '电子产品', 'IN_STOCK', NOW(), NOW()),
(3, 'Nike Air Max 270', '经典运动鞋，舒适透气，适合日常穿着', 899.00, 'https://example.com/images/nikeairmax270.jpg', '运动用品', 'IN_STOCK', NOW(), NOW()),
(4, '阿迪达斯Ultra Boost 22', '顶级跑鞋，Boost中底科技，提供卓越缓震', 1299.00, 'https://example.com/images/ultraboost22.jpg', '运动用品', 'LOW_STOCK', NOW(), NOW()),
(5, 'IKEA比利书架', '简约风格书架，白色，可调节隔板', 199.00, 'https://example.com/images/billybookshelf.jpg', '家居用品', 'IN_STOCK', NOW(), NOW()),
(6, '小米智能台灯', 'LED智能台灯，无线充电，多档调光', 399.00, 'https://example.com/images/xiaomilamp.jpg', '电子产品', 'IN_STOCK', NOW(), NOW()),
(7, 'PlayStation 5', '索尼次世代游戏机，4K游戏体验', 3899.00, 'https://example.com/images/ps5.jpg', '电子产品', 'OUT_OF_STOCK', NOW(), NOW()),
(8, '戴森V15无线吸尘器', '激光显尘技术，强劲吸力，无线便携', 4590.00, 'https://example.com/images/dysonv15.jpg', '家居用品', 'IN_STOCK', NOW(), NOW()),
(9, '星巴克咖啡杯', '经典Logo设计，陶瓷材质，350ml容量', 89.00, 'https://example.com/images/starbuckscup.jpg', '生活用品', 'IN_STOCK', NOW(), NOW()),
(10, 'AirPods Pro 2代', '主动降噪无线耳机，H2芯片，空间音频', 1899.00, 'https://example.com/images/airpodspro2.jpg', '电子产品', 'IN_STOCK', NOW(), NOW()),
(11, '优衣库羽绒服', '轻薄保暖，多色可选，适合秋冬穿着', 599.00, 'https://example.com/images/uniqlodownjacket.jpg', '服装', 'IN_STOCK', NOW(), NOW()),
(12, 'ZARA连衣裙', '时尚设计，高品质面料，多种尺码', 459.00, 'https://example.com/images/zaradress.jpg', '服装', 'LOW_STOCK', NOW(), NOW()),
(13, '施华洛世奇项链', '精致水晶设计，银色链条，优雅时尚', 899.00, 'https://example.com/images/swarovskinecklace.jpg', '首饰', 'IN_STOCK', NOW(), NOW()),
(14, 'Kindle Paperwhite', '6.8英寸电子墨水屏，防水设计，超长续航', 998.00, 'https://example.com/images/kindlepaperwhite.jpg', '电子产品', 'IN_STOCK', NOW(), NOW()),
(15, '乐高建筑系列', '埃菲尔铁塔模型，1149个零件，成人收藏', 699.00, 'https://example.com/images/legoarchitecture.jpg', '玩具', 'IN_STOCK', NOW(), NOW()),
(16, '蒙牛纯牛奶', '250ml*12盒装，新鲜营养，家庭必备', 36.90, 'https://example.com/images/mengniumilk.jpg', '食品', 'IN_STOCK', NOW(), NOW()),
(17, '华为Watch GT3', '智能手表，健康监测，14天续航', 1388.00, 'https://example.com/images/huaweiwatchgt3.jpg', '电子产品', 'IN_STOCK', NOW(), NOW()),
(18, '小度智能音箱', 'AI语音助手，高品质音效，智能家居控制', 199.00, 'https://example.com/images/xiaoduspeaker.jpg', '电子产品', 'IN_STOCK', NOW(), NOW()),
(19, '网易云音乐黑胶唱片', '限量版收藏，经典歌曲合集', 168.00, 'https://example.com/images/neteasevinyc.jpg', '音像制品', 'LIMITED_STOCK', NOW(), NOW()),
(20, '百事可乐', '330ml*24罐装，经典可乐口味', 48.00, 'https://example.com/images/pepsicola.jpg', '食品', 'IN_STOCK', NOW(), NOW());