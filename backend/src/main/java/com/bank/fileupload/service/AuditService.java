package com.bank.fileupload.service;

import com.bank.fileupload.dto.AuditLogResponse;
import com.bank.fileupload.entity.AuditLog;
import com.bank.fileupload.entity.Document;
import com.bank.fileupload.enums.AuditAction;
import com.bank.fileupload.enums.ContextType;
import com.bank.fileupload.repository.AuditLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Service for handling audit logging operations.
 * Provides comprehensive audit trail for all file upload activities.
 */
@Service
@Transactional
public class AuditService {

    private static final Logger logger = LoggerFactory.getLogger(AuditService.class);

    private final AuditLogRepository auditLogRepository;

    @Autowired
    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    /**
     * Log file upload event
     */
    @Async
    public void logUploadEvent(Document document, String userId, String ipAddress) {
        logger.debug("Logging upload event for document: {}", document.getDocumentId());
        
        Map<String, Object> details = new HashMap<>();
        details.put("fileName", document.getOriginalFileName());
        details.put("fileSize", document.getFileSize());
        details.put("contentType", document.getContentType());
        details.put("documentType", document.getDocumentType());
        
        AuditLog auditLog = new AuditLog(
                document.getDocumentId(),
                document.getContextType(),
                document.getContextId(),
                AuditAction.UPLOAD,
                userId,
                ipAddress
        );
        
        auditLog.setDetails(details);
        auditLog.setResult("File uploaded successfully");
        auditLog.setSuccess(true);
        
        auditLogRepository.save(auditLog);
        
        logger.info("Upload event logged for document: {} by user: {}", 
                document.getDocumentId(), userId);
    }

    /**
     * Log file download event
     */
    @Async
    public void logDownloadEvent(Document document, String userId, String ipAddress) {
        logger.debug("Logging download event for document: {}", document.getDocumentId());
        
        Map<String, Object> details = new HashMap<>();
        details.put("fileName", document.getOriginalFileName());
        details.put("fileSize", document.getFileSize());
        
        AuditLog auditLog = new AuditLog(
                document.getDocumentId(),
                document.getContextType(),
                document.getContextId(),
                AuditAction.DOWNLOAD,
                userId,
                ipAddress
        );
        
        auditLog.setDetails(details);
        auditLog.setResult("File downloaded successfully");
        auditLog.setSuccess(true);
        
        auditLogRepository.save(auditLog);
        
        logger.info("Download event logged for document: {} by user: {}", 
                document.getDocumentId(), userId);
    }

    /**
     * Log file deletion event
     */
    @Async
    public void logDeleteEvent(Document document, String userId, String ipAddress) {
        logger.debug("Logging delete event for document: {}", document.getDocumentId());
        
        Map<String, Object> details = new HashMap<>();
        details.put("fileName", document.getOriginalFileName());
        details.put("fileSize", document.getFileSize());
        details.put("documentType", document.getDocumentType());
        
        AuditLog auditLog = new AuditLog(
                document.getDocumentId(),
                document.getContextType(),
                document.getContextId(),
                AuditAction.DELETE,
                userId,
                ipAddress
        );
        
        auditLog.setDetails(details);
        auditLog.setResult("File deleted successfully");
        auditLog.setSuccess(true);
        
        auditLogRepository.save(auditLog);
        
        logger.info("Delete event logged for document: {} by user: {}", 
                document.getDocumentId(), userId);
    }

    /**
     * Log document view event
     */
    @Async
    public void logViewEvent(Document document, String userId, String ipAddress) {
        logger.debug("Logging view event for document: {}", document.getDocumentId());
        
        Map<String, Object> details = new HashMap<>();
        details.put("fileName", document.getOriginalFileName());
        details.put("documentType", document.getDocumentType());
        
        AuditLog auditLog = new AuditLog(
                document.getDocumentId(),
                document.getContextType(),
                document.getContextId(),
                AuditAction.VIEW,
                userId,
                ipAddress
        );
        
        auditLog.setDetails(details);
        auditLog.setResult("Document viewed successfully");
        auditLog.setSuccess(true);
        
        auditLogRepository.save(auditLog);
        
        logger.debug("View event logged for document: {} by user: {}", 
                document.getDocumentId(), userId);
    }

    /**
     * Log document approval event
     */
    @Async
    public void logApprovalEvent(Document document, String userId, String ipAddress, String reason) {
        logger.debug("Logging approval event for document: {}", document.getDocumentId());
        
        Map<String, Object> details = new HashMap<>();
        details.put("fileName", document.getOriginalFileName());
        details.put("documentType", document.getDocumentType());
        details.put("reason", reason);
        
        AuditLog auditLog = new AuditLog(
                document.getDocumentId(),
                document.getContextType(),
                document.getContextId(),
                AuditAction.APPROVE,
                userId,
                ipAddress
        );
        
        auditLog.setDetails(details);
        auditLog.setResult("Document approved");
        auditLog.setSuccess(true);
        
        auditLogRepository.save(auditLog);
        
        logger.info("Approval event logged for document: {} by user: {}", 
                document.getDocumentId(), userId);
    }

    /**
     * Log document rejection event
     */
    @Async
    public void logRejectionEvent(Document document, String userId, String ipAddress, String reason) {
        logger.debug("Logging rejection event for document: {}", document.getDocumentId());
        
        Map<String, Object> details = new HashMap<>();
        details.put("fileName", document.getOriginalFileName());
        details.put("documentType", document.getDocumentType());
        details.put("reason", reason);
        
        AuditLog auditLog = new AuditLog(
                document.getDocumentId(),
                document.getContextType(),
                document.getContextId(),
                AuditAction.REJECT,
                userId,
                ipAddress
        );
        
        auditLog.setDetails(details);
        auditLog.setResult("Document rejected");
        auditLog.setSuccess(true);
        
        auditLogRepository.save(auditLog);
        
        logger.info("Rejection event logged for document: {} by user: {}", 
                document.getDocumentId(), userId);
    }

    /**
     * Log failed operation
     */
    @Async
    public void logFailedOperation(ContextType contextType, UUID contextId, AuditAction action,
                                 String userId, String ipAddress, String errorMessage, 
                                 Map<String, Object> additionalDetails) {
        logger.debug("Logging failed operation: {} for context: {}", action, contextType);
        
        AuditLog auditLog = new AuditLog(
                contextType,
                contextId,
                action,
                userId,
                ipAddress
        );
        
        auditLog.setDetails(additionalDetails);
        auditLog.setErrorMessage(errorMessage);
        auditLog.setSuccess(false);
        
        auditLogRepository.save(auditLog);
        
        logger.warn("Failed operation logged: {} for context: {} by user: {}", 
                action, contextType, userId);
    }

    /**
     * Get audit logs with filters
     */
    @Transactional(readOnly = true)
    public Page<AuditLog> getAuditLogs(ContextType contextType, UUID contextId, String userId,
                                     AuditAction action, LocalDateTime startDate, 
                                     LocalDateTime endDate, Pageable pageable) {
        logger.debug("Retrieving audit logs with filters");
        
        return auditLogRepository.findWithFilters(
                contextType, contextId, userId, action, startDate, endDate, pageable
        );
    }

    /**
     * Get audit logs for a specific document
     */
    @Transactional(readOnly = true)
    public AuditLogResponse getDocumentAuditLogs(UUID documentId, Pageable pageable) {
        logger.debug("Retrieving audit logs for document: {}", documentId);
        
        // For simplicity, we'll return all logs for the document
        // In a real implementation, you might want to add pagination
        var auditLogs = auditLogRepository.findByDocumentId(documentId);
        
        // Convert to response format
        // This is a simplified implementation - you would typically use a proper mapper
        return new AuditLogResponse(auditLogs, pageable.getPageNumber(), auditLogs.size());
    }

    /**
     * Get audit statistics for monitoring
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getAuditStatistics(LocalDateTime startDate, LocalDateTime endDate) {
        logger.debug("Retrieving audit statistics from {} to {}", startDate, endDate);
        
        Map<String, Object> statistics = new HashMap<>();
        
        // Get action statistics
        var actionStats = auditLogRepository.getAuditStatistics(startDate, endDate);
        Map<String, Long> actionCounts = new HashMap<>();
        for (Object[] stat : actionStats) {
            actionCounts.put(stat[0].toString(), (Long) stat[1]);
        }
        statistics.put("actionCounts", actionCounts);
        
        // Get failed operations
        Page<AuditLog> failedOps = auditLogRepository.findFailedOperations(
                Pageable.ofSize(100)
        );
        statistics.put("failedOperationsCount", failedOps.getTotalElements());
        
        // Get suspicious activity
        var suspiciousActivity = auditLogRepository.findSuspiciousActivity(
                startDate, 10 // threshold for suspicious activity
        );
        statistics.put("suspiciousActivityCount", suspiciousActivity.size());
        
        return statistics;
    }

    /**
     * Clean up old audit logs (for maintenance)
     */
    @Transactional
    public int cleanupOldAuditLogs(LocalDateTime beforeDate) {
        logger.info("Cleaning up audit logs older than: {}", beforeDate);
        
        int deletedCount = auditLogRepository.deleteOldAuditLogs(beforeDate);
        
        logger.info("Cleaned up {} old audit log entries", deletedCount);
        return deletedCount;
    }

    /**
     * Check for suspicious activity from an IP address
     */
    @Transactional(readOnly = true)
    public boolean isSuspiciousActivity(String ipAddress, int timeWindowHours, int threshold) {
        LocalDateTime since = LocalDateTime.now().minusHours(timeWindowHours);
        
        var recentLogs = auditLogRepository.findRecentByIpAddress(ipAddress, since);
        
        long failedAttempts = recentLogs.stream()
                .filter(log -> !log.getSuccess())
                .count();
        
        return failedAttempts >= threshold;
    }
}