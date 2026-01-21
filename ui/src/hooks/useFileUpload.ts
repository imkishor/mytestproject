import { useState, useCallback } from 'react';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { apiClient } from '@/lib/api-client';
import {
  FileUploadResponse,
  PaymentUploadFormData,
  BeneficiaryUploadFormData,
  ContextType,
  UploadProgress,
  ApiError,
} from '@/types/api';

interface UseFileUploadOptions {
  contextType: ContextType;
  contextId: string;
  onSuccess?: (response: FileUploadResponse) => void;
  onError?: (error: ApiError) => void;
  onProgress?: (progress: UploadProgress) => void;
}

interface UseFileUploadReturn {
  upload: (data: Omit<PaymentUploadFormData, 'paymentId'> | Omit<BeneficiaryUploadFormData, 'beneficiaryId'>) => void;
  isUploading: boolean;
  progress: number;
  error: ApiError | null;
  reset: () => void;
}

export function useFileUpload({
  contextType,
  contextId,
  onSuccess,
  onError,
  onProgress,
}: UseFileUploadOptions): UseFileUploadReturn {
  const [progress, setProgress] = useState(0);
  const queryClient = useQueryClient();

  const uploadMutation = useMutation({
    mutationFn: async (data: Omit<PaymentUploadFormData, 'paymentId'> | Omit<BeneficiaryUploadFormData, 'beneficiaryId'>) => {
      const handleProgress = (progressValue: number) => {
        setProgress(progressValue);
        if (onProgress) {
          onProgress({
            fileName: data.file.name,
            progress: progressValue,
            status: progressValue === 100 ? 'processing' : 'uploading',
          });
        }
      };

      if (contextType === 'payment') {
        return apiClient.uploadPaymentDocument(
          contextId,
          data as Omit<PaymentUploadFormData, 'paymentId'>,
          handleProgress
        );
      } else {
        return apiClient.uploadBeneficiaryDocument(
          contextId,
          data as Omit<BeneficiaryUploadFormData, 'beneficiaryId'>,
          handleProgress
        );
      }
    },
    onSuccess: (response) => {
      setProgress(100);
      if (onProgress) {
        onProgress({
          documentId: response.documentId,
          fileName: response.fileName,
          progress: 100,
          status: 'completed',
        });
      }
      
      // Invalidate and refetch documents list
      queryClient.invalidateQueries({
        queryKey: ['documents', contextType, contextId],
      });
      
      onSuccess?.(response);
    },
    onError: (error: ApiError) => {
      setProgress(0);
      if (onProgress) {
        onProgress({
          fileName: '',
          progress: 0,
          status: 'error',
          error: error.message,
        });
      }
      onError?.(error);
    },
  });

  const upload = useCallback(
    (data: Omit<PaymentUploadFormData, 'paymentId'> | Omit<BeneficiaryUploadFormData, 'beneficiaryId'>) => {
      setProgress(0);
      uploadMutation.mutate(data);
    },
    [uploadMutation]
  );

  const reset = useCallback(() => {
    setProgress(0);
    uploadMutation.reset();
  }, [uploadMutation]);

  return {
    upload,
    isUploading: uploadMutation.isPending,
    progress,
    error: uploadMutation.error,
    reset,
  };
}

// Hook for multiple file uploads
interface UseMultipleFileUploadOptions extends Omit<UseFileUploadOptions, 'onProgress'> {
  onProgress?: (fileIndex: number, progress: UploadProgress) => void;
  onComplete?: (results: FileUploadResponse[]) => void;
}

interface UseMultipleFileUploadReturn {
  uploadMultiple: (files: Array<{
    data: Omit<PaymentUploadFormData, 'paymentId'> | Omit<BeneficiaryUploadFormData, 'beneficiaryId'>;
    file: File;
  }>) => void;
  isUploading: boolean;
  progress: Record<number, number>;
  errors: Record<number, ApiError>;
  completed: Record<number, FileUploadResponse>;
  reset: () => void;
}

export function useMultipleFileUpload({
  contextType,
  contextId,
  onSuccess,
  onError,
  onProgress,
  onComplete,
}: UseMultipleFileUploadOptions): UseMultipleFileUploadReturn {
  const [progress, setProgress] = useState<Record<number, number>>({});
  const [errors, setErrors] = useState<Record<number, ApiError>>({});
  const [completed, setCompleted] = useState<Record<number, FileUploadResponse>>({});
  const [isUploading, setIsUploading] = useState(false);
  const queryClient = useQueryClient();

  const uploadMultiple = useCallback(
    async (files: Array<{
      data: Omit<PaymentUploadFormData, 'paymentId'> | Omit<BeneficiaryUploadFormData, 'beneficiaryId'>;
      file: File;
    }>) => {
      setIsUploading(true);
      setProgress({});
      setErrors({});
      setCompleted({});

      const results: FileUploadResponse[] = [];
      
      // Upload files sequentially to avoid overwhelming the server
      for (let i = 0; i < files.length; i++) {
        const { data } = files[i];
        
        try {
          const handleProgress = (progressValue: number) => {
            setProgress(prev => ({ ...prev, [i]: progressValue }));
            if (onProgress) {
              onProgress(i, {
                fileName: data.file.name,
                progress: progressValue,
                status: progressValue === 100 ? 'processing' : 'uploading',
              });
            }
          };

          let response: FileUploadResponse;
          if (contextType === 'payment') {
            response = await apiClient.uploadPaymentDocument(
              contextId,
              data as Omit<PaymentUploadFormData, 'paymentId'>,
              handleProgress
            );
          } else {
            response = await apiClient.uploadBeneficiaryDocument(
              contextId,
              data as Omit<BeneficiaryUploadFormData, 'beneficiaryId'>,
              handleProgress
            );
          }

          setCompleted(prev => ({ ...prev, [i]: response }));
          results.push(response);
          onSuccess?.(response);
        } catch (error) {
          const apiError = error as ApiError;
          setErrors(prev => ({ ...prev, [i]: apiError }));
          onError?.(apiError);
        }
      }

      setIsUploading(false);
      
      // Invalidate and refetch documents list
      queryClient.invalidateQueries({
        queryKey: ['documents', contextType, contextId],
      });
      
      onComplete?.(results);
    },
    [contextType, contextId, onSuccess, onError, onProgress, onComplete, queryClient]
  );

  const reset = useCallback(() => {
    setProgress({});
    setErrors({});
    setCompleted({});
    setIsUploading(false);
  }, []);

  return {
    uploadMultiple,
    isUploading,
    progress,
    errors,
    completed,
    reset,
  };
}