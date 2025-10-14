package com.example.productdisplay.repository;

import com.example.productdisplay.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    /**
     * 根据实体类型和ID查询审计日志
     * @param entityType 实体类型
     * @param entityId 实体ID
     * @param pageable 分页参数
     * @return 分页的审计日志列表
     */
    Page<AuditLog> findByEntityTypeAndEntityId(String entityType, Long entityId, Pageable pageable);

    /**
     * 根据用户ID查询审计日志
     * @param userId 用户ID
     * @param pageable 分页参数
     * @return 分页的审计日志列表
     */
    Page<AuditLog> findByUserId(String userId, Pageable pageable);

    /**
     * 根据操作类型查询审计日志
     * @param action 操作类型
     * @param pageable 分页参数
     * @return 分页的审计日志列表
     */
    Page<AuditLog> findByAction(String action, Pageable pageable);

    /**
     * 查询指定时间范围内的审计日志
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param pageable 分页参数
     * @return 分页的审计日志列表
     */
    @Query("SELECT al FROM AuditLog al WHERE al.createdAt BETWEEN :startTime AND :endTime ORDER BY al.createdAt DESC")
    Page<AuditLog> findByTimeRange(@Param("startTime") LocalDateTime startTime,
                                   @Param("endTime") LocalDateTime endTime,
                                   Pageable pageable);

    /**
     * 查询最近的N条审计日志
     * @param limit 记录数限制
     * @return 审计日志列表
     */
    @Query("SELECT al FROM AuditLog al ORDER BY al.createdAt DESC")
    List<AuditLog> findRecentLogs(Pageable pageable);

    /**
     * 清理指定日期之前的审计日志
     * @param beforeDate 日期界限
     */
    void deleteByCreatedAtBefore(LocalDateTime beforeDate);
}