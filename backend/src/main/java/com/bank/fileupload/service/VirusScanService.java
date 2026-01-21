package com.bank.fileupload.service;

import com.bank.fileupload.entity.Document;
import com.bank.fileupload.enums.ProcessingStatus;
import com.bank.fileupload.enums.VirusScanStatus;
import com.bank.fileupload.repository.DocumentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Service for virus scanning operations.
 * Provides asynchronous virus scanning capabilities for uploaded files.
 */
@Service
public class VirusScanService {

    private static final Logger logger = LoggerFactory.getLogger(VirusScanService.class);

    private final DocumentRepository documentRepository;
    private final FileStorageService fileStorageService;

    @Autowired
    public VirusScanService(DocumentRepository documentRepository,
                           FileStorageService fileStorageService) {
        this.documentRepository = documentRepository;
        this.fileStorageService = fileStorageService;
    }

    /**
     * Scan a file asynchronously for viruses
     */
    @Async
    @Transactional
    public CompletableFuture<VirusScanStatus> scanFileAsync(UUID documentId, String filePath) {
        logger.info("Starting virus scan for document: {}", documentId);

        try {
            Optional<Document> documentOpt = documentRepository.findById(documentId);
            if (documentOpt.isEmpty()) {
                logger.error("Document not found for virus scan: {}", documentId);
                return CompletableFuture.completedFuture(VirusScanStatus.FAILED);
            }

            Document document = documentOpt.get();
            
            // Update status to indicate scanning is in progress
            document.setVirusScanStatus(VirusScanStatus.PENDING);
            document.setProcessingProgress(50);
            documentRepository.save(document);

            // Perform the actual virus scan
            VirusScanStatus scanResult = performVirusScan(filePath);

            // Update document with scan results
            document.setVirusScanStatus(scanResult);
            
            if (scanResult == VirusScanStatus.CLEAN) {
                document.setProcessingStatus(ProcessingStatus.COMPLETED);
                document.setProcessingProgress(100);
                document.setProcessingMessages("File uploaded and scanned successfully");
            } else if (scanResult == VirusScanStatus.INFECTED) {
                document.setProcessingStatus(ProcessingStatus.FAILED);
                document.setProcessingProgress(100);
                document.setProcessingMessages("Virus detected in uploaded file");
                
                // Quarantine the infected file
                quarantineFile(filePath, documentId);
            } else {
                document.setProcessingStatus(ProcessingStatus.FAILED);
                document.setProcessingProgress(100);
                document.setProcessingMessages("Virus scan failed due to technical issues");
            }

            documentRepository.save(document);
            
            logger.info("Virus scan completed for document: {} with result: {}", documentId, scanResult);
            return CompletableFuture.completedFuture(scanResult);

        } catch (Exception e) {
            logger.error("Virus scan failed for document: {}", documentId, e);
            
            // Update document status to failed
            try {
                Optional<Document> documentOpt = documentRepository.findById(documentId);
                if (documentOpt.isPresent()) {
                    Document document = documentOpt.get();
                    document.setVirusScanStatus(VirusScanStatus.FAILED);
                    document.setProcessingStatus(ProcessingStatus.FAILED);
                    document.setProcessingProgress(100);
                    document.setProcessingMessages("Virus scan failed: " + e.getMessage());
                    documentRepository.save(document);
                }
            } catch (Exception updateException) {
                logger.error("Failed to update document status after scan failure", updateException);
            }
            
            return CompletableFuture.completedFuture(VirusScanStatus.FAILED);
        }
    }

    /**
     * Process pending virus scans (for batch processing)
     */
    @Transactional
    public void processPendingScans() {
        logger.info("Processing pending virus scans");

        List<Document> pendingDocuments = documentRepository.findDocumentsNeedingVirusScan();
        
        for (Document document : pendingDocuments) {
            try {
                scanFileAsync(document.getDocumentId(), document.getFilePath());
            } catch (Exception e) {
                logger.error("Failed to initiate virus scan for document: {}", document.getDocumentId(), e);
            }
        }

        logger.info("Initiated virus scans for {} documents", pendingDocuments.size());
    }

