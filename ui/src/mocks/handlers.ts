import { http, HttpResponse } from 'msw';
import {
  FileUploadResponse,
  DocumentInfo,
  DocumentStatus,
  UploadConfig,
  AuditLogResponse,
  ErrorResponse,
} from '@/types/api';

const baseURL = process.env.NEXT_PUBLIC_API_BASE_URL || 'https://api.bank.com/v1';

// Mock data generators
function generateDocumentId(): string {
  return `doc-${Math.random().toString(36).substr(2, 9)}`;
}

function generateFileUploadResponse(contextType: 'payment' | 'beneficiary', contextId: string, fileName: string): FileUploadResponse {
  return {
    documentId: generateDocumentId(),
    fileName,
    fileSize: Math.floor(Math.random() * 5000000) + 100000, // 100KB to 5MB
    contentType: fileName.endsWith('.pdf') ? 'application/pdf' : 
                 fileName.endsWith('.jpg') || fileName.endsWith('.jpeg') ? 'image/jpeg' :
                 fileName.endsWith('.png') ? 'image/png' : 'application/octet-stream',
    contextType,
    contextId,
    documentType: contextType === 'payment' ? 'invoice' : 'identity_proof',
    status: 'completed',
    uploadedAt: new Date().toISOString(),
    uploadedBy: 'user@example.com',
    virusScanStatus: 'clean',
  };
}

function generateDocumentInfo(): DocumentInfo {
  const docTypes = ['invoice', 'receipt', 'identity_proof', 'address_proof'];
  const statuses = ['pending', 'approved', 'rejected'];
  
  return {
    documentId: generateDocumentId(),
    fileName: `document-${Math.random().toString(36).substr(2, 6)}.pdf`,
    fileSize: Math.floor(Math.random() * 5000000) + 100000,
    contentType: 'application/pdf',
    documentType: docTypes[Math.floor(Math.random() * docTypes.length)] as any,
    description: 'Sample document description',
    status: statuses[Math.floor(Math.random() * statuses.length)] as any,
    uploadedAt: new Date(Date.now() - Math.random() * 30 * 24 * 60 * 60 * 1000).toISOString(),
    uploadedBy: 'user@example.com',
    virusScanStatus: 'clean',
  };
}

