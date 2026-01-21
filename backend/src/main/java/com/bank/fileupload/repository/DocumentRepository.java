package com.bank.fileupload.repository;

import com.bank.fileupload.entity.Document;
import com.bank.fileupload.enums.ContextType;
import com.bank.fileupload.enums.ProcessingStatus;
import com.bank.fileupload.enums.VerificationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for Document entity operations.
 * Provides custom queries for document management and retrieval.
 */
@Repository
public interface DocumentRepository extends JpaRepository<Document, UUID> {

    /**
     * Find documents by context type and context ID, excluding soft-deleted documents
     */
    @Query("SELECT d FROM Document d WHERE d.contextType = :contextType " +
           "AND d.contextId = :contextId AND d.deletedAt IS NULL")
    List<Document> findByContextTypeAndContextId(
        @Param("contextType") ContextType contextType,
        @Param("contextId") UUID contextId
    );

    /**
     * Find documents by context type, context ID, and document type
     */
    @Query("SELECT d FROM Document d WHERE d.contextType = :contextType " +
           "AND d.contextId = :contextId AND d.documentType = :documentType " +
           "AND d.deletedAt IS NULL")
    List<Document> findByContextTypeAndContextIdAndDocumentType(
        @Param("contextType") ContextType contextType,
        @Param("contextId") UUID contextId,
        @Param("documentType") String documentType
    );

    /**
     * Find documents by context type, context ID, and verification status
     */
    @Query("SELECT d FROM Document d WHERE d.contextType = :contextType " +
           "AND d.contextId = :contextId AND d.verificationStatus = :status " +
           "AND d.deletedAt IS NULL")
    List<Document> findByContextTypeAndContextIdAndVerificationStatus(
        @Param("contextType") ContextType contextType,
        @Param("contextId") UUID contextId,
        @Param("status") VerificationStatus status
    );

    /**
     * Find a document by ID, excluding soft-deleted documents
     */
    @Query("SELECT d FROM Document d WHERE d.documentId = :documentId AND d.deletedAt IS NULL")
    Optional<Document> findByIdNotDeleted(@Param("documentId") UUID documentId);

    /**
     * Find documents uploaded by a specific user
     */
    @Query("SELECT d FROM Document d WHERE d.uploadedBy = :uploadedBy " +
           "AND d.deletedAt IS NULL ORDER BY d.uploadedAt DESC")
    Page<Document> findByUploadedBy(
        @Param("uploadedBy") String uploadedBy,
        Pageable pageable
    );

    /**
     * Find documents by processing status
     */
    @Query("SELECT d FROM Document d WHERE d.processingStatus = :status " +
           "AND d.deletedAt IS NULL ORDER BY d.uploadedAt ASC")
    List<Document> findByProcessingStatus(@Param("status") ProcessingStatus status);

    /**
     * Find expired documents that need to be cleaned up
     */
    @Query("SELECT d FROM Document d WHERE d.expiryDate < CURRENT_DATE " +
           "AND d.deletedAt IS NULL")
    List<Document> findExpiredDocuments();

    /**
     * Find documents uploaded before a specific date (for cleanup)
     */
    @Query("SELECT d FROM Document d WHERE d.uploadedAt < :beforeDate " +
           "AND d.deletedAt IS NULL")
    List<Document> findDocumentsOlderThan(@Param("beforeDate") LocalDateTime beforeDate);

    /**
     * Count documents by context type and context ID
     */
    @Query("SELECT COUNT(d) FROM Document d WHERE d.contextType = :contextType " +
           "AND d.contextId = :contextId AND d.deletedAt IS NULL")
    long countByContextTypeAndContextId(
        @Param("contextType") ContextType contextType,
        @Param("contextId") UUID contextId
    );

    /**
     * Count documents by verification status
     */
    @Query("SELECT COUNT(d) FROM Document d WHERE d.verificationStatus = :status " +
           "AND d.deletedAt IS NULL")
    long countByVerificationStatus(@Param("status") VerificationStatus status);

    /**
     * Soft delete a document by setting the deletion timestamp
     */
    @Modifying
    @Query("UPDATE Document d SET d.deletedAt = CURRENT_TIMESTAMP " +
           "WHERE d.documentId = :documentId AND d.deletedAt IS NULL")
    int softDeleteDocument(@Param("documentId") UUID documentId);

    /**
     * Update document processing status and progress
     */
    @Modifying
    @Query("UPDATE Document d SET d.processingStatus = :status, " +
           "d.processingProgress = :progress, d.processingMessages = :messages " +
           "WHERE d.documentId = :documentId")
    int updateProcessingStatus(
        @Param("documentId") UUID documentId,
        @Param("status") ProcessingStatus status,
        @Param("progress") Integer progress,
        @Param("messages") String messages
    );

    /**
     * Update document verification status
     */
    @Modifying
    @Query("UPDATE Document d SET d.verificationStatus = :status " +
           "WHERE d.documentId = :documentId")
    int updateVerificationStatus(
        @Param("documentId") UUID documentId,
        @Param("status") VerificationStatus status
    );

    /**
     * Find documents that need virus scanning
     */
    @Query("SELECT d FROM Document d WHERE d.virusScanStatus = 'PENDING' " +
           "AND d.processingStatus != 'FAILED' AND d.deletedAt IS NULL " +
           "ORDER BY d.uploadedAt ASC")
    List<Document> findDocumentsNeedingVirusScan();

    /**
     * Check if a document with the same hash already exists for the context
     */
    @Query("SELECT COUNT(d) > 0 FROM Document d WHERE d.fileHash = :fileHash " +
           "AND d.contextType = :contextType AND d.contextId = :contextId " +
           "AND d.deletedAt IS NULL")
    boolean existsByFileHashAndContext(
        @Param("fileHash") String fileHash,
        @Param("contextType") ContextType contextType,
        @Param("contextId") UUID contextId
    );
}