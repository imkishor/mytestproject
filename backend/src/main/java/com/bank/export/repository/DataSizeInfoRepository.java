package com.bank.export.repository;

import com.bank.export.entity.DataSizeInfo;
import com.bank.export.entity.ExportTemplateInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for DataSizeInfo entity.
 * Provides data access methods for size calculation management.
 */
@Repository
public interface DataSizeInfoRepository extends JpaRepository<DataSizeInfo, String> {
    
    /**
     * Find size info by template
     */
    Optional<DataSizeInfo> findByTemplate(ExportTemplateInfo template);
    
    /**
     * Find size info by template ID
     */
    Optional<DataSizeInfo> findByTemplateId(String templateId);
    
    /**
     * Find all cached size info
     */
    List<DataSizeInfo> findByIsCachedTrue();
    
    /**
     * Find expired cached entries
     */
    List<DataSizeInfo> findByIsCachedTrueAndCacheExpiresAtBefore(LocalDateTime now);
    
    /**
     * Find valid cached entries
     */
    List<DataSizeInfo> findByIsCachedTrueAndCacheExpiresAtAfter(LocalDateTime now);
    
    /**
     * Find size info calculated after specific date
     */
    List<DataSizeInfo> findByCalculatedAtAfter(LocalDateTime date);
    
    /**
     * Find size info with calculation time longer than threshold
     */
    List<DataSizeInfo> findByCalculationDurationMsGreaterThan(Long thresholdMs);
    
    /**
     * Find size info by row count range
     */
    List<DataSizeInfo> findByRowCountBetween(Long minRows, Long maxRows);
    
    /**
     * Find size info with filters applied
     */
    @Query("SELECT d FROM DataSizeInfo d JOIN d.filters f WHERE f IS NOT NULL")
    List<DataSizeInfo> findWithFiltersApplied();
    
    /**
     * Find size info by template type
     */
    @Query("SELECT d FROM DataSizeInfo d JOIN d.template t WHERE t.templateType = :templateType")
    List<DataSizeInfo> findByTemplateType(@Param("templateType") ExportTemplateInfo.TemplateType templateType);
    
    /**
     * Find size info with specific row count threshold
     */
    @Query("SELECT d FROM DataSizeInfo d WHERE d.rowCount > :threshold")
    List<DataSizeInfo> findLargeDataSets(@Param("threshold") Long threshold);
    
    /**
     * Get average calculation time by template type
     */
    @Query("SELECT AVG(d.calculationDurationMs) FROM DataSizeInfo d " +
           "JOIN d.template t WHERE t.templateType = :templateType " +
           "AND d.calculationDurationMs IS NOT NULL")
    Double getAverageCalculationTimeByType(@Param("templateType") ExportTemplateInfo.TemplateType templateType);
    
    /**
     * Get total row count by template type
     */
    @Query("SELECT SUM(d.rowCount) FROM DataSizeInfo d " +
           "JOIN d.template t WHERE t.templateType = :templateType")
    Long getTotalRowCountByType(@Param("templateType") ExportTemplateInfo.TemplateType templateType);
    
    /**
     * Find recently calculated size info
     */
    @Query("SELECT d FROM DataSizeInfo d WHERE d.calculatedAt > :since " +
           "ORDER BY d.calculatedAt DESC")
    List<DataSizeInfo> findRecentCalculations(@Param("since") LocalDateTime since);
    
    /**
     * Delete expired cache entries
     */
    @Modifying
    @Query("DELETE FROM DataSizeInfo d WHERE d.isCached = true " +
           "AND d.cacheExpiresAt < :now")
    int deleteExpiredCacheEntries(@Param("now") LocalDateTime now);
    
    /**
     * Update cache expiration for template
     */
    @Modifying
    @Query("UPDATE DataSizeInfo d SET d.cacheExpiresAt = :newExpiration " +
           "WHERE d.template.id = :templateId")
    int updateCacheExpiration(@Param("templateId") String templateId, 
                             @Param("newExpiration") LocalDateTime newExpiration);
    
    /**
     * Invalidate cache for template
     */
    @Modifying
    @Query("UPDATE DataSizeInfo d SET d.isCached = false, d.cacheExpiresAt = null " +
           "WHERE d.template.id = :templateId")
    int invalidateCacheForTemplate(@Param("templateId") String templateId);
    
    /**
     * Find size info needing recalculation
     */
    @Query("SELECT d FROM DataSizeInfo d WHERE " +
           "(d.isCached = false OR d.cacheExpiresAt < :now) " +
           "AND d.template.isActive = true")
    List<DataSizeInfo> findNeedingRecalculation(@Param("now") LocalDateTime now);
    
    /**
     * Get statistics for monitoring
     */
    @Query("SELECT COUNT(d), AVG(d.rowCount), AVG(d.calculationDurationMs) " +
           "FROM DataSizeInfo d WHERE d.calculatedAt > :since")
    Object[] getCalculationStatistics(@Param("since") LocalDateTime since);
    
    /**
     * Find templates with largest datasets
     */
    @Query("SELECT d FROM DataSizeInfo d ORDER BY d.rowCount DESC")
    List<DataSizeInfo> findLargestDatasets(org.springframework.data.domain.Pageable pageable);
    
    /**
     * Find templates with slowest calculations
     */
    @Query("SELECT d FROM DataSizeInfo d WHERE d.calculationDurationMs IS NOT NULL " +
           "ORDER BY d.calculationDurationMs DESC")
    List<DataSizeInfo> findSlowestCalculations(org.springframework.data.domain.Pageable pageable);
    
    /**
     * Count cached vs non-cached entries
     */
    @Query("SELECT d.isCached, COUNT(d) FROM DataSizeInfo d GROUP BY d.isCached")
    List<Object[]> getCacheStatistics();
    
    /**
     * Find size info by estimated size range
     */
    List<DataSizeInfo> findByEstimatedSizeBytesBetween(Long minSize, Long maxSize);
    
    /**
     * Check if template has valid cached size info
     */
    @Query("SELECT CASE WHEN COUNT(d) > 0 THEN true ELSE false END " +
           "FROM DataSizeInfo d WHERE d.template.id = :templateId " +
           "AND d.isCached = true AND d.cacheExpiresAt > :now")
    boolean hasValidCachedSize(@Param("templateId") String templateId, @Param("now") LocalDateTime now);
}