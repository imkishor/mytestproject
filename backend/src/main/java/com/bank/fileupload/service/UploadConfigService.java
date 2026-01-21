package com.bank.fileupload.service;

import com.bank.fileupload.config.UploadProperties;
import com.bank.fileupload.dto.UploadConfigResponse;
import com.bank.fileupload.enums.ContextType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service for managing upload configuration.
 * Provides context-specific upload rules and validation parameters.
 */
@Service
public class UploadConfigService {

    private final UploadProperties uploadProperties;

    @Autowired
    public UploadConfigService(UploadProperties uploadProperties) {
        this.uploadProperties = uploadProperties;
    }

    /**
     * Get upload configuration for a specific context
     */
    @Cacheable(value = "uploadConfigs", key = "#contextType")
    public UploadConfigResponse getUploadConfig(ContextType contextType) {
        switch (contextType) {
            case PAYMENT:
                return createPaymentConfig();
            case BENEFICIARY:
                return createBeneficiaryConfig();
            default:
                throw new IllegalArgumentException("Unsupported context type: " + contextType);
        }
    }

    /**
     * Check if virus scanning is enabled for a context
     */
    public boolean isVirusScanEnabled(ContextType contextType) {
        return uploadProperties.getVirusScan().getEnabled();
    }

    /**
     * Get maximum file size for a context
     */
    public long getMaxFileSize(ContextType contextType) {
        return switch (contextType) {
            case PAYMENT -> parseFileSize(uploadProperties.getPayment().getMaxFileSize());
            case BENEFICIARY -> parseFileSize(uploadProperties.getBeneficiary().getMaxFileSize());
        };
    }

    /**
     * Get allowed document types for a context
     */
    public List<String> getAllowedDocumentTypes(ContextType contextType) {
        return switch (contextType) {
            case PAYMENT -> uploadProperties.getPayment().getAllowedDocumentTypes();
            case BENEFICIARY -> uploadProperties.getBeneficiary().getAllowedDocumentTypes();
        };
    }

    /**
     * Validate if a document type is allowed for a context
     */
    public boolean isDocumentTypeAllowed(ContextType contextType, String documentType) {
        return getAllowedDocumentTypes(contextType).contains(documentType);
    }

    /**
     * Validate if a MIME type is allowed for a context
     */
    public boolean isMimeTypeAllowed(ContextType contextType, String mimeType) {
        List<String> allowedMimeTypes = switch (contextType) {
            case PAYMENT -> uploadProperties.getPayment().getAllowedMimeTypes();
            case BENEFICIARY -> uploadProperties.getBeneficiary().getAllowedMimeTypes();
        };
        return allowedMimeTypes.contains(mimeType);
    }

    /**
     * Validate if a file extension is allowed for a context
     */
    public boolean isExtensionAllowed(ContextType contextType, String extension) {
        List<String> allowedExtensions = switch (contextType) {
            case PAYMENT -> uploadProperties.getPayment().getAllowedExtensions();
            case BENEFICIARY -> uploadProperties.getBeneficiary().getAllowedExtensions();
        };
        return allowedExtensions.contains(extension.toLowerCase());
    }

    /**
     * Create payment context configuration
     */
    private UploadConfigResponse createPaymentConfig() {
        UploadProperties.PaymentConfig paymentConfig = uploadProperties.getPayment();
        
        return new UploadConfigResponse(
                ContextType.PAYMENT,
                parseFileSize(paymentConfig.getMaxFileSize()),
                paymentConfig.getAllowedMimeTypes(),
                paymentConfig.getAllowedExtensions(),
                paymentConfig.getAllowedDocumentTypes(),
                uploadProperties.getVirusScan().getEnabled(),
                uploadProperties.getFileStorage().getEncryptionEnabled(),
                paymentConfig.getRetentionPeriodDays()
        );
    }

    /**
     * Create beneficiary context configuration
     */
    private UploadConfigResponse createBeneficiaryConfig() {
        UploadProperties.BeneficiaryConfig beneficiaryConfig = uploadProperties.getBeneficiary();
        
        return new UploadConfigResponse(
                ContextType.BENEFICIARY,
                parseFileSize(beneficiaryConfig.getMaxFileSize()),
                beneficiaryConfig.getAllowedMimeTypes(),
                beneficiaryConfig.getAllowedExtensions(),
                beneficiaryConfig.getAllowedDocumentTypes(),
                uploadProperties.getVirusScan().getEnabled(),
                uploadProperties.getFileStorage().getEncryptionEnabled(),
                beneficiaryConfig.getRetentionPeriodDays()
        );
    }

    /**
     * Parse file size string (e.g., "10MB", "5GB") to bytes
     */
    private long parseFileSize(String sizeStr) {
        if (sizeStr == null || sizeStr.trim().isEmpty()) {
            return 0L;
        }

        String size = sizeStr.trim().toUpperCase();
        long multiplier = 1L;

        if (size.endsWith("KB")) {
            multiplier = 1024L;
            size = size.substring(0, size.length() - 2);
        } else if (size.endsWith("MB")) {
            multiplier = 1024L * 1024L;
            size = size.substring(0, size.length() - 2);
        } else if (size.endsWith("GB")) {
            multiplier = 1024L * 1024L * 1024L;
            size = size.substring(0, size.length() - 2);
        } else if (size.endsWith("B")) {
            size = size.substring(0, size.length() - 1);
        }

        try {
            return Long.parseLong(size.trim()) * multiplier;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid file size format: " + sizeStr, e);
        }
    }

    /**
     * Format file size from bytes to human-readable string
     */
    public String formatFileSize(long bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        } else if (bytes < 1024 * 1024) {
            return String.format("%.1f KB", bytes / 1024.0);
        } else if (bytes < 1024 * 1024 * 1024) {
            return String.format("%.1f MB", bytes / (1024.0 * 1024.0));
        } else {
            return String.format("%.1f GB", bytes / (1024.0 * 1024.0 * 1024.0));
        }
    }

    /**
     * Get retention period for a context
     */
    public int getRetentionPeriodDays(ContextType contextType) {
        return switch (contextType) {
            case PAYMENT -> uploadProperties.getPayment().getRetentionPeriodDays();
            case BENEFICIARY -> uploadProperties.getBeneficiary().getRetentionPeriodDays();
        };
    }

    /**
     * Check if encryption is enabled
     */
    public boolean isEncryptionEnabled() {
        return uploadProperties.getFileStorage().getEncryptionEnabled();
    }

    /**
     * Get virus scan timeout
     */
    public long getVirusScanTimeout() {
        return uploadProperties.getVirusScan().getTimeout();
    }
}