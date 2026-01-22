package com.bank.export.service;

import com.bank.export.entity.ExportOperation;
import com.bank.export.entity.ExportTemplateInfo;
import com.bank.export.exception.ResourceNotFoundException;
import com.bank.export.exception.ValidationException;
import com.bank.export.repository.ExportOperationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/**
 * Service for managing export operations.
 * Handles creation, execution, and monitoring of asynchronous export processes.
 */
@Service
@Transactional
public class ExportOperationService {
    
    private static final Logger logger = LoggerFactory.getLogger(ExportOperationService.class);
    
    private final ExportOperationRepository operationRepository;
    private final ExportTemplateService templateService;
    private final ExportExecutionService executionService;
    private final NotificationService notificationService;
    
    @Value("${app.export.max-row-count:1000000}")
    private long maxRowCount;
    
    @Value("${app.export.timeout-seconds:300}")
    private long timeoutSeconds;
    
    @Autowired
    public ExportOperationService(ExportOperationRepository operationRepository,
                                ExportTemplateService templateService,
                                ExportExecutionService executionService,
                                NotificationService notificationService) {
        this.operationRepository = operationRepository;
        this.templateService = templateService;
        this.executionService = executionService;
        this.notificationService = notificationService;
    }
    
    /**
     * Initiate a new export operation
     */
    public ExportOperation initiateExport(String templateId, ExportRequest request, String userId) {
        logger.debug("Initiating export for template {} by user {}", templateId, userId);
        
        // Validate request
        validateExportRequest(templateId, request, userId);
        
        // Get template
        ExportTemplateInfo template = templateService.getTemplateById(templateId);
        
        // Check data size before starting export
        validateDataSize(template, request);
        
        // Create operation
        ExportOperation operation = new ExportOperation(template, request.getFormat(), userId);
        operation.setNotificationEmail(request.getNotificationEmail());
        operation.setIncludeHeaders(request.getIncludeHeaders());
        operation.setCompressionEnabled(request.getCompressionEnabled());
        
        // Estimate completion time
        LocalDateTime estimatedCompletion = calculateEstimatedCompletion(template, request);
        operation.setEstimatedCompletionTime(estimatedCompletion);
        
        // Save operation
        operation = operationRepository.save(operation);
        
        // Start async execution
        executeExportAsync(operation, request);
        
        logger.info("Initiated export operation {} for template {} by user {}", 
                   operation.getOperationId(), templateId, userId);
        
        return operation;
    }
    
    /**
     * Get operation status
     */
    @Transactional(readOnly = true)
    public ExportOperation getOperationStatus(String operationId) {
        logger.debug("Getting status for operation {}", operationId);
        
        if (!StringUtils.hasText(operationId)) {
            throw new ValidationException("Operation ID cannot be empty");
        }
        
        Optional<ExportOperation> operation = operationRepository.findById(operationId);
        if (operation.isEmpty()) {
            throw new ResourceNotFoundException("Export operation not found: " + operationId);
        }
        
        return operation.get();
    }
    
    /**
     * Get operations for user with pagination
     */
    @Transactional(readOnly = true)
    public Page<ExportOperation> getUserOperations(String userId, Pageable pageable) {
        logger.debug("Getting operations for user {} with page {}", userId, pageable.getPageNumber());
        
        return operationRepository.findByCreatedBy(userId, pageable);
    }
    
    /**
     * Get operations by template
     */
    @Transactional(readOnly = true)
    public Page<ExportOperation> getTemplateOperations(String templateId, Pageable pageable) {
        logger.debug("Getting operations for template {} with page {}", templateId, pageable.getPageNumber());
        
        return operationRepository.findByTemplateId(templateId, pageable);
    }
    
    /**
     * Get active operations
     */
    @Transactional(readOnly = true)
    public List<ExportOperation> getActiveOperations() {
        return operationRepository.findActiveOperations();
    }
    
