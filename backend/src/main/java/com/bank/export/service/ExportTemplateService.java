package com.bank.export.service;

import com.bank.export.entity.*;
import com.bank.export.exception.ResourceNotFoundException;
import com.bank.export.exception.ValidationException;
import com.bank.export.repository.DataSizeInfoRepository;
import com.bank.export.repository.ExportTemplateRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service class for managing export templates and data size calculations.
 * Provides business logic for template operations, size calculations, and caching.
 */
@Service
@Transactional
public class ExportTemplateService {
    
    private static final Logger logger = LoggerFactory.getLogger(ExportTemplateService.class);
    
    private final ExportTemplateRepository templateRepository;
    private final DataSizeInfoRepository dataSizeRepository;
    private final CacheService cacheService;
    private final DataSizeCalculationService calculationService;
    
    @Value("${app.cache.size-calculation-ttl:3600}")
    private long sizeCacheTtlSeconds;
    
    @Value("${app.export.max-row-count:1000000}")
    private long maxRowCount;
    
    @Value("${app.export.timeout-seconds:300}")
    private long calculationTimeoutSeconds;
    
    @Autowired
    public ExportTemplateService(ExportTemplateRepository templateRepository,
                               DataSizeInfoRepository dataSizeRepository,
                               CacheService cacheService,
                               DataSizeCalculationService calculationService) {
        this.templateRepository = templateRepository;
        this.dataSizeRepository = dataSizeRepository;
        this.cacheService = cacheService;
        this.calculationService = calculationService;
    }
    
    /**
     * Get all export templates with optional type filtering
     */
    @Transactional(readOnly = true)
    public List<ExportTemplateInfo> getAllTemplates(ExportTemplateInfo.TemplateType templateType, boolean includeSize) {
        logger.debug("Getting all templates with type: {} and includeSize: {}", templateType, includeSize);
        
        List<ExportTemplateInfo> templates;
        
        if (templateType != null) {
            templates = templateRepository.findByTemplateTypeAndIsActiveTrue(templateType);
        } else {
            if (includeSize) {
                templates = templateRepository.findActiveTemplatesWithSize();
            } else {
                templates = templateRepository.findByIsActiveTrue();
            }
        }
        
        if (includeSize) {
            templates.forEach(this::ensureSizeInformation);
        }
        
        logger.info("Retrieved {} templates", templates.size());
        return templates;
    }
    
    /**
     * Get templates with pagination
     */
    @Transactional(readOnly = true)
    public Page<ExportTemplateInfo> getTemplates(ExportTemplateInfo.TemplateType templateType, 
                                               boolean includeSize, Pageable pageable) {
        logger.debug("Getting templates page with type: {}, includeSize: {}, page: {}", 
                    templateType, includeSize, pageable.getPageNumber());
        
        Page<ExportTemplateInfo> templates;
        
        if (templateType != null) {
            templates = templateRepository.findByTemplateType(templateType, pageable);
        } else {
            templates = templateRepository.findByIsActiveTrue(pageable);
        }
        
        if (includeSize) {
            templates.getContent().forEach(this::ensureSizeInformation);
        }
        
        return templates;
    }
    
    /**
     * Get template by ID
     */
    @Transactional(readOnly = true)
    @Cacheable(value = "templates", key = "#templateId")
    public ExportTemplateInfo getTemplateById(String templateId) {
        logger.debug("Getting template by ID: {}", templateId);
        
        if (!StringUtils.hasText(templateId)) {
            throw new ValidationException("Template ID cannot be empty");
        }
        
        Optional<ExportTemplateInfo> template = templateRepository.findByIdWithCompleteInfo(templateId);
        if (template.isEmpty()) {
            throw new ResourceNotFoundException("Export template not found with ID: " + templateId);
        }
        
        ExportTemplateInfo templateInfo = template.get();
        ensureSizeInformation(templateInfo);
        
        logger.info("Retrieved template: {} ({})", templateInfo.getName(), templateId);
        return templateInfo;
    }
    
