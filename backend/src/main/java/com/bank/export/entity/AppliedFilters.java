package com.bank.export.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Entity representing filters applied to data size calculations.
 * Tracks date ranges, account filters, and additional custom filters.
 */
@Entity
@Table(name = "applied_filters")
public class AppliedFilters {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "data_size_info_id", nullable = false)
    @JsonIgnore
    private DataSizeInfo dataSizeInfo;
    
    @Column(name = "start_date")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;
    
    @Column(name = "end_date")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;
    
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "filter_account_ids", joinColumns = @JoinColumn(name = "applied_filters_id"))
    @Column(name = "account_id")
    private List<String> accountIds = new ArrayList<>();
    
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "additional_filters", joinColumns = @JoinColumn(name = "applied_filters_id"))
    @MapKeyColumn(name = "filter_key")
    @Column(name = "filter_value")
    private Map<String, String> additionalFilters = new HashMap<>();
    
    // Default constructor
    public AppliedFilters() {}
    
    // Constructor with date range
    public AppliedFilters(LocalDate startDate, LocalDate endDate) {
        this.startDate = startDate;
        this.endDate = endDate;
    }
    
    // Constructor with all filters
    public AppliedFilters(LocalDate startDate, LocalDate endDate, List<String> accountIds) {
        this.startDate = startDate;
        this.endDate = endDate;
        this.accountIds = accountIds != null ? new ArrayList<>(accountIds) : new ArrayList<>();
    }
    
    /**
     * Check if any filters are applied
     */
    public boolean hasFilters() {
        return startDate != null || endDate != null || 
               (accountIds != null && !accountIds.isEmpty()) ||
               (additionalFilters != null && !additionalFilters.isEmpty());
    }
    
    /**
     * Add an account ID to the filter
     */
    public void addAccountId(String accountId) {
        if (this.accountIds == null) {
            this.accountIds = new ArrayList<>();
        }
        if (!this.accountIds.contains(accountId)) {
            this.accountIds.add(accountId);
        }
    }
    
    /**
     * Add an additional filter
     */
    public void addAdditionalFilter(String key, String value) {
        if (this.additionalFilters == null) {
            this.additionalFilters = new HashMap<>();
        }
        this.additionalFilters.put(key, value);
    }
    
    /**
     * Get additional filter value by key
     */
    public String getAdditionalFilter(String key) {
        return additionalFilters != null ? additionalFilters.get(key) : null;
    }
    
    /**
     * Check if date range is specified
     */
    public boolean hasDateRange() {
        return startDate != null || endDate != null;
    }
    
    /**
     * Check if account filters are specified
     */
    public boolean hasAccountFilters() {
        return accountIds != null && !accountIds.isEmpty();
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public DataSizeInfo getDataSizeInfo() {
        return dataSizeInfo;
    }
    
    public void setDataSizeInfo(DataSizeInfo dataSizeInfo) {
        this.dataSizeInfo = dataSizeInfo;
    }
    
    public LocalDate getStartDate() {
        return startDate;
    }
    
    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }
    
    public LocalDate getEndDate() {
        return endDate;
    }
    
    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
    
    public List<String> getAccountIds() {
        return accountIds;
    }
    
    public void setAccountIds(List<String> accountIds) {
        this.accountIds = accountIds;
    }
    
    public Map<String, String> getAdditionalFilters() {
        return additionalFilters;
    }
    
    public void setAdditionalFilters(Map<String, String> additionalFilters) {
        this.additionalFilters = additionalFilters;
    }
}