package com.bank.export.service;

import com.bank.export.entity.DataSizeInfo;
import com.bank.export.entity.ExportTemplateInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

/**
 * Service for calculating data size for export templates.
 * This is a mock implementation that simulates real data size calculations.
 * In a real implementation, this would query actual data sources.
 */
@Service
public class DataSizeCalculationService {
    
    private static final Logger logger = LoggerFactory.getLogger(DataSizeCalculationService.class);
    
    private final Random random = new Random();
    
    @Value("${app.export.timeout-seconds:300}")
    private long calculationTimeoutSeconds;
    
    /**
     * Calculate data size for the given template and filters.
     * This is a mock implementation that generates realistic test data.
     */
    public DataSizeInfo calculateSize(ExportTemplateInfo template, LocalDate startDate, 
                                    LocalDate endDate, List<String> accountIds) {
        logger.debug("Calculating size for template: {} with filters", template.getId());
        
        long startTime = System.currentTimeMillis();
        
        try {
            // Simulate calculation time based on template type and filters
            simulateCalculationDelay(template, startDate, endDate, accountIds);
            
            // Calculate row count based on template type and filters
            long rowCount = calculateRowCount(template, startDate, endDate, accountIds);
            
            // Estimate file size based on row count and template type
            long estimatedSizeBytes = estimateFileSize(template, rowCount);
            
            long calculationTime = System.currentTimeMillis() - startTime;
            
            DataSizeInfo sizeInfo = new DataSizeInfo(template, rowCount, estimatedSizeBytes, 
                                                    calculationTime, false, null);
            
            logger.info("Calculated size for template {}: {} rows, {} bytes in {}ms", 
                       template.getId(), rowCount, estimatedSizeBytes, calculationTime);
            
            return sizeInfo;
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Size calculation was interrupted", e);
        } catch (Exception e) {
            long calculationTime = System.currentTimeMillis() - startTime;
            logger.error("Failed to calculate size for template {} after {}ms: {}", 
                        template.getId(), calculationTime, e.getMessage(), e);
            throw new RuntimeException("Size calculation failed", e);
        }
    }
    
    /**
     * Calculate row count based on template type and applied filters
     */
    private long calculateRowCount(ExportTemplateInfo template, LocalDate startDate, 
                                 LocalDate endDate, List<String> accountIds) {
        
        // Base row count by template type
        long baseRowCount = getBaseRowCountForTemplateType(template.getTemplateType());
        
        // Apply date range filter
        if (startDate != null && endDate != null) {
            long daysBetween = java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate);
            // Assume daily data, so multiply by days
            baseRowCount = (long) (baseRowCount * (daysBetween / 365.0));
        } else if (startDate != null || endDate != null) {
            // Partial date filter reduces data by ~50%
            baseRowCount = (long) (baseRowCount * 0.5);
        }
        
        // Apply account filter
        if (accountIds != null && !accountIds.isEmpty()) {
            // Assume filtering by accounts reduces data proportionally
            double filterRatio = Math.min(1.0, accountIds.size() / 100.0); // Assume 100 total accounts
            baseRowCount = (long) (baseRowCount * filterRatio);
        }
        
        // Add some randomness to make it more realistic
        double variance = 0.1; // 10% variance
        double multiplier = 1.0 + (random.nextDouble() - 0.5) * 2 * variance;
        baseRowCount = (long) (baseRowCount * multiplier);
        
