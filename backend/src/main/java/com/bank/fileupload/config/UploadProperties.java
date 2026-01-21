package com.bank.fileupload.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Configuration properties for upload settings.
 */
@Component
@ConfigurationProperties(prefix = "app.upload")
public class UploadProperties {

    private PaymentConfig payment = new PaymentConfig();
    private BeneficiaryConfig beneficiary = new BeneficiaryConfig();
    private VirusScanConfig virusScan = new VirusScanConfig();
    private FileStorageConfig fileStorage = new FileStorageConfig();

    // Getters and Setters
    public PaymentConfig getPayment() {
        return payment;
    }

    public void setPayment(PaymentConfig payment) {
        this.payment = payment;
    }

    public BeneficiaryConfig getBeneficiary() {
        return beneficiary;
    }

    public void setBeneficiary(BeneficiaryConfig beneficiary) {
        this.beneficiary = beneficiary;
    }

    public VirusScanConfig getVirusScan() {
        return virusScan;
    }

    public void setVirusScan(VirusScanConfig virusScan) {
        this.virusScan = virusScan;
    }

    public FileStorageConfig getFileStorage() {
        return fileStorage;
    }

    public void setFileStorage(FileStorageConfig fileStorage) {
        this.fileStorage = fileStorage;
    }

    /**
     * Payment upload configuration
     */
    public static class PaymentConfig {
        private String maxFileSize = "25MB";
        private List<String> allowedMimeTypes = List.of(
                "application/pdf",
                "image/jpeg",
                "image/png",
                "image/tiff",
                "application/msword",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
        );
        private List<String> allowedExtensions = List.of(
                "pdf", "jpg", "jpeg", "png", "tiff", "doc", "docx"
        );
        private List<String> allowedDocumentTypes = List.of(
                "invoice", "receipt", "authorization", "supporting_document"
        );
        private Integer retentionPeriodDays = 2555; // 7 years

        // Getters and Setters
        public String getMaxFileSize() {
            return maxFileSize;
        }

        public void setMaxFileSize(String maxFileSize) {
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

        public Integer getRetentionPeriodDays() {
            return retentionPeriodDays;
        }

        public void setRetentionPeriodDays(Integer retentionPeriodDays) {
            this.retentionPeriodDays = retentionPeriodDays;
        }
    }

    /**
     * Beneficiary upload configuration
     */
    public static class BeneficiaryConfig {
        private String maxFileSize = "10MB";
        private List<String> allowedMimeTypes = List.of(
                "application/pdf",
                "image/jpeg",
                "image/png",
                "image/tiff"
        );
        private List<String> allowedExtensions = List.of(
                "pdf", "jpg", "jpeg", "png", "tiff"
        );
        private List<String> allowedDocumentTypes = List.of(
                "identity_proof", "address_proof", "bank_statement", "tax_document", "kyc_document"
        );
        private Integer retentionPeriodDays = 1825; // 5 years

        // Getters and Setters
        public String getMaxFileSize() {
            return maxFileSize;
        }

        public void setMaxFileSize(String maxFileSize) {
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

        public Integer getRetentionPeriodDays() {
            return retentionPeriodDays;
        }

        public void setRetentionPeriodDays(Integer retentionPeriodDays) {
            this.retentionPeriodDays = retentionPeriodDays;
        }
    }

    /**
     * Virus scan configuration
     */
    public static class VirusScanConfig {
        private Boolean enabled = true;
        private Long timeout = 30000L; // 30 seconds
        private String quarantinePath = "/var/lib/fileupload/quarantine";

        // Getters and Setters
        public Boolean getEnabled() {
            return enabled;
        }

        public void setEnabled(Boolean enabled) {
            this.enabled = enabled;
        }

        public Long getTimeout() {
            return timeout;
        }

        public void setTimeout(Long timeout) {
            this.timeout = timeout;
        }

        public String getQuarantinePath() {
            return quarantinePath;
        }

        public void setQuarantinePath(String quarantinePath) {
            this.quarantinePath = quarantinePath;
        }
    }

    /**
     * File storage configuration
     */
    public static class FileStorageConfig {
        private Boolean encryptionEnabled = true;

        // Getters and Setters
        public Boolean getEncryptionEnabled() {
            return encryptionEnabled;
        }

        public void setEncryptionEnabled(Boolean encryptionEnabled) {
            this.encryptionEnabled = encryptionEnabled;
        }
    }
}