// Request handlers
export const handlers = [
  // Payment document upload
  http.post(`${baseURL}/uploads/payment/:paymentId/documents`, async ({ request, params }) => {
    const { paymentId } = params;
    
    // Simulate upload delay
    await new Promise(resolve => setTimeout(resolve, 2000));
    
    // Get form data
    const formData = await request.formData();
    const file = formData.get('file') as File;
    
    if (!file) {
      const errorResponse: ErrorResponse = {
        error: 'MISSING_FILE',
        message: 'No file provided in the request',
        timestamp: new Date().toISOString(),
        path: `/uploads/payment/${paymentId}/documents`,
      };
      return HttpResponse.json(errorResponse, { status: 400 });
    }
    
    // Simulate file size validation
    if (file.size > 10 * 1024 * 1024) {
      const errorResponse: ErrorResponse = {
        error: 'FILE_TOO_LARGE',
        message: 'File size exceeds maximum limit of 10MB',
        timestamp: new Date().toISOString(),
        path: `/uploads/payment/${paymentId}/documents`,
      };
      return HttpResponse.json(errorResponse, { status: 413 });
    }
    
    const response = generateFileUploadResponse('payment', paymentId as string, file.name);
    return HttpResponse.json(response, { status: 201 });
  }),

  // Beneficiary document upload
  http.post(`${baseURL}/uploads/beneficiary/:beneficiaryId/documents`, async ({ request, params }) => {
    const { beneficiaryId } = params;
    
    // Simulate upload delay
    await new Promise(resolve => setTimeout(resolve, 2000));
    
    const formData = await request.formData();
    const file = formData.get('file') as File;
    
    if (!file) {
      const errorResponse: ErrorResponse = {
        error: 'MISSING_FILE',
        message: 'No file provided in the request',
        timestamp: new Date().toISOString(),
        path: `/uploads/beneficiary/${beneficiaryId}/documents`,
      };
      return HttpResponse.json(errorResponse, { status: 400 });
    }
    
    const response = generateFileUploadResponse('beneficiary', beneficiaryId as string, file.name);
    return HttpResponse.json(response, { status: 201 });
  }),

  // Get payment documents
  http.get(`${baseURL}/uploads/payment/:paymentId/documents`, () => {
    const documents = Array.from({ length: Math.floor(Math.random() * 5) + 1 }, generateDocumentInfo);
    return HttpResponse.json(documents);
  }),

  // Get beneficiary documents
  http.get(`${baseURL}/uploads/beneficiary/:beneficiaryId/documents`, () => {
    const documents = Array.from({ length: Math.floor(Math.random() * 5) + 1 }, generateDocumentInfo);
    return HttpResponse.json(documents);
  }),

  // Download document
  http.get(`${baseURL}/uploads/:documentId`, ({ params }) => {
    const { documentId } = params;
    
    // Simulate PDF content
    const pdfContent = new Uint8Array([
      0x25, 0x50, 0x44, 0x46, 0x2d, 0x31, 0x2e, 0x34, // %PDF-1.4
      0x0a, 0x25, 0xc4, 0xe5, 0xf2, 0xe5, 0xeb, 0xa7, // Binary comment
    ]);
    
    return HttpResponse.arrayBuffer(pdfContent.buffer, {
      headers: {
        'Content-Type': 'application/pdf',
        'Content-Disposition': `attachment; filename="document-${documentId}.pdf"`,
      },
    });
  }),

  // Delete document
  http.delete(`${baseURL}/uploads/:documentId`, () => {
    return new HttpResponse(null, { status: 204 });
  }),

  // Get document status
  http.get(`${baseURL}/uploads/:documentId/status`, ({ params }) => {
    const { documentId } = params;
    
    const status: DocumentStatus = {
      documentId: documentId as string,
      processingStatus: 'completed',
      virusScanStatus: 'clean',
      verificationStatus: 'approved',
      processingProgress: 100,
      lastUpdated: new Date().toISOString(),
      messages: ['Document processed successfully'],
    };
    
    return HttpResponse.json(status);
  }),

  // Get upload configuration
  http.get(`${baseURL}/uploads/config/:context`, ({ params }) => {
    const { context } = params;
    
    const config: UploadConfig = {
      context: context as 'payment' | 'beneficiary',
      maxFileSize: 10 * 1024 * 1024, // 10MB
      allowedMimeTypes: [
        'application/pdf',
        'application/msword',
        'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
        'image/jpeg',
        'image/png',
      ],
      allowedExtensions: ['.pdf', '.doc', '.docx', '.jpg', '.jpeg', '.png'],
      allowedDocumentTypes: context === 'payment' 
        ? ['invoice', 'receipt', 'authorization', 'supporting_document']
        : ['identity_proof', 'address_proof', 'bank_statement', 'tax_document', 'kyc_document'],
      virusScanEnabled: true,
      encryptionEnabled: true,
      retentionPeriodDays: 2555, // 7 years
    };
    
    return HttpResponse.json(config);
  }),

  // Get audit logs
  http.get(`${baseURL}/uploads/audit`, ({ request }) => {
    const url = new URL(request.url);
    const page = parseInt(url.searchParams.get('page') || '1') - 1;
    const size = parseInt(url.searchParams.get('size') || '20');
    
    const totalElements = 100;
    const totalPages = Math.ceil(totalElements / size);
    
    const auditResponse: AuditLogResponse = {
      content: Array.from({ length: Math.min(size, totalElements - (page * size)) }, (_, index) => ({
        auditId: `audit-${page * size + index}`,
        documentId: generateDocumentId(),
        contextType: Math.random() > 0.5 ? 'payment' : 'beneficiary',
        contextId: `ctx-${Math.random().toString(36).substr(2, 9)}`,
        action: ['upload', 'download', 'view'][Math.floor(Math.random() * 3)] as any,
        userId: 'user@example.com',
        timestamp: new Date(Date.now() - Math.random() * 30 * 24 * 60 * 60 * 1000).toISOString(),
        ipAddress: `192.168.1.${Math.floor(Math.random() * 255)}`,
        userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36',
      })),
      pageable: {
        sort: { empty: true, sorted: false, unsorted: true },
        offset: page * size,
        pageNumber: page,
        pageSize: size,
        paged: true,
        unpaged: false,
      },
      totalElements,
      totalPages,
      size,
      number: page,
    };
    
    return HttpResponse.json(auditResponse);
  }),

  // Health check
  http.get(`${baseURL}/health`, () => {
    return HttpResponse.json({ status: 'healthy', timestamp: new Date().toISOString() });
  }),

  // Error simulation for testing
  http.post(`${baseURL}/uploads/error-test`, () => {
    const errorResponse: ErrorResponse = {
      error: 'INTERNAL_SERVER_ERROR',
      message: 'Simulated server error for testing',
      timestamp: new Date().toISOString(),
      path: '/uploads/error-test',
    };
    return HttpResponse.json(errorResponse, { status: 500 });
  }),
];