    /**
     * Perform the actual virus scan
     * This is a placeholder implementation - in production, you would integrate with
     * actual antivirus engines like ClamAV, Windows Defender, or cloud-based services
     */
    private VirusScanStatus performVirusScan(String filePath) {
        logger.debug("Performing virus scan on file: {}", filePath);

        try {
            Path path = Paths.get(filePath);
            
            // Check if file exists
            if (!Files.exists(path)) {
                logger.error("File not found for virus scan: {}", filePath);
                return VirusScanStatus.FAILED;
            }

            // Simulate virus scanning process
            // In a real implementation, this would:
            // 1. Call external antivirus API or command-line tool
            // 2. Parse the scan results
            // 3. Return appropriate status
            
            // For demonstration, we'll simulate a scan that takes some time
            Thread.sleep(2000); // Simulate scan time
            
            // Basic file validation checks
            if (isKnownMaliciousPattern(filePath)) {
                logger.warn("Malicious pattern detected in file: {}", filePath);
                return VirusScanStatus.INFECTED;
            }
            
            // Check file size (very large files might be suspicious)
            long fileSize = Files.size(path);
            if (fileSize > 100 * 1024 * 1024) { // 100MB
                logger.warn("Suspiciously large file detected: {} bytes", fileSize);
                // In a real implementation, you might want to scan these more thoroughly
            }
            
            // If we reach here, the file is considered clean
            logger.debug("File passed virus scan: {}", filePath);
            return VirusScanStatus.CLEAN;
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Virus scan interrupted for file: {}", filePath, e);
            return VirusScanStatus.FAILED;
        } catch (Exception e) {
            logger.error("Virus scan failed for file: {}", filePath, e);
            return VirusScanStatus.FAILED;
        }
    }

    /**
     * Check for known malicious patterns (placeholder implementation)
     */
    private boolean isKnownMaliciousPattern(String filePath) {
        try {
            Path path = Paths.get(filePath);
            String fileName = path.getFileName().toString().toLowerCase();
            
            // Check for suspicious file names
            String[] suspiciousPatterns = {
                "virus", "malware", "trojan", "backdoor", "keylogger",
                "ransomware", "spyware", "adware", "rootkit"
            };
            
            for (String pattern : suspiciousPatterns) {
                if (fileName.contains(pattern)) {
                    return true;
                }
            }
            
            // Check for suspicious file extensions
            String[] suspiciousExtensions = {
                ".exe", ".bat", ".cmd", ".scr", ".pif", ".com", ".vbs", ".js"
            };
            
            for (String extension : suspiciousExtensions) {
                if (fileName.endsWith(extension)) {
                    logger.warn("Suspicious file extension detected: {}", extension);
                    return true;
                }
            }
            
            return false;
            
        } catch (Exception e) {
            logger.error("Error checking for malicious patterns", e);
            return false;
        }
    }

    /**
     * Quarantine an infected file
     */
    private void quarantineFile(String filePath, UUID documentId) {
        logger.warn("Quarantining infected file: {} for document: {}", filePath, documentId);
        
        try {
            Path originalPath = Paths.get(filePath);
            Path quarantinePath = Paths.get(filePath + ".quarantine");
            
            // Move file to quarantine
            Files.move(originalPath, quarantinePath);
            
            logger.info("File quarantined successfully: {}", quarantinePath);
            
        } catch (Exception e) {
            logger.error("Failed to quarantine infected file: {}", filePath, e);
            
            // If quarantine fails, delete the file as a last resort
            try {
                fileStorageService.deleteFile(filePath);
                logger.warn("Infected file deleted after quarantine failure: {}", filePath);
            } catch (Exception deleteException) {
                logger.error("Failed to delete infected file after quarantine failure: {}", filePath, deleteException);
            }
        }
    }

    /**
     * Get virus scan statistics
     */
    @Transactional(readOnly = true)
    public VirusScanStatistics getVirusScanStatistics() {
        long totalScanned = documentRepository.count();
        long cleanFiles = documentRepository.countByVerificationStatus(com.bank.fileupload.enums.VerificationStatus.APPROVED);
        long pendingScans = documentRepository.findDocumentsNeedingVirusScan().size();
        
        // Note: This is a simplified statistics implementation
        // In a real system, you might want to maintain separate statistics tables
        
        return new VirusScanStatistics(totalScanned, cleanFiles, 0L, pendingScans);
    }

    /**
     * Inner class for virus scan statistics
     */
    public static class VirusScanStatistics {
        private final long totalScanned;
        private final long cleanFiles;
        private final long infectedFiles;
        private final long pendingScans;

        public VirusScanStatistics(long totalScanned, long cleanFiles, long infectedFiles, long pendingScans) {
            this.totalScanned = totalScanned;
            this.cleanFiles = cleanFiles;
            this.infectedFiles = infectedFiles;
            this.pendingScans = pendingScans;
        }

        // Getters
        public long getTotalScanned() { return totalScanned; }
        public long getCleanFiles() { return cleanFiles; }
        public long getInfectedFiles() { return infectedFiles; }
        public long getPendingScans() { return pendingScans; }
    }
}