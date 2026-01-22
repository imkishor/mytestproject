import React from 'react';
import { clsx } from 'clsx';
import { RefreshCw, Clock, Database, AlertTriangle } from 'lucide-react';
import { DataSizeInfo } from '@/types/api';
import { formatDistanceToNow } from 'date-fns';
import Button from './ui/Button';
import LoadingSpinner from './ui/LoadingSpinner';

interface DataSizeDisplayProps {
  data?: DataSizeInfo;
  loading?: boolean;
  error?: string | null;
  onRefresh?: () => void;
  refreshing?: boolean;
  compact?: boolean;
  showDetails?: boolean;
  className?: string;
}

const DataSizeDisplay: React.FC<DataSizeDisplayProps> = ({
  data,
  loading = false,
  error,
  onRefresh,
  refreshing = false,
  compact = false,
  showDetails = true,
  className,
}) => {
  const formatBytes = (bytes: number): string => {
    if (bytes === 0) return '0 Bytes';
    const k = 1024;
    const sizes = ['Bytes', 'KB', 'MB', 'GB'];
    const i = Math.floor(Math.log(bytes) / Math.log(k));
    return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
  };

  const formatRowCount = (count: number): string => {
    if (count < 1000) return count.toString();
    if (count < 1000000) return (count / 1000).toFixed(1) + 'K';
    return (count / 1000000).toFixed(1) + 'M';
  };

  const getRowCountColor = (count: number): string => {
    if (count < 1000) return 'text-success-600';
    if (count < 10000) return 'text-warning-600';
    return 'text-error-600';
  };

  const getCacheStatus = (): { text: string; color: string; icon: React.ReactNode } => {
    if (!data) return { text: 'Unknown', color: 'text-secondary-500', icon: null };
    
    if (data.isCached) {
      const isExpired = data.cacheExpiresAt && new Date(data.cacheExpiresAt) < new Date();
      return {
        text: isExpired ? 'Expired' : 'Cached',
        color: isExpired ? 'text-warning-600' : 'text-success-600',
        icon: <Database className="w-3 h-3" />,
      };
    }
    
    return {
      text: 'Live',
      color: 'text-primary-600',
      icon: <RefreshCw className="w-3 h-3" />,
    };
  };

  if (loading) {
    return (
      <div className={clsx('flex items-center gap-2', className)}>
        <LoadingSpinner size="sm" text={compact ? undefined : 'Calculating size...'} />
      </div>
    );
  }

  if (error) {
    return (
      <div className={clsx('flex items-center gap-2 text-error-600', className)}>
        <AlertTriangle className="w-4 h-4" />
        <span className="text-sm">
          {compact ? 'Error' : error}
        </span>
        {onRefresh && (
          <Button
            variant="ghost"
            size="sm"
            onClick={onRefresh}
            loading={refreshing}
            icon={RefreshCw}
            className="text-error-600 hover:text-error-700"
          >
            Retry
          </Button>
        )}
      </div>
    );
  }

  if (!data) {
    return (
      <div className={clsx('flex items-center gap-2 text-secondary-500', className)}>
        <Database className="w-4 h-4" />
        <span className="text-sm">No size data available</span>
        {onRefresh && (
          <Button
            variant="ghost"
            size="sm"
            onClick={onRefresh}
            loading={refreshing}
            icon={RefreshCw}
          >
            Calculate
          </Button>
        )}
      </div>
    );
  }

  const cacheStatus = getCacheStatus();
  const calculatedTime = formatDistanceToNow(new Date(data.calculatedAt), { addSuffix: true });

  if (compact) {
    return (
      <div className={clsx('flex items-center gap-2', className)}>
        <div className="flex items-center gap-1">
          <Database className="w-4 h-4 text-secondary-400" />
          <span className={clsx('font-medium', getRowCountColor(data.rowCount))}>
            {formatRowCount(data.rowCount)} rows
          </span>
        </div>
        
        {data.estimatedSizeBytes && (
          <span className="text-sm text-secondary-600">
            ({formatBytes(data.estimatedSizeBytes)})
          </span>
        )}
        
        <div className={clsx('flex items-center gap-1', cacheStatus.color)}>
          {cacheStatus.icon}
          <span className="text-xs">{cacheStatus.text}</span>
        </div>
        
        {onRefresh && (
          <Button
            variant="ghost"
            size="sm"
            onClick={onRefresh}
            loading={refreshing}
            icon={RefreshCw}
            className="ml-auto"
          />
        )}
      </div>
    );
  }

  return (
    <div className={clsx('space-y-3', className)}>
      {/* Main Size Information */}
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-3">
          <div className="flex items-center gap-2">
            <Database className="w-5 h-5 text-secondary-400" />
            <div>
              <div className={clsx('text-lg font-semibold', getRowCountColor(data.rowCount))}>
                {data.rowCount.toLocaleString()} rows
              </div>
              {data.estimatedSizeBytes && (
                <div className="text-sm text-secondary-600">
                  Estimated size: {formatBytes(data.estimatedSizeBytes)}
                </div>
              )}
            </div>
          </div>
        </div>
        
        {onRefresh && (
          <Button
            variant="outline"
            size="sm"
            onClick={onRefresh}
            loading={refreshing}
            icon={RefreshCw}
          >
            Refresh
          </Button>
        )}
      </div>

      {/* Details */}
      {showDetails && (
        <div className="grid grid-cols-1 md:grid-cols-3 gap-3 text-sm">
          <div className="flex items-center gap-2">
            <Clock className="w-4 h-4 text-secondary-400" />
            <div>
              <div className="text-secondary-600">Calculated</div>
              <div className="font-medium">{calculatedTime}</div>
            </div>
          </div>
          
          <div className="flex items-center gap-2">
            {cacheStatus.icon}
            <div>
              <div className="text-secondary-600">Status</div>
              <div className={clsx('font-medium', cacheStatus.color)}>
                {cacheStatus.text}
              </div>
            </div>
          </div>
          
          {data.calculationDurationMs && (
            <div className="flex items-center gap-2">
              <RefreshCw className="w-4 h-4 text-secondary-400" />
              <div>
                <div className="text-secondary-600">Duration</div>
                <div className="font-medium">{data.calculationDurationMs}ms</div>
              </div>
            </div>
          )}
        </div>
      )}

      {/* Applied Filters */}
      {data.filters && showDetails && (
        <div className="border-t border-secondary-200 pt-3">
          <div className="text-sm text-secondary-600 mb-2">Applied Filters:</div>
          <div className="flex flex-wrap gap-2">
            {data.filters.startDate && (
              <span className="px-2 py-1 bg-secondary-100 text-secondary-700 rounded text-xs">
                From: {data.filters.startDate}
              </span>
            )}
            {data.filters.endDate && (
              <span className="px-2 py-1 bg-secondary-100 text-secondary-700 rounded text-xs">
                To: {data.filters.endDate}
              </span>
            )}
            {data.filters.accountIds && data.filters.accountIds.length > 0 && (
              <span className="px-2 py-1 bg-secondary-100 text-secondary-700 rounded text-xs">
                Accounts: {data.filters.accountIds.length}
              </span>
            )}
          </div>
        </div>
      )}
    </div>
  );
};

export default DataSizeDisplay;