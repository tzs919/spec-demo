package com.example.productdisplay.validation;

import com.example.productdisplay.model.StockStatus;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 产品数据验证器
 * 提供产品相关数据的验证方法
 */
@Component
public class ProductValidator {

    private static final Pattern URL_PATTERN = Pattern.compile(
        "^https?://[-a-zA-Z0-9+&@#/%?=~_|!:,.;]*[-a-zA-Z0-9+&@#/%=~_|]"
    );

    private static final int MAX_NAME_LENGTH = 100;
    private static final int MAX_CATEGORY_LENGTH = 50;
    private static final int MAX_DESCRIPTION_LENGTH = 1000;
    private static final int MAX_SPECIFICATIONS_LENGTH = 2000;
    private static final int MAX_SUPPLIER_INFO_LENGTH = 500;

    /**
     * 验证产品名称
     */
    public List<String> validateProductName(String name) {
        List<String> errors = new ArrayList<>();

        if (name == null || name.trim().isEmpty()) {
            errors.add("产品名称不能为空");
            return errors;
        }

        String trimmedName = name.trim();

        if (trimmedName.length() > MAX_NAME_LENGTH) {
            errors.add("产品名称长度不能超过" + MAX_NAME_LENGTH + "字符");
        }

        if (containsHtmlTags(trimmedName)) {
            errors.add("产品名称不能包含HTML标签");
        }

        if (containsSqlInjectionPatterns(trimmedName)) {
            errors.add("产品名称包含非法字符");
        }

        return errors;
    }

    /**
     * 验证产品分类
     */
    public List<String> validateCategory(String category) {
        List<String> errors = new ArrayList<>();

        if (category == null || category.trim().isEmpty()) {
            errors.add("产品分类不能为空");
            return errors;
        }

        String trimmedCategory = category.trim();

        if (trimmedCategory.length() > MAX_CATEGORY_LENGTH) {
            errors.add("产品分类长度不能超过" + MAX_CATEGORY_LENGTH + "字符");
        }

        if (containsHtmlTags(trimmedCategory)) {
            errors.add("产品分类不能包含HTML标签");
        }

        if (containsSqlInjectionPatterns(trimmedCategory)) {
            errors.add("产品分类包含非法字符");
        }

        return errors;
    }

    /**
     * 验证产品价格
     */
    public List<String> validatePrice(BigDecimal price) {
        List<String> errors = new ArrayList<>();

        if (price == null) {
            errors.add("产品价格不能为空");
            return errors;
        }

        if (price.compareTo(BigDecimal.ZERO) <= 0) {
            errors.add("产品价格必须大于0");
        }

        if (price.scale() > 2) {
            errors.add("产品价格精度不能超过2位小数");
        }

        // 检查价格是否过大（防止溢出）
        BigDecimal maxPrice = new BigDecimal("999999999.99");
        if (price.compareTo(maxPrice) > 0) {
            errors.add("产品价格过大");
        }

        return errors;
    }

    /**
     * 验证库存状态
     */
    public List<String> validateStockStatus(String stockStatus) {
        List<String> errors = new ArrayList<>();

        if (stockStatus == null || stockStatus.trim().isEmpty()) {
            return errors; // 允许为空
        }

        try {
            StockStatus.valueOf(stockStatus.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            errors.add("无效的库存状态，有效值为: IN_STOCK, OUT_OF_STOCK");
        }

        return errors;
    }

    /**
     * 验证库存数量
     */
    public List<String> validateStockQuantity(Integer stockQuantity) {
        List<String> errors = new ArrayList<>();

        if (stockQuantity == null) {
            errors.add("库存数量不能为空");
            return errors;
        }

        if (stockQuantity < 0) {
            errors.add("库存数量不能为负数");
        }

        if (stockQuantity > 999999) {
            errors.add("库存数量过大");
        }

        return errors;
    }

    /**
     * 验证产品描述
     */
    public List<String> validateDescription(String description) {
        List<String> errors = new ArrayList<>();

        if (description != null) {
            if (description.length() > MAX_DESCRIPTION_LENGTH) {
                errors.add("产品描述长度不能超过" + MAX_DESCRIPTION_LENGTH + "字符");
            }

            if (containsHtmlTags(description)) {
                errors.add("产品描述不能包含HTML标签");
            }
        }

        return errors;
    }

    /**
     * 验证产品规格
     */
    public List<String> validateSpecifications(String specifications) {
        List<String> errors = new ArrayList<>();

        if (specifications != null) {
            if (specifications.length() > MAX_SPECIFICATIONS_LENGTH) {
                errors.add("产品规格长度不能超过" + MAX_SPECIFICATIONS_LENGTH + "字符");
            }

            // 验证JSON格式（如果不为空）
            if (!specifications.trim().isEmpty() && !isValidJson(specifications)) {
                errors.add("产品规格必须为有效的JSON格式");
            }
        }

        return errors;
    }

    /**
     * 验证图片URL
     */
    public List<String> validateImageUrl(String imageUrl) {
        List<String> errors = new ArrayList<>();

        if (imageUrl != null && !imageUrl.trim().isEmpty()) {
            if (!URL_PATTERN.matcher(imageUrl.trim()).matches()) {
                errors.add("图片URL格式不正确");
            }

            if (imageUrl.length() > 500) {
                errors.add("图片URL长度过长");
            }
        }

        return errors;
    }

    /**
     * 验证供应商信息
     */
    public List<String> validateSupplierInfo(String supplierInfo) {
        List<String> errors = new ArrayList<>();

        if (supplierInfo != null) {
            if (supplierInfo.length() > MAX_SUPPLIER_INFO_LENGTH) {
                errors.add("供应商信息长度不能超过" + MAX_SUPPLIER_INFO_LENGTH + "字符");
            }

            if (containsHtmlTags(supplierInfo)) {
                errors.add("供应商信息不能包含HTML标签");
            }
        }

        return errors;
    }

    /**
     * 验证分页参数
     */
    public List<String> validatePaginationParams(Integer page, Integer size) {
        List<String> errors = new ArrayList<>();

        if (page != null && page < 0) {
            errors.add("页码不能为负数");
        }

        if (size != null) {
            if (size <= 0) {
                errors.add("页大小必须大于0");
            }
            if (size > 100) {
                errors.add("页大小不能超过100");
            }
        }

        return errors;
    }

    /**
     * 验证ID参数
     */
    public List<String> validateId(Long id) {
        List<String> errors = new ArrayList<>();

        if (id == null) {
            errors.add("ID不能为空");
        } else if (id <= 0) {
            errors.add("ID必须为正整数");
        }

        return errors;
    }

    /**
     * 检查字符串是否包含HTML标签
     */
    private boolean containsHtmlTags(String input) {
        if (input == null) return false;
        return input.matches(".*<[^>]+>.*");
    }

    /**
     * 检查字符串是否包含SQL注入模式
     */
    private boolean containsSqlInjectionPatterns(String input) {
        if (input == null) return false;

        String lowerInput = input.toLowerCase();
        String[] sqlKeywords = {
            "select", "insert", "update", "delete", "drop", "create", "alter",
            "union", "script", "--", "/*", "*/", "'", "\""
        };

        for (String keyword : sqlKeywords) {
            if (lowerInput.contains(keyword)) {
                return true;
            }
        }

        return false;
    }

    /**
     * 简单的JSON格式验证
     */
    private boolean isValidJson(String json) {
        if (json == null || json.trim().isEmpty()) {
            return true;
        }

        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            mapper.readTree(json);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 清理输入字符串（移除潜在的恶意内容）
     */
    public String sanitizeInput(String input) {
        if (input == null) return null;

        return input.trim()
                   .replaceAll("<[^>]*>", "")  // 移除HTML标签
                   .replaceAll("['\";]", "")   // 移除潜在的SQL注入字符
                   .replaceAll("\\s+", " ");   // 规范化空白字符
    }

    /**
     * 验证查询参数的安全性
     */
    public boolean isSafeQueryParameter(String param) {
        if (param == null) return true;

        // 检查长度
        if (param.length() > 1000) return false;

        // 检查是否包含恶意内容
        return !containsHtmlTags(param) && !containsSqlInjectionPatterns(param);
    }
}