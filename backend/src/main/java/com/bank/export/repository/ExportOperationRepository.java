package com.bank.export.repository;

import com.bank.export.entity.ExportOperation;
import com.bank.export.entity.ExportTemplateInfo;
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

/**
 * Repository interface for ExportOperation entity.
 * Provides data access methods for export operation management.
 */
@Repository
public interface ExportOperationRepository extends JpaRepository<ExportOperation, String> {
    
    /**
     * Find operations by status
     */
    List<ExportOperation> findByStatus(ExportOperation.OperationStatus status);
    
    /**
     * Find operations by template
     */
    List<ExportOperation> findByTemplate(ExportTemplateInfo template);
    
    /**
     * Find operations by template ID
     */
    List<ExportOperation> findByTemplateId(String templateId);
    
    /**
     * Find operations by created user
     */
    List<ExportOperation> findByCreatedBy(String createdBy);
    
    /**
     * Find operations created after specific date
     */
    List<ExportOperation> findByCreatedAtAfter(LocalDateTime date);
    
    /**
     * Find operations by status and created after date
     */
    List<ExportOperation> findByStatusAndCreatedAtAfter(ExportOperation.OperationStatus status, LocalDateTime date);
    
    /**
     * Find active operations (in progress)
     */
    @Query("SELECT o FROM ExportOperation o WHERE o.status = 'IN_PROGRESS'")
    List<ExportOperation> findActiveOperations();
    
    /**
     * Find completed operations
     */
    @Query("SELECT o FROM ExportOperation o WHERE o.status IN ('COMPLETED', 'FAILED', 'CANCELLED')")
    List<ExportOperation> findCompletedOperations();
    
    /**
     * Find operations by format
     */
    List<ExportOperation> findByFormat(ExportOperation.ExportFormat format);
    
    /**
     * Find operations with pagination
     */
    Page<ExportOperation> findByCreatedBy(String createdBy, Pageable pageable);
    
    /**
     * Find operations by status with pagination
     */
    Page<ExportOperation> findByStatus(ExportOperation.OperationStatus status, Pageable pageable);
    
    /**
     * Find operations by template with pagination
     */
    Page<ExportOperation> findByTemplateId(String templateId, Pageable pageable);
    
    /**
     * Find operations created between dates
     */
    List<ExportOperation> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Find long-running operations
     */
    @Query("SELECT o FROM ExportOperation o WHERE o.status = 'IN_PROGRESS' " +
           "AND o.startedAt < :threshold")
    List<ExportOperation> findLongRunningOperations(@Param("threshold") LocalDateTime threshold);
    
    /**
     * Find operations by user and date range
     */
    @Query("SELECT o FROM ExportOperation o WHERE o.createdBy = :createdBy " +
           "AND o.createdAt BETWEEN :startDate AND :endDate " +
           "ORDER BY o.createdAt DESC")
    List<ExportOperation> findByUserAndDateRange(@Param("createdBy") String createdBy,
                                                @Param("startDate") LocalDateTime startDate,
                                                @Param("endDate") LocalDateTime endDate);
    
    /**
     * Count operations by status
     */
    long countByStatus(ExportOperation.OperationStatus status);
    
    /**
     * Count operations by template
     */
    long countByTemplateId(String templateId);
    
    /**
     * Count operations by user
     */
    long countByCreatedBy(String createdBy);
    
    /**
     * Find recent operations for user
     */
    @Query("SELECT o FROM ExportOperation o WHERE o.createdBy = :createdBy " +
           "ORDER BY o.createdAt DESC")
    List<ExportOperation> findRecentOperationsByUser(@Param("createdBy") String createdBy, 
                                                    Pageable pageable);
    
    /**
     * Find operations with download URLs
     */
    @Query("SELECT o FROM ExportOperation o WHERE o.downloadUrl IS NOT NULL " +
           "AND o.status = 'COMPLETED'")
    List<ExportOperation> findOperationsWithDownloadUrls();
    