        // Ensure minimum of 0
        return Math.max(0, baseRowCount);
    }
    
    /**
     * Get base row count for different template types
     */
    private long getBaseRowCountForTemplateType(ExportTemplateInfo.TemplateType templateType) {
        return switch (templateType) {
            case ACCOUNT_SUMMARY -> 1000 + random.nextInt(5000); // 1K-6K rows
            case TRANSACTION_DETAIL -> 10000 + random.nextInt(90000); // 10K-100K rows
            case BALANCE_REPORT -> 500 + random.nextInt(2000); // 500-2.5K rows
            case CUSTOMER_INFO -> 2000 + random.nextInt(8000); // 2K-10K rows
        };
    }
    
    /**
     * Estimate file size based on row count and template type
     */
    private long estimateFileSize(ExportTemplateInfo template, long rowCount) {
        // Estimate bytes per row based on template type
        int bytesPerRow = getBytesPerRowForTemplateType(template.getTemplateType());
        
        // Calculate total size
        long totalSize = rowCount * bytesPerRow;
        
        // Add header overhead (assume ~1KB for headers)
        totalSize += 1024;
        
        // Add some variance
        double variance = 0.05; // 5% variance
        double multiplier = 1.0 + (random.nextDouble() - 0.5) * 2 * variance;
        
        return (long) (totalSize * multiplier);
    }
    
    /**
     * Get estimated bytes per row for different template types
     */
    private int getBytesPerRowForTemplateType(ExportTemplateInfo.TemplateType templateType) {
        return switch (templateType) {
            case ACCOUNT_SUMMARY -> 150; // Account number, name, balance, etc.
            case TRANSACTION_DETAIL -> 200; // Transaction ID, date, amount, description, etc.
            case BALANCE_REPORT -> 100; // Account, balance, date
            case CUSTOMER_INFO -> 300; // Name, address, contact info, etc.
        };
    }
    
    /**
     * Simulate calculation delay based on complexity
     */
    private void simulateCalculationDelay(ExportTemplateInfo template, LocalDate startDate, 
                                        LocalDate endDate, List<String> accountIds) throws InterruptedException {
        
        // Base delay by template type (in milliseconds)
        int baseDelay = getBaseDelayForTemplateType(template.getTemplateType());
        
        // Add delay for date range complexity
        if (startDate != null && endDate != null) {
            long daysBetween = java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate);
            baseDelay += (int) Math.min(daysBetween / 10, 500); // Max 500ms additional
        }
        
        // Add delay for account filtering
        if (accountIds != null && !accountIds.isEmpty()) {
            baseDelay += accountIds.size() * 2; // 2ms per account
        }
        
        // Add random variance
        int variance = baseDelay / 4; // 25% variance
        int actualDelay = baseDelay + random.nextInt(variance * 2) - variance;
        
        // Ensure minimum delay
        actualDelay = Math.max(10, actualDelay);
        
        // Ensure maximum delay doesn't exceed timeout
        actualDelay = Math.min(actualDelay, (int) (calculationTimeoutSeconds * 1000));
        
        logger.debug("Simulating calculation delay of {}ms for template {}", actualDelay, template.getId());
        
        Thread.sleep(actualDelay);
    }
    
    /**
     * Get base calculation delay for different template types
     */
    private int getBaseDelayForTemplateType(ExportTemplateInfo.TemplateType templateType) {
        return switch (templateType) {
            case ACCOUNT_SUMMARY -> 100; // Fast calculation
            case TRANSACTION_DETAIL -> 500; // Slower due to complexity
            case BALANCE_REPORT -> 200; // Medium complexity
            case CUSTOMER_INFO -> 300; // Medium-high complexity
        };
    }
    
    /**
     * Validate calculation parameters
     */
    public void validateCalculationParameters(ExportTemplateInfo template, LocalDate startDate, 
                                            LocalDate endDate, List<String> accountIds) {
        if (template == null) {
            throw new IllegalArgumentException("Template cannot be null");
        }
        
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }
        
        if (startDate != null && startDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Start date cannot be in the future");
        }
        
        if (endDate != null && endDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("End date cannot be in the future");
        }
        
        if (accountIds != null && accountIds.size() > 1000) {
            throw new IllegalArgumentException("Cannot filter by more than 1000 accounts");
        }
    }
    
    /**
     * Check if calculation would likely timeout
     */
    public boolean wouldLikelyTimeout(ExportTemplateInfo template, LocalDate startDate, 
                                    LocalDate endDate, List<String> accountIds) {
        
        // Estimate calculation time
        int estimatedTimeMs = getBaseDelayForTemplateType(template.getTemplateType());
        
        if (startDate != null && endDate != null) {
            long daysBetween = java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate);
            if (daysBetween > 365 * 2) { // More than 2 years
                estimatedTimeMs += 2000;
            }
        }
        
        if (accountIds != null && accountIds.size() > 100) {
            estimatedTimeMs += 1000;
        }
        
        return estimatedTimeMs > (calculationTimeoutSeconds * 1000 * 0.8); // 80% of timeout
    }
    
    /**
     * Get calculation complexity score (0-100)
     */
    public int getCalculationComplexity(ExportTemplateInfo template, LocalDate startDate, 
                                      LocalDate endDate, List<String> accountIds) {
        int complexity = 0;
        
        // Base complexity by template type
        complexity += switch (template.getTemplateType()) {
            case ACCOUNT_SUMMARY -> 10;
            case TRANSACTION_DETAIL -> 40;
            case BALANCE_REPORT -> 20;
            case CUSTOMER_INFO -> 30;
        };
        
        // Add complexity for date range
        if (startDate != null && endDate != null) {
            long daysBetween = java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate);
            if (daysBetween > 365) {
                complexity += 20;
            } else if (daysBetween > 90) {
                complexity += 10;
            }
        }
        
        // Add complexity for account filtering
        if (accountIds != null) {
            if (accountIds.size() > 100) {
                complexity += 20;
            } else if (accountIds.size() > 10) {
                complexity += 10;
            }
        }
        
        return Math.min(100, complexity);
    }
}