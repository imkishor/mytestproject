package com.bank.fileupload.service;

import com.bank.fileupload.dto.*;
import com.bank.fileupload.entity.Document;
import com.bank.fileupload.enums.ContextType;
import com.bank.fileupload.enums.ProcessingStatus;
import com.bank.fileupload.enums.VerificationStatus;
import com.bank.fileupload.enums.VirusScanStatus;
import com.bank.fileupload.exception.DocumentNotFoundException;
import com.bank.fileupload.exception.FileUploadException;
import com.bank.fileupload.exception.InvalidFileTypeException;
import com.bank.fileupload.exception.VirusDetectedException;
import com.bank.fileupload.repository.DocumentRepository;
import org.apache.commons.io.FilenameUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.Principal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service class for handling file upload operations.
 * Provides context-specific file upload, validation, and processing.
 */
@Service
@Transactional
public class FileUploadService {

    private static final Logger logger = LoggerFactory.getLogger(FileUploadService.class);

    private final DocumentRepository documentRepository;
    private final FileStorageService fileStorageService;
    private final VirusScanService virusScanService;
    private final UploadConfigService uploadConfigService;
    private final AuditService auditService;

    @Autowired
    public FileUploadService(DocumentRepository documentRepository,
                           FileStorageService fileStorageService,
                           VirusScanService virusScanService,
                           UploadConfigService uploadConfigService,
                           AuditService auditService) {
        this.documentRepository = documentRepository;
        this.fileStorageService = fileStorageService;
        this.virusScanService = virusScanService;
        this.uploadConfigService = uploadConfigService;
        this.auditService = auditService;
    }

    /**
     * Upload a file for a specific context (payment or beneficiary)
     */
    public FileUploadResponse uploadFile(ContextType contextType, UUID contextId,
                                       FileUploadRequest request, Principal principal,
                                       String ipAddress) {
        logger.info("Starting file upload for context: {}, contextId: {}, user: {}",
                contextType, contextId, principal.getName());

        try {
            // Validate the upload request
            validateUploadRequest(contextType, request);

            MultipartFile file = request.getFile();
            String originalFileName = file.getOriginalFilename();
            String contentType = file.getContentType();
            long fileSize = file.getSize();

            // Create document entity
            Document document = new Document(
                generateUniqueFileName(originalFileName),
                originalFileName,
                fileSize,
                contentType,
                contextType,
                contextId,
                request.getDocumentType(),
                principal.getName()
            );

            document.setDescription(request.getDescription());
            document.setExpiryDate(request.getExpiryDate());
            document.setProcessingStatus(ProcessingStatus.UPLOADING);
            document.setVirusScanStatus(VirusScanStatus.PENDING);

            // Save document metadata to database
            document = documentRepository.save(document);

            try {
                // Store the file
                String filePath = fileStorageService.storeFile(file, contextType, document.getDocumentId());
                document.setFilePath(filePath);

                // Calculate file hash for duplicate detection
                String fileHash = fileStorageService.calculateFileHash(file);
                document.setFileHash(fileHash);

                // Update document with file storage information
                document.setProcessingStatus(ProcessingStatus.PROCESSING);
                document.setProcessingProgress(25);
                documentRepository.save(document);

                // Initiate virus scan asynchronously
                if (uploadConfigService.isVirusScanEnabled(contextType)) {
                    virusScanService.scanFileAsync(document.getDocumentId(), filePath);
                } else {
                    document.setVirusScanStatus(VirusScanStatus.CLEAN);
                    document.setProcessingStatus(ProcessingStatus.COMPLETED);
                    document.setProcessingProgress(100);
                    documentRepository.save(document);
                }

                // Log audit event
                auditService.logUploadEvent(document, principal.getName(), ipAddress);

                logger.info("File upload completed successfully for document: {}", document.getDocumentId());

                return mapToFileUploadResponse(document);

            } catch (Exception e) {
                // Clean up document record if file storage fails
                documentRepository.delete(document);
                throw new FileUploadException("Failed to store file: " + e.getMessage(), e);
            }

        } catch (Exception e) {
            logger.error("File upload failed for context: {}, contextId: {}", contextType, contextId, e);
            throw e;
        }
    }

    /**
     * Get documents for a specific context
     */
    @Transactional(readOnly = true)
    public List<DocumentInfoResponse> getDocuments(ContextType contextType, UUID contextId,
                                                  String documentType, VerificationStatus status) {
        logger.debug("Retrieving documents for context: {}, contextId: {}", contextType, contextId);

        List<Document> documents;

        if (documentType != null && status != null) {
            documents = documentRepository.findByContextTypeAndContextIdAndDocumentType(contextType, contextId, documentType)
                    .stream()
                    .filter(doc -> doc.getVerificationStatus() == status)
                    .collect(Collectors.toList());
        } else if (documentType != null) {
            documents = documentRepository.findByContextTypeAndContextIdAndDocumentType(contextType, contextId, documentType);
        } else if (status != null) {
            documents = documentRepository.findByContextTypeAndContextIdAndVerificationStatus(contextType, contextId, status);
        } else {
            documents = documentRepository.findByContextTypeAndContextId(contextType, contextId);
        }

        return documents.stream()
                .map(this::mapToDocumentInfoResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get document status by ID
     */
    @Transactional(readOnly = true)
    public DocumentStatusResponse getDocumentStatus(UUID documentId) {
        logger.debug("Retrieving status for document: {}", documentId);

        Document document = documentRepository.findByIdNotDeleted(documentId)
                .orElseThrow(() -> new DocumentNotFoundException("Document not found: " + documentId));

        List<String> messages = parseProcessingMessages(document.getProcessingMessages());

        return new DocumentStatusResponse(
                document.getDocumentId(),
                document.getProcessingStatus(),
                document.getVirusScanStatus(),
                document.getVerificationStatus(),
                document.getProcessingProgress(),
                document.getUpdatedAt(),
                messages
        );
    }

    /**
     * Download a document file
     */
    @Transactional(readOnly = true)
    public Resource downloadDocument(UUID documentId, Principal principal, String ipAddress) {
        logger.info("Downloading document: {} by user: {}", documentId, principal.getName());

        Document document = documentRepository.findByIdNotDeleted(documentId)
                .orElseThrow(() -> new DocumentNotFoundException("Document not found: " + documentId));

        // Check if virus scan is clean
        if (document.getVirusScanStatus() == VirusScanStatus.INFECTED) {
            throw new VirusDetectedException("Cannot download infected file");
        }

        if (document.getVirusScanStatus() == VirusScanStatus.PENDING) {
            throw new FileUploadException("File is still being scanned for viruses");
        }

        try {
            Path filePath = Paths.get(document.getFilePath());
            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists() && resource.isReadable()) {
                // Log audit event
                auditService.logDownloadEvent(document, principal.getName(), ipAddress);
                return resource;
            } else {
                throw new DocumentNotFoundException("File not found or not readable: " + document.getFilePath());
            }
        } catch (Exception e) {
            logger.error("Failed to download document: {}", documentId, e);
            throw new FileUploadException("Failed to download file: " + e.getMessage(), e);
        }
    }

    /**
     * Delete a document
     */
    public void deleteDocument(UUID documentId, Principal principal, String ipAddress) {
        logger.info("Deleting document: {} by user: {}", documentId, principal.getName());

        Document document = documentRepository.findByIdNotDeleted(documentId)
                .orElseThrow(() -> new DocumentNotFoundException("Document not found: " + documentId));

        // Soft delete the document
        document.markAsDeleted();
        documentRepository.save(document);

        // Delete the physical file
        try {
            fileStorageService.deleteFile(document.getFilePath());
        } catch (Exception e) {
            logger.warn("Failed to delete physical file: {}", document.getFilePath(), e);
        }

        // Log audit event
        auditService.logDeleteEvent(document, principal.getName(), ipAddress);

        logger.info("Document deleted successfully: {}", documentId);
    }

    /**
     * Validate upload request against context-specific rules
     */
    private void validateUploadRequest(ContextType contextType, FileUploadRequest request) {
        MultipartFile file = request.getFile();
        
        if (file == null || file.isEmpty()) {
            throw new FileUploadException("File is required");
        }

        UploadConfigResponse config = uploadConfigService.getUploadConfig(contextType);

        // Validate file size
        if (file.getSize() > config.getMaxFileSize()) {
            throw new FileUploadException(String.format(
                    "File size (%d bytes) exceeds maximum allowed size (%d bytes)",
                    file.getSize(), config.getMaxFileSize()));
        }

        // Validate content type
        String contentType = file.getContentType();
        if (contentType == null || !config.getAllowedMimeTypes().contains(contentType)) {
            throw new InvalidFileTypeException("Unsupported file type: " + contentType);
        }

        // Validate file extension
        String originalFileName = file.getOriginalFilename();
        if (originalFileName != null) {
            String extension = FilenameUtils.getExtension(originalFileName).toLowerCase();
            if (!config.getAllowedExtensions().contains(extension)) {
                throw new InvalidFileTypeException("Unsupported file extension: " + extension);
            }
        }

        // Validate document type
        if (!config.getAllowedDocumentTypes().contains(request.getDocumentType())) {
            throw new FileUploadException("Invalid document type for context: " + request.getDocumentType());
        }
    }

    /**
     * Generate a unique filename to prevent conflicts
     */
    private String generateUniqueFileName(String originalFileName) {
        String extension = FilenameUtils.getExtension(originalFileName);
        String baseName = FilenameUtils.getBaseName(originalFileName);
        String timestamp = String.valueOf(System.currentTimeMillis());
        String uuid = UUID.randomUUID().toString().substring(0, 8);
        
        return String.format("%s_%s_%s.%s", baseName, timestamp, uuid, extension);
    }

    /**
     * Parse processing messages from string to list
     */
    private List<String> parseProcessingMessages(String messages) {
        if (messages == null || messages.trim().isEmpty()) {
            return List.of();
        }
        return Arrays.asList(messages.split("\\n"));
    }

    /**
     * Map Document entity to FileUploadResponse DTO
     */
    private FileUploadResponse mapToFileUploadResponse(Document document) {
        return new FileUploadResponse(
                document.getDocumentId(),
                document.getOriginalFileName(),
                document.getFileSize(),
                document.getContentType(),
                document.getContextType(),
                document.getContextId(),
                document.getDocumentType(),
                document.getProcessingStatus(),
                document.getUploadedAt(),
                document.getUploadedBy(),
                document.getVirusScanStatus()
        );
    }

    /**
     * Map Document entity to DocumentInfoResponse DTO
     */
    private DocumentInfoResponse mapToDocumentInfoResponse(Document document) {
        return new DocumentInfoResponse(
                document.getDocumentId(),
                document.getOriginalFileName(),
                document.getFileSize(),
                document.getContentType(),
                document.getDocumentType(),
                document.getDescription(),
                document.getVerificationStatus(),
                document.getUploadedAt(),
                document.getUploadedBy(),
                document.getExpiryDate(),
                document.getVirusScanStatus()
        );
    }
}