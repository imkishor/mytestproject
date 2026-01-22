package com.bank.export.service;

import com.bank.export.entity.ExportOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Service for executing export operations.
 * This is a mock implementation that simulates real export processing.
 */
@Service
public class ExportExecutionService {
    
    private static final Logger logger = LoggerFactory.getLogger(ExportExecutionService.class);
    
    private final Map<String, AtomicBoolean> cancelFlags = new ConcurrentHashMap<>();
    
    @Value("${app.export.batch-size:1000}")
    private int batchSize;
    
    private final ExportOperationService operationService;
    
    @Autowired
    public ExportExecutionService(ExportOperationService operationService) {
        this.operationService = operationService;
    }
    
    /**
     * Execute export operation
     */
    public void executeExport(ExportOperation operation, ExportOperationService.ExportRequest request) {
        String operationId = operation.getOperationId();
        logger.info("Starting export execution for operation {}", operationId);
        
        try {
            // Initialize cancel flag
            cancelFlags.put(operationId, new AtomicBoolean(false));
            
            // Start the operation
            operation.start();
            
            // Simulate export processing
            simulateExportProcessing(operation, request);
            
            // Complete the operation if not cancelled
            if (!isCancelled(operationId)) {
                String downloadUrl = generateDownloadUrl(operation);
                Long fileSize = calculateFileSize(operation);
                operationService.completeOperation(operationId, downloadUrl, fileSize);
            }
            
        } catch (Exception e) {
            logger.error("Export execution failed for operation {}: {}", operationId, e.getMessage(), e);
            operationService.failOperation(operationId, e.getMessage());
        } finally {
            // Clean up cancel flag
            cancelFlags.remove(operationId);
        }
    }
    
    /**
     * Cancel export execution
     */
    public void cancelExecution(String operationId) {
        logger.info("Cancelling export execution for operation {}", operationId);
        
        AtomicBoolean cancelFlag = cancelFlags.get(operationId);
        if (cancelFlag != null) {
            cancelFlag.set(true);
        }
    }
    
    /**
     * Check if operation is cancelled
     */
    private boolean isCancelled(String operationId) {
        AtomicBoolean cancelFlag = cancelFlags.get(operationId);
        return cancelFlag != null && cancelFlag.get();
    }
    
    /**
     * Simulate export processing with progress updates
     */
    private void simulateExportProcessing(ExportOperation operation, ExportOperationService.ExportRequest request) 
            throws InterruptedException {
        
        String operationId = operation.getOperationId();
        
        // Simulate data size calculation
        long totalRows = simulateTotalRowCalculation(operation, request);
        operationService.updateProgress(operationId, 0, totalRows);
        
        logger.info("Processing {} rows for operation {}", totalRows, operationId);
        
        // Process data in batches
        long processedRows = 0;
        int batchCount = (int) Math.ceil((double) totalRows / batchSize);
        
        for (int batch = 0; batch < batchCount; batch++) {
            // Check for cancellation
            if (isCancelled(operationId)) {
                logger.info("Export cancelled for operation {}", operationId);
                return;
            }
            
            // Simulate batch processing time
            simulateBatchProcessing(operation, batch, batchCount);
            
            // Update progress
            long batchRows = Math.min(batchSize, totalRows - processedRows);
            processedRows += batchRows;
            operationService.updateProgress(operationId, processedRows, totalRows);
            
            logger.debug("Processed batch {}/{} for operation {} ({} rows)", 
                        batch + 1, batchCount, operationId, processedRows);
        }
        
        // Simulate file generation time
        simulateFileGeneration(operation, request);
        
        logger.info("Completed export processing for operation {} ({} rows)", operationId, totalRows);
    }
    
    /**
     * Simulate total row calculation
     */
    private long simulateTotalRowCalculation(ExportOperation operation, ExportOperationService.ExportRequest request) {
        // Base row count by template type
        long baseRows = switch (operation.getTemplate().getTemplateType()) {
            case ACCOUNT_SUMMARY -> 5000;
            case TRANSACTION_DETAIL -> 50000;
            case BALANCE_REPORT -> 2000;
            case CUSTOMER_INFO -> 10000;
        };
        
        // Apply filters
        if (request.getStartDate() != null && request.getEndDate() != null) {
            long daysBetween = java.time.temporal.ChronoUnit.DAYS.between(request.getStartDate(), request.getEndDate());
            baseRows = (long) (baseRows * Math.min(1.0, daysBetween / 365.0));
        }
        
        if (request.getAccountIds() != null && !request.getAccountIds().isEmpty()) {
            double filterRatio = Math.min(1.0, request.getAccountIds().size() / 100.0);
            baseRows = (long) (baseRows * filterRatio);
        }
        
        return Math.max(100, baseRows); // Minimum 100 rows
    }
    
