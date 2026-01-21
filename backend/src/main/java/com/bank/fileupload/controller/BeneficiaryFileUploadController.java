package com.bank.fileupload.controller;

import com.bank.fileupload.dto.*;
import com.bank.fileupload.enums.ContextType;
import com.bank.fileupload.enums.VerificationStatus;
import com.bank.fileupload.service.AuditService;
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
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

/**
 * REST Controller for beneficiary-related file upload operations.
 * Handles file uploads, downloads, and management for beneficiary documents.
 */
@RestController
@RequestMapping("/uploads/beneficiary")
@Tag(name = "Beneficiary File Upload", description = "File upload operations for beneficiary documents")
public class BeneficiaryFileUploadController {

    private static final Logger logger = LoggerFactory.getLogger(BeneficiaryFileUploadController.class);

    private final FileUploadService fileUploadService;
    private final UploadConfigService uploadConfigService;
    private final AuditService auditService;

    @Autowired
    public BeneficiaryFileUploadController(FileUploadService fileUploadService,
                                         UploadConfigService uploadConfigService,
                                         AuditService auditService) {
        this.fileUploadService = fileUploadService;
        this.uploadConfigService = uploadConfigService;
        this.auditService = auditService;
    }

    @Operation(
        summary = "Upload beneficiary-related documents",
        description = "Upload documents for beneficiary verification with beneficiary-specific validation rules"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Document uploaded successfully",
                    content = @Content(schema = @Schema(implementation = FileUploadResponse.class))),
        @ApiResponse(responseCode = "400", description = "Bad request - validation errors",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Beneficiary not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "413", description = "File too large",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "415", description = "Unsupported media type",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "422", description = "Virus detected or file processing failed",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping(value = "/{beneficiaryId}/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FileUploadResponse> uploadBeneficiaryDocuments(
            @Parameter(description = "Unique identifier for the beneficiary", required = true)
            @PathVariable UUID beneficiaryId,
            @Valid @ModelAttribute FileUploadRequest request,
            Principal principal,
            HttpServletRequest httpRequest) {
        
        logger.info("Uploading beneficiary document for beneficiary: {} by user: {}", 
                beneficiaryId, principal.getName());
        
        String ipAddress = getClientIpAddress(httpRequest);
        
        try {
            FileUploadResponse response = fileUploadService.uploadFile(
                ContextType.BENEFICIARY, 
                beneficiaryId, 
                request, 
                principal, 
                ipAddress
            );
            
            logger.info("Beneficiary document uploaded successfully: {} for beneficiary: {}", 
                    response.getDocumentId(), beneficiaryId);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
            
        } catch (Exception e) {
            logger.error("Failed to upload beneficiary document for beneficiary: {}", beneficiaryId, e);
            throw e;
        }
    }

    @Operation(
        summary = "Get beneficiary documents",
        description = "Retrieve list of documents uploaded for a beneficiary"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Documents retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Beneficiary not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{beneficiaryId}/documents")
    public ResponseEntity<List<DocumentInfoResponse>> getBeneficiaryDocuments(
            @Parameter(description = "Unique identifier for the beneficiary", required = true)
            @PathVariable UUID beneficiaryId,
            @Parameter(description = "Filter by document type")
            @RequestParam(required = false) String documentType,
            @Parameter(description = "Filter by verification status")
            @RequestParam(required = false) VerificationStatus status,
            Principal principal,
            HttpServletRequest httpRequest) {
        
        logger.debug("Retrieving beneficiary documents for beneficiary: {} by user: {}", 
                beneficiaryId, principal.getName());
        
        List<DocumentInfoResponse> documents = fileUploadService.getDocuments(
            ContextType.BENEFICIARY, 
            beneficiaryId, 
            documentType, 
            status
        );
        
        logger.debug("Retrieved {} beneficiary documents for beneficiary: {}", 
                documents.size(), beneficiaryId);
        
        return ResponseEntity.ok(documents);
    }

    @Operation(
        summary = "Get beneficiary upload configuration",
        description = "Get beneficiary-specific upload configuration including file size limits, allowed formats, etc."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Configuration retrieved successfully",
                    content = @Content(schema = @Schema(implementation = UploadConfigResponse.class)))
    })
    @GetMapping("/config")
    public ResponseEntity<UploadConfigResponse> getBeneficiaryUploadConfig() {
        logger.debug("Retrieving beneficiary upload configuration");
        
        UploadConfigResponse config = uploadConfigService.getUploadConfig(ContextType.BENEFICIARY);
        
        return ResponseEntity.ok(config);
    }

    @Operation(
        summary = "Download beneficiary document",
        description = "Download a specific beneficiary document by its ID"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Document downloaded successfully"),
        @ApiResponse(responseCode = "404", description = "Document not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/documents/{documentId}/download")
    public ResponseEntity<Resource> downloadBeneficiaryDocument(
            @Parameter(description = "Unique identifier for the document", required = true)
            @PathVariable UUID documentId,
            Principal principal,
            HttpServletRequest httpRequest) {
        
        logger.info("Downloading beneficiary document: {} by user: {}", 
                documentId, principal.getName());
        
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
        summary = "Delete beneficiary document",
        description = "Delete a specific beneficiary document by its ID"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Document deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Document not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @DeleteMapping("/documents/{documentId}")
    public ResponseEntity<Void> deleteBeneficiaryDocument(
            @Parameter(description = "Unique identifier for the document", required = true)
            @PathVariable UUID documentId,
            Principal principal,
            HttpServletRequest httpRequest) {
        
        logger.info("Deleting beneficiary document: {} by user: {}", 
                documentId, principal.getName());
        
        String ipAddress = getClientIpAddress(httpRequest);
        
        fileUploadService.deleteDocument(documentId, principal, ipAddress);
        
        logger.info("Beneficiary document deleted successfully: {}", documentId);
        
        return ResponseEntity.noContent().build();
    }

    @Operation(
        summary = "Get beneficiary document processing status",
        description = "Check the processing status of an uploaded beneficiary document"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Document status retrieved successfully",
                    content = @Content(schema = @Schema(implementation = DocumentStatusResponse.class))),
        @ApiResponse(responseCode = "404", description = "Document not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/documents/{documentId}/status")
    public ResponseEntity<DocumentStatusResponse> getBeneficiaryDocumentStatus(
            @Parameter(description = "Unique identifier for the document", required = true)
            @PathVariable UUID documentId,
            Principal principal) {
        
        logger.debug("Retrieving status for beneficiary document: {} by user: {}", 
                documentId, principal.getName());
        
        DocumentStatusResponse status = fileUploadService.getDocumentStatus(documentId);
        
        return ResponseEntity.ok(status);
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