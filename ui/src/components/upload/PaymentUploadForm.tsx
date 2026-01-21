'use client';

import React, { useState } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { FileUpload } from '@/components/ui/FileUpload';
import { Button } from '@/components/ui/Button';
import { useFileUpload } from '@/hooks/useFileUpload';
import { PaymentDocumentType, UploadProgress } from '@/types/api';
import { clsx } from 'clsx';
import { AlertCircle, CheckCircle2, Upload } from 'lucide-react';

const paymentUploadSchema = z.object({
  paymentId: z.string().uuid('Invalid payment ID'),
  documentType: z.enum(['invoice', 'receipt', 'authorization', 'supporting_document']),
  description: z.string().max(500, 'Description must be less than 500 characters').optional(),
  files: z.array(z.instanceof(File)).min(1, 'At least one file is required'),
});

type PaymentUploadFormData = z.infer<typeof paymentUploadSchema>;

interface PaymentUploadFormProps {
  paymentId: string;
  onSuccess?: () => void;
  onCancel?: () => void;
  className?: string;
}

const documentTypeOptions: { value: PaymentDocumentType; label: string; description: string }[] = [
  {
    value: 'invoice',
    label: 'Invoice',
    description: 'Original invoice or bill for the payment',
  },
  {
    value: 'receipt',
    label: 'Receipt',
    description: 'Payment receipt or confirmation',
  },
  {
    value: 'authorization',
    label: 'Authorization',
    description: 'Payment authorization document',
  },
  {
    value: 'supporting_document',
    label: 'Supporting Document',
    description: 'Additional supporting documentation',
  },
];

