package com.bank.fileupload.dto;

import com.bank.fileupload.enums.ContextType;
import com.bank.fileupload.enums.ProcessingStatus;
import com.bank.fileupload.enums.VirusScanStatus;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for file upload responses.
 * Contains information about the uploaded document.
 */
public class FileUploadResponse {

    private UUID documentId;
    private String fileName;
    private Long fileSize;
    private String contentType;
    private ContextType contextType;
    private UUID contextId;
    private String documentType;
    private ProcessingStatus status;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
    private LocalDateTime uploadedAt;
    
    private String uploadedBy;
    private VirusScanStatus virusScanStatus;

    // Constructors
    public FileUploadResponse() {}

    public FileUploadResponse(UUID documentId, String fileName, Long fileSize, String contentType,
                             ContextType contextType, UUID contextId, String documentType,
                             ProcessingStatus status, LocalDateTime uploadedAt, String uploadedBy,
                             VirusScanStatus virusScanStatus) {
        this.documentId = documentId;
        this.fileName = fileName;
        this.fileSize = fileSize;
        this.contentType = contentType;
        this.contextType = contextType;
        this.contextId = contextId;
        this.documentType = documentType;
        this.status = status;
        this.uploadedAt = uploadedAt;
        this.uploadedBy = uploadedBy;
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

    public ContextType getContextType() {
        return contextType;
    }

    public void setContextType(ContextType contextType) {
        this.contextType = contextType;
    }

    public UUID getContextId() {
        return contextId;
    }

    public void setContextId(UUID contextId) {
        this.contextId = contextId;
    }

    public String getDocumentType() {
        return documentType;
    }

    public void setDocumentType(String documentType) {
        this.documentType = documentType;
    }

    public ProcessingStatus getStatus() {
        return status;
    }

    public void setStatus(ProcessingStatus status) {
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

    public VirusScanStatus getVirusScanStatus() {
        return virusScanStatus;
    }

    public void setVirusScanStatus(VirusScanStatus virusScanStatus) {
        this.virusScanStatus = virusScanStatus;
    }

    @Override
    public String toString() {
        return "FileUploadResponse{" +
                "documentId=" + documentId +
                ", fileName='" + fileName + '\'' +
                ", fileSize=" + fileSize +
                ", contextType=" + contextType +
                ", contextId=" + contextId +
                ", documentType='" + documentType + '\'' +
                ", status=" + status +
                ", uploadedAt=" + uploadedAt +
                ", uploadedBy='" + uploadedBy + '\'' +
                '}';
    }
}