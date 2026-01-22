package com.bank.export.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Entity representing a field in an export template.
 * Defines the structure and properties of data fields in export templates.
 */
@Entity
@Table(name = "template_fields", indexes = {
    @Index(name = "idx_template_field", columnList = "template_id, name"),
    @Index(name = "idx_field_required", columnList = "isRequired")
})
public class TemplateField {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "template_id", nullable = false)
    @JsonIgnore
    private ExportTemplateInfo template;
    
    @Column(name = "name", nullable = false, length = 100)
    @NotBlank
    private String name;
    
    @Column(name = "display_name", length = 150)
    private String displayName;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "data_type", nullable = false, length = 20)
    @NotNull
    private DataType dataType;
    
    @Column(name = "is_required", nullable = false)
    private Boolean isRequired = false;
    
    @Column(name = "is_hidden", nullable = false)
    private Boolean isHidden = false;
    
    @Column(name = "max_length")
    private Integer maxLength;
    
    @Column(name = "field_order")
    private Integer fieldOrder;
    
    @Column(name = "default_value", length = 500)
    private String defaultValue;
    
    @Column(name = "validation_pattern", length = 255)
    private String validationPattern;
    
    @Column(name = "description", length = 500)
    private String description;
    
    // Default constructor
    public TemplateField() {}
    
    // Constructor with required fields
    public TemplateField(ExportTemplateInfo template, String name, DataType dataType) {
        this.template = template;
        this.name = name;
        this.dataType = dataType;
    }
    
    // Constructor with all common fields
    public TemplateField(ExportTemplateInfo template, String name, String displayName, 
                        DataType dataType, Boolean isRequired, Integer maxLength) {
        this.template = template;
        this.name = name;
        this.displayName = displayName;
        this.dataType = dataType;
        this.isRequired = isRequired;
        this.maxLength = maxLength;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public ExportTemplateInfo getTemplate() {
        return template;
    }
    
    public void setTemplate(ExportTemplateInfo template) {
        this.template = template;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }
    
    public DataType getDataType() {
        return dataType;
    }
    
    public void setDataType(DataType dataType) {
        this.dataType = dataType;
    }
    
    public Boolean getIsRequired() {
        return isRequired;
    }
    
    public void setIsRequired(Boolean isRequired) {
        this.isRequired = isRequired;
    }
    
    public Boolean getIsHidden() {
        return isHidden;
    }
    
    public void setIsHidden(Boolean isHidden) {
        this.isHidden = isHidden;
    }
    
    public Integer getMaxLength() {
        return maxLength;
    }
    
    public void setMaxLength(Integer maxLength) {
        this.maxLength = maxLength;
    }
    
    public Integer getFieldOrder() {
        return fieldOrder;
    }
    
    public void setFieldOrder(Integer fieldOrder) {
        this.fieldOrder = fieldOrder;
    }
    
    public String getDefaultValue() {
        return defaultValue;
    }
    
    public void setDefaultValue(String defaultValue) {
        this.defaultValue = defaultValue;
    }
    
    public String getValidationPattern() {
        return validationPattern;
    }
    
    public void setValidationPattern(String validationPattern) {
        this.validationPattern = validationPattern;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public enum DataType {
        STRING,
        NUMBER,
        DATE,
        BOOLEAN,
        CURRENCY
    }
}