    /**
     * Simulate batch processing time
     */
    private void simulateBatchProcessing(ExportOperation operation, int batchNumber, int totalBatches) 
            throws InterruptedException {
        
        // Base processing time per batch
        int baseTimeMs = switch (operation.getTemplate().getTemplateType()) {
            case ACCOUNT_SUMMARY -> 100;
            case TRANSACTION_DETAIL -> 300;
            case BALANCE_REPORT -> 150;
            case CUSTOMER_INFO -> 200;
        };
        
        // Add format-specific processing time
        baseTimeMs += switch (operation.getFormat()) {
            case CSV -> 0;
            case XLSX -> 50;
            case PDF -> 200;
            case JSON -> 25;
        };
        
        // Add some variance
        int variance = baseTimeMs / 4;
        int actualTime = baseTimeMs + (int) (Math.random() * variance * 2) - variance;
        actualTime = Math.max(50, actualTime); // Minimum 50ms
        
        Thread.sleep(actualTime);
    }
    
    /**
     * Simulate file generation time
     */
    private void simulateFileGeneration(ExportOperation operation, ExportOperationService.ExportRequest request) 
            throws InterruptedException {
        
        // Base file generation time
        int baseTimeMs = switch (operation.getFormat()) {
            case CSV -> 200;
            case XLSX -> 1000;
            case PDF -> 2000;
            case JSON -> 300;
        };
        
        // Add compression time if enabled
        if (Boolean.TRUE.equals(request.getCompressionEnabled())) {
            baseTimeMs += 500;
        }
        
        Thread.sleep(baseTimeMs);
    }
    
    /**
     * Generate download URL for completed export
     */
    private String generateDownloadUrl(ExportOperation operation) {
        String fileExtension = switch (operation.getFormat()) {
            case CSV -> "csv";
            case XLSX -> "xlsx";
            case PDF -> "pdf";
            case JSON -> "json";
        };
        
        // In a real implementation, this would be a signed URL to a file storage service
        return String.format("/api/v1/exports/%s/download.%s", operation.getOperationId(), fileExtension);
    }
    
    /**
     * Calculate file size for completed export
     */
    private Long calculateFileSize(ExportOperation operation) {
        // Estimate file size based on processed rows and format
        long totalRows = operation.getTotalRows() != null ? operation.getTotalRows() : 0;
        
        int bytesPerRow = switch (operation.getTemplate().getTemplateType()) {
            case ACCOUNT_SUMMARY -> 150;
            case TRANSACTION_DETAIL -> 200;
            case BALANCE_REPORT -> 100;
            case CUSTOMER_INFO -> 300;
        };
        
        // Adjust for format overhead
        double formatMultiplier = switch (operation.getFormat()) {
            case CSV -> 1.0;
            case XLSX -> 1.5;
            case PDF -> 3.0;
            case JSON -> 1.2;
        };
        
        long estimatedSize = (long) (totalRows * bytesPerRow * formatMultiplier);
        
        // Add header/footer overhead
        estimatedSize += 1024; // 1KB overhead
        
        // Apply compression if enabled
        if (Boolean.TRUE.equals(operation.getCompressionEnabled())) {
            estimatedSize = (long) (estimatedSize * 0.7); // 30% compression
        }
        
        return Math.max(1024, estimatedSize); // Minimum 1KB
    }
    
    /**
     * Get execution statistics
     */
    public ExecutionStatistics getExecutionStatistics() {
        int activeExecutions = cancelFlags.size();
        return new ExecutionStatistics(activeExecutions);
    }
    
    /**
     * Inner class for execution statistics
     */
    public static class ExecutionStatistics {
        private final int activeExecutions;
        
        public ExecutionStatistics(int activeExecutions) {
            this.activeExecutions = activeExecutions;
        }
        
        public int getActiveExecutions() {
            return activeExecutions;
        }
    }
}