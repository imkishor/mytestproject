package com.bank.export.entity;

import java.util.ArrayList;
import java.util.List;

/**
 * Legacy Report class to maintain backward compatibility with existing ExportTemplateInfo.
 * This class represents the report data structure used in the original implementation.
 */
public class Report {
    
    private String id;
    private String name;
    private String description;
    private ReportView view;
    private List<RowItem> rowItems;
    private ReportMetadata metadata;
    
    public Report() {
        this.rowItems = new ArrayList<>();
        this.view = new ReportView();
        this.metadata = new ReportMetadata();
    }
    
    public Report(String id, String name) {
        this();
        this.id = id;
        this.name = name;
    }
    
    // Getters and Setters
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
    
    public ReportView getView() {
        return view;
    }
    
    public void setView(ReportView view) {
        this.view = view;
    }
    
    public List<RowItem> getRowItems() {
        return rowItems;
    }
    
    public void setRowItems(List<RowItem> rowItems) {
        this.rowItems = rowItems;
    }
    
    public ReportMetadata getMetadata() {
        return metadata;
    }
    
    public void setMetadata(ReportMetadata metadata) {
        this.metadata = metadata;
    }
    
    /**
     * Add a row item to the report
     */
    public void addRowItem(RowItem rowItem) {
        if (this.rowItems == null) {
            this.rowItems = new ArrayList<>();
        }
        this.rowItems.add(rowItem);
    }
    
    /**
     * Get the total number of rows in the report
     */
    public int getRowCount() {
        return rowItems != null ? rowItems.size() : 0;
    }
    
    /**
     * Check if the report has any data
     */
    public boolean hasData() {
        return rowItems != null && !rowItems.isEmpty();
    }
    
    /**
     * Clear all row items
     */
    public void clearData() {
        if (rowItems != null) {
            rowItems.clear();
        }
    }
    
    /**
     * Inner class representing a row item in the report
     */
    public static class RowItem {
        private String id;
        private Object[] data;
        private String rowType;
        
        public RowItem() {}
        
        public RowItem(String id, Object[] data) {
            this.id = id;
            this.data = data;
        }
        
        public String getId() {
            return id;
        }
        
        public void setId(String id) {
            this.id = id;
        }
        
        public Object[] getData() {
            return data;
        }
        
        public void setData(Object[] data) {
            this.data = data;
        }
        
        public String getRowType() {
            return rowType;
        }
        
        public void setRowType(String rowType) {
            this.rowType = rowType;
        }
    }
    
    /**
     * Inner class representing the report view configuration
     */
    public static class ReportView {
        private List<ReportColumn> columns;
        private String viewType;
        private boolean showHeaders;
        
        public ReportView() {
            this.columns = new ArrayList<>();
            this.showHeaders = true;
        }
        
        public List<ReportColumn> getColumns() {
            return columns;
        }
        
        public void setColumns(List<ReportColumn> columns) {
            this.columns = columns;
        }
        
        public String getViewType() {
            return viewType;
        }
        
        public void setViewType(String viewType) {
            this.viewType = viewType;
        }
        
        public boolean isShowHeaders() {
            return showHeaders;
        }
        
        public void setShowHeaders(boolean showHeaders) {
            this.showHeaders = showHeaders;
        }
        
        /**
         * Get a column by name
         */
        public ReportColumn getColumn(String columnName) {
            return columns.stream()
                .filter(col -> col.getName().equals(columnName))
                .findFirst()
                .orElse(new ReportColumn(columnName, false)); // Return invisible column if not found
        }
        
        /**
         * Add a column to the view
         */
        public void addColumn(ReportColumn column) {
            if (this.columns == null) {
                this.columns = new ArrayList<>();
            }
            this.columns.add(column);
        }
    }
    
    /**
     * Inner class representing a report column
     */
    public static class ReportColumn {
        private String name;
        private String displayName;
        private String dataType;
        private boolean visible;
        private int width;
        
        public ReportColumn() {
            this.visible = true;
        }
        
        public ReportColumn(String name, boolean visible) {
            this.name = name;
            this.visible = visible;
        }
        
        public ReportColumn(String name, String displayName, String dataType, boolean visible) {
            this.name = name;
            this.displayName = displayName;
            this.dataType = dataType;
            this.visible = visible;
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
        
        public String getDataType() {
            return dataType;
        }
        
        public void setDataType(String dataType) {
            this.dataType = dataType;
        }
        
        public boolean isVisible() {
            return visible;
        }
        
        public void setVisible(boolean visible) {
            this.visible = visible;
        }
        
        public int getWidth() {
            return width;
        }
        
        public void setWidth(int width) {
            this.width = width;
        }
    }
    
    /**
     * Inner class for report metadata
     */
    public static class ReportMetadata {
        private String generatedBy;
        private String generatedAt;
        private String reportType;
        private String version;
        
        public String getGeneratedBy() {
            return generatedBy;
        }
        
        public void setGeneratedBy(String generatedBy) {
            this.generatedBy = generatedBy;
        }
        
        public String getGeneratedAt() {
            return generatedAt;
        }
        
        public void setGeneratedAt(String generatedAt) {
            this.generatedAt = generatedAt;
        }
        
        public String getReportType() {
            return reportType;
        }
        
        public void setReportType(String reportType) {
            this.reportType = reportType;
        }
        
        public String getVersion() {
            return version;
        }
        
        public void setVersion(String version) {
            this.version = version;
        }
    }
}