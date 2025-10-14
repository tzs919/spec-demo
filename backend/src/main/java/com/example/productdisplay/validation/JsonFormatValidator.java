package com.example.productdisplay.validation;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

@Component
public class JsonFormatValidator {

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 验证字符串是否为有效的JSON格式
     * @param jsonString 待验证的JSON字符串
     * @return 如果是有效的JSON返回true，否则返回false
     */
    public boolean isValidJson(String jsonString) {
        if (jsonString == null || jsonString.trim().isEmpty()) {
            return true; // 空值被认为是有效的（可选字段）
        }

        try {
            objectMapper.readTree(jsonString);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 验证JSON字符串并返回错误信息
     * @param jsonString 待验证的JSON字符串
     * @return 如果有效返回null，否则返回错误信息
     */
    public String validateJson(String jsonString) {
        if (jsonString == null || jsonString.trim().isEmpty()) {
            return null; // 空值是有效的
        }

        try {
            objectMapper.readTree(jsonString);
            return null;
        } catch (Exception e) {
            return "无效的JSON格式: " + e.getMessage();
        }
    }

    /**
     * 格式化JSON字符串
     * @param jsonString 原始JSON字符串
     * @return 格式化后的JSON字符串
     */
    public String formatJson(String jsonString) {
        if (jsonString == null || jsonString.trim().isEmpty()) {
            return jsonString;
        }

        try {
            Object json = objectMapper.readValue(jsonString, Object.class);
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(json);
        } catch (Exception e) {
            return jsonString; // 如果格式化失败，返回原始字符串
        }
    }

    /**
     * 压缩JSON字符串（去除空白字符）
     * @param jsonString 原始JSON字符串
     * @return 压缩后的JSON字符串
     */
    public String compactJson(String jsonString) {
        if (jsonString == null || jsonString.trim().isEmpty()) {
            return jsonString;
        }

        try {
            Object json = objectMapper.readValue(jsonString, Object.class);
            return objectMapper.writeValueAsString(json);
        } catch (Exception e) {
            return jsonString; // 如果压缩失败，返回原始字符串
        }
    }
}