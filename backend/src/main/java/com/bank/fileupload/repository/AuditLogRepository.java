package com.bank.fileupload.repository;

import com.bank.fileupload.entity.AuditLog;
import com.bank.fileupload.enums.AuditAction;
import com.bank.fileupload.enums.ContextType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Repository interface for AuditLog entity operations.
 * Provides custom queries for audit log retrieval and analysis.
 */
@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, UUID> {

    /**
     * Find audit logs by context type and context ID with pagination
     */
    @Query("SELECT a FROM AuditLog a WHERE a.contextType = :contextType " +
           "AND a.contextId = :contextId ORDER BY a.timestamp DESC")
    Page<AuditLog> findByContextTypeAndContextId(
        @Param("contextType") ContextType contextType,
        @Param("contextId") UUID contextId,
        Pageable pageable
    );

    /**
     * Find audit logs by user ID with pagination
     */
    @Query("SELECT a FROM AuditLog a WHERE a.userId = :userId ORDER BY a.timestamp DESC")
    Page<AuditLog> findByUserId(
        @Param("userId") String userId,
        Pageable pageable
    );

    /**
     * Find audit logs by document ID
     */
    @Query("SELECT a FROM AuditLog a WHERE a.documentId = :documentId ORDER BY a.timestamp DESC")
    List<AuditLog> findByDocumentId(@Param("documentId") UUID documentId);

    /**
     * Find audit logs by action type with pagination
     */
    @Query("SELECT a FROM AuditLog a WHERE a.action = :action ORDER BY a.timestamp DESC")
    Page<AuditLog> findByAction(
        @Param("action") AuditAction action,
        Pageable pageable
    );

    /**
     * Find audit logs within a date range with pagination
     */
    @Query("SELECT a FROM AuditLog a WHERE a.timestamp BETWEEN :startDate AND :endDate " +
           "ORDER BY a.timestamp DESC")
    Page<AuditLog> findByTimestampBetween(
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate,
        Pageable pageable
    );

    /**
     * Find audit logs with multiple filters
     */
    @Query("SELECT a FROM AuditLog a WHERE " +
           "(:contextType IS NULL OR a.contextType = :contextType) AND " +
           "(:contextId IS NULL OR a.contextId = :contextId) AND " +
           "(:userId IS NULL OR a.userId = :userId) AND " +
           "(:action IS NULL OR a.action = :action) AND " +
           "(:startDate IS NULL OR a.timestamp >= :startDate) AND " +
           "(:endDate IS NULL OR a.timestamp <= :endDate) " +
           "ORDER BY a.timestamp DESC")
    Page<AuditLog> findWithFilters(
        @Param("contextType") ContextType contextType,
        @Param("contextId") UUID contextId,
        @Param("userId") String userId,
        @Param("action") AuditAction action,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate,
        Pageable pageable
    );

    /**
     * Count audit logs by action type
     */
    @Query("SELECT COUNT(a) FROM AuditLog a WHERE a.action = :action")
    long countByAction(@Param("action") AuditAction action);

    /**
     * Count audit logs by user ID within a date range
     */
    @Query("SELECT COUNT(a) FROM AuditLog a WHERE a.userId = :userId " +
           "AND a.timestamp BETWEEN :startDate AND :endDate")
    long countByUserIdAndTimestampBetween(
        @Param("userId") String userId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    /**
     * Find failed operations (for monitoring)
     */
    @Query("SELECT a FROM AuditLog a WHERE a.success = false " +
           "ORDER BY a.timestamp DESC")
    Page<AuditLog> findFailedOperations(Pageable pageable);

    /**
     * Find recent audit logs for a specific IP address
     */
    @Query("SELECT a FROM AuditLog a WHERE a.ipAddress = :ipAddress " +
           "AND a.timestamp >= :since ORDER BY a.timestamp DESC")
    List<AuditLog> findRecentByIpAddress(
        @Param("ipAddress") String ipAddress,
        @Param("since") LocalDateTime since
    );

    /**
     * Delete old audit logs (for cleanup)
     */
    @Query("DELETE FROM AuditLog a WHERE a.timestamp < :beforeDate")
    int deleteOldAuditLogs(@Param("beforeDate") LocalDateTime beforeDate);

    /**
     * Find suspicious activity (multiple failed attempts from same IP)
     */
    @Query("SELECT a.ipAddress, COUNT(a) as failureCount FROM AuditLog a " +
           "WHERE a.success = false AND a.timestamp >= :since " +
           "GROUP BY a.ipAddress HAVING COUNT(a) >= :threshold")
    List<Object[]> findSuspiciousActivity(
        @Param("since") LocalDateTime since,
        @Param("threshold") long threshold
    );

    /**
     * Get audit statistics for a time period
     */
    @Query("SELECT a.action, COUNT(a) FROM AuditLog a " +
           "WHERE a.timestamp BETWEEN :startDate AND :endDate " +
           "GROUP BY a.action")
    List<Object[]> getAuditStatistics(
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );
}