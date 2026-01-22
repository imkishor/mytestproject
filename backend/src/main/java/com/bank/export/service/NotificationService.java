package com.bank.export.service;

import com.bank.export.entity.ExportOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Service for sending notifications about export operations.
 * This is a mock implementation that logs notifications instead of sending emails.
 */
@Service
public class NotificationService {
    
    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);
    
    /**
     * Send export completion notification
     */
    public void sendExportCompletionNotification(ExportOperation operation) {
        logger.info("NOTIFICATION: Export completed for operation {} - Download URL: {}", 
                   operation.getOperationId(), operation.getDownloadUrl());
        
        // In a real implementation, this would send an email notification
        String subject = "Export Completed - " + operation.getTemplate().getName();
        String message = buildCompletionMessage(operation);
        
        sendEmail(operation.getNotificationEmail(), subject, message);
    }
    
    /**
     * Send export failure notification
     */
    public void sendExportFailureNotification(ExportOperation operation) {
        logger.error("NOTIFICATION: Export failed for operation {} - Error: {}", 
                    operation.getOperationId(), operation.getErrorMessage());
        
        // In a real implementation, this would send an email notification
        String subject = "Export Failed - " + operation.getTemplate().getName();
        String message = buildFailureMessage(operation);
        
        sendEmail(operation.getNotificationEmail(), subject, message);
    }
    
    /**
     * Send export cancellation notification
     */
    public void sendExportCancellationNotification(ExportOperation operation) {
        logger.info("NOTIFICATION: Export cancelled for operation {}", operation.getOperationId());
        
        String subject = "Export Cancelled - " + operation.getTemplate().getName();
        String message = buildCancellationMessage(operation);
        
        sendEmail(operation.getNotificationEmail(), subject, message);
    }
    
    /**
     * Mock email sending implementation
     */
    private void sendEmail(String to, String subject, String message) {
        logger.info("EMAIL NOTIFICATION:\nTo: {}\nSubject: {}\nMessage: {}", to, subject, message);
        
        // In a real implementation, this would integrate with an email service like:
        // - SendGrid
        // - Amazon SES
        // - SMTP server
        // - Internal notification system
    }
    
    /**
     * Build completion notification message
     */
    private String buildCompletionMessage(ExportOperation operation) {
        StringBuilder message = new StringBuilder();
        message.append("Your export operation has completed successfully.\n\n");
        message.append("Operation Details:\n");
        message.append("- Operation ID: ").append(operation.getOperationId()).append("\n");
        message.append("- Template: ").append(operation.getTemplate().getName()).append("\n");
        message.append("- Format: ").append(operation.getFormat()).append("\n");
        message.append("- Rows Processed: ").append(operation.getProcessedRows()).append("\n");
        message.append("- File Size: ").append(formatFileSize(operation.getFileSize())).append("\n");
        message.append("- Completed At: ").append(operation.getCompletedAt()).append("\n\n");
        message.append("Download your file at: ").append(operation.getDownloadUrl()).append("\n\n");
        message.append("Note: The download link will expire in 24 hours.\n");
        
        return message.toString();
    }
    
    /**
     * Build failure notification message
     */
    private String buildFailureMessage(ExportOperation operation) {
        StringBuilder message = new StringBuilder();
        message.append("Your export operation has failed.\n\n");
        message.append("Operation Details:\n");
        message.append("- Operation ID: ").append(operation.getOperationId()).append("\n");
        message.append("- Template: ").append(operation.getTemplate().getName()).append("\n");
        message.append("- Format: ").append(operation.getFormat()).append("\n");
        message.append("- Failed At: ").append(operation.getCompletedAt()).append("\n");
        message.append("- Error: ").append(operation.getErrorMessage()).append("\n\n");
        message.append("Please try again or contact support if the issue persists.\n");
        
        return message.toString();
    }
    
    /**
     * Build cancellation notification message
     */
    private String buildCancellationMessage(ExportOperation operation) {
        StringBuilder message = new StringBuilder();
        message.append("Your export operation has been cancelled.\n\n");
        message.append("Operation Details:\n");
        message.append("- Operation ID: ").append(operation.getOperationId()).append("\n");
        message.append("- Template: ").append(operation.getTemplate().getName()).append("\n");
        message.append("- Format: ").append(operation.getFormat()).append("\n");
        message.append("- Cancelled At: ").append(operation.getCompletedAt()).append("\n\n");
        message.append("You can start a new export operation at any time.\n");
        
        return message.toString();
    }
    
    /**
     * Format file size for display
     */
    private String formatFileSize(Long sizeBytes) {
        if (sizeBytes == null || sizeBytes == 0) {
            return "0 B";
        }
        
        String[] units = {"B", "KB", "MB", "GB", "TB"};
        int unitIndex = 0;
        double size = sizeBytes.doubleValue();
        
        while (size >= 1024 && unitIndex < units.length - 1) {
            size /= 1024;
            unitIndex++;
        }
        
        return String.format("%.1f %s", size, units[unitIndex]);
    }
}