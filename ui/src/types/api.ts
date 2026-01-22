// API Response Types based on OpenAPI specification

export interface ExportTemplateInfo {
  id: string;
  name: string;
  description?: string;
  templateType: 'ACCOUNT_SUMMARY' | 'TRANSACTION_DETAIL' | 'BALANCE_REPORT' | 'CUSTOMER_INFO';
  version: string;
  createdDate: string;
  lastModifiedDate?: string;
  isActive?: boolean;
  size?: DataSizeInfo;
  fields?: TemplateField[];
}

export interface DataSizeInfo {
  rowCount: number;
  estimatedSizeBytes?: number;
  calculatedAt: string;
  isCached?: boolean;
  cacheExpiresAt?: string;
  calculationDurationMs?: number;
  filters?: AppliedFilters;
}

export interface TemplateField {
  name: string;
  displayName?: string;
  dataType: 'STRING' | 'NUMBER' | 'DATE' | 'BOOLEAN' | 'CURRENCY';
  isRequired?: boolean;
  maxLength?: number;
}

export interface AppliedFilters {
  startDate?: string;
  endDate?: string;
  accountIds?: string[];
  additionalFilters?: Record<string, any>;
}

export interface ExportRequest {
  format: 'CSV' | 'XLSX' | 'PDF' | 'JSON';
  startDate?: string;
  endDate?: string;
  accountIds?: string[];
  includeHeaders?: boolean;
  compressionEnabled?: boolean;
  notificationEmail?: string;
}

export interface ExportOperationResponse {
  operationId: string;
  status: 'INITIATED' | 'IN_PROGRESS' | 'COMPLETED' | 'FAILED' | 'CANCELLED';
  estimatedCompletionTime: string;
  expectedRowCount?: number;
}

export interface ExportOperationStatus {
  operationId: string;
  status: 'INITIATED' | 'IN_PROGRESS' | 'COMPLETED' | 'FAILED' | 'CANCELLED';
  progress?: {
    processedRows?: number;
    totalRows?: number;
    percentComplete?: number;
  };
  createdAt: string;
  startedAt?: string;
  completedAt?: string;
  downloadUrl?: string;
  errorMessage?: string;
  fileSize?: number;
}

export interface ErrorResponse {
  error: {
    code: string;
    message: string;
    details?: string;
  };
  timestamp: string;
  path: string;
  traceId?: string;
}

export interface ExportTemplatesListResponse {
  templates: ExportTemplateInfo[];
  totalCount: number;
  timestamp: string;
}

// Query Parameters
export interface GetExportTemplatesParams {
  includeSize?: boolean;
  templateType?: ExportTemplateInfo['templateType'];
}

export interface GetDataSizeParams {
  startDate?: string;
  endDate?: string;
  accountIds?: string;
  useCache?: boolean;
}

// UI State Types
export interface LoadingState {
  isLoading: boolean;
  error?: string | null;
}

export interface ExportFormData {
  templateId: string;
  format: ExportRequest['format'];
  startDate?: string;
  endDate?: string;
  accountIds?: string[];
  includeHeaders: boolean;
  compressionEnabled: boolean;
  notificationEmail?: string;
}

// Utility Types
export type TemplateType = ExportTemplateInfo['templateType'];
export type ExportFormat = ExportRequest['format'];
export type OperationStatus = ExportOperationStatus['status'];