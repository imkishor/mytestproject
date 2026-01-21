package com.bank.fileupload.enums;

/**
 * Enumeration representing the processing status of uploaded documents.
 */
public enum ProcessingStatus {
    /**
     * File is currently being uploaded
     */
    UPLOADING,
    
    /**
     * File is being processed (virus scan, validation, etc.)
     */
    PROCESSING,
    
    /**
     * File processing completed successfully
     */
    COMPLETED,
    
    /**
     * File processing failed
     */
    FAILED
}