// API Types based on OpenAPI specification

export type ContextType = 'payment' | 'beneficiary';

export type PaymentDocumentType = 'invoice' | 'receipt' | 'authorization' | 'supporting_document';

export type BeneficiaryDocumentType = 'identity_proof' | 'address_proof' | 'bank_statement' | 'tax_document' | 'kyc_document';

export type DocumentType = PaymentDocumentType | BeneficiaryDocumentType;

export type ProcessingStatus = 'uploading' | 'processing' | 'completed' | 'failed';

export type VirusScanStatus = 'pending' | 'clean' | 'infected' | 'failed';

export type VerificationStatus = 'pending' | 'approved' | 'rejected' | 'expired';

export type AuditAction = 'upload' | 'download' | 'delete' | 'view' | 'approve' | 'reject';

export interface FileUploadRequest {
  file: File;
  documentType: DocumentType;
  description?: string;
  expiryDate?: string; // For beneficiary documents
}

export interface FileUploadResponse {
  documentId: string;
  fileName: string;
  fileSize: number;
  contentType: string;
  contextType: ContextType;
  contextId: string;
  documentType: DocumentType;
  status: ProcessingStatus;
  uploadedAt: string;
  uploadedBy: string;
  virusScanStatus: VirusScanStatus;
}

export interface DocumentInfo {
  documentId: string;
  fileName: string;
  fileSize: number;
  contentType: string;
  documentType: DocumentType;
  description?: string;
  status: VerificationStatus;
  uploadedAt: string;
  uploadedBy: string;
  expiryDate?: string;
  virusScanStatus: VirusScanStatus;
}

export interface DocumentStatus {
  documentId: string;
  processingStatus: ProcessingStatus;
  virusScanStatus: VirusScanStatus;
  verificationStatus: VerificationStatus;
  processingProgress: number;
  lastUpdated: string;
  messages: string[];
}

export interface UploadConfig {
  context: ContextType;
  maxFileSize: number;
  allowedMimeTypes: string[];
  allowedExtensions: string[];
  allowedDocumentTypes: string[];
  virusScanEnabled: boolean;
  encryptionEnabled: boolean;
  retentionPeriodDays: number;
}

export interface ValidationError {
  field: string;
  rejectedValue?: string;
  message: string;
}

export interface ErrorResponse {
  error: string;
  message: string;
  timestamp: string;
  path: string;
  details?: Record<string, any>;
  validationErrors?: ValidationError[];
}

export interface AuditLogEntry {
  auditId: string;
  documentId?: string;
  contextType: ContextType;
  contextId: string;
  action: AuditAction;
  userId: string;
  timestamp: string;
  ipAddress: string;
  userAgent?: string;
  details?: Record<string, any>;
}

export interface Pageable {
  sort: {
    empty: boolean;
    sorted: boolean;
    unsorted: boolean;
  };
  offset: number;
  pageNumber: number;
  pageSize: number;
  paged: boolean;
  unpaged: boolean;
}

export interface AuditLogResponse {
  content: AuditLogEntry[];
  pageable: Pageable;
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
}

export interface ApiError extends Error {
  status?: number;
  code?: string;
  details?: ErrorResponse;
}

// Upload progress tracking
export interface UploadProgress {
  documentId?: string;
  fileName: string;
  progress: number;
  status: 'uploading' | 'processing' | 'completed' | 'error';
  error?: string;
}

// Form data interfaces
export interface PaymentUploadFormData {
  paymentId: string;
  file: File;
  documentType: PaymentDocumentType;
  description?: string;
}

export interface BeneficiaryUploadFormData {
  beneficiaryId: string;
  file: File;
  documentType: BeneficiaryDocumentType;
  description?: string;
  expiryDate?: string;
}

// Query parameters
export interface GetDocumentsParams {
  documentType?: DocumentType;
  status?: VerificationStatus;
}

export interface GetAuditLogsParams {
  contextType?: ContextType;
  contextId?: string;
  userId?: string;
  startDate?: string;
  endDate?: string;
  page?: number;
  size?: number;
}

// API Response wrappers
export interface ApiResponse<T> {
  data: T;
  status: number;
  statusText: string;
}

export interface PaginatedResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
  first: boolean;
  last: boolean;
  empty: boolean;
}