    /**
     * Find failed operations with error messages
     */
    @Query("SELECT o FROM ExportOperation o WHERE o.status = 'FAILED' " +
           "AND o.errorMessage IS NOT NULL")
    List<ExportOperation> findFailedOperationsWithErrors();
    
    /**
     * Get operation statistics
     */
    @Query("SELECT o.status, COUNT(o), AVG(o.percentComplete) " +
           "FROM ExportOperation o WHERE o.createdAt > :since " +
           "GROUP BY o.status")
    List<Object[]> getOperationStatistics(@Param("since") LocalDateTime since);
    
    /**
     * Get average completion time by format
     */
    @Query("SELECT o.format, AVG(EXTRACT(EPOCH FROM (o.completedAt - o.startedAt))) " +
           "FROM ExportOperation o WHERE o.status = 'COMPLETED' " +
           "AND o.startedAt IS NOT NULL AND o.completedAt IS NOT NULL " +
           "GROUP BY o.format")
    List<Object[]> getAverageCompletionTimeByFormat();
    
    /**
     * Find operations needing cleanup (old completed operations)
     */
    @Query("SELECT o FROM ExportOperation o WHERE o.status IN ('COMPLETED', 'FAILED', 'CANCELLED') " +
           "AND o.completedAt < :cutoffDate")
    List<ExportOperation> findOperationsForCleanup(@Param("cutoffDate") LocalDateTime cutoffDate);
    
    /**
     * Delete old completed operations
     */
    @Modifying
    @Query("DELETE FROM ExportOperation o WHERE o.status IN ('COMPLETED', 'FAILED', 'CANCELLED') " +
           "AND o.completedAt < :cutoffDate")
    int deleteOldOperations(@Param("cutoffDate") LocalDateTime cutoffDate);
    
    /**
     * Update operation status
     */
    @Modifying
    @Query("UPDATE ExportOperation o SET o.status = :status, o.completedAt = :completedAt " +
           "WHERE o.operationId = :operationId")
    int updateOperationStatus(@Param("operationId") String operationId,
                             @Param("status") ExportOperation.OperationStatus status,
                             @Param("completedAt") LocalDateTime completedAt);
    
    /**
     * Update operation progress
     */
    @Modifying
    @Query("UPDATE ExportOperation o SET o.processedRows = :processedRows, " +
           "o.percentComplete = :percentComplete WHERE o.operationId = :operationId")
    int updateOperationProgress(@Param("operationId") String operationId,
                               @Param("processedRows") Long processedRows,
                               @Param("percentComplete") Double percentComplete);
    
    /**
     * Find operations by multiple statuses
     */
    @Query("SELECT o FROM ExportOperation o WHERE o.status IN :statuses")
    List<ExportOperation> findByStatusIn(@Param("statuses") List<ExportOperation.OperationStatus> statuses);
    
    /**
     * Find operations by template type
     */
    @Query("SELECT o FROM ExportOperation o JOIN o.template t " +
           "WHERE t.templateType = :templateType")
    List<ExportOperation> findByTemplateType(@Param("templateType") ExportTemplateInfo.TemplateType templateType);
    
    /**
     * Check if user has active operations
     */
    @Query("SELECT CASE WHEN COUNT(o) > 0 THEN true ELSE false END " +
           "FROM ExportOperation o WHERE o.createdBy = :createdBy " +
           "AND o.status IN ('INITIATED', 'IN_PROGRESS')")
    boolean hasActiveOperations(@Param("createdBy") String createdBy);
    
    /**
     * Find largest export operations by file size
     */
    @Query("SELECT o FROM ExportOperation o WHERE o.fileSize IS NOT NULL " +
           "ORDER BY o.fileSize DESC")
    List<ExportOperation> findLargestExports(Pageable pageable);
    
    /**
     * Get export volume statistics
     */
    @Query("SELECT DATE(o.createdAt), COUNT(o), SUM(o.totalRows) " +
           "FROM ExportOperation o WHERE o.createdAt > :since " +
           "GROUP BY DATE(o.createdAt) ORDER BY DATE(o.createdAt)")
    List<Object[]> getExportVolumeStatistics(@Param("since") LocalDateTime since);
}