package com.example.productdisplay.exception;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 错误响应对象
 * 符合OpenAPI规范中定义的ErrorResponse结构
 */
@Schema(description = "错误响应对象")
public class ErrorResponse {

    @Schema(description = "错误发生时间", example = "2025-09-28T10:00:00")
    private String timestamp;

    @Schema(description = "HTTP状态码", example = "400")
    private int status;

    @Schema(description = "错误类型", example = "Bad Request")
    private String error;

    @Schema(description = "错误详细信息", example = "Invalid parameter: page must be >= 0")
    private String message;

    @Schema(description = "请求路径", example = "/products")
    private String path;

    // 默认构造函数
    public ErrorResponse() {}

    // 全参构造函数
    public ErrorResponse(String timestamp, int status, String error, String message, String path) {
        this.timestamp = timestamp;
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
    }

    // Getters and Setters
    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    @Override
    public String toString() {
        return "ErrorResponse{" +
                "timestamp='" + timestamp + '\'' +
                ", status=" + status +
                ", error='" + error + '\'' +
                ", message='" + message + '\'' +
                ", path='" + path + '\'' +
                '}';
    }
}