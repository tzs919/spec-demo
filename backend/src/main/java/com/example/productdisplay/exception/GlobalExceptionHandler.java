package com.example.productdisplay.exception;

import com.example.productdisplay.controller.ProductController;
import com.example.productdisplay.service.ProductService;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;

/**
 * 全局异常处理器
 * 统一处理所有异常并返回标准格式的错误响应
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    /**
     * 处理产品不存在异常
     */
    @ExceptionHandler(ProductService.ProductNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleProductNotFound(
            ProductService.ProductNotFoundException ex, WebRequest request) {

        logger.warn("产品不存在: {}", ex.getMessage());

        ErrorResponse error = new ErrorResponse(
            LocalDateTime.now().format(formatter),
            HttpStatus.NOT_FOUND.value(),
            "Not Found",
            ex.getMessage(),
            request.getDescription(false).replace("uri=", "")
        );

        return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
    }

    /**
     * 处理产品名称已存在异常
     */
    @ExceptionHandler(ProductController.ProductNameExistsException.class)
    public ResponseEntity<ErrorResponse> handleProductNameExists(
            ProductController.ProductNameExistsException ex, WebRequest request) {

        logger.warn("产品名称已存在: {}", ex.getMessage());

        ErrorResponse error = new ErrorResponse(
            LocalDateTime.now().format(formatter),
            HttpStatus.CONFLICT.value(),
            "Conflict",
            ex.getMessage(),
            request.getDescription(false).replace("uri=", "")
        );

        return new ResponseEntity<>(error, HttpStatus.CONFLICT);
    }

    /**
     * 处理参数验证异常
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(
            IllegalArgumentException ex, WebRequest request) {

        logger.warn("参数验证失败: {}", ex.getMessage());

        ErrorResponse error = new ErrorResponse(
            LocalDateTime.now().format(formatter),
            HttpStatus.BAD_REQUEST.value(),
            "Bad Request",
            ex.getMessage(),
            request.getDescription(false).replace("uri=", "")
        );

        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    /**
     * 处理约束验证异常（@Valid注解）
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(
            ConstraintViolationException ex, WebRequest request) {

        String message = ex.getConstraintViolations().stream()
            .map(ConstraintViolation::getMessage)
            .collect(Collectors.joining("; "));

        logger.warn("约束验证失败: {}", message);

        ErrorResponse error = new ErrorResponse(
            LocalDateTime.now().format(formatter),
            HttpStatus.BAD_REQUEST.value(),
            "Bad Request",
            "Invalid parameter: " + message,
            request.getDescription(false).replace("uri=", "")
        );

        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    /**
     * 处理方法参数验证异常
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, WebRequest request) {

        String message = ex.getBindingResult().getFieldErrors().stream()
            .map(error -> error.getField() + ": " + error.getDefaultMessage())
            .collect(Collectors.joining("; "));

        logger.warn("方法参数验证失败: {}", message);

        ErrorResponse error = new ErrorResponse(
            LocalDateTime.now().format(formatter),
            HttpStatus.BAD_REQUEST.value(),
            "Bad Request",
            "Validation failed: " + message,
            request.getDescription(false).replace("uri=", "")
        );

        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    /**
     * 处理参数类型转换异常
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex, WebRequest request) {

        String message = String.format("Invalid parameter format: %s should be of type %s",
                                      ex.getName(), ex.getRequiredType().getSimpleName());

        logger.warn("参数类型转换失败: {}", message);

        ErrorResponse error = new ErrorResponse(
            LocalDateTime.now().format(formatter),
            HttpStatus.BAD_REQUEST.value(),
            "Bad Request",
            message,
            request.getDescription(false).replace("uri=", "")
        );

        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    /**
     * 处理缺少请求参数异常
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingParameter(
            MissingServletRequestParameterException ex, WebRequest request) {

        String message = String.format("Missing required parameter: %s", ex.getParameterName());

        logger.warn("缺少必需参数: {}", message);

        ErrorResponse error = new ErrorResponse(
            LocalDateTime.now().format(formatter),
            HttpStatus.BAD_REQUEST.value(),
            "Bad Request",
            message,
            request.getDescription(false).replace("uri=", "")
        );

        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    /**
     * 处理HTTP方法不支持异常
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotSupported(
            HttpRequestMethodNotSupportedException ex, WebRequest request) {

        String message = String.format("HTTP method %s is not supported for this endpoint. Supported methods: %s",
                                      ex.getMethod(), String.join(", ", ex.getSupportedMethods()));

        logger.warn("不支持的HTTP方法: {}", ex.getMethod());

        ErrorResponse error = new ErrorResponse(
            LocalDateTime.now().format(formatter),
            HttpStatus.METHOD_NOT_ALLOWED.value(),
            "Method Not Allowed",
            message,
            request.getDescription(false).replace("uri=", "")
        );

        return new ResponseEntity<>(error, HttpStatus.METHOD_NOT_ALLOWED);
    }

    /**
     * 处理HTTP消息不可读异常
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex, WebRequest request) {

        logger.warn("HTTP消息格式错误: {}", ex.getMessage());

        ErrorResponse error = new ErrorResponse(
            LocalDateTime.now().format(formatter),
            HttpStatus.BAD_REQUEST.value(),
            "Bad Request",
            "Invalid request format or content",
            request.getDescription(false).replace("uri=", "")
        );

        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    /**
     * 处理404异常
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoHandlerFound(
            NoHandlerFoundException ex, WebRequest request) {

        logger.warn("请求的资源不存在: {} {}", ex.getHttpMethod(), ex.getRequestURL());

        ErrorResponse error = new ErrorResponse(
            LocalDateTime.now().format(formatter),
            HttpStatus.NOT_FOUND.value(),
            "Not Found",
            String.format("No endpoint %s %s", ex.getHttpMethod(), ex.getRequestURL()),
            request.getDescription(false).replace("uri=", "")
        );

        return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
    }

    /**
     * 处理运行时异常
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> handleRuntimeException(
            RuntimeException ex, WebRequest request) {

        logger.error("运行时异常", ex);

        // 检查是否是已知的业务异常
        if (ex.getCause() instanceof ProductService.ProductNotFoundException) {
            return handleProductNotFound((ProductService.ProductNotFoundException) ex.getCause(), request);
        }

        ErrorResponse error = new ErrorResponse(
            LocalDateTime.now().format(formatter),
            HttpStatus.INTERNAL_SERVER_ERROR.value(),
            "Internal Server Error",
            "An unexpected error occurred",
            request.getDescription(false).replace("uri=", "")
        );

        return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * 处理所有其他异常
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(
            Exception ex, WebRequest request) {

        logger.error("未处理的异常", ex);

        ErrorResponse error = new ErrorResponse(
            LocalDateTime.now().format(formatter),
            HttpStatus.INTERNAL_SERVER_ERROR.value(),
            "Internal Server Error",
            "An unexpected error occurred",
            request.getDescription(false).replace("uri=", "")
        );

        return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}