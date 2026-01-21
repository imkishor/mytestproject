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
 * REST Controller for payment-related file upload operations.
 * Handles file uploads, downloads, and management for payment documents.
 */
@RestController
@RequestMapping("/uploads/payment")
@Tag(name = "Payment File Upload", description = "File upload operations for payment documents")
public class PaymentFileUploadController {

    private static final Logger logger = LoggerFactory.getLogger(PaymentFileUploadController.class);

    private final FileUploadService fileUploadService;
    private final UploadConfigService uploadConfigService;
    private final AuditService auditService;

    @Autowired
    public PaymentFileUploadController(FileUploadService fileUploadService,
                                     UploadConfigService uploadConfigService,
                                     AuditService auditService) {
        this.fileUploadService = fileUploadService;
        this.uploadConfigService = uploadConfigService;
        this.auditService = auditService;
    }

    @Operation(
        summary = "Upload payment-related documents",
        description = "Upload documents for payment processing with payment-specific validation rules"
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
        @ApiResponse(responseCode = "404", description = "Payment not found",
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
    @PostMapping(value = "/{paymentId}/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FileUploadResponse> uploadPaymentDocuments(
            @Parameter(description = "Unique identifier for the payment", required = true)
            @PathVariable UUID paymentId,
            @Valid @ModelAttribute FileUploadRequest request,
            Principal principal,
            HttpServletRequest httpRequest) {
        
        logger.info("Uploading payment document for payment: {} by user: {}", 
                paymentId, principal.getName());
        
        String ipAddress = getClientIpAddress(httpRequest);
        
        try {
            FileUploadResponse response = fileUploadService.uploadFile(
                ContextType.PAYMENT, 
                paymentId, 
                request, 
                principal, 
                ipAddress
            );
            
            logger.info("Payment document uploaded successfully: {} for payment: {}", 
                    response.getDocumentId(), paymentId);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
            
        } catch (Exception e) {
            logger.error("Failed to upload payment document for payment: {}", paymentId, e);
            throw e;
        }
    }

    @Operation(
        summary = "Get payment documents",
        description = "Retrieve list of documents uploaded for a payment"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Documents retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Payment not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{paymentId}/documents")
    public ResponseEntity<List<DocumentInfoResponse>> getPaymentDocuments(
            @Parameter(description = "Unique identifier for the payment", required = true)
            @PathVariable UUID paymentId,
            @Parameter(description = "Filter by document type")
            @RequestParam(required = false) String documentType,
            @Parameter(description = "Filter by verification status")
            @RequestParam(required = false) VerificationStatus status,
            Principal principal,
            HttpServletRequest httpRequest) {
        
        logger.debug("Retrieving payment documents for payment: {} by user: {}", 
                paymentId, principal.getName());
        
        List<DocumentInfoResponse> documents = fileUploadService.getDocuments(
            ContextType.PAYMENT, 
            paymentId, 
            documentType, 
            status
        );
        
        logger.debug("Retrieved {} payment documents for payment: {}", 
                documents.size(), paymentId);
        
        return ResponseEntity.ok(documents);
    }

    @Operation(
        summary = "Get payment upload configuration",
        description = "Get payment-specific upload configuration including file size limits, allowed formats, etc."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Configuration retrieved successfully",
                    content = @Content(schema = @Schema(implementation = UploadConfigResponse.class)))
    })
    @GetMapping("/config")
    public ResponseEntity<UploadConfigResponse> getPaymentUploadConfig() {
        logger.debug("Retrieving payment upload configuration");
        
        UploadConfigResponse config = uploadConfigService.getUploadConfig(ContextType.PAYMENT);
        
        return ResponseEntity.ok(config);
    }

    @Operation(
        summary = "Download payment document",
        description = "Download a specific payment document by its ID"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Document downloaded successfully"),
        @ApiResponse(responseCode = "404", description = "Document not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/documents/{documentId}/download")
    public ResponseEntity<Resource> downloadPaymentDocument(
            @Parameter(description = "Unique identifier for the document", required = true)
            @PathVariable UUID documentId,
            Principal principal,
            HttpServletRequest httpRequest) {
        
        logger.info("Downloading payment document: {} by user: {}", 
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
        summary = "Delete payment document",
        description = "Delete a specific payment document by its ID"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Document deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Document not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @DeleteMapping("/documents/{documentId}")
    public ResponseEntity<Void> deletePaymentDocument(
            @Parameter(description = "Unique identifier for the document", required = true)
            @PathVariable UUID documentId,
            Principal principal,
            HttpServletRequest httpRequest) {
        
        logger.info("Deleting payment document: {} by user: {}", 
                documentId, principal.getName());
        
        String ipAddress = getClientIpAddress(httpRequest);
        
        fileUploadService.deleteDocument(documentId, principal, ipAddress);
        
        logger.info("Payment document deleted successfully: {}", documentId);
        
        return ResponseEntity.noContent().build();
    }

    @Operation(
        summary = "Get payment document processing status",
        description = "Check the processing status of an uploaded payment document"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Document status retrieved successfully",
                    content = @Content(schema = @Schema(implementation = DocumentStatusResponse.class))),
        @ApiResponse(responseCode = "404", description = "Document not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/documents/{documentId}/status")
    public ResponseEntity<DocumentStatusResponse> getPaymentDocumentStatus(
            @Parameter(description = "Unique identifier for the document", required = true)
            @PathVariable UUID documentId,
            Principal principal) {
        
        logger.debug("Retrieving status for payment document: {} by user: {}", 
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