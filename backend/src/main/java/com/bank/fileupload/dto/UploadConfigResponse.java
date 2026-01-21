package com.bank.fileupload.dto;

import com.bank.fileupload.enums.ContextType;

import java.util.List;

/**
 * DTO for upload configuration responses.
 * Contains context-specific upload rules and limitations.
 */
public class UploadConfigResponse {

    private ContextType context;
    private Long maxFileSize;
    private List<String> allowedMimeTypes;
    private List<String> allowedExtensions;
    private List<String> allowedDocumentTypes;
    private Boolean virusScanEnabled;
    private Boolean encryptionEnabled;
    private Integer retentionPeriodDays;

    // Constructors
    public UploadConfigResponse() {}

    public UploadConfigResponse(ContextType context, Long maxFileSize, List<String> allowedMimeTypes,
                               List<String> allowedExtensions, List<String> allowedDocumentTypes,
                               Boolean virusScanEnabled, Boolean encryptionEnabled, Integer retentionPeriodDays) {
        this.context = context;
        this.maxFileSize = maxFileSize;
        this.allowedMimeTypes = allowedMimeTypes;
        this.allowedExtensions = allowedExtensions;
        this.allowedDocumentTypes = allowedDocumentTypes;
        this.virusScanEnabled = virusScanEnabled;
        this.encryptionEnabled = encryptionEnabled;
        this.retentionPeriodDays = retentionPeriodDays;
    }

    // Getters and Setters
    public ContextType getContext() {
        return context;
    }

    public void setContext(ContextType context) {
        this.context = context;
    }

    public Long getMaxFileSize() {
        return maxFileSize;
    }

    public void setMaxFileSize(Long maxFileSize) {
        this.maxFileSize = maxFileSize;
    }

    public List<String> getAllowedMimeTypes() {
        return allowedMimeTypes;
    }

    public void setAllowedMimeTypes(List<String> allowedMimeTypes) {
        this.allowedMimeTypes = allowedMimeTypes;
    }

    public List<String> getAllowedExtensions() {
        return allowedExtensions;
    }

    public void setAllowedExtensions(List<String> allowedExtensions) {
        this.allowedExtensions = allowedExtensions;
    }

    public List<String> getAllowedDocumentTypes() {
        return allowedDocumentTypes;
    }

    public void setAllowedDocumentTypes(List<String> allowedDocumentTypes) {
        this.allowedDocumentTypes = allowedDocumentTypes;
    }

    public Boolean getVirusScanEnabled() {
        return virusScanEnabled;
    }

    public void setVirusScanEnabled(Boolean virusScanEnabled) {
        this.virusScanEnabled = virusScanEnabled;
    }

    public Boolean getEncryptionEnabled() {
        return encryptionEnabled;
    }

    public void setEncryptionEnabled(Boolean encryptionEnabled) {
        this.encryptionEnabled = encryptionEnabled;
    }

    public Integer getRetentionPeriodDays() {
        return retentionPeriodDays;
    }

    public void setRetentionPeriodDays(Integer retentionPeriodDays) {
        this.retentionPeriodDays = retentionPeriodDays;
    }

    @Override
    public String toString() {
        return "UploadConfigResponse{" +
                "context=" + context +
                ", maxFileSize=" + maxFileSize +
                ", allowedMimeTypes=" + allowedMimeTypes +
                ", allowedExtensions=" + allowedExtensions +
                ", allowedDocumentTypes=" + allowedDocumentTypes +
                ", virusScanEnabled=" + virusScanEnabled +
                ", encryptionEnabled=" + encryptionEnabled +
                ", retentionPeriodDays=" + retentionPeriodDays +
                '}';
    }
}