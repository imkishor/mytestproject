package com.bank.export.repository;

import com.bank.export.entity.ExportTemplateInfo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for ExportTemplateInfo entity.
 * Provides data access methods for export template management.
 */
@Repository
public interface ExportTemplateRepository extends JpaRepository<ExportTemplateInfo, String> {
    
    /**
     * Find all active templates
     */
    List<ExportTemplateInfo> findByIsActiveTrue();
    
    /**
     * Find templates by type
     */
    List<ExportTemplateInfo> findByTemplateType(ExportTemplateInfo.TemplateType templateType);
    
    /**
     * Find active templates by type
     */
    List<ExportTemplateInfo> findByTemplateTypeAndIsActiveTrue(ExportTemplateInfo.TemplateType templateType);
    
    /**
     * Find templates by name containing (case insensitive)
     */
    List<ExportTemplateInfo> findByNameContainingIgnoreCase(String name);
    
    /**
     * Find templates created after a specific date
     */
    List<ExportTemplateInfo> findByCreatedDateAfter(LocalDateTime date);
    
    /**
     * Find templates modified after a specific date
     */
    List<ExportTemplateInfo> findByLastModifiedDateAfter(LocalDateTime date);
    
    /**
     * Find template by name and version
     */
    Optional<ExportTemplateInfo> findByNameAndVersion(String name, String version);
    
    /**
     * Check if template exists by name and version
     */
    boolean existsByNameAndVersion(String name, String version);
    
    /**
     * Find all templates with pagination
     */
    Page<ExportTemplateInfo> findAll(Pageable pageable);
    
    /**
     * Find active templates with pagination
     */
    Page<ExportTemplateInfo> findByIsActiveTrue(Pageable pageable);
    
    /**
     * Find templates by type with pagination
     */
    Page<ExportTemplateInfo> findByTemplateType(ExportTemplateInfo.TemplateType templateType, Pageable pageable);
    
    /**
     * Find templates with size information
     */
    @Query("SELECT t FROM ExportTemplateInfo t LEFT JOIN FETCH t.size WHERE t.isActive = true")
    List<ExportTemplateInfo> findActiveTemplatesWithSize();
    
    /**
     * Find template with size information by ID
     */
    @Query("SELECT t FROM ExportTemplateInfo t LEFT JOIN FETCH t.size WHERE t.id = :id")
    Optional<ExportTemplateInfo> findByIdWithSize(@Param("id") String id);
    
    /**
     * Find templates with fields
     */
    @Query("SELECT t FROM ExportTemplateInfo t LEFT JOIN FETCH t.fields WHERE t.isActive = true")
    List<ExportTemplateInfo> findActiveTemplatesWithFields();
    
    /**
     * Find template with fields by ID
     */
    @Query("SELECT t FROM ExportTemplateInfo t LEFT JOIN FETCH t.fields WHERE t.id = :id")
    Optional<ExportTemplateInfo> findByIdWithFields(@Param("id") String id);
    
    /**
     * Find templates with both size and fields information
     */
    @Query("SELECT t FROM ExportTemplateInfo t " +
           "LEFT JOIN FETCH t.size " +
           "LEFT JOIN FETCH t.fields " +
           "WHERE t.isActive = true")
    List<ExportTemplateInfo> findActiveTemplatesWithSizeAndFields();
    
    /**
     * Find template with complete information by ID
     */
    @Query("SELECT t FROM ExportTemplateInfo t " +
           "LEFT JOIN FETCH t.size s " +
           "LEFT JOIN FETCH s.filters " +
           "LEFT JOIN FETCH t.fields " +
           "WHERE t.id = :id")
    Optional<ExportTemplateInfo> findByIdWithCompleteInfo(@Param("id") String id);
    
    /**
     * Count templates by type
     */
    long countByTemplateType(ExportTemplateInfo.TemplateType templateType);
    
    /**
     * Count active templates
     */
    long countByIsActiveTrue();
    
    /**
     * Find templates that need size recalculation (no size info or old cache)
     */
    @Query("SELECT t FROM ExportTemplateInfo t " +
           "LEFT JOIN t.size s " +
           "WHERE t.isActive = true AND " +
           "(s IS NULL OR s.isCached = false OR s.cacheExpiresAt < :now)")
    List<ExportTemplateInfo> findTemplatesNeedingSizeRecalculation(@Param("now") LocalDateTime now);
    
    /**
     * Find templates by multiple types
     */
    @Query("SELECT t FROM ExportTemplateInfo t WHERE t.templateType IN :types AND t.isActive = true")
    List<ExportTemplateInfo> findByTemplateTypeIn(@Param("types") List<ExportTemplateInfo.TemplateType> types);
    
    /**
     * Search templates by name or description
     */
    @Query("SELECT t FROM ExportTemplateInfo t WHERE " +
           "(LOWER(t.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(t.description) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) AND " +
           "t.isActive = true")
    List<ExportTemplateInfo> searchTemplates(@Param("searchTerm") String searchTerm);
    
    /**
     * Find latest version of templates by name
     */
    @Query("SELECT t FROM ExportTemplateInfo t WHERE t.name = :name " +
           "ORDER BY t.version DESC")
    List<ExportTemplateInfo> findLatestVersionsByName(@Param("name") String name);
    
    /**
     * Delete inactive templates older than specified date
     */
    @Query("DELETE FROM ExportTemplateInfo t WHERE t.isActive = false " +
           "AND t.lastModifiedDate < :cutoffDate")
    void deleteInactiveTemplatesOlderThan(@Param("cutoffDate") LocalDateTime cutoffDate);
}