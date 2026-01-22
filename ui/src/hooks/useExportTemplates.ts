import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { exportTemplatesApi } from '@/lib/api-client';
import {
  ExportTemplateInfo,
  ExportTemplatesListResponse,
  DataSizeInfo,
  ExportRequest,
  ExportOperationResponse,
  GetExportTemplatesParams,
  GetDataSizeParams,
} from '@/types/api';

// Query Keys
const QUERY_KEYS = {
  exportTemplates: ['export-templates'] as const,
  exportTemplate: (id: string) => ['export-templates', id] as const,
  dataSize: (id: string, params?: GetDataSizeParams) => 
    ['export-templates', id, 'size', params] as const,
} as const;

// Hook for fetching all export templates
export function useExportTemplates(params?: GetExportTemplatesParams) {
  return useQuery({
    queryKey: [...QUERY_KEYS.exportTemplates, params],
    queryFn: () => exportTemplatesApi.getAll(params),
    staleTime: 5 * 60 * 1000, // 5 minutes
    gcTime: 10 * 60 * 1000, // 10 minutes (formerly cacheTime)
    refetchOnWindowFocus: false,
    retry: (failureCount, error) => {
      // Don't retry on client errors
      if (error.message.includes('400') || error.message.includes('404')) {
        return false;
      }
      return failureCount < 3;
    },
  });
}

// Hook for fetching a specific export template
export function useExportTemplate(templateId: string) {
  return useQuery({
    queryKey: QUERY_KEYS.exportTemplate(templateId),
    queryFn: () => exportTemplatesApi.getById(templateId),
    enabled: !!templateId,
    staleTime: 5 * 60 * 1000,
    gcTime: 10 * 60 * 1000,
    refetchOnWindowFocus: false,
  });
}

// Hook for fetching data size information
export function useDataSize(templateId: string, params?: GetDataSizeParams) {
  return useQuery({
    queryKey: QUERY_KEYS.dataSize(templateId, params),
    queryFn: () => exportTemplatesApi.getDataSize(templateId, params),
    enabled: !!templateId,
    staleTime: 2 * 60 * 1000, // 2 minutes (size can change more frequently)
    gcTime: 5 * 60 * 1000,
    refetchOnWindowFocus: true, // Refetch size when user returns to tab
    refetchInterval: (data) => {
      // Auto-refetch every 30 seconds if data is not cached
      return data?.isCached ? false : 30 * 1000;
    },
  });
}

// Hook for initiating export operations
export function useInitiateExport() {
  const queryClient = useQueryClient();
  
  return useMutation({
    mutationFn: ({ templateId, request }: { templateId: string; request: ExportRequest }) =>
      exportTemplatesApi.initiateExport(templateId, request),
    onSuccess: (data, variables) => {
      // Invalidate related queries after successful export initiation
      queryClient.invalidateQueries({
        queryKey: QUERY_KEYS.exportTemplate(variables.templateId),
      });
      
      // Optionally update the template's last used timestamp
      queryClient.invalidateQueries({
        queryKey: QUERY_KEYS.exportTemplates,
      });
    },
    onError: (error) => {
      console.error('Export initiation failed:', error);
    },
  });
}

// Hook for cache invalidation
export function useInvalidateCache() {
  const queryClient = useQueryClient();
  
  return useMutation({
    mutationFn: (templateId: string) => exportTemplatesApi.invalidateCache(templateId),
    onSuccess: (_, templateId) => {
      // Invalidate all size-related queries for this template
      queryClient.invalidateQueries({
        queryKey: ['export-templates', templateId, 'size'],
      });
      
      // Also invalidate the template itself to refresh size info
      queryClient.invalidateQueries({
        queryKey: QUERY_KEYS.exportTemplate(templateId),
      });
      
      // Refetch data size immediately
      queryClient.refetchQueries({
        queryKey: ['export-templates', templateId, 'size'],
      });
    },
    onError: (error) => {
      console.error('Cache invalidation failed:', error);
    },
  });
}

// Hook for refreshing data size
export function useRefreshDataSize() {
  const queryClient = useQueryClient();
  
  return useMutation({
    mutationFn: async ({ templateId, params }: { templateId: string; params?: GetDataSizeParams }) => {
      // First invalidate cache, then fetch fresh data
      await exportTemplatesApi.invalidateCache(templateId);
      return exportTemplatesApi.getDataSize(templateId, { ...params, useCache: false });
    },
    onSuccess: (data, variables) => {
      // Update the cache with fresh data
      queryClient.setQueryData(
        QUERY_KEYS.dataSize(variables.templateId, variables.params),
        data
      );
      
      // Also update the template's size info if it's cached
      queryClient.setQueryData(
        QUERY_KEYS.exportTemplate(variables.templateId),
        (oldData: ExportTemplateInfo | undefined) => {
          if (oldData) {
            return { ...oldData, size: data };
          }
          return oldData;
        }
      );
    },
    onError: (error) => {
      console.error('Data size refresh failed:', error);
    },
  });
}

// Utility hook for optimistic updates
export function useOptimisticDataSize() {
  const queryClient = useQueryClient();
  
  const updateOptimistic = (templateId: string, params: GetDataSizeParams | undefined, newSize: Partial<DataSizeInfo>) => {
    const queryKey = QUERY_KEYS.dataSize(templateId, params);
    
    queryClient.setQueryData(queryKey, (oldData: DataSizeInfo | undefined) => {
      if (oldData) {
        return { ...oldData, ...newSize };
      }
      return oldData;
    });
  };
  
  const revertOptimistic = (templateId: string, params: GetDataSizeParams | undefined) => {
    queryClient.invalidateQueries({
      queryKey: QUERY_KEYS.dataSize(templateId, params),
    });
  };
  
  return { updateOptimistic, revertOptimistic };
}

// Export query keys for external use
export { QUERY_KEYS };