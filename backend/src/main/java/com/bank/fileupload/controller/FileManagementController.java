package com.bank.fileupload.controller;

import com.bank.fileupload.dto.DocumentStatusResponse;
import com.bank.fileupload.dto.ErrorResponse;
import com.bank.fileupload.dto.UploadConfigResponse;
import com.bank.fileupload.enums.ContextType;
import com.bank.fileupload.service.FileUploadService;
import com.bank.fileupload.service.UploadConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.UUID;

/**
 * REST Controller for general file management operations.
 * Handles document downloads, status checks, and configuration retrieval.
 */
@RestController
@RequestMapping("/uploads")
@Tag(name = "File Management", description = "General file management operations")
public class FileManagementController {

    private static final Logger logger = LoggerFactory.getLogger(FileManagementController.class);

    private final FileUploadService fileUploadService;
    private final UploadConfigService uploadConfigService;

    @Autowired
    public FileManagementController(FileUploadService fileUploadService,
                                   UploadConfigService uploadConfigService) {
        this.fileUploadService = fileUploadService;
        this.uploadConfigService = uploadConfigService;
    }

    @Operation(
        summary = "Download document",
        description = "Download a specific document by its ID"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Document downloaded successfully"),
        @ApiResponse(responseCode = "404", description = "Document not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{documentId}")
    public ResponseEntity<Resource> downloadDocument(
            @Parameter(description = "Unique identifier for the document", required = true)
            @PathVariable UUID documentId,
            Principal principal,
            HttpServletRequest httpRequest) {
        
        logger.info("Downloading document: {} by user: {}", documentId, principal.getName());
        
        String ipAddress = getClientIpAddress(httpRequest);
        
        Resource resource = fileUploadService.downloadDocument(documentId, principal, ipAddress);
        
        // Determine content type
        String contentType = "application/octet-stream";
        try {
            contentType = httpRequest.getServletContext().getMimeType(resource.getFile().getAbsolutePath());
        } catch (Exception e) {
            logger.debug("Could not determine file type for document: {}", documentId);
        }
        
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, 
                        "attachment; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }

    @Operation(
        summary = "Delete document",
        description = "Delete a specific document by its ID"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Document deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Document not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @DeleteMapping("/{documentId}")
    public ResponseEntity<Void> deleteDocument(
            @Parameter(description = "Unique identifier for the document", required = true)
            @PathVariable UUID documentId,
            Principal principal,
            HttpServletRequest httpRequest) {
        
        logger.info("Deleting document: {} by user: {}", documentId, principal.getName());
        
        String ipAddress = getClientIpAddress(httpRequest);
        
        fileUploadService.deleteDocument(documentId, principal, ipAddress);
        
        logger.info("Document deleted successfully: {}", documentId);
        
        return ResponseEntity.noContent().build();
    }

    @Operation(
        summary = "Get document processing status",
        description = "Check the processing status of an uploaded document"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Document status retrieved successfully",
                    content = @Content(schema = @Schema(implementation = DocumentStatusResponse.class))),
        @ApiResponse(responseCode = "404", description = "Document not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{documentId}/status")
    public ResponseEntity<DocumentStatusResponse> getDocumentStatus(
            @Parameter(description = "Unique identifier for the document", required = true)
            @PathVariable UUID documentId,
            Principal principal) {
        
        logger.debug("Retrieving status for document: {} by user: {}", 
                documentId, principal.getName());
        
        DocumentStatusResponse status = fileUploadService.getDocumentStatus(documentId);
        
        return ResponseEntity.ok(status);
    }

    @Operation(
        summary = "Get upload configuration",
        description = "Get context-specific upload configuration including file size limits, allowed formats, etc."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Configuration retrieved successfully",
                    content = @Content(schema = @Schema(implementation = UploadConfigResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid context",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/config/{context}")
    public ResponseEntity<UploadConfigResponse> getUploadConfig(
            @Parameter(description = "Upload context (payment or beneficiary)", required = true)
            @PathVariable String context) {
        
        logger.debug("Retrieving upload configuration for context: {}", context);
        
        try {
            ContextType contextType = ContextType.valueOf(context.toUpperCase());
            UploadConfigResponse config = uploadConfigService.getUploadConfig(contextType);
            
            return ResponseEntity.ok(config);
            
        } catch (IllegalArgumentException e) {
            logger.warn("Invalid context type requested: {}", context);
            throw new IllegalArgumentException("Invalid context type: " + context);
        }
    }

    /**
     * Extract client IP address from HTTP request
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty() && !"unknown".equalsIgnoreCase(xForwardedFor)) {
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty() && !"unknown".equalsIgnoreCase(xRealIp)) {
            return xRealIp;
        }
        
        return request.getRemoteAddr();
    }
}