    /**
     * Calculate data size for template with optional filters
     */
    @Transactional(readOnly = true)
    public DataSizeInfo calculateDataSize(String templateId, LocalDate startDate, LocalDate endDate, 
                                        List<String> accountIds, boolean useCache) {
        logger.debug("Calculating data size for template: {} with filters - start: {}, end: {}, accounts: {}, useCache: {}", 
                    templateId, startDate, endDate, accountIds != null ? accountIds.size() : 0, useCache);
        
        ExportTemplateInfo template = getTemplateById(templateId);
        
        // Check cache first if enabled
        if (useCache) {
            DataSizeInfo cachedSize = getCachedSizeInfo(template, startDate, endDate, accountIds);
            if (cachedSize != null) {
                logger.debug("Returning cached size info for template: {}", templateId);
                return cachedSize;
            }
        }
        
        // Perform calculation
        long startTime = System.currentTimeMillis();
        
        try {
            DataSizeInfo sizeInfo = calculationService.calculateSize(template, startDate, endDate, accountIds);
            long calculationTime = System.currentTimeMillis() - startTime;
            sizeInfo.setCalculationDurationMs(calculationTime);
            
            // Validate row count
            if (sizeInfo.getRowCount() > maxRowCount) {
                logger.warn("Data size exceeds maximum allowed rows: {} > {}", sizeInfo.getRowCount(), maxRowCount);
                throw new ValidationException(String.format(
                    "Data size (%d rows) exceeds maximum allowed (%d rows). Please apply more restrictive filters.", 
                    sizeInfo.getRowCount(), maxRowCount));
            }
            
            // Apply filters information
            if (startDate != null || endDate != null || (accountIds != null && !accountIds.isEmpty())) {
                AppliedFilters filters = new AppliedFilters(startDate, endDate, accountIds);
                sizeInfo.setFilters(filters);
                filters.setDataSizeInfo(sizeInfo);
            }
            
            // Cache the result if enabled
            if (useCache) {
                LocalDateTime expiresAt = LocalDateTime.now().plusSeconds(sizeCacheTtlSeconds);
                sizeInfo.markAsCached(expiresAt);
                cacheService.cacheSizeInfo(templateId, sizeInfo, sizeCacheTtlSeconds);
            }
            
            // Save or update the size info
            sizeInfo = dataSizeRepository.save(sizeInfo);
            
            logger.info("Calculated data size for template {}: {} rows in {}ms", 
                       templateId, sizeInfo.getRowCount(), calculationTime);
            
            return sizeInfo;
            
        } catch (Exception e) {
            long calculationTime = System.currentTimeMillis() - startTime;
            logger.error("Failed to calculate data size for template {} after {}ms: {}", 
                        templateId, calculationTime, e.getMessage(), e);
            throw new RuntimeException("Failed to calculate data size: " + e.getMessage(), e);
        }
    }
    
    /**
     * Invalidate cache for template
     */
    @CacheEvict(value = {"templates", "sizeInfo"}, key = "#templateId")
    public void invalidateCache(String templateId) {
        logger.debug("Invalidating cache for template: {}", templateId);
        
        // Invalidate database cache flags
        dataSizeRepository.invalidateCacheForTemplate(templateId);
        
        // Invalidate Redis cache
        cacheService.evictSizeInfo(templateId);
        
        logger.info("Cache invalidated for template: {}", templateId);
    }
    
    /**
     * Create new export template
     */
    public ExportTemplateInfo createTemplate(ExportTemplateInfo template) {
        logger.debug("Creating new template: {}", template.getName());
        
        validateTemplate(template);
        
        // Check for duplicate name and version
        if (templateRepository.existsByNameAndVersion(template.getName(), template.getVersion())) {
            throw new ValidationException(String.format(
                "Template with name '%s' and version '%s' already exists", 
                template.getName(), template.getVersion()));
        }
        
        template.setCreatedDate(LocalDateTime.now());
        template.setIsActive(true);
        
        ExportTemplateInfo savedTemplate = templateRepository.save(template);
        logger.info("Created template: {} with ID: {}", savedTemplate.getName(), savedTemplate.getId());
        
        return savedTemplate;
    }
    
