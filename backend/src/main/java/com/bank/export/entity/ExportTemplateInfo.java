package com.bank.export.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.util.Assert;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Enhanced ExportTemplateInfo entity that maintains compatibility with existing code
 * while adding new fields for data size tracking and template management.
 */
@Entity
@Table(name = "export_templates", indexes = {
    @Index(name = "idx_template_type", columnList = "templateType"),
    @Index(name = "idx_active_templates", columnList = "isActive"),
    @Index(name = "idx_created_date", columnList = "createdDate")
})
public class ExportTemplateInfo {
    
    @Id
    @Column(name = "id", length = 50)
    @NotBlank
    private String id;
    
    @Column(name = "name", nullable = false, length = 255)
    @NotBlank
    private String name;
    
    @Column(name = "description", length = 1000)
    private String description;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "template_type", nullable = false, length = 50)
    @NotNull
    private TemplateType templateType;
    
    @Column(name = "version", nullable = false, length = 20)
    @NotBlank
    private String version;
    
    @Column(name = "created_date", nullable = false)
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
    private LocalDateTime createdDate;
    
    @Column(name = "last_modified_date")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
    private LocalDateTime lastModifiedDate;
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    
    // Legacy fields for backward compatibility
    @Transient
    private boolean firstPage;
    
    @Transient
    private boolean lastPage;
    
    @Transient
    @JsonIgnore
    private Report report;
    
    @Transient
    @JsonIgnore
    private IUserSessionDetails userSessionDetails;
    
    @Transient
    private String requestDate;
    
    @Transient
    private String imagePath;
    
    @Transient
    private String styleSheetPath;
    
    // New fields for enhanced functionality
    @OneToOne(mappedBy = "template", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private DataSizeInfo size;
    
    @OneToMany(mappedBy = "template", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<TemplateField> fields = new ArrayList<>();
    
    // Default constructor for JPA
    public ExportTemplateInfo() {
        this.id = UUID.randomUUID().toString();
        this.createdDate = LocalDateTime.now();
    }
    
    // Legacy constructor for backward compatibility
    public ExportTemplateInfo(IUserSessionDetails userSessionDetails, Report report) {
        this();
        Assert.isTrue(userSessionDetails != null, "userSessionDetails cannot be null");
        Assert.isTrue(report != null, "report cannot be null");
        this.userSessionDetails = userSessionDetails;
        this.report = report;
        // Set default values from report if available
        if (report != null) {
            this.name = "Generated Template";
            this.templateType = TemplateType.ACCOUNT_SUMMARY; // Default type
            this.version = "1.0";
        }
    }
    
    // Constructor for new template creation
    public ExportTemplateInfo(String name, String description, TemplateType templateType, String version) {
        this();
        this.name = name;
        this.description = description;
        this.templateType = templateType;
        this.version = version;
    }
    
    // Legacy methods for backward compatibility
    public void setFirstPage(boolean firstPage) {
        this.firstPage = firstPage;
    }
    
    public void setLastPage(boolean lastPage) {
        this.lastPage = lastPage;
    }
    
    public void setRequestDate(String requestDate) {
        this.requestDate = requestDate;
    }
    
    public boolean isFirstPage() {
        return firstPage;
    }
    
    public boolean isLastPage() {
        return lastPage;
    }
    
    public Report getReport() {
        return report;
    }
    
    public void setReport(Report report) {
        this.report = report;
    }
    
    public IUserSessionDetails getUserSessionDetails() {
        return userSessionDetails;
    }
    
    public void setUserSessionDetails(IUserSessionDetails userSessionDetails) {
        this.userSessionDetails = userSessionDetails;
    }
    
    public String getRequestDate() {
        return requestDate;
    }
    
    /**
     * Legacy getSize method that returns string representation of row count.
     * Maintains backward compatibility while integrating with new size tracking.
     */
    public String getSize() {
        if (size != null && size.getRowCount() != null) {
            return String.valueOf(size.getRowCount());
        }
        if (report != null && report.getRowItems() != null) {
            return String.valueOf(report.getRowItems().size());
        }
        return "0";
    }
    
    public boolean isColumnVisible(String columnName) {
        if (report != null && report.getView() != null) {
            return report.getView().getColumn(columnName).isVisible();
        }
        // Check template fields for visibility
        return fields.stream()
            .anyMatch(field -> field.getName().equals(columnName) && !field.getIsHidden());
    }
    
    public boolean isInternalUser() {
        return userSessionDetails != null && userSessionDetails.isInternalUser();
    }
    
    public String getImagePath() {
        return imagePath;
    }
    
    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }
    
    public String getStyleSheetPath() {
        return styleSheetPath;
    }
    
    public void setStyleSheetPath(String styleSheetPath) {
        this.styleSheetPath = styleSheetPath;
    }
    
    // New getters and setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public TemplateType getTemplateType() {
        return templateType;
    }
    
    public void setTemplateType(TemplateType templateType) {
        this.templateType = templateType;
    }
    
    public String getVersion() {
        return version;
    }
    
    public void setVersion(String version) {
        this.version = version;
    }
    
    public LocalDateTime getCreatedDate() {
        return createdDate;
    }
    
    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }
    
    public LocalDateTime getLastModifiedDate() {
        return lastModifiedDate;
    }
    
    public void setLastModifiedDate(LocalDateTime lastModifiedDate) {
        this.lastModifiedDate = lastModifiedDate;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    public DataSizeInfo getSizeInfo() {
        return size;
    }
    
    public void setSizeInfo(DataSizeInfo size) {
        this.size = size;
    }
    
    public List<TemplateField> getFields() {
        return fields;
    }
    
    public void setFields(List<TemplateField> fields) {
        this.fields = fields;
    }
    
    @PreUpdate
    protected void onUpdate() {
        this.lastModifiedDate = LocalDateTime.now();
    }
    
    public enum TemplateType {
        ACCOUNT_SUMMARY,
        TRANSACTION_DETAIL,
        BALANCE_REPORT,
        CUSTOMER_INFO
    }
}