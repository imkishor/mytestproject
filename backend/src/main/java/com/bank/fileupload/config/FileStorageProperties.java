package com.bank.fileupload.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configuration properties for file storage.
 */
@Component
@ConfigurationProperties(prefix = "app.file-storage")
public class FileStorageProperties {

    private String basePath = "/var/lib/fileupload";
    private String paymentPath = "payments";
    private String beneficiaryPath = "beneficiaries";
    private String tempPath = "temp";
    private Boolean encryptionEnabled = true;
    private String encryptionAlgorithm = "AES/GCM/NoPadding";

    // Getters and Setters
    public String getBasePath() {
        return basePath;
    }

    public void setBasePath(String basePath) {
        this.basePath = basePath;
    }

    public String getPaymentPath() {
        return paymentPath;
    }

    public void setPaymentPath(String paymentPath) {
        this.paymentPath = paymentPath;
    }

    public String getBeneficiaryPath() {
        return beneficiaryPath;
    }

    public void setBeneficiaryPath(String beneficiaryPath) {
        this.beneficiaryPath = beneficiaryPath;
    }

    public String getTempPath() {
        return tempPath;
    }

    public void setTempPath(String tempPath) {
        this.tempPath = tempPath;
    }

    public Boolean getEncryptionEnabled() {
        return encryptionEnabled;
    }

    public void setEncryptionEnabled(Boolean encryptionEnabled) {
        this.encryptionEnabled = encryptionEnabled;
    }

    public String getEncryptionAlgorithm() {
        return encryptionAlgorithm;
    }

    public void setEncryptionAlgorithm(String encryptionAlgorithm) {
        this.encryptionAlgorithm = encryptionAlgorithm;
    }
}