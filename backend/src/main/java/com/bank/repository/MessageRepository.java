package com.bank.repository;

import com.bank.model.Message;
import com.bank.model.enums.MessageStatus;
import com.bank.model.enums.MessageType;
import com.bank.model.enums.OperationType;
import com.bank.model.enums.SeverityLevel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for Message entity operations.
 * 
 * This repository provides data access methods for managing messages
 * in the banking system, including filtering, pagination, and status updates.
 */
@Repository
public interface MessageRepository extends JpaRepository<Message, UUID> {

    /**
     * Find messages by type with pagination.
     */
    Page<Message> findByType(MessageType type, Pageable pageable);

    /**
     * Find messages by severity level with pagination.
     */
    Page<Message> findBySeverity(SeverityLevel severity, Pageable pageable);

    /**
     * Find messages by operation type with pagination.
     */
    Page<Message> findByOperation(OperationType operation, Pageable pageable);

    /**
     * Find messages by user ID with pagination.
     */
    Page<Message> findByUserId(UUID userId, Pageable pageable);

    /**
     * Find messages by correlation ID.
     */
    List<Message> findByCorrelationId(UUID correlationId);

    /**
     * Find messages by status with pagination.
     */
    Page<Message> findByStatus(MessageStatus status, Pageable pageable);

    /**
     * Find active messages (status = ACTIVE and not expired).
     */
    @Query("SELECT m FROM Message m WHERE m.status = 'ACTIVE' AND (m.expiresAt IS NULL OR m.expiresAt > :now)")
    Page<Message> findActiveMessages(@Param("now") LocalDateTime now, Pageable pageable);

    /**
     * Find messages by multiple criteria with pagination.
     */
    @Query("SELECT m FROM Message m WHERE " +
           "(:type IS NULL OR m.type = :type) AND " +
           "(:severity IS NULL OR m.severity = :severity) AND " +
           "(:operation IS NULL OR m.operation = :operation) AND " +
           "(:status IS NULL OR m.status = :status) AND " +
           "(:userId IS NULL OR m.userId = :userId)")
    Page<Message> findByCriteria(
        @Param("type") MessageType type,
        @Param("severity") SeverityLevel severity,
        @Param("operation") OperationType operation,
        @Param("status") MessageStatus status,
        @Param("userId") UUID userId,
        Pageable pageable
    );

    /**
     * Find messages created within a time range.
     */
    @Query("SELECT m FROM Message m WHERE m.timestamp BETWEEN :startTime AND :endTime")
    Page<Message> findByTimestampBetween(
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime,
        Pageable pageable
    );

    /**
     * Find messages by session ID.
     */
    List<Message> findBySessionId(String sessionId);

    /**
     * Count messages by type.
     */
    long countByType(MessageType type);

    /**
     * Count messages by severity.
     */
    long countBySeverity(SeverityLevel severity);

    /**
     * Count messages by user ID.
     */
    long countByUserId(UUID userId);

    /**
     * Count active messages for a user.
     */
    @Query("SELECT COUNT(m) FROM Message m WHERE m.userId = :userId AND m.status = 'ACTIVE' AND (m.expiresAt IS NULL OR m.expiresAt > :now)")
    long countActiveMessagesByUserId(@Param("userId") UUID userId, @Param("now") LocalDateTime now);

    /**
     * Update message status.
     */
    @Modifying
    @Query("UPDATE Message m SET m.status = :status, m.lastModified = :lastModified WHERE m.id = :id")
    int updateMessageStatus(@Param("id") UUID id, @Param("status") MessageStatus status, @Param("lastModified") LocalDateTime lastModified);

    /**
     * Mark expired messages as EXPIRED.
     */
    @Modifying
    @Query("UPDATE Message m SET m.status = 'EXPIRED', m.lastModified = :now WHERE m.status = 'ACTIVE' AND m.expiresAt IS NOT NULL AND m.expiresAt <= :now")
    int markExpiredMessages(@Param("now") LocalDateTime now);

    /**
     * Delete messages older than specified date.
     */
    @Modifying
    @Query("DELETE FROM Message m WHERE m.timestamp < :cutoffDate")
    int deleteMessagesOlderThan(@Param("cutoffDate") LocalDateTime cutoffDate);

    /**
     * Find messages by title containing text (case insensitive).
     */
    @Query("SELECT m FROM Message m WHERE LOWER(m.title) LIKE LOWER(CONCAT('%', :searchText, '%'))")
    Page<Message> findByTitleContainingIgnoreCase(@Param("searchText") String searchText, Pageable pageable);

    /**
     * Find messages by content containing text (case insensitive).
     */
    @Query("SELECT m FROM Message m WHERE LOWER(m.content) LIKE LOWER(CONCAT('%', :searchText, '%'))")
    Page<Message> findByContentContainingIgnoreCase(@Param("searchText") String searchText, Pageable pageable);

    /**
     * Find recent messages for a user (last N days).
     */
    @Query("SELECT m FROM Message m WHERE m.userId = :userId AND m.timestamp >= :sinceDate ORDER BY m.timestamp DESC")
    List<Message> findRecentMessagesByUserId(@Param("userId") UUID userId, @Param("sinceDate") LocalDateTime sinceDate);

    /**
     * Check if a message exists by correlation ID and type.
     */
    boolean existsByCorrelationIdAndType(UUID correlationId, MessageType type);

    /**
     * Find the latest message by correlation ID.
     */
    @Query("SELECT m FROM Message m WHERE m.correlationId = :correlationId ORDER BY m.timestamp DESC")
    Optional<Message> findLatestByCorrelationId(@Param("correlationId") UUID correlationId);
}