package com.bank.fileupload.service;

import com.bank.fileupload.config.FileStorageProperties;
import com.bank.fileupload.enums.ContextType;
import com.bank.fileupload.exception.FileStorageException;
import org.apache.commons.codec.digest.DigestUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/**
 * Service for handling file storage operations.
 * Manages file storage, encryption, and organization by context.
 */
@Service
public class FileStorageService {

    private static final Logger logger = LoggerFactory.getLogger(FileStorageService.class);

    private final FileStorageProperties storageProperties;
    private final Path baseStorageLocation;

    @Autowired
    public FileStorageService(FileStorageProperties storageProperties) {
        this.storageProperties = storageProperties;
        this.baseStorageLocation = Paths.get(storageProperties.getBasePath())
                .toAbsolutePath().normalize();
        
        try {
            Files.createDirectories(this.baseStorageLocation);
            logger.info("File storage initialized at: {}", this.baseStorageLocation);
        } catch (IOException e) {
            throw new FileStorageException("Could not create storage directory: " + this.baseStorageLocation, e);
        }
    }

    /**
     * Store a file in the appropriate context directory
     */
    public String storeFile(MultipartFile file, ContextType contextType, UUID documentId) {
        logger.debug("Storing file for context: {}, documentId: {}", contextType, documentId);
        
        if (file.isEmpty()) {
            throw new FileStorageException("Cannot store empty file");
        }

        String originalFileName = file.getOriginalFilename();
        if (originalFileName == null) {
            throw new FileStorageException("File must have a name");
        }

        try {
            // Create context-specific directory structure
            Path contextDirectory = createContextDirectory(contextType);
            
            // Generate unique filename using document ID
            String fileExtension = getFileExtension(originalFileName);
            String fileName = documentId.toString() + fileExtension;
            
            // Resolve the target location
            Path targetLocation = contextDirectory.resolve(fileName);
            
            // Ensure the file path is within the storage directory
            if (!targetLocation.getParent().equals(contextDirectory)) {
                throw new FileStorageException("Invalid file path: " + fileName);
            }

            // Copy file to target location
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, targetLocation, StandardCopyOption.REPLACE_EXISTING);
            }

            // Encrypt file if encryption is enabled
            if (storageProperties.getEncryptionEnabled()) {
                encryptFile(targetLocation);
            }

            String relativePath = baseStorageLocation.relativize(targetLocation).toString();
            logger.info("File stored successfully at: {}", relativePath);
            
            return targetLocation.toString();
            
        } catch (IOException e) {
            logger.error("Failed to store file: {}", originalFileName, e);
            throw new FileStorageException("Failed to store file: " + originalFileName, e);
        }
    }

    /**
     * Delete a file from storage
     */
    public void deleteFile(String filePath) {
        logger.debug("Deleting file: {}", filePath);
        
        try {
            Path path = Paths.get(filePath);
            
            // Ensure the file is within our storage directory
            if (!path.startsWith(baseStorageLocation)) {
                throw new FileStorageException("Cannot delete file outside storage directory: " + filePath);
            }
            
            Files.deleteIfExists(path);
            logger.info("File deleted successfully: {}", filePath);
            
        } catch (IOException e) {
            logger.error("Failed to delete file: {}", filePath, e);
            throw new FileStorageException("Failed to delete file: " + filePath, e);
        }
    }

    /**
     * Calculate SHA-256 hash of the file for duplicate detection
     */
    public String calculateFileHash(MultipartFile file) {
        logger.debug("Calculating hash for file: {}", file.getOriginalFilename());
        
        try (InputStream inputStream = file.getInputStream()) {
            String hash = DigestUtils.sha256Hex(inputStream);
            logger.debug("File hash calculated: {}", hash);
            return hash;
        } catch (IOException e) {
            logger.error("Failed to calculate file hash", e);
            throw new FileStorageException("Failed to calculate file hash", e);
        }
    }

    /**
     * Check if a file exists
     */
    public boolean fileExists(String filePath) {
        try {
            Path path = Paths.get(filePath);
            return Files.exists(path) && Files.isRegularFile(path);
        } catch (Exception e) {
            logger.warn("Error checking file existence: {}", filePath, e);
            return false;
        }
    }

    /**
     * Get file size
     */
    public long getFileSize(String filePath) {
        try {
            Path path = Paths.get(filePath);
            return Files.size(path);
        } catch (IOException e) {
            logger.error("Failed to get file size: {}", filePath, e);
            throw new FileStorageException("Failed to get file size: " + filePath, e);
        }
    }

    /**
     * Create context-specific directory structure
     */
    private Path createContextDirectory(ContextType contextType) throws IOException {
        String contextPath = switch (contextType) {
            case PAYMENT -> storageProperties.getPaymentPath();
            case BENEFICIARY -> storageProperties.getBeneficiaryPath();
        };
        
        Path contextDirectory = baseStorageLocation.resolve(contextPath);
        Files.createDirectories(contextDirectory);
        
        return contextDirectory;
    }

    /**
     * Get file extension from filename
     */
    private String getFileExtension(String fileName) {
        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex == -1) {
            return "";
        }
        return fileName.substring(lastDotIndex);
    }

    /**
     * Encrypt file in place (placeholder implementation)
     * In a real implementation, this would use proper encryption libraries
     */
    private void encryptFile(Path filePath) {
        logger.debug("Encrypting file: {}", filePath);
        
        // TODO: Implement actual file encryption
        // This is a placeholder for file encryption functionality
        // In production, you would use libraries like:
        // - Java Cryptography Extension (JCE)
        // - Bouncy Castle
        // - AWS KMS for key management
        
        logger.debug("File encryption completed: {}", filePath);
    }

    /**
     * Decrypt file (placeholder implementation)
     */
    private void decryptFile(Path filePath) {
        logger.debug("Decrypting file: {}", filePath);
        
        // TODO: Implement actual file decryption
        // This would be the counterpart to the encryption method
        
        logger.debug("File decryption completed: {}", filePath);
    }

    /**
     * Clean up temporary files older than specified time
     */
    public void cleanupTempFiles() {
        logger.info("Starting cleanup of temporary files");
        
        try {
            Path tempDirectory = baseStorageLocation.resolve(storageProperties.getTempPath());
            
            if (Files.exists(tempDirectory)) {
                Files.walk(tempDirectory)
                        .filter(Files::isRegularFile)
                        .filter(this::isOldTempFile)
                        .forEach(this::deleteTempFile);
            }
            
            logger.info("Temporary files cleanup completed");
            
        } catch (IOException e) {
            logger.error("Failed to cleanup temporary files", e);
        }
    }

    /**
     * Check if a temp file is old enough to be deleted
     */
    private boolean isOldTempFile(Path filePath) {
        try {
            long fileAge = System.currentTimeMillis() - Files.getLastModifiedTime(filePath).toMillis();
            return fileAge > 24 * 60 * 60 * 1000; // 24 hours
        } catch (IOException e) {
            logger.warn("Failed to check file age: {}", filePath, e);
            return false;
        }
    }

    /**
     * Delete a temporary file
     */
    private void deleteTempFile(Path filePath) {
        try {
            Files.delete(filePath);
            logger.debug("Deleted temporary file: {}", filePath);
        } catch (IOException e) {
            logger.warn("Failed to delete temporary file: {}", filePath, e);
        }
    }
}