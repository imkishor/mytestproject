import React from 'react';
import Link from 'next/link';
import { clsx } from 'clsx';
import { Calendar, FileText, Eye, Download, MoreVertical } from 'lucide-react';
import { ExportTemplateInfo } from '@/types/api';
import { Card, CardHeader, CardTitle, CardDescription, CardContent, CardFooter } from './ui/Card';
import Button from './ui/Button';
import DataSizeDisplay from './DataSizeDisplay';
import { formatDistanceToNow } from 'date-fns';

interface ExportTemplateCardProps {
  template: ExportTemplateInfo;
  onExport?: (templateId: string) => void;
  onRefreshSize?: (templateId: string) => void;
  refreshingSize?: boolean;
  className?: string;
}

const ExportTemplateCard: React.FC<ExportTemplateCardProps> = ({
  template,
  onExport,
  onRefreshSize,
  refreshingSize = false,
  className,
}) => {
  const getTemplateTypeColor = (type: ExportTemplateInfo['templateType']): string => {
    const colors = {
      ACCOUNT_SUMMARY: 'bg-primary-100 text-primary-700 border-primary-200',
      TRANSACTION_DETAIL: 'bg-success-100 text-success-700 border-success-200',
      BALANCE_REPORT: 'bg-warning-100 text-warning-700 border-warning-200',
      CUSTOMER_INFO: 'bg-secondary-100 text-secondary-700 border-secondary-200',
    };
    return colors[type] || colors.CUSTOMER_INFO;
  };

  const getTemplateTypeLabel = (type: ExportTemplateInfo['templateType']): string => {
    const labels = {
      ACCOUNT_SUMMARY: 'Account Summary',
      TRANSACTION_DETAIL: 'Transaction Detail',
      BALANCE_REPORT: 'Balance Report',
      CUSTOMER_INFO: 'Customer Info',
    };
    return labels[type] || type;
  };

  const formatDate = (dateString: string): string => {
    try {
      return formatDistanceToNow(new Date(dateString), { addSuffix: true });
    } catch {
      return 'Unknown';
    }
  };

  const handleExport = (e: React.MouseEvent) => {
    e.preventDefault();
    e.stopPropagation();
    onExport?.(template.id);
  };

  const handleRefreshSize = (e: React.MouseEvent) => {
    e.preventDefault();
    e.stopPropagation();
    onRefreshSize?.(template.id);
  };

  return (
    <Link href={`/templates/${template.id}`} className="block">
      <Card
        hover
        className={clsx(
          'h-full transition-all duration-200',
          !template.isActive && 'opacity-75',
          className
        )}
      >
        <CardHeader>
          <div className="flex items-start justify-between">
            <div className="flex-1 min-w-0">
              <CardTitle className="truncate">{template.name}</CardTitle>
              <div className="flex items-center gap-2 mt-1">
                <span className={clsx(
                  'inline-flex items-center px-2 py-1 rounded-md text-xs font-medium border',
                  getTemplateTypeColor(template.templateType)
                )}>
                  {getTemplateTypeLabel(template.templateType)}
                </span>
                <span className="text-xs text-secondary-500">
                  v{template.version}
                </span>
                {!template.isActive && (
                  <span className="inline-flex items-center px-2 py-1 rounded-md text-xs font-medium bg-error-100 text-error-700 border border-error-200">
                    Inactive
                  </span>
                )}
              </div>
            </div>
            
            <div className="flex items-center gap-1">
              <Button
                variant="ghost"
                size="sm"
                onClick={handleExport}
                disabled={!template.isActive}
                icon={Download}
                className="opacity-0 group-hover:opacity-100 transition-opacity"
              />
              <Button
                variant="ghost"
                size="sm"
                icon={MoreVertical}
                className="opacity-0 group-hover:opacity-100 transition-opacity"
              />
            </div>
          </div>
          
          {template.description && (
            <CardDescription className="mt-2 line-clamp-2">
              {template.description}
            </CardDescription>
          )}
        </CardHeader>

        <CardContent>
          {/* Data Size Information */}
          <div className="mb-4">
            <DataSizeDisplay
              data={template.size}
              onRefresh={() => handleRefreshSize}
              refreshing={refreshingSize}
              compact
              showDetails={false}
            />
          </div>

          {/* Template Metadata */}
          <div className="space-y-2 text-sm">
            <div className="flex items-center gap-2 text-secondary-600">
              <Calendar className="w-4 h-4" />
              <span>Created {formatDate(template.createdDate)}</span>
            </div>
            
            {template.lastModifiedDate && (
              <div className="flex items-center gap-2 text-secondary-600">
                <FileText className="w-4 h-4" />
                <span>Modified {formatDate(template.lastModifiedDate)}</span>
              </div>
            )}
            
            {template.fields && (
              <div className="flex items-center gap-2 text-secondary-600">
                <Eye className="w-4 h-4" />
                <span>{template.fields.length} fields</span>
              </div>
            )}
          </div>
        </CardContent>

        <CardFooter border={false} justify="between">
          <Button
            variant="outline"
            size="sm"
            onClick={(e) => {
              e.preventDefault();
              e.stopPropagation();
              // Navigate to template details
            }}
            icon={Eye}
          >
            View Details
          </Button>
          
          <Button
            variant="primary"
            size="sm"
            onClick={handleExport}
            disabled={!template.isActive}
            icon={Download}
          >
            Export
          </Button>
        </CardFooter>
      </Card>
    </Link>
  );
};

export default ExportTemplateCard;