    /**
     * Cancel operation
     */
    public void cancelOperation(String operationId, String userId) {
        logger.debug("Cancelling operation {} by user {}", operationId, userId);
        
        ExportOperation operation = getOperationStatus(operationId);
        
        // Check if user can cancel this operation
        if (!operation.getCreatedBy().equals(userId)) {
            throw new ValidationException("User not authorized to cancel this operation");
        }
        
        // Check if operation can be cancelled
        if (operation.isCompleted()) {
            throw new ValidationException("Cannot cancel completed operation");
        }
        
        // Cancel the operation
        operation.cancel();
        operationRepository.save(operation);
        
        // Notify execution service to stop processing
        executionService.cancelExecution(operationId);
        
        logger.info("Cancelled operation {} by user {}", operationId, userId);
    }
    
    /**
     * Update operation progress
     */
    public void updateProgress(String operationId, long processedRows, long totalRows) {
        logger.debug("Updating progress for operation {}: {}/{} rows", operationId, processedRows, totalRows);
        
        Optional<ExportOperation> optOperation = operationRepository.findById(operationId);
        if (optOperation.isPresent()) {
            ExportOperation operation = optOperation.get();
            operation.setProcessedRows(processedRows);
            operation.setTotalRows(totalRows);
            operation.updateProgress();
            
            operationRepository.save(operation);
        }
    }
    
    /**
     * Mark operation as completed
     */
    public void completeOperation(String operationId, String downloadUrl, Long fileSize) {
        logger.debug("Completing operation {} with download URL: {}", operationId, downloadUrl);
        
        Optional<ExportOperation> optOperation = operationRepository.findById(operationId);
        if (optOperation.isPresent()) {
            ExportOperation operation = optOperation.get();
            operation.complete(downloadUrl, fileSize);
            
            operationRepository.save(operation);
            
            // Send notification if email provided
            if (StringUtils.hasText(operation.getNotificationEmail())) {
                notificationService.sendExportCompletionNotification(operation);
            }
            
            logger.info("Completed operation {} with file size {} bytes", operationId, fileSize);
        }
    }
    
    /**
     * Mark operation as failed
     */
    public void failOperation(String operationId, String errorMessage) {
        logger.debug("Failing operation {} with error: {}", operationId, errorMessage);
        
        Optional<ExportOperation> optOperation = operationRepository.findById(operationId);
        if (optOperation.isPresent()) {
            ExportOperation operation = optOperation.get();
            operation.fail(errorMessage);
            
            operationRepository.save(operation);
            
            // Send failure notification if email provided
            if (StringUtils.hasText(operation.getNotificationEmail())) {
                notificationService.sendExportFailureNotification(operation);
            }
            
            logger.error("Failed operation {} with error: {}", operationId, errorMessage);
        }
    }
    
    /**
     * Get operation statistics
     */
    @Transactional(readOnly = true)
    public OperationStatistics getOperationStatistics(LocalDateTime since) {
        logger.debug("Getting operation statistics since {}", since);
        
        List<Object[]> stats = operationRepository.getOperationStatistics(since);
        List<Object[]> completionTimes = operationRepository.getAverageCompletionTimeByFormat();
        
        return new OperationStatistics(stats, completionTimes);
    }
    
    /**
     * Clean up old operations
     */
    @Transactional
    public int cleanupOldOperations(LocalDateTime cutoffDate) {
        logger.debug("Cleaning up operations older than {}", cutoffDate);
        
        int deletedCount = operationRepository.deleteOldOperations(cutoffDate);
        
        logger.info("Cleaned up {} old operations", deletedCount);
        return deletedCount;
    }
    
    // Private helper methods
    
    @Async
    private CompletableFuture<Void> executeExportAsync(ExportOperation operation, ExportRequest request) {
        return CompletableFuture.runAsync(() -> {
            try {
                executionService.executeExport(operation, request);
            } catch (Exception e) {
                logger.error("Export execution failed for operation {}: {}", 
                           operation.getOperationId(), e.getMessage(), e);
                failOperation(operation.getOperationId(), e.getMessage());
            }
        });
    }
    
    private void validateExportRequest(String templateId, ExportRequest request, String userId) {
        if (!StringUtils.hasText(templateId)) {
            throw new ValidationException("Template ID cannot be empty");
        }
        
        if (request == null) {
            throw new ValidationException("Export request cannot be null");
        }
        
        if (request.getFormat() == null) {
            throw new ValidationException("Export format is required");
        }
        
        if (!StringUtils.hasText(userId)) {
            throw new ValidationException("User ID cannot be empty");
        }
        
        if (request.getStartDate() != null && request.getEndDate() != null && 
            request.getStartDate().isAfter(request.getEndDate())) {
            throw new ValidationException("Start date cannot be after end date");
        }
        
        if (request.getAccountIds() != null && request.getAccountIds().size() > 1000) {
            throw new ValidationException("Cannot export more than 1000 accounts at once");
        }
    }
    
    private void validateDataSize(ExportTemplateInfo template, ExportRequest request) {
        try {
            // Calculate data size to validate before export
            var sizeInfo = templateService.calculateDataSize(
                template.getId(), 
                request.getStartDate(), 
                request.getEndDate(), 
                request.getAccountIds(), 
                true // Use cache for validation
            );
            
            if (sizeInfo.getRowCount() > maxRowCount) {
                throw new ValidationException(String.format(
                    "Export data size (%d rows) exceeds maximum allowed (%d rows). Please apply more restrictive filters.",
                    sizeInfo.getRowCount(), maxRowCount));
            }
            
        } catch (ValidationException e) {
            throw e; // Re-throw validation exceptions
        } catch (Exception e) {
            logger.warn("Could not validate data size for export: {}", e.getMessage());
            // Continue with export if size validation fails
        }
    }
    
    private LocalDateTime calculateEstimatedCompletion(ExportTemplateInfo template, ExportRequest request) {
        // Base estimation on template type and format
        int baseMinutes = switch (template.getTemplateType()) {
            case ACCOUNT_SUMMARY -> 2;
            case TRANSACTION_DETAIL -> 10;
            case BALANCE_REPORT -> 5;
            case CUSTOMER_INFO -> 7;
        };
        
        // Adjust for format
        baseMinutes += switch (request.getFormat()) {
            case CSV -> 0;
            case XLSX -> 2;
            case PDF -> 5;
            case JSON -> 1;
        };
        
        // Adjust for filters
        if (request.getStartDate() != null && request.getEndDate() != null) {
            long daysBetween = java.time.temporal.ChronoUnit.DAYS.between(request.getStartDate(), request.getEndDate());
            if (daysBetween > 365) {
                baseMinutes += 5;
            }
        }
        
        if (request.getAccountIds() != null && request.getAccountIds().size() > 100) {
            baseMinutes += 3;
        }
        
        return LocalDateTime.now().plusMinutes(baseMinutes);
    }
    
    /**
     * Inner class for export request
     */
    public static class ExportRequest {
        private ExportOperation.ExportFormat format;
        private LocalDate startDate;
        private LocalDate endDate;
        private List<String> accountIds;
        private Boolean includeHeaders = true;
        private Boolean compressionEnabled = false;
        private String notificationEmail;
        
        // Getters and setters
        public ExportOperation.ExportFormat getFormat() { return format; }
        public void setFormat(ExportOperation.ExportFormat format) { this.format = format; }
        
        public LocalDate getStartDate() { return startDate; }
        public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
        
        public LocalDate getEndDate() { return endDate; }
        public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
        
        public List<String> getAccountIds() { return accountIds; }
        public void setAccountIds(List<String> accountIds) { this.accountIds = accountIds; }
        
        public Boolean getIncludeHeaders() { return includeHeaders; }
        public void setIncludeHeaders(Boolean includeHeaders) { this.includeHeaders = includeHeaders; }
        
        public Boolean getCompressionEnabled() { return compressionEnabled; }
        public void setCompressionEnabled(Boolean compressionEnabled) { this.compressionEnabled = compressionEnabled; }
        
        public String getNotificationEmail() { return notificationEmail; }
        public void setNotificationEmail(String notificationEmail) { this.notificationEmail = notificationEmail; }
    }
    
    /**
     * Inner class for operation statistics
     */
    public static class OperationStatistics {
        private final List<Object[]> statusStats;
        private final List<Object[]> completionTimes;
        
        public OperationStatistics(List<Object[]> statusStats, List<Object[]> completionTimes) {
            this.statusStats = statusStats;
            this.completionTimes = completionTimes;
        }
        
        public List<Object[]> getStatusStats() { return statusStats; }
        public List<Object[]> getCompletionTimes() { return completionTimes; }
    }
}