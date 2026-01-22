package com.bank.export.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entity representing an export operation with status tracking.
 * Manages asynchronous export processes and their lifecycle.
 */
@Entity
@Table(name = "export_operations", indexes = {
    @Index(name = "idx_operation_status", columnList = "status"),
    @Index(name = "idx_operation_created", columnList = "createdAt"),
    @Index(name = "idx_template_operation", columnList = "template_id")
})
public class ExportOperation {
    
    @Id
    @Column(name = "operation_id", length = 36)
    private String operationId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "template_id", nullable = false)
    private ExportTemplateInfo template;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @NotNull
    private OperationStatus status;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "format", nullable = false, length = 10)
    @NotNull
    private ExportFormat format;
    
    @Column(name = "created_at", nullable = false)
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
    private LocalDateTime createdAt;
    
    @Column(name = "started_at")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
    private LocalDateTime startedAt;
    
    @Column(name = "completed_at")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
    private LocalDateTime completedAt;
    
    @Column(name = "estimated_completion_time")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
    private LocalDateTime estimatedCompletionTime;
    
    @Column(name = "processed_rows")
    private Long processedRows = 0L;
    
    @Column(name = "total_rows")
    private Long totalRows;
    
    @Column(name = "percent_complete")
    private Double percentComplete = 0.0;
    
    @Column(name = "download_url", length = 500)
    private String downloadUrl;
    
    @Column(name = "error_message", length = 1000)
    private String errorMessage;
    
    @Column(name = "file_size")
    private Long fileSize;
    
    @Column(name = "notification_email", length = 255)
    private String notificationEmail;
    
    @Column(name = "include_headers")
    private Boolean includeHeaders = true;
    
    @Column(name = "compression_enabled")
    private Boolean compressionEnabled = false;
    
    @Column(name = "created_by", length = 100)
    @NotBlank
    private String createdBy;
    
    // Default constructor
    public ExportOperation() {
        this.operationId = UUID.randomUUID().toString();
        this.createdAt = LocalDateTime.now();
        this.status = OperationStatus.INITIATED;
    }
    
    // Constructor with required fields
    public ExportOperation(ExportTemplateInfo template, ExportFormat format, String createdBy) {
        this();
        this.template = template;
        this.format = format;
        this.createdBy = createdBy;
    }
    
    /**
     * Start the operation
     */
    public void start() {
        this.status = OperationStatus.IN_PROGRESS;
        this.startedAt = LocalDateTime.now();
        updateProgress();
    }
    
    /**
     * Complete the operation successfully
     */
    public void complete(String downloadUrl, Long fileSize) {
        this.status = OperationStatus.COMPLETED;
        this.completedAt = LocalDateTime.now();
        this.downloadUrl = downloadUrl;
        this.fileSize = fileSize;
        this.percentComplete = 100.0;
        this.processedRows = this.totalRows;
    }
    
    /**
     * Fail the operation with error message
     */
    public void fail(String errorMessage) {
        this.status = OperationStatus.FAILED;
        this.completedAt = LocalDateTime.now();
        this.errorMessage = errorMessage;
    }
    
    /**
     * Cancel the operation
     */
    public void cancel() {
        this.status = OperationStatus.CANCELLED;
        this.completedAt = LocalDateTime.now();
    }
    
    /**
     * Update progress based on processed rows
     */
    public void updateProgress() {
        if (totalRows != null && totalRows > 0 && processedRows != null) {
            this.percentComplete = (double) processedRows / totalRows * 100.0;
        }
    }
    
    /**
     * Update processed rows and recalculate progress
     */
    public void updateProcessedRows(Long processedRows) {
        this.processedRows = processedRows;
        updateProgress();
    }
    
    /**
     * Check if operation is completed (success or failure)
     */
    public boolean isCompleted() {
        return status == OperationStatus.COMPLETED || 
               status == OperationStatus.FAILED || 
               status == OperationStatus.CANCELLED;
    }
    
    /**
     * Check if operation is in progress
     */
    public boolean isInProgress() {
        return status == OperationStatus.IN_PROGRESS;
    }
    
    /**
     * Get operation duration in milliseconds
     */
    public Long getDurationMs() {
        if (startedAt == null) return null;
        LocalDateTime endTime = completedAt != null ? completedAt : LocalDateTime.now();
        return java.time.Duration.between(startedAt, endTime).toMillis();
    }
    
    // Getters and Setters
    public String getOperationId() {
        return operationId;
    }
    
    public void setOperationId(String operationId) {
        this.operationId = operationId;
    }
    
    public ExportTemplateInfo getTemplate() {
        return template;
    }
    
    public void setTemplate(ExportTemplateInfo template) {
        this.template = template;
    }
    
    public OperationStatus getStatus() {
        return status;
    }
    
    public void setStatus(OperationStatus status) {
        this.status = status;
    }
    
    public ExportFormat getFormat() {
        return format;
    }
    
    public void setFormat(ExportFormat format) {
        this.format = format;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getStartedAt() {
        return startedAt;
    }
    
    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }
    
    public LocalDateTime getCompletedAt() {
        return completedAt;
    }
    
    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }
    
    public LocalDateTime getEstimatedCompletionTime() {
        return estimatedCompletionTime;
    }
    
    public void setEstimatedCompletionTime(LocalDateTime estimatedCompletionTime) {
        this.estimatedCompletionTime = estimatedCompletionTime;
    }
    
    public Long getProcessedRows() {
        return processedRows;
    }
    
    public void setProcessedRows(Long processedRows) {
        this.processedRows = processedRows;
        updateProgress();
    }
    
    public Long getTotalRows() {
        return totalRows;
    }
    
    public void setTotalRows(Long totalRows) {
        this.totalRows = totalRows;
        updateProgress();
    }
    
    public Double getPercentComplete() {
        return percentComplete;
    }
    
    public void setPercentComplete(Double percentComplete) {
        this.percentComplete = percentComplete;
    }
    
    public String getDownloadUrl() {
        return downloadUrl;
    }
    
    public void setDownloadUrl(String downloadUrl) {
        this.downloadUrl = downloadUrl;
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
    
    public Long getFileSize() {
        return fileSize;
    }
    
    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }
    
    public String getNotificationEmail() {
        return notificationEmail;
    }
    
    public void setNotificationEmail(String notificationEmail) {
        this.notificationEmail = notificationEmail;
    }
    
    public Boolean getIncludeHeaders() {
        return includeHeaders;
    }
    
    public void setIncludeHeaders(Boolean includeHeaders) {
        this.includeHeaders = includeHeaders;
    }
    
    public Boolean getCompressionEnabled() {
        return compressionEnabled;
    }
    
    public void setCompressionEnabled(Boolean compressionEnabled) {
        this.compressionEnabled = compressionEnabled;
    }
    
    public String getCreatedBy() {
        return createdBy;
    }
    
    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }
    
    public enum OperationStatus {
        INITIATED,
        IN_PROGRESS,
        COMPLETED,
        FAILED,
        CANCELLED
    }
    
    public enum ExportFormat {
        CSV,
        XLSX,
        PDF,
        JSON
    }
}