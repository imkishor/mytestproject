package com.bank.fileupload.dto;

import com.bank.fileupload.enums.ProcessingStatus;
import com.bank.fileupload.enums.VerificationStatus;
import com.bank.fileupload.enums.VirusScanStatus;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * DTO for document status responses.
 * Contains processing and verification status information.
 */
public class DocumentStatusResponse {

    private UUID documentId;
    private ProcessingStatus processingStatus;
    private VirusScanStatus virusScanStatus;
    private VerificationStatus verificationStatus;
    private Integer processingProgress;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
    private LocalDateTime lastUpdated;
    
    private List<String> messages;

    // Constructors
    public DocumentStatusResponse() {}

    public DocumentStatusResponse(UUID documentId, ProcessingStatus processingStatus,
                                 VirusScanStatus virusScanStatus, VerificationStatus verificationStatus,
                                 Integer processingProgress, LocalDateTime lastUpdated, List<String> messages) {
        this.documentId = documentId;
        this.processingStatus = processingStatus;
        this.virusScanStatus = virusScanStatus;
        this.verificationStatus = verificationStatus;
        this.processingProgress = processingProgress;
        this.lastUpdated = lastUpdated;
        this.messages = messages;
    }

    // Getters and Setters
    public UUID getDocumentId() {
        return documentId;
    }

    public void setDocumentId(UUID documentId) {
        this.documentId = documentId;
    }

    public ProcessingStatus getProcessingStatus() {
        return processingStatus;
    }

    public void setProcessingStatus(ProcessingStatus processingStatus) {
        this.processingStatus = processingStatus;
    }

    public VirusScanStatus getVirusScanStatus() {
        return virusScanStatus;
    }

    public void setVirusScanStatus(VirusScanStatus virusScanStatus) {
        this.virusScanStatus = virusScanStatus;
    }

    public VerificationStatus getVerificationStatus() {
        return verificationStatus;
    }

    public void setVerificationStatus(VerificationStatus verificationStatus) {
        this.verificationStatus = verificationStatus;
    }

    public Integer getProcessingProgress() {
        return processingProgress;
    }

    public void setProcessingProgress(Integer processingProgress) {
        this.processingProgress = processingProgress;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public List<String> getMessages() {
        return messages;
    }

    public void setMessages(List<String> messages) {
        this.messages = messages;
    }

    @Override
    public String toString() {
        return "DocumentStatusResponse{" +
                "documentId=" + documentId +
                ", processingStatus=" + processingStatus +
                ", virusScanStatus=" + virusScanStatus +
                ", verificationStatus=" + verificationStatus +
                ", processingProgress=" + processingProgress +
                ", lastUpdated=" + lastUpdated +
                '}';
    }
}