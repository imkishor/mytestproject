'use client';

import React, { useState } from 'react';
import { Search, Filter, Plus, RefreshCw } from 'lucide-react';
import { useExportTemplates, useInitiateExport, useRefreshDataSize } from '@/hooks/useExportTemplates';
import { ExportTemplateInfo, TemplateType } from '@/types/api';
import ExportTemplateCard from '@/components/ExportTemplateCard';
import Button from '@/components/ui/Button';
import LoadingSpinner from '@/components/ui/LoadingSpinner';
import { Card, CardContent } from '@/components/ui/Card';

const TEMPLATE_TYPE_OPTIONS: { value: TemplateType | 'ALL'; label: string }[] = [
  { value: 'ALL', label: 'All Templates' },
  { value: 'ACCOUNT_SUMMARY', label: 'Account Summary' },
  { value: 'TRANSACTION_DETAIL', label: 'Transaction Detail' },
  { value: 'BALANCE_REPORT', label: 'Balance Report' },
  { value: 'CUSTOMER_INFO', label: 'Customer Info' },
];

export default function HomePage() {
  const [searchTerm, setSearchTerm] = useState('');
  const [selectedType, setSelectedType] = useState<TemplateType | 'ALL'>('ALL');
  const [refreshingTemplates, setRefreshingTemplates] = useState<Set<string>>(new Set());

  // Fetch export templates
  const {
    data: templatesData,
    isLoading,
    error,
    refetch,
    isRefetching,
  } = useExportTemplates({
    includeSize: true,
    templateType: selectedType === 'ALL' ? undefined : selectedType,
  });

  // Mutations
  const initiateExportMutation = useInitiateExport();
  const refreshDataSizeMutation = useRefreshDataSize();

  // Filter templates based on search term
  const filteredTemplates = React.useMemo(() => {
    if (!templatesData?.templates) return [];
    
    return templatesData.templates.filter((template) => {
      const matchesSearch = searchTerm === '' || 
        template.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
        template.description?.toLowerCase().includes(searchTerm.toLowerCase());
      
      return matchesSearch;
    });
  }, [templatesData?.templates, searchTerm]);

  const handleExport = async (templateId: string) => {
    try {
      const result = await initiateExportMutation.mutateAsync({
        templateId,
        request: {
          format: 'CSV',
          includeHeaders: true,
          compressionEnabled: false,
        },
      });
      
      // Redirect to export status page
      window.location.href = `/exports/${result.operationId}`;
    } catch (error) {
      console.error('Export failed:', error);
      // In a real app, show a toast notification
    }
  };

  const handleRefreshSize = async (templateId: string) => {
    setRefreshingTemplates(prev => new Set(prev).add(templateId));
    
    try {
      await refreshDataSizeMutation.mutateAsync({
        templateId,
        params: { useCache: false },
      });
    } catch (error) {
      console.error('Size refresh failed:', error);
    } finally {
      setRefreshingTemplates(prev => {
        const newSet = new Set(prev);
        newSet.delete(templateId);
        return newSet;
      });
    }
  };

  const handleRefreshAll = () => {
    refetch();
  };

  if (error) {
    return (
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <Card className="p-8 text-center">
          <div className="text-error-600 mb-4">
            <svg className="w-12 h-12 mx-auto" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-2.5L13.732 4c-.77-.833-1.964-.833-2.732 0L4.082 16.5c-.77.833.192 2.5 1.732 2.5z" />
            </svg>
          </div>
          <h3 className="text-lg font-medium text-secondary-900 mb-2">
            Failed to load export templates
          </h3>
          <p className="text-secondary-600 mb-4">
            {error instanceof Error ? error.message : 'An unexpected error occurred'}
          </p>
          <Button onClick={handleRefreshAll} icon={RefreshCw}>
            Try Again
          </Button>
        </Card>
      </div>
    );
  }

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
      {/* Page Header */}
      <div className="mb-8">
        <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
          <div>
            <h1 className="text-2xl font-bold text-secondary-900">
              Export Templates
            </h1>
            <p className="text-secondary-600 mt-1">
              Manage and export banking account data using predefined templates
            </p>
          </div>
          
          <div className="flex items-center gap-3">
            <Button
              variant="outline"
              onClick={handleRefreshAll}
              loading={isRefetching}
              icon={RefreshCw}
            >
              Refresh
            </Button>
            <Button
              variant="primary"
              icon={Plus}
              disabled // Placeholder for future functionality
            >
              New Template
            </Button>
          </div>
        </div>
      </div>

      {/* Filters and Search */}
      <div className="mb-6">
        <div className="flex flex-col sm:flex-row gap-4">
          {/* Search */}
          <div className="flex-1 relative">
            <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
              <Search className="h-4 w-4 text-secondary-400" />
            </div>
            <input
              type="text"
              placeholder="Search templates..."
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
              className="form-input pl-10"
            />
          </div>
          
          {/* Template Type Filter */}
          <div className="sm:w-48">
            <select
              value={selectedType}
              onChange={(e) => setSelectedType(e.target.value as TemplateType | 'ALL')}
              className="form-input"
            >
              {TEMPLATE_TYPE_OPTIONS.map((option) => (
                <option key={option.value} value={option.value}>
                  {option.label}
                </option>
              ))}
            </select>
          </div>
        </div>
      </div>

      {/* Templates Grid */}
      {isLoading ? (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {[...Array(6)].map((_, i) => (
            <Card key={i} className="p-6">
              <div className="animate-pulse space-y-4">
                <div className="h-4 bg-secondary-200 rounded w-3/4"></div>
                <div className="h-3 bg-secondary-200 rounded w-1/2"></div>
                <div className="space-y-2">
                  <div className="h-3 bg-secondary-200 rounded"></div>
                  <div className="h-3 bg-secondary-200 rounded w-5/6"></div>
                </div>
                <div className="flex justify-between pt-4">
                  <div className="h-8 bg-secondary-200 rounded w-20"></div>
                  <div className="h-8 bg-secondary-200 rounded w-16"></div>
                </div>
              </div>
            </Card>
          ))}
        </div>
      ) : filteredTemplates.length === 0 ? (
        <Card className="p-8 text-center">
          <div className="text-secondary-400 mb-4">
            <Filter className="w-12 h-12 mx-auto" />
          </div>
          <h3 className="text-lg font-medium text-secondary-900 mb-2">
            No templates found
          </h3>
          <p className="text-secondary-600">
            {searchTerm || selectedType !== 'ALL'
              ? 'Try adjusting your search criteria or filters'
              : 'No export templates are available at the moment'}
          </p>
        </Card>
      ) : (
        <>
          {/* Results Summary */}
          <div className="mb-4 text-sm text-secondary-600">
            Showing {filteredTemplates.length} of {templatesData?.totalCount || 0} templates
            {templatesData?.timestamp && (
              <span className="ml-2">
                • Last updated {new Date(templatesData.timestamp).toLocaleTimeString()}
              </span>
            )}
          </div>
          
          {/* Templates Grid */}
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
            {filteredTemplates.map((template) => (
              <ExportTemplateCard
                key={template.id}
                template={template}
                onExport={handleExport}
                onRefreshSize={handleRefreshSize}
                refreshingSize={refreshingTemplates.has(template.id)}
              />
            ))}
          </div>
        </>
      )}
    </div>
  );
}