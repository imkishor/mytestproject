package com.bank.export.entity;

/**
 * Interface for user session details to maintain backward compatibility
 * with existing ExportTemplateInfo implementation.
 */
public interface IUserSessionDetails {
    
    /**
     * Get the user ID
     */
    String getUserId();
    
    /**
     * Get the username
     */
    String getUsername();
    
    /**
     * Check if the user is an internal user
     */
    boolean isInternalUser();
    
    /**
     * Get user roles
     */
    String[] getRoles();
    
    /**
     * Get session ID
     */
    String getSessionId();
    
    /**
     * Check if session is active
     */
    boolean isSessionActive();
    
    /**
     * Get user's organization ID
     */
    String getOrganizationId();
    
    /**
     * Get user's department
     */
    String getDepartment();
    
    /**
     * Check if user has specific permission
     */
    boolean hasPermission(String permission);
    
    /**
     * Get user's email
     */
    String getEmail();
    
    /**
     * Get user's full name
     */
    String getFullName();
}