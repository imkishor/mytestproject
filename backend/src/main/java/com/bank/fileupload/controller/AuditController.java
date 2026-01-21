package com.bank.fileupload.controller;

import com.bank.fileupload.dto.AuditLogResponse;
import com.bank.fileupload.dto.ErrorResponse;
import com.bank.fileupload.entity.AuditLog;
import com.bank.fileupload.enums.AuditAction;
import com.bank.fileupload.enums.ContextType;
import com.bank.fileupload.service.AuditService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * REST Controller for audit operations.
 * Handles audit log retrieval and analysis for compliance and monitoring.
 */
@RestController
@RequestMapping("/uploads/audit")
@Tag(name = "Audit", description = "Audit and logging endpoints")
public class AuditController {

    private static final Logger logger = LoggerFactory.getLogger(AuditController.class);

    private final AuditService auditService;

    @Autowired
    public AuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    @Operation(
        summary = "Get upload audit logs",
        description = "Retrieve audit logs for file upload activities"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Audit logs retrieved successfully"),
        @ApiResponse(responseCode = "403", description = "Access denied - insufficient audit permissions",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('AUDITOR')")
    public ResponseEntity<Page<AuditLog>> getUploadAuditLogs(
            @Parameter(description = "Filter by context type")
            @RequestParam(required = false) ContextType contextType,
            @Parameter(description = "Filter by context ID")
            @RequestParam(required = false) UUID contextId,
            @Parameter(description = "Filter by user ID")
            @RequestParam(required = false) String userId,
            @Parameter(description = "Filter by action type")
            @RequestParam(required = false) AuditAction action,
            @Parameter(description = "Start date for filtering")
            @RequestParam(required = false) 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @Parameter(description = "End date for filtering")
            @RequestParam(required = false) 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @Parameter(description = "Page number for pagination")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size for pagination")
            @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Sort field")
            @RequestParam(defaultValue = "timestamp") String sortBy,
            @Parameter(description = "Sort direction")
            @RequestParam(defaultValue = "desc") String sortDir,
            Principal principal) {
        
        logger.info("Retrieving audit logs by user: {} with filters - contextType: {}, contextId: {}, userId: {}", 
                principal.getName(), contextType, contextId, userId);
        
        // Validate page parameters
        if (page < 0) page = 0;
        if (size < 1 || size > 100) size = 20;
        
        // Create sort object
        Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<AuditLog> auditLogs = auditService.getAuditLogs(
                contextType, contextId, userId, action, startDate, endDate, pageable
        );
        
        logger.debug("Retrieved {} audit log entries", auditLogs.getTotalElements());
        
        return ResponseEntity.ok(auditLogs);
    }

    @Operation(
        summary = "Get audit logs for a specific document",
        description = "Retrieve all audit logs related to a specific document"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Document audit logs retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Document not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/document/{documentId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AUDITOR') or @documentSecurityService.canAccessDocument(#documentId, authentication.name)")
    public ResponseEntity<AuditLogResponse> getDocumentAuditLogs(
            @Parameter(description = "Unique identifier for the document", required = true)
            @PathVariable UUID documentId,
            @Parameter(description = "Page number for pagination")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size for pagination")
            @RequestParam(defaultValue = "20") int size,
            Principal principal) {
        
        logger.info("Retrieving audit logs for document: {} by user: {}", 
                documentId, principal.getName());
        
        // Validate page parameters
        if (page < 0) page = 0;
        if (size < 1 || size > 100) size = 20;
        
        Pageable pageable = PageRequest.of(page, size);
        
        AuditLogResponse auditLogs = auditService.getDocumentAuditLogs(documentId, pageable);
        
        logger.debug("Retrieved {} audit log entries for document: {}", 
                auditLogs.getContent().size(), documentId);
        
        return ResponseEntity.ok(auditLogs);
    }

    @Operation(
        summary = "Get audit statistics",
        description = "Retrieve audit statistics for monitoring and reporting"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Audit statistics retrieved successfully"),
        @ApiResponse(responseCode = "403", description = "Access denied - insufficient permissions",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN') or hasRole('AUDITOR')")
    public ResponseEntity<Map<String, Object>> getAuditStatistics(
            @Parameter(description = "Start date for statistics")
            @RequestParam(required = false) 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @Parameter(description = "End date for statistics")
            @RequestParam(required = false) 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            Principal principal) {
        
        logger.info("Retrieving audit statistics by user: {} from {} to {}", 
                principal.getName(), startDate, endDate);
        
        // Default to last 30 days if no dates provided
        if (startDate == null) {
            startDate = LocalDateTime.now().minusDays(30);
        }
        if (endDate == null) {
            endDate = LocalDateTime.now();
        }
        
        Map<String, Object> statistics = auditService.getAuditStatistics(startDate, endDate);
        
        logger.debug("Retrieved audit statistics for period {} to {}", startDate, endDate);
        
        return ResponseEntity.ok(statistics);
    }

    @Operation(
        summary = "Check for suspicious activity",
        description = "Check if there's suspicious activity from a specific IP address"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Suspicious activity check completed"),
        @ApiResponse(responseCode = "403", description = "Access denied - insufficient permissions",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/suspicious-activity")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SECURITY')")
    public ResponseEntity<Map<String, Object>> checkSuspiciousActivity(
            @Parameter(description = "IP address to check")
            @RequestParam String ipAddress,
            @Parameter(description = "Time window in hours")
            @RequestParam(defaultValue = "24") int timeWindowHours,
            @Parameter(description = "Threshold for suspicious activity")
            @RequestParam(defaultValue = "10") int threshold,
            Principal principal) {
        
        logger.info("Checking suspicious activity for IP: {} by user: {}", 
                ipAddress, principal.getName());
        
        boolean isSuspicious = auditService.isSuspiciousActivity(ipAddress, timeWindowHours, threshold);
        
        Map<String, Object> result = Map.of(
                "ipAddress", ipAddress,
                "isSuspicious", isSuspicious,
                "timeWindowHours", timeWindowHours,
                "threshold", threshold,
                "checkedAt", LocalDateTime.now()
        );
        
        if (isSuspicious) {
            logger.warn("Suspicious activity detected for IP: {}", ipAddress);
        }
        
        return ResponseEntity.ok(result);
    }

    @Operation(
        summary = "Clean up old audit logs",
        description = "Remove audit logs older than specified date (admin only)"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Audit logs cleaned up successfully"),
        @ApiResponse(responseCode = "403", description = "Access denied - admin only",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @DeleteMapping("/cleanup")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> cleanupOldAuditLogs(
            @Parameter(description = "Delete logs older than this date", required = true)
            @RequestParam 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime beforeDate,
            Principal principal) {
        
        logger.warn("Cleaning up audit logs older than {} by admin user: {}", 
                beforeDate, principal.getName());
        
        int deletedCount = auditService.cleanupOldAuditLogs(beforeDate);
        
        Map<String, Object> result = Map.of(
                "deletedCount", deletedCount,
                "beforeDate", beforeDate,
                "cleanedUpAt", LocalDateTime.now(),
                "cleanedUpBy", principal.getName()
        );
        
        logger.warn("Cleaned up {} audit log entries older than {}", deletedCount, beforeDate);
        
        return ResponseEntity.ok(result);
    }
}