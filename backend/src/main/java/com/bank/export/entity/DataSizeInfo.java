package com.bank.export.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entity representing data size calculation results with caching metadata.
 * Tracks row count, estimated file size, and calculation performance metrics.
 */
@Entity
@Table(name = "data_size_info", indexes = {
    @Index(name = "idx_template_id", columnList = "template_id"),
    @Index(name = "idx_calculated_at", columnList = "calculatedAt"),
    @Index(name = "idx_cache_expires", columnList = "cacheExpiresAt")
})
public class DataSizeInfo {
    
    @Id
    @Column(name = "id")
    private String id;
    
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "template_id", nullable = false)
    @JsonIgnore
    private ExportTemplateInfo template;
    
    @Column(name = "row_count", nullable = false)
    @NotNull
    @Min(0)
    private Long rowCount;
    
    @Column(name = "estimated_size_bytes")
    @Min(0)
    private Long estimatedSizeBytes;
    
    @Column(name = "calculated_at", nullable = false)
    @NotNull
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
    private LocalDateTime calculatedAt;
    
    @Column(name = "is_cached", nullable = false)
    private Boolean isCached = false;
    
    @Column(name = "cache_expires_at")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
    private LocalDateTime cacheExpiresAt;
    
    @Column(name = "calculation_duration_ms")
    @Min(0)
    private Long calculationDurationMs;
    
    @OneToOne(mappedBy = "dataSizeInfo", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private AppliedFilters filters;
    
    // Default constructor
    public DataSizeInfo() {
        this.id = UUID.randomUUID().toString();
        this.calculatedAt = LocalDateTime.now();
    }
    
    // Constructor with required fields
    public DataSizeInfo(ExportTemplateInfo template, Long rowCount) {
        this();
        this.template = template;
        this.rowCount = rowCount;
    }
    
    // Constructor with all fields
    public DataSizeInfo(ExportTemplateInfo template, Long rowCount, Long estimatedSizeBytes, 
                       Long calculationDurationMs, Boolean isCached, LocalDateTime cacheExpiresAt) {
        this();
        this.template = template;
        this.rowCount = rowCount;
        this.estimatedSizeBytes = estimatedSizeBytes;
        this.calculationDurationMs = calculationDurationMs;
        this.isCached = isCached;
        this.cacheExpiresAt = cacheExpiresAt;
    }
    
    /**
     * Check if the cached data is still valid
     */
    public boolean isCacheValid() {
        return isCached && cacheExpiresAt != null && LocalDateTime.now().isBefore(cacheExpiresAt);
    }
    
    /**
     * Mark this size info as cached with expiration time
     */
    public void markAsCached(LocalDateTime expiresAt) {
        this.isCached = true;
        this.cacheExpiresAt = expiresAt;
    }
    
    /**
     * Invalidate the cache
     */
    public void invalidateCache() {
        this.isCached = false;
        this.cacheExpiresAt = null;
    }
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public ExportTemplateInfo getTemplate() {
        return template;
    }
    
    public void setTemplate(ExportTemplateInfo template) {
        this.template = template;
    }
    
    public Long getRowCount() {
        return rowCount;
    }
    
    public void setRowCount(Long rowCount) {
        this.rowCount = rowCount;
    }
    
    public Long getEstimatedSizeBytes() {
        return estimatedSizeBytes;
    }
    
    public void setEstimatedSizeBytes(Long estimatedSizeBytes) {
        this.estimatedSizeBytes = estimatedSizeBytes;
    }
    
    public LocalDateTime getCalculatedAt() {
        return calculatedAt;
    }
    
    public void setCalculatedAt(LocalDateTime calculatedAt) {
        this.calculatedAt = calculatedAt;
    }
    
    public Boolean getIsCached() {
        return isCached;
    }
    
    public void setIsCached(Boolean isCached) {
        this.isCached = isCached;
    }
    
    public LocalDateTime getCacheExpiresAt() {
        return cacheExpiresAt;
    }
    
    public void setCacheExpiresAt(LocalDateTime cacheExpiresAt) {
        this.cacheExpiresAt = cacheExpiresAt;
    }
    
    public Long getCalculationDurationMs() {
        return calculationDurationMs;
    }
    
    public void setCalculationDurationMs(Long calculationDurationMs) {
        this.calculationDurationMs = calculationDurationMs;
    }
    
    public AppliedFilters getFilters() {
        return filters;
    }
    
    public void setFilters(AppliedFilters filters) {
        this.filters = filters;
    }
}