package com.example.productdisplay.service;

import com.example.productdisplay.entity.AuditLog;
import com.example.productdisplay.model.Product;
import com.example.productdisplay.repository.AuditLogRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@Transactional
public class AuditLogService {

    private static final Logger logger = LoggerFactory.getLogger(AuditLogService.class);

    @Autowired
    private AuditLogRepository auditLogRepository;

    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    /**
     * 记录产品创建操作
     *
     * @param product 创建的产品
     */
    public void logProductCreation(Product product) {
        try {
            AuditLog auditLog = AuditLog.builder()
                    .entityType("Product")
                    .entityId(product.getId())
                    .action("CREATE")
                    .newValue(convertToJson(product))
                    .details("产品创建: " + product.getName())
                    .build();

            // 设置请求信息
            setRequestInfo(auditLog);

            auditLogRepository.save(auditLog);
            logger.debug("产品创建审计日志已记录 - 产品ID: {}", product.getId());
        } catch (Exception e) {
            logger.error("记录产品创建审计日志失败", e);
        }
    }

    /**
     * 记录产品更新操作
     *
     * @param oldProduct 原产品信息
     * @param newProduct 新产品信息
     */
    public void logProductUpdate(Product oldProduct, Product newProduct) {
        try {
            AuditLog auditLog = AuditLog.builder()
                    .entityType("Product")
                    .entityId(newProduct.getId())
                    .action("UPDATE")
                    .oldValue(convertToJson(oldProduct))
                    .newValue(convertToJson(newProduct))
                    .details(buildUpdateDetails(oldProduct, newProduct))
                    .build();

            // 设置请求信息
            setRequestInfo(auditLog);

            auditLogRepository.save(auditLog);
            logger.debug("产品更新审计日志已记录 - 产品ID: {}", newProduct.getId());
        } catch (Exception e) {
            logger.error("记录产品更新审计日志失败", e);
        }
    }

    /**
     * 记录产品删除操作
     *
     * @param product 被删除的产品
     */
    public void logProductDeletion(Product product) {
        try {
            AuditLog auditLog = AuditLog.builder()
                    .entityType("Product")
                    .entityId(product.getId())
                    .action("DELETE")
                    .oldValue(convertToJson(product))
                    .details("产品删除: " + product.getName())
                    .build();

            // 设置请求信息
            setRequestInfo(auditLog);

            auditLogRepository.save(auditLog);
            logger.debug("产品删除审计日志已记录 - 产品ID: {}", product.getId());
        } catch (Exception e) {
            logger.error("记录产品删除审计日志失败", e);
        }
    }

    /**
     * 记录通用操作
     *
     * @param entityType 实体类型
     * @param entityId   实体ID
     * @param action     操作类型
     * @param details    操作详情
     */
    public void logAction(String entityType, Long entityId, String action, String details) {
        try {
            AuditLog auditLog = AuditLog.builder()
                    .entityType(entityType)
                    .entityId(entityId)
                    .action(action)
                    .details(details)
                    .build();

            // 设置请求信息
            setRequestInfo(auditLog);

            auditLogRepository.save(auditLog);
            logger.debug("审计日志已记录 - 实体: {}, ID: {}, 操作: {}", entityType, entityId, action);
        } catch (Exception e) {
            logger.error("记录审计日志失败", e);
        }
    }

    /**
     * 获取实体的审计日志
     *
     * @param entityType 实体类型
     * @param entityId   实体ID
     * @param pageable   分页参数
     * @return 审计日志列表
     */
    public Page<AuditLog> getEntityAuditLogs(String entityType, Long entityId, Pageable pageable) {
        return auditLogRepository.findByEntityTypeAndEntityId(entityType, entityId, pageable);
    }

    /**
     * 获取用户的审计日志
     *
     * @param userId   用户ID
     * @param pageable 分页参数
     * @return 审计日志列表
     */
    public Page<AuditLog> getUserAuditLogs(String userId, Pageable pageable) {
        return auditLogRepository.findByUserId(userId, pageable);
    }

    /**
     * 获取指定时间范围的审计日志
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @param pageable  分页参数
     * @return 审计日志列表
     */
    public Page<AuditLog> getAuditLogsByTimeRange(LocalDateTime startTime, LocalDateTime endTime, Pageable pageable) {
        return auditLogRepository.findByTimeRange(startTime, endTime, pageable);
    }

    /**
     * 清理过期的审计日志
     *
     * @param beforeDate 日期界限
     */
    @Transactional
    public void cleanupOldLogs(LocalDateTime beforeDate) {
        try {
            auditLogRepository.deleteByCreatedAtBefore(beforeDate);
            logger.info("已清理 {} 之前的审计日志", beforeDate);
        } catch (Exception e) {
            logger.error("清理审计日志失败", e);
        }
    }

    /**
     * 设置请求信息
     *
     * @param auditLog 审计日志
     */
    private void setRequestInfo(AuditLog auditLog) {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                auditLog.setIpAddress(getClientIpAddress(request));
                auditLog.setUserAgent(request.getHeader("User-Agent"));

                // 如果有用户认证，设置用户信息
                // TODO: 集成认证系统后设置实际用户信息
                auditLog.setUserId("anonymous");
                auditLog.setUserName("匿名用户");
            }
        } catch (Exception e) {
            logger.debug("获取请求信息失败", e);
        }
    }

    /**
     * 获取客户端IP地址
     *
     * @param request HTTP请求
     * @return IP地址
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }

    /**
     * 将对象转换为JSON字符串
     *
     * @param object 要转换的对象
     * @return JSON字符串
     */
    private String convertToJson(Object object) {
        try {
            return objectMapper.writeValueAsString(object);
        } catch (Exception e) {
            logger.error("转换为JSON失败", e);
            return null;
        }
    }

    /**
     * 构建更新详情
     *
     * @param oldProduct 原产品
     * @param newProduct 新产品
     * @return 更新详情
     */
    private String buildUpdateDetails(Product oldProduct, Product newProduct) {
        Map<String, String> changes = new HashMap<>();

        if (!oldProduct.getName().equals(newProduct.getName())) {
            changes.put("名称", oldProduct.getName() + " -> " + newProduct.getName());
        }
        if (!oldProduct.getPrice().equals(newProduct.getPrice())) {
            changes.put("价格", oldProduct.getPrice() + " -> " + newProduct.getPrice());
        }
        if (!oldProduct.getStockQuantity().equals(newProduct.getStockQuantity())) {
            changes.put("库存", oldProduct.getStockQuantity() + " -> " + newProduct.getStockQuantity());
        }

        return changes.isEmpty() ? "无变更" : "变更: " + changes.toString();
    }
}