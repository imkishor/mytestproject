package com.bank.fileupload.dto;

import com.bank.fileupload.enums.VerificationStatus;
import com.bank.fileupload.enums.VirusScanStatus;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for document information responses.
 * Contains detailed information about a document.
 */
public class DocumentInfoResponse {

    private UUID documentId;
    private String fileName;
    private Long fileSize;
    private String contentType;
    private String documentType;
    private String description;
    private VerificationStatus status;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
    private LocalDateTime uploadedAt;
    
    private String uploadedBy;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate expiryDate;
    
    private VirusScanStatus virusScanStatus;

    // Constructors
    public DocumentInfoResponse() {}

    public DocumentInfoResponse(UUID documentId, String fileName, Long fileSize, String contentType,
                               String documentType, String description, VerificationStatus status,
                               LocalDateTime uploadedAt, String uploadedBy, LocalDate expiryDate,
                               VirusScanStatus virusScanStatus) {
        this.documentId = documentId;
        this.fileName = fileName;
        this.fileSize = fileSize;
        this.contentType = contentType;
        this.documentType = documentType;
        this.description = description;
        this.status = status;
        this.uploadedAt = uploadedAt;
        this.uploadedBy = uploadedBy;
        this.expiryDate = expiryDate;
        this.virusScanStatus = virusScanStatus;
    }

    // Getters and Setters
    public UUID getDocumentId() {
        return documentId;
    }

    public void setDocumentId(UUID documentId) {
        this.documentId = documentId;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public String getDocumentType() {
        return documentType;
    }

    public void setDocumentType(String documentType) {
        this.documentType = documentType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public VerificationStatus getStatus() {
        return status;
    }

    public void setStatus(VerificationStatus status) {
        this.status = status;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }

    public void setUploadedAt(LocalDateTime uploadedAt) {
        this.uploadedAt = uploadedAt;
    }

    public String getUploadedBy() {
        return uploadedBy;
    }

    public void setUploadedBy(String uploadedBy) {
        this.uploadedBy = uploadedBy;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public VirusScanStatus getVirusScanStatus() {
        return virusScanStatus;
    }

    public void setVirusScanStatus(VirusScanStatus virusScanStatus) {
        this.virusScanStatus = virusScanStatus;
    }

    @Override
    public String toString() {
        return "DocumentInfoResponse{" +
                "documentId=" + documentId +
                ", fileName='" + fileName + '\'' +
                ", documentType='" + documentType + '\'' +
                ", status=" + status +
                ", uploadedAt=" + uploadedAt +
                ", uploadedBy='" + uploadedBy + '\'' +
                '}';
    }
}