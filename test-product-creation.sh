#!/bin/bash

echo "========================================"
echo "产品创建功能测试脚本"
echo "========================================"
echo ""

BASE_URL="http://localhost:8080/api/products"

# 1. 测试产品名称验证
echo "1. 测试产品名称验证"
echo "   检查名称'测试产品123'是否可用："
curl -s -G "${BASE_URL}/validate-name" --data-urlencode "name=测试产品123"
echo -e "\n"

# 2. 创建不带图片的产品
echo "2. 创建不带图片的产品"
RESPONSE=$(curl -s -X POST "${BASE_URL}" \
  -H "Content-Type: multipart/form-data" \
  -F "name=测试产品-无图片-$(date +%s)" \
  -F "category=电子产品" \
  -F "price=599.99" \
  -F "description=这是一个不带图片的测试产品" \
  -F "specifications={\"brand\":\"测试品牌\",\"model\":\"NO-IMG-001\"}" \
  -F "stockStatus=IN_STOCK" \
  -F "stockQuantity=50" \
  -F "supplierInfo=标准供应商")

echo "$RESPONSE" | jq '.'
PRODUCT_ID=$(echo "$RESPONSE" | jq -r '.id')
echo "   创建的产品ID: $PRODUCT_ID"
echo ""

# 3. 创建带图片的产品
echo "3. 创建带图片的产品"

# 创建测试图片
echo -n -e '\x89PNG\r\n\x1a\n\x00\x00\x00\rIHDR\x00\x00\x00\x01\x00\x00\x00\x01\x08\x06\x00\x00\x00\x1f\x15\xc4\x89\x00\x00\x00\rIDATx\x9cc\xf8\x0f\x00\x00\x01\x01\x00\x05\x00\x00\x00\x00IEND\xaeB`\x82' > /tmp/test-product.png

RESPONSE=$(curl -s -X POST "${BASE_URL}" \
  -H "Content-Type: multipart/form-data" \
  -F "name=测试产品-带图片-$(date +%s)" \
  -F "category=服装" \
  -F "price=1999.99" \
  -F "description=这是一个带图片的高端测试产品" \
  -F "specifications={\"material\":\"高级材料\",\"size\":\"XL\"}" \
  -F "stockStatus=IN_STOCK" \
  -F "stockQuantity=20" \
  -F "supplierInfo=高端供应商" \
  -F "image=@/tmp/test-product.png")

echo "$RESPONSE" | jq '.'
PRODUCT_ID_IMG=$(echo "$RESPONSE" | jq -r '.id')
echo "   创建的产品ID: $PRODUCT_ID_IMG"
echo ""

# 4. 获取产品详情
echo "4. 获取刚创建的产品详情（ID: $PRODUCT_ID_IMG）"
curl -s "${BASE_URL}/${PRODUCT_ID_IMG}" | jq '.'
echo ""

# 5. 测试重复名称验证
echo "5. 测试重复名称（应该返回false）"
PRODUCT_NAME=$(echo "$RESPONSE" | jq -r '.name')
echo "   检查名称'$PRODUCT_NAME'是否可用："
curl -s -G "${BASE_URL}/validate-name" --data-urlencode "name=$PRODUCT_NAME"
echo -e "\n"

# 6. 获取产品列表
echo "6. 获取产品列表（前5个）"
curl -s "${BASE_URL}?size=5&page=0" | jq '.content | length, .[].name'
echo ""

# 7. 获取产品分类
echo "7. 获取所有产品分类"
curl -s "${BASE_URL}/categories" | jq '.'
echo ""

echo "========================================"
echo "测试完成！"
echo "========================================"