    /**
     * Update existing export template
     */
    @CacheEvict(value = "templates", key = "#templateId")
    public ExportTemplateInfo updateTemplate(String templateId, ExportTemplateInfo updatedTemplate) {
        logger.debug("Updating template: {}", templateId);
        
        ExportTemplateInfo existingTemplate = getTemplateById(templateId);
        
        // Update fields
        existingTemplate.setName(updatedTemplate.getName());
        existingTemplate.setDescription(updatedTemplate.getDescription());
        existingTemplate.setTemplateType(updatedTemplate.getTemplateType());
        existingTemplate.setVersion(updatedTemplate.getVersion());
        existingTemplate.setLastModifiedDate(LocalDateTime.now());
        
        validateTemplate(existingTemplate);
        
        ExportTemplateInfo savedTemplate = templateRepository.save(existingTemplate);
        
        // Invalidate size cache since template changed
        invalidateCache(templateId);
        
        logger.info("Updated template: {} ({})", savedTemplate.getName(), templateId);
        return savedTemplate;
    }
    
    /**
     * Deactivate template (soft delete)
     */
    @CacheEvict(value = "templates", key = "#templateId")
    public void deactivateTemplate(String templateId) {
        logger.debug("Deactivating template: {}", templateId);
        
        ExportTemplateInfo template = getTemplateById(templateId);
        template.setIsActive(false);
        template.setLastModifiedDate(LocalDateTime.now());
        
        templateRepository.save(template);
        
        logger.info("Deactivated template: {} ({})", template.getName(), templateId);
    }
    
    /**
     * Search templates by name or description
     */
    @Transactional(readOnly = true)
    public List<ExportTemplateInfo> searchTemplates(String searchTerm) {
        logger.debug("Searching templates with term: {}", searchTerm);
        
        if (!StringUtils.hasText(searchTerm)) {
            return templateRepository.findByIsActiveTrue();
        }
        
        List<ExportTemplateInfo> templates = templateRepository.searchTemplates(searchTerm.trim());
        logger.info("Found {} templates for search term: {}", templates.size(), searchTerm);
        
        return templates;
    }
    
    /**
     * Get template statistics
     */
    @Transactional(readOnly = true)
    public TemplateStatistics getTemplateStatistics() {
        logger.debug("Getting template statistics");
        
        long totalTemplates = templateRepository.countByIsActiveTrue();
        long accountSummaryCount = templateRepository.countByTemplateType(ExportTemplateInfo.TemplateType.ACCOUNT_SUMMARY);
        long transactionDetailCount = templateRepository.countByTemplateType(ExportTemplateInfo.TemplateType.TRANSACTION_DETAIL);
        long balanceReportCount = templateRepository.countByTemplateType(ExportTemplateInfo.TemplateType.BALANCE_REPORT);
        long customerInfoCount = templateRepository.countByTemplateType(ExportTemplateInfo.TemplateType.CUSTOMER_INFO);
        
        return new TemplateStatistics(totalTemplates, accountSummaryCount, 
                                    transactionDetailCount, balanceReportCount, customerInfoCount);
    }
    
    // Private helper methods
    
    private void ensureSizeInformation(ExportTemplateInfo template) {
        if (template.getSizeInfo() == null) {
            // Try to get cached size info
            Optional<DataSizeInfo> sizeInfo = dataSizeRepository.findByTemplate(template);
            if (sizeInfo.isPresent() && sizeInfo.get().isCacheValid()) {
                template.setSizeInfo(sizeInfo.get());
            } else {
                // Create placeholder size info
                DataSizeInfo placeholderSize = new DataSizeInfo(template, 0L);
                template.setSizeInfo(placeholderSize);
            }
        }
    }
    
    private DataSizeInfo getCachedSizeInfo(ExportTemplateInfo template, LocalDate startDate, 
                                         LocalDate endDate, List<String> accountIds) {
        // Check Redis cache first
        String cacheKey = buildCacheKey(template.getId(), startDate, endDate, accountIds);
        DataSizeInfo cachedInfo = cacheService.getCachedSizeInfo(cacheKey);
        
        if (cachedInfo != null && cachedInfo.isCacheValid()) {
            return cachedInfo;
        }
        
        // Check database cache
        Optional<DataSizeInfo> dbCachedInfo = dataSizeRepository.findByTemplate(template);
        if (dbCachedInfo.isPresent() && dbCachedInfo.get().isCacheValid()) {
            // Check if filters match (simplified check)
            DataSizeInfo sizeInfo = dbCachedInfo.get();
            AppliedFilters filters = sizeInfo.getFilters();
            if (filtersMatch(filters, startDate, endDate, accountIds)) {
                return sizeInfo;
            }
        }
        
        return null;
    }
    
    private String buildCacheKey(String templateId, LocalDate startDate, LocalDate endDate, List<String> accountIds) {
        StringBuilder key = new StringBuilder(templateId);
        if (startDate != null) key.append("_start:").append(startDate);
        if (endDate != null) key.append("_end:").append(endDate);
        if (accountIds != null && !accountIds.isEmpty()) {
            key.append("_accounts:").append(String.join(",", accountIds));
        }
        return key.toString();
    }
    
    private boolean filtersMatch(AppliedFilters filters, LocalDate startDate, 
                               LocalDate endDate, List<String> accountIds) {
        if (filters == null) {
            return startDate == null && endDate == null && (accountIds == null || accountIds.isEmpty());
        }
        
        boolean dateMatch = (filters.getStartDate() == null ? startDate == null : filters.getStartDate().equals(startDate)) &&
                           (filters.getEndDate() == null ? endDate == null : filters.getEndDate().equals(endDate));
        
        boolean accountMatch = (filters.getAccountIds() == null || filters.getAccountIds().isEmpty()) ?
                              (accountIds == null || accountIds.isEmpty()) :
                              filters.getAccountIds().equals(accountIds);
        
        return dateMatch && accountMatch;
    }
    
    private void validateTemplate(ExportTemplateInfo template) {
        if (!StringUtils.hasText(template.getName())) {
            throw new ValidationException("Template name is required");
        }
        
        if (!StringUtils.hasText(template.getVersion())) {
            throw new ValidationException("Template version is required");
        }
        
        if (template.getTemplateType() == null) {
            throw new ValidationException("Template type is required");
        }
        
        if (template.getName().length() > 255) {
            throw new ValidationException("Template name cannot exceed 255 characters");
        }
        
        if (template.getDescription() != null && template.getDescription().length() > 1000) {
            throw new ValidationException("Template description cannot exceed 1000 characters");
        }
    }
    
    /**
     * Inner class for template statistics
     */
    public static class TemplateStatistics {
        private final long totalTemplates;
        private final long accountSummaryCount;
        private final long transactionDetailCount;
        private final long balanceReportCount;
        private final long customerInfoCount;
        
        public TemplateStatistics(long totalTemplates, long accountSummaryCount, 
                                long transactionDetailCount, long balanceReportCount, long customerInfoCount) {
            this.totalTemplates = totalTemplates;
            this.accountSummaryCount = accountSummaryCount;
            this.transactionDetailCount = transactionDetailCount;
            this.balanceReportCount = balanceReportCount;
            this.customerInfoCount = customerInfoCount;
        }
        
        // Getters
        public long getTotalTemplates() { return totalTemplates; }
        public long getAccountSummaryCount() { return accountSummaryCount; }
        public long getTransactionDetailCount() { return transactionDetailCount; }
        public long getBalanceReportCount() { return balanceReportCount; }
        public long getCustomerInfoCount() { return customerInfoCount; }
    }
}