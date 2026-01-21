package com.bank.fileupload.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

/**
 * DTO for file upload requests.
 * Contains file data and metadata for upload operations.
 */
public class FileUploadRequest {

    @NotNull(message = "File is required")
    private MultipartFile file;

    @NotBlank(message = "Document type is required")
    @Size(max = 50, message = "Document type must not exceed 50 characters")
    private String documentType;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;

    private LocalDate expiryDate;

    // Constructors
    public FileUploadRequest() {}

    public FileUploadRequest(MultipartFile file, String documentType) {
        this.file = file;
        this.documentType = documentType;
    }

    public FileUploadRequest(MultipartFile file, String documentType, String description) {
        this.file = file;
        this.documentType = documentType;
        this.description = description;
    }

    // Getters and Setters
    public MultipartFile getFile() {
        return file;
    }

    public void setFile(MultipartFile file) {
        this.file = file;
    }

    public String getDocumentType() {
        return documentType;
    }

    public void setDocumentType(String documentType) {
        this.documentType = documentType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    @Override
    public String toString() {
        return "FileUploadRequest{" +
                "file=" + (file != null ? file.getOriginalFilename() : "null") +
                ", documentType='" + documentType + '\'' +
                ", description='" + description + '\'' +
                ", expiryDate=" + expiryDate +
                '}';
    }
}