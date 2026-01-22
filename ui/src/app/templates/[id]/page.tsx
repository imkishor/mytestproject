'use client';

import React, { useState } from 'react';
import { useParams, useRouter } from 'next/navigation';
import { ArrowLeft, Download, RefreshCw, Calendar, FileText, Database, Settings } from 'lucide-react';
import { useExportTemplate, useDataSize, useInitiateExport, useRefreshDataSize } from '@/hooks/useExportTemplates';
import { ExportFormData, ExportFormat } from '@/types/api';
import { Card, CardHeader, CardTitle, CardDescription, CardContent, CardFooter } from '@/components/ui/Card';
import Button from '@/components/ui/Button';
import LoadingSpinner from '@/components/ui/LoadingSpinner';
import DataSizeDisplay from '@/components/DataSizeDisplay';
import { formatDistanceToNow } from 'date-fns';

const EXPORT_FORMATS: { value: ExportFormat; label: string; description: string }[] = [
  { value: 'CSV', label: 'CSV', description: 'Comma-separated values, ideal for spreadsheets' },
  { value: 'XLSX', label: 'Excel', description: 'Microsoft Excel format with formatting' },
  { value: 'PDF', label: 'PDF', description: 'Portable document format for reports' },
  { value: 'JSON', label: 'JSON', description: 'JavaScript Object Notation for APIs' },
];

export default function TemplateDetailPage() {
  const params = useParams();
  const router = useRouter();
  const templateId = params?.id as string;
  
  const [exportForm, setExportForm] = useState<ExportFormData>({
    templateId,
    format: 'CSV',
    includeHeaders: true,
    compressionEnabled: false,
  });
  
  const [showAdvancedOptions, setShowAdvancedOptions] = useState(false);

  // Fetch template details
  const {
    data: template,
    isLoading: templateLoading,
    error: templateError,
  } = useExportTemplate(templateId);

  // Fetch data size with current filters
  const {
    data: sizeData,
    isLoading: sizeLoading,
    error: sizeError,
    refetch: refetchSize,
  } = useDataSize(templateId, {
    startDate: exportForm.startDate,
    endDate: exportForm.endDate,
    accountIds: exportForm.accountIds?.join(','),
  });

  // Mutations
  const initiateExportMutation = useInitiateExport();
  const refreshDataSizeMutation = useRefreshDataSize();

  const handleExport = async () => {
    try {
      const result = await initiateExportMutation.mutateAsync({
        templateId,
        request: {
          format: exportForm.format,
          startDate: exportForm.startDate,
          endDate: exportForm.endDate,
          accountIds: exportForm.accountIds,
          includeHeaders: exportForm.includeHeaders,
          compressionEnabled: exportForm.compressionEnabled,
          notificationEmail: exportForm.notificationEmail,
        },
      });
      
      // Navigate to export status page
      router.push(`/exports/${result.operationId}`);
    } catch (error) {
      console.error('Export failed:', error);
    }
  };

  const handleRefreshSize = async () => {
    try {
      await refreshDataSizeMutation.mutateAsync({
        templateId,
        params: {
          startDate: exportForm.startDate,
          endDate: exportForm.endDate,
          accountIds: exportForm.accountIds?.join(','),
          useCache: false,
        },
      });
    } catch (error) {
      console.error('Size refresh failed:', error);
    }
  };

  const updateExportForm = (updates: Partial<ExportFormData>) => {
    setExportForm(prev => ({ ...prev, ...updates }));
  };

  if (templateLoading) {
    return (
      <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <LoadingSpinner size="lg" text="Loading template details..." center />
      </div>
    );
  }

  if (templateError || !template) {
    return (
      <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <Card className="p-8 text-center">
          <div className="text-error-600 mb-4">
            <FileText className="w-12 h-12 mx-auto" />
          </div>
          <h3 className="text-lg font-medium text-secondary-900 mb-2">
            Template not found
          </h3>
          <p className="text-secondary-600 mb-4">
            The requested export template could not be loaded.
          </p>
          <Button onClick={() => router.push('/')} icon={ArrowLeft}>
            Back to Templates
          </Button>
        </Card>
      </div>
    );
  }

  const getTemplateTypeLabel = (type: string): string => {
    const labels: Record<string, string> = {
      ACCOUNT_SUMMARY: 'Account Summary',
      TRANSACTION_DETAIL: 'Transaction Detail',
      BALANCE_REPORT: 'Balance Report',
      CUSTOMER_INFO: 'Customer Info',
    };
    return labels[type] || type;
  };

  return (
    <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
      {/* Header */}
      <div className="mb-8">
        <div className="flex items-center gap-4 mb-4">
          <Button
            variant="ghost"
            onClick={() => router.push('/')}
            icon={ArrowLeft}
            size="sm"
          >
            Back
          </Button>
          
          <div className="flex-1">
            <h1 className="text-2xl font-bold text-secondary-900">
              {template.name}
            </h1>
            <div className="flex items-center gap-2 mt-1">
              <span className="text-sm text-secondary-600">
                {getTemplateTypeLabel(template.templateType)} • v{template.version}
              </span>
              {!template.isActive && (
                <span className="inline-flex items-center px-2 py-1 rounded-md text-xs font-medium bg-error-100 text-error-700 border border-error-200">
                  Inactive
                </span>
              )}
            </div>
          </div>
        </div>
        
        {template.description && (
          <p className="text-secondary-600">{template.description}</p>
        )}
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
        {/* Template Information */}
        <div className="lg:col-span-2 space-y-6">
          {/* Data Size Information */}
          <Card>
            <CardHeader>
              <CardTitle className="flex items-center gap-2">
                <Database className="w-5 h-5" />
                Data Size Information
              </CardTitle>
              <CardDescription>
                Current size based on selected filters
              </CardDescription>
            </CardHeader>
            <CardContent>
              <DataSizeDisplay
                data={sizeData}
                loading={sizeLoading}
                error={sizeError?.message}
                onRefresh={handleRefreshSize}
                refreshing={refreshDataSizeMutation.isPending}
                showDetails
              />
            </CardContent>
          </Card>

          {/* Template Fields */}
          {template.fields && template.fields.length > 0 && (
            <Card>
              <CardHeader>
                <CardTitle>Template Fields</CardTitle>
                <CardDescription>
                  {template.fields.length} fields will be included in the export
                </CardDescription>
              </CardHeader>
              <CardContent>
                <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
                  {template.fields.map((field, index) => (
                    <div
                      key={index}
                      className="flex items-center justify-between p-3 bg-secondary-50 rounded-lg"
                    >
                      <div>
                        <div className="font-medium text-sm">
                          {field.displayName || field.name}
                        </div>
                        <div className="text-xs text-secondary-600">
                          {field.dataType}
                          {field.isRequired && ' • Required'}
                        </div>
                      </div>
                    </div>
                  ))}
                </div>
              </CardContent>
            </Card>
          )}

          {/* Template Metadata */}
          <Card>
            <CardHeader>
              <CardTitle>Template Information</CardTitle>
            </CardHeader>
            <CardContent>
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4 text-sm">
                <div className="flex items-center gap-2">
                  <Calendar className="w-4 h-4 text-secondary-400" />
                  <div>
                    <div className="text-secondary-600">Created</div>
                    <div className="font-medium">
                      {formatDistanceToNow(new Date(template.createdDate), { addSuffix: true })}
                    </div>
                  </div>
                </div>
                
                {template.lastModifiedDate && (
                  <div className="flex items-center gap-2">
                    <FileText className="w-4 h-4 text-secondary-400" />
                    <div>
                      <div className="text-secondary-600">Last Modified</div>
                      <div className="font-medium">
                        {formatDistanceToNow(new Date(template.lastModifiedDate), { addSuffix: true })}
                      </div>
                    </div>
                  </div>
                )}
              </div>
            </CardContent>
          </Card>
        </div>

        {/* Export Configuration */}
        <div className="space-y-6">
          <Card>
            <CardHeader>
              <CardTitle>Export Configuration</CardTitle>
              <CardDescription>
                Configure your export settings
              </CardDescription>
            </CardHeader>
            <CardContent className="space-y-4">
              {/* Format Selection */}
              <div>
                <label className="form-label">Export Format</label>
                <select
                  value={exportForm.format}
                  onChange={(e) => updateExportForm({ format: e.target.value as ExportFormat })}
                  className="form-input"
                >
                  {EXPORT_FORMATS.map((format) => (
                    <option key={format.value} value={format.value}>
                      {format.label}
                    </option>
                  ))}
                </select>
                <p className="text-xs text-secondary-600 mt-1">
                  {EXPORT_FORMATS.find(f => f.value === exportForm.format)?.description}
                </p>
              </div>

              {/* Date Range */}
              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="form-label">Start Date</label>
                  <input
                    type="date"
                    value={exportForm.startDate || ''}
                    onChange={(e) => updateExportForm({ startDate: e.target.value || undefined })}
                    className="form-input"
                  />
                </div>
                <div>
                  <label className="form-label">End Date</label>
                  <input
                    type="date"
                    value={exportForm.endDate || ''}
                    onChange={(e) => updateExportForm({ endDate: e.target.value || undefined })}
                    className="form-input"
                  />
                </div>
              </div>

              {/* Advanced Options Toggle */}
              <Button
                variant="ghost"
                size="sm"
                onClick={() => setShowAdvancedOptions(!showAdvancedOptions)}
                icon={Settings}
                className="w-full justify-center"
              >
                {showAdvancedOptions ? 'Hide' : 'Show'} Advanced Options
              </Button>

              {/* Advanced Options */}
              {showAdvancedOptions && (
                <div className="space-y-4 pt-4 border-t border-secondary-200">
                  <div className="flex items-center gap-2">
                    <input
                      type="checkbox"
                      id="includeHeaders"
                      checked={exportForm.includeHeaders}
                      onChange={(e) => updateExportForm({ includeHeaders: e.target.checked })}
                      className="rounded border-secondary-300 text-primary-600 focus:ring-primary-500"
                    />
                    <label htmlFor="includeHeaders" className="text-sm text-secondary-700">
                      Include column headers
                    </label>
                  </div>
                  
                  <div className="flex items-center gap-2">
                    <input
                      type="checkbox"
                      id="compressionEnabled"
                      checked={exportForm.compressionEnabled}
                      onChange={(e) => updateExportForm({ compressionEnabled: e.target.checked })}
                      className="rounded border-secondary-300 text-primary-600 focus:ring-primary-500"
                    />
                    <label htmlFor="compressionEnabled" className="text-sm text-secondary-700">
                      Enable compression
                    </label>
                  </div>
                  
                  <div>
                    <label className="form-label">Notification Email (Optional)</label>
                    <input
                      type="email"
                      value={exportForm.notificationEmail || ''}
                      onChange={(e) => updateExportForm({ notificationEmail: e.target.value || undefined })}
                      placeholder="email@example.com"
                      className="form-input"
                    />
                  </div>
                </div>
              )}
            </CardContent>
            <CardFooter>
              <Button
                onClick={handleExport}
                loading={initiateExportMutation.isPending}
                disabled={!template.isActive}
                icon={Download}
                fullWidth
              >
                Start Export
              </Button>
            </CardFooter>
          </Card>
        </div>
      </div>
    </div>
  );
}