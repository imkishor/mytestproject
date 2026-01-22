'use client';

import React, { useEffect } from 'react';
import { useParams, useRouter } from 'next/navigation';
import { useQuery } from '@tanstack/react-query';
import { ArrowLeft, Download, CheckCircle, XCircle, Clock, AlertCircle } from 'lucide-react';
import { exportTemplatesApi } from '@/lib/api-client';
import { ExportOperationStatus } from '@/types/api';
import { Card, CardHeader, CardTitle, CardDescription, CardContent, CardFooter } from '@/components/ui/Card';
import Button from '@/components/ui/Button';
import LoadingSpinner from '@/components/ui/LoadingSpinner';
import { formatDistanceToNow } from 'date-fns';

const STATUS_CONFIG = {
  INITIATED: {
    icon: Clock,
    color: 'text-secondary-600',
    bgColor: 'bg-secondary-100',
    label: 'Initiated',
    description: 'Export request has been received and queued for processing',
  },
  IN_PROGRESS: {
    icon: LoadingSpinner,
    color: 'text-primary-600',
    bgColor: 'bg-primary-100',
    label: 'In Progress',
    description: 'Export is currently being processed',
  },
  COMPLETED: {
    icon: CheckCircle,
    color: 'text-success-600',
    bgColor: 'bg-success-100',
    label: 'Completed',
    description: 'Export has been completed successfully',
  },
  FAILED: {
    icon: XCircle,
    color: 'text-error-600',
    bgColor: 'bg-error-100',
    label: 'Failed',
    description: 'Export failed due to an error',
  },
  CANCELLED: {
    icon: XCircle,
    color: 'text-warning-600',
    bgColor: 'bg-warning-100',
    label: 'Cancelled',
    description: 'Export was cancelled by user or system',
  },
};

export default function ExportStatusPage() {
  const params = useParams();
  const router = useRouter();
  const operationId = params?.operationId as string;

  // Fetch export status with auto-refresh for active operations
  const {
    data: exportStatus,
    isLoading,
    error,
    refetch,
  } = useQuery({
    queryKey: ['export-status', operationId],
    queryFn: () => exportTemplatesApi.getExportStatus(operationId),
    enabled: !!operationId,
    refetchInterval: (data) => {
      // Auto-refresh every 2 seconds for active operations
      if (data?.status === 'INITIATED' || data?.status === 'IN_PROGRESS') {
        return 2000;
      }
      return false;
    },
    staleTime: 1000, // Consider data stale after 1 second for active operations
  });

  const statusConfig = exportStatus ? STATUS_CONFIG[exportStatus.status] : null;

  const formatBytes = (bytes: number): string => {
    if (bytes === 0) return '0 Bytes';
    const k = 1024;
    const sizes = ['Bytes', 'KB', 'MB', 'GB'];
    const i = Math.floor(Math.log(bytes) / Math.log(k));
    return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
  };

  const formatDuration = (startTime: string, endTime?: string): string => {
    const start = new Date(startTime);
    const end = endTime ? new Date(endTime) : new Date();
    const durationMs = end.getTime() - start.getTime();
    
    if (durationMs < 1000) return `${durationMs}ms`;
    if (durationMs < 60000) return `${Math.round(durationMs / 1000)}s`;
    return `${Math.round(durationMs / 60000)}m`;
  };

  const handleDownload = () => {
    if (exportStatus?.downloadUrl) {
      window.open(exportStatus.downloadUrl, '_blank');
    }
  };

  if (isLoading) {
    return (
      <div className="max-w-2xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <LoadingSpinner size="lg" text="Loading export status..." center />
      </div>
    );
  }

  if (error || !exportStatus) {
    return (
      <div className="max-w-2xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <Card className="p-8 text-center">
          <div className="text-error-600 mb-4">
            <AlertCircle className="w-12 h-12 mx-auto" />
          </div>
          <h3 className="text-lg font-medium text-secondary-900 mb-2">
            Export status not found
          </h3>
          <p className="text-secondary-600 mb-4">
            The requested export operation could not be found or has expired.
          </p>
          <Button onClick={() => router.push('/')} icon={ArrowLeft}>
            Back to Templates
          </Button>
        </Card>
      </div>
    );
  }

  return (
    <div className="max-w-2xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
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
              Export Status
            </h1>
            <p className="text-secondary-600 mt-1">
              Operation ID: {operationId}
            </p>
          </div>
        </div>
      </div>

      {/* Status Card */}
      <Card className="mb-6">
        <CardHeader>
          <div className="flex items-center gap-3">
            {statusConfig && (
              <div className={`p-2 rounded-full ${statusConfig.bgColor}`}>
                {statusConfig.icon === LoadingSpinner ? (
                  <LoadingSpinner size="sm" className={statusConfig.color} />
                ) : (
                  <statusConfig.icon className={`w-5 h-5 ${statusConfig.color}`} />
                )}
              </div>
            )}
            <div>
              <CardTitle className={statusConfig?.color}>
                {statusConfig?.label}
              </CardTitle>
              <CardDescription>
                {statusConfig?.description}
              </CardDescription>
            </div>
          </div>
        </CardHeader>
        
        {/* Progress Bar (for in-progress exports) */}
        {exportStatus.status === 'IN_PROGRESS' && exportStatus.progress && (
          <CardContent>
            <div className="space-y-2">
              <div className="flex justify-between text-sm">
                <span>Progress</span>
                <span>{Math.round(exportStatus.progress.percentComplete || 0)}%</span>
              </div>
              <div className="w-full bg-secondary-200 rounded-full h-2">
                <div
                  className="bg-primary-600 h-2 rounded-full transition-all duration-300"
                  style={{ width: `${exportStatus.progress.percentComplete || 0}%` }}
                />
              </div>
              {exportStatus.progress.processedRows && exportStatus.progress.totalRows && (
                <div className="text-xs text-secondary-600 text-center">
                  {exportStatus.progress.processedRows.toLocaleString()} of{' '}
                  {exportStatus.progress.totalRows.toLocaleString()} rows processed
                </div>
              )}
            </div>
          </CardContent>
        )}
      </Card>

      {/* Details Card */}
      <Card className="mb-6">
        <CardHeader>
          <CardTitle>Export Details</CardTitle>
        </CardHeader>
        <CardContent>
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4 text-sm">
            <div>
              <div className="text-secondary-600">Created</div>
              <div className="font-medium">
                {formatDistanceToNow(new Date(exportStatus.createdAt), { addSuffix: true })}
              </div>
            </div>
            
            {exportStatus.startedAt && (
              <div>
                <div className="text-secondary-600">Started</div>
                <div className="font-medium">
                  {formatDistanceToNow(new Date(exportStatus.startedAt), { addSuffix: true })}
                </div>
              </div>
            )}
            
            {exportStatus.completedAt && (
              <div>
                <div className="text-secondary-600">Completed</div>
                <div className="font-medium">
                  {formatDistanceToNow(new Date(exportStatus.completedAt), { addSuffix: true })}
                </div>
              </div>
            )}
            
            {exportStatus.startedAt && (
              <div>
                <div className="text-secondary-600">Duration</div>
                <div className="font-medium">
                  {formatDuration(exportStatus.startedAt, exportStatus.completedAt)}
                </div>
              </div>
            )}
            
            {exportStatus.fileSize && (
              <div>
                <div className="text-secondary-600">File Size</div>
                <div className="font-medium">
                  {formatBytes(exportStatus.fileSize)}
                </div>
              </div>
            )}
          </div>
          
          {/* Error Message */}
          {exportStatus.status === 'FAILED' && exportStatus.errorMessage && (
            <div className="mt-4 p-3 bg-error-50 border border-error-200 rounded-lg">
              <div className="text-sm text-error-800">
                <strong>Error:</strong> {exportStatus.errorMessage}
              </div>
            </div>
          )}
        </CardContent>
        
        {/* Actions */}
        <CardFooter justify="between">
          <Button
            variant="outline"
            onClick={() => refetch()}
            icon={Clock}
            size="sm"
          >
            Refresh Status
          </Button>
          
          {exportStatus.status === 'COMPLETED' && exportStatus.downloadUrl && (
            <Button
              onClick={handleDownload}
              icon={Download}
            >
              Download File
            </Button>
          )}
        </CardFooter>
      </Card>

      {/* Auto-refresh indicator */}
      {(exportStatus.status === 'INITIATED' || exportStatus.status === 'IN_PROGRESS') && (
        <div className="text-center text-sm text-secondary-600">
          <div className="flex items-center justify-center gap-2">
            <div className="w-2 h-2 bg-primary-600 rounded-full animate-pulse"></div>
            <span>Auto-refreshing every 2 seconds</span>
          </div>
        </div>
      )}
    </div>
  );
}