package com.bank.fileupload.enums;

/**
 * Enumeration representing the virus scan status of uploaded files.
 */
public enum VirusScanStatus {
    /**
     * Virus scan is pending
     */
    PENDING,
    
    /**
     * File is clean (no virus detected)
     */
    CLEAN,
    
    /**
     * Virus or malware detected in file
     */
    INFECTED,
    
    /**
     * Virus scan failed due to technical issues
     */
    FAILED
}