export function PaymentUploadForm({
  paymentId,
  onSuccess,
  onCancel,
  className,
}: PaymentUploadFormProps) {
  const [selectedFiles, setSelectedFiles] = useState<File[]>([]);
  const [uploadProgress, setUploadProgress] = useState<Record<string, UploadProgress>>({});
  const [uploadedCount, setUploadedCount] = useState(0);

  const {
    register,
    handleSubmit,
    formState: { errors },
    watch,
    setValue,
    reset,
  } = useForm<PaymentUploadFormData>({
    resolver: zodResolver(paymentUploadSchema),
    defaultValues: {
      paymentId,
      documentType: 'invoice',
      description: '',
      files: [],
    },
  });

  const { upload, isUploading, error: uploadError } = useFileUpload({
    contextType: 'payment',
    contextId: paymentId,
    onSuccess: (response) => {
      setUploadedCount(prev => prev + 1);
      
      // If all files are uploaded, call onSuccess
      if (uploadedCount + 1 >= selectedFiles.length) {
        setTimeout(() => {
          onSuccess?.();
          reset();
          setSelectedFiles([]);
          setUploadProgress({});
          setUploadedCount(0);
        }, 1000);
      }
    },
    onProgress: (progress) => {
      setUploadProgress(prev => ({
        ...prev,
        [progress.fileName]: progress,
      }));
    },
  });

  const handleFileSelect = (files: File[]) => {
    setSelectedFiles(files);
    setValue('files', files);
  };

  const onSubmit = async (data: PaymentUploadFormData) => {
    if (!data.files || data.files.length === 0) {
      return;
    }

    setUploadedCount(0);
    setUploadProgress({});

    // Upload files sequentially
    for (const file of data.files) {
      await new Promise<void>((resolve) => {
        upload({
          file,
          documentType: data.documentType,
          description: data.description,
        });
        
        // Wait for upload to complete before proceeding
        const checkComplete = () => {
          const progress = uploadProgress[file.name];
          if (progress?.status === 'completed' || progress?.status === 'error') {
            resolve();
          } else {
            setTimeout(checkComplete, 100);
          }
        };
        
        setTimeout(checkComplete, 100);
      });
    }
  };

  const handleCancel = () => {
    reset();
    setSelectedFiles([]);
    setUploadProgress({});
    setUploadedCount(0);
    onCancel?.();
  };

  const selectedDocumentType = watch('documentType');
  const selectedOption = documentTypeOptions.find(opt => opt.value === selectedDocumentType);

  return (
    <div className={clsx('space-y-6', className)}>
      <div className="border-b border-secondary-200 pb-4">
        <h2 className="text-lg font-semibold text-secondary-900">
          Upload Payment Documents
        </h2>
        <p className="mt-1 text-sm text-secondary-600">
          Upload documents related to payment ID: <code className="bg-secondary-100 px-1 py-0.5 rounded text-xs">{paymentId}</code>
        </p>
      </div>

      <form onSubmit={handleSubmit(onSubmit)} className="space-y-6">
        {/* Document Type Selection */}
        <div className="space-y-3">
          <label className="block text-sm font-medium text-secondary-900">
            Document Type <span className="text-error-500">*</span>
          </label>
          
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
            {documentTypeOptions.map((option) => (
              <label
                key={option.value}
                className={clsx(
                  'relative flex cursor-pointer rounded-lg border p-4 focus:outline-none',
                  {
                    'border-primary-600 ring-2 ring-primary-600 bg-primary-50': selectedDocumentType === option.value,
                    'border-secondary-300 hover:border-secondary-400': selectedDocumentType !== option.value,
                  }
                )}
              >
                <input
                  type="radio"
                  {...register('documentType')}
                  value={option.value}
                  className="sr-only"
                />
                <div className="flex flex-1 flex-col">
                  <span className="block text-sm font-medium text-secondary-900">
                    {option.label}
                  </span>
                  <span className="mt-1 text-xs text-secondary-500">
                    {option.description}
                  </span>
                </div>
                {selectedDocumentType === option.value && (
                  <CheckCircle2 className="h-5 w-5 text-primary-600" />
                )}
              </label>
            ))}
          </div>
          
          {errors.documentType && (
            <p className="text-sm text-error-600">{errors.documentType.message}</p>
          )}
        </div>

        {/* Description */}
        <div className="space-y-2">
          <label htmlFor="description" className="block text-sm font-medium text-secondary-900">
            Description (Optional)
          </label>
          <textarea
            id="description"
            {...register('description')}
            rows={3}
            className={clsx(
              'block w-full rounded-md border-secondary-300 shadow-sm',
              'focus:border-primary-500 focus:ring-primary-500',
              'disabled:bg-secondary-50 disabled:text-secondary-500',
              {
                'border-error-300 focus:border-error-500 focus:ring-error-500': errors.description,
              }
            )}
            placeholder="Enter a description for the uploaded documents..."
            disabled={isUploading}
          />
          {errors.description && (
            <p className="text-sm text-error-600">{errors.description.message}</p>
          )}
        </div>

        {/* File Upload */}
        <div className="space-y-2">
          <label className="block text-sm font-medium text-secondary-900">
            Upload Files <span className="text-error-500">*</span>
          </label>
          
          <FileUpload
            onFileSelect={handleFileSelect}
            acceptedFileTypes={['.pdf', '.doc', '.docx', '.jpg', '.jpeg', '.png']}
            maxFileSize={10 * 1024 * 1024} // 10MB
            maxFiles={5}
            multiple={true}
            disabled={isUploading}
            progress={uploadProgress}
          />
          
          {errors.files && (
            <p className="text-sm text-error-600">{errors.files.message}</p>
          )}
        </div>

        {/* Upload Error */}
        {uploadError && (
          <div className="rounded-md bg-error-50 p-4">
            <div className="flex">
              <AlertCircle className="h-5 w-5 text-error-400" />
              <div className="ml-3">
                <h3 className="text-sm font-medium text-error-800">Upload Failed</h3>
                <p className="mt-1 text-sm text-error-700">{uploadError.message}</p>
              </div>
            </div>
          </div>
        )}

        {/* Upload Progress Summary */}
        {isUploading && (
          <div className="rounded-md bg-primary-50 p-4">
            <div className="flex">
              <Upload className="h-5 w-5 text-primary-400 animate-pulse" />
              <div className="ml-3">
                <h3 className="text-sm font-medium text-primary-800">Uploading Files</h3>
                <p className="mt-1 text-sm text-primary-700">
                  {uploadedCount} of {selectedFiles.length} files uploaded successfully
                </p>
              </div>
            </div>
          </div>
        )}

        {/* Form Actions */}
        <div className="flex items-center justify-end space-x-3 pt-4 border-t border-secondary-200">
          <Button
            type="button"
            variant="outline"
            onClick={handleCancel}
            disabled={isUploading}
          >
            Cancel
          </Button>
          
          <Button
            type="submit"
            loading={isUploading}
            disabled={selectedFiles.length === 0}
            leftIcon={<Upload className="h-4 w-4" />}
          >
            {isUploading ? 'Uploading...' : `Upload ${selectedFiles.length} File${selectedFiles.length !== 1 ? 's' : ''}`}
          </Button>
        </div>
      </form>
    </div>
  );
}