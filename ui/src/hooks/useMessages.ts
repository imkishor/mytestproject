import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { MessageApiService } from '@/services/api';
import {
  MessageResponse,
  MessageListResponse,
  CreateMessageRequest,
  MessageFilters,
  AuthenticationMessageRequest,
  AuthorizationMessageRequest,
  ValidationMessageRequest,
  OperationConfirmationMessageRequest,
  EntityStateMessageRequest,
} from '@/types/api';
import { useToast } from '@/components/ui/Toast';

// Query keys
export const messageQueryKeys = {
  all: ['messages'] as const,
  lists: () => [...messageQueryKeys.all, 'list'] as const,
  list: (filters?: MessageFilters) => [...messageQueryKeys.lists(), filters] as const,
  details: () => [...messageQueryKeys.all, 'detail'] as const,
  detail: (id: string) => [...messageQueryKeys.details(), id] as const,
};

// Hook for fetching messages list
export const useMessages = (filters?: MessageFilters) => {
  return useQuery({
    queryKey: messageQueryKeys.list(filters),
    queryFn: () => MessageApiService.getMessages(filters),
    staleTime: 30 * 1000, // 30 seconds
    gcTime: 5 * 60 * 1000, // 5 minutes
    refetchOnWindowFocus: true,
    retry: (failureCount, error: any) => {
      // Retry on 5xx errors, but not on 4xx errors
      if (error?.status >= 500) {
        return failureCount < 3;
      }
      return false;
    },
  });
};

// Hook for fetching a single message
export const useMessage = (messageId: string) => {
  return useQuery({
    queryKey: messageQueryKeys.detail(messageId),
    queryFn: () => MessageApiService.getMessageById(messageId),
    enabled: !!messageId,
    staleTime: 60 * 1000, // 1 minute
    gcTime: 10 * 60 * 1000, // 10 minutes
  });
};

// Hook for creating messages
export const useCreateMessage = () => {
  const queryClient = useQueryClient();
  const { showMessage } = useToast();

  return useMutation({
    mutationFn: (request: CreateMessageRequest) => MessageApiService.createMessage(request),
    onSuccess: (data) => {
      // Invalidate messages list to refetch
      queryClient.invalidateQueries({ queryKey: messageQueryKeys.lists() });
      
      // Add the new message to cache
      queryClient.setQueryData(messageQueryKeys.detail(data.id), data);
      
      showMessage('SUCCESS', 'Message created successfully');
    },
    onError: (error: any) => {
      showMessage('ERROR', 'Failed to create message', error.message);
    },
  });
};

// Hook for creating authentication messages
export const useCreateAuthenticationMessage = () => {
  const queryClient = useQueryClient();
  const { showMessage } = useToast();

  return useMutation({
    mutationFn: (request: AuthenticationMessageRequest) =>
      MessageApiService.createAuthenticationMessage(request),
    onSuccess: (data) => {
      queryClient.invalidateQueries({ queryKey: messageQueryKeys.lists() });
      queryClient.setQueryData(messageQueryKeys.detail(data.id), data);
      showMessage('SUCCESS', 'Authentication message created');
    },
    onError: (error: any) => {
      showMessage('ERROR', 'Failed to create authentication message', error.message);
    },
  });
};

// Hook for creating authorization messages
export const useCreateAuthorizationMessage = () => {
  const queryClient = useQueryClient();
  const { showMessage } = useToast();

  return useMutation({
    mutationFn: (request: AuthorizationMessageRequest) =>
      MessageApiService.createAuthorizationMessage(request),
    onSuccess: (data) => {
      queryClient.invalidateQueries({ queryKey: messageQueryKeys.lists() });
      queryClient.setQueryData(messageQueryKeys.detail(data.id), data);
      showMessage('SUCCESS', 'Authorization message created');
    },
    onError: (error: any) => {
      showMessage('ERROR', 'Failed to create authorization message', error.message);
    },
  });
};

// Hook for creating validation messages
export const useCreateValidationMessage = () => {
  const queryClient = useQueryClient();
  const { showMessage } = useToast();

  return useMutation({
    mutationFn: (request: ValidationMessageRequest) =>
      MessageApiService.createValidationMessage(request),
    onSuccess: (data) => {
      queryClient.invalidateQueries({ queryKey: messageQueryKeys.lists() });
      queryClient.setQueryData(messageQueryKeys.detail(data.id), data);
      showMessage('SUCCESS', 'Validation message created');
    },
    onError: (error: any) => {
      showMessage('ERROR', 'Failed to create validation message', error.message);
    },
  });
};

// Hook for creating operation confirmation messages
export const useCreateOperationConfirmationMessage = () => {
  const queryClient = useQueryClient();
  const { showMessage } = useToast();

  return useMutation({
    mutationFn: (request: OperationConfirmationMessageRequest) =>
      MessageApiService.createOperationConfirmationMessage(request),
    onSuccess: (data) => {
      queryClient.invalidateQueries({ queryKey: messageQueryKeys.lists() });
      queryClient.setQueryData(messageQueryKeys.detail(data.id), data);
      showMessage('SUCCESS', 'Operation confirmation message created');
    },
    onError: (error: any) => {
      showMessage('ERROR', 'Failed to create operation confirmation message', error.message);
    },
  });
};

// Hook for creating entity state messages
export const useCreateEntityStateMessage = () => {
  const queryClient = useQueryClient();
  const { showMessage } = useToast();

  return useMutation({
    mutationFn: (request: EntityStateMessageRequest) =>
      MessageApiService.createEntityStateMessage(request),
    onSuccess: (data) => {
      queryClient.invalidateQueries({ queryKey: messageQueryKeys.lists() });
      queryClient.setQueryData(messageQueryKeys.detail(data.id), data);
      showMessage('SUCCESS', 'Entity state message created');
    },
    onError: (error: any) => {
      showMessage('ERROR', 'Failed to create entity state message', error.message);
    },
  });
};

// Hook for message actions (acknowledge, dismiss)
export const useMessageActions = () => {
  const queryClient = useQueryClient();
  const { showMessage } = useToast();

  const acknowledgeMessage = useMutation({
    mutationFn: async (messageId: string) => {
      // This would typically call an API endpoint to acknowledge the message
      // For now, we'll simulate it by updating the local cache
      const queryKey = messageQueryKeys.detail(messageId);
      const currentMessage = queryClient.getQueryData<MessageResponse>(queryKey);
      
      if (currentMessage) {
        const updatedMessage = {
          ...currentMessage,
          status: 'ACKNOWLEDGED' as const,
        };
        queryClient.setQueryData(queryKey, updatedMessage);
        return updatedMessage;
      }
      
      throw new Error('Message not found');
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: messageQueryKeys.lists() });
      showMessage('SUCCESS', 'Message acknowledged');
    },
    onError: (error: any) => {
      showMessage('ERROR', 'Failed to acknowledge message', error.message);
    },
  });

  const dismissMessage = useMutation({
    mutationFn: async (messageId: string) => {
      // This would typically call an API endpoint to dismiss the message
      // For now, we'll simulate it by updating the local cache
      const queryKey = messageQueryKeys.detail(messageId);
      const currentMessage = queryClient.getQueryData<MessageResponse>(queryKey);
      
      if (currentMessage) {
        const updatedMessage = {
          ...currentMessage,
          status: 'DISMISSED' as const,
        };
        queryClient.setQueryData(queryKey, updatedMessage);
        return updatedMessage;
      }
      
      throw new Error('Message not found');
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: messageQueryKeys.lists() });
      showMessage('SUCCESS', 'Message dismissed');
    },
    onError: (error: any) => {
      showMessage('ERROR', 'Failed to dismiss message', error.message);
    },
  });

  return {
    acknowledgeMessage: acknowledgeMessage.mutate,
    dismissMessage: dismissMessage.mutate,
    isAcknowledging: acknowledgeMessage.isPending,
    isDismissing: dismissMessage.isPending,
  };
};

// Hook for optimistic message updates
export const useOptimisticMessage = () => {
  const queryClient = useQueryClient();

  const updateMessageOptimistically = (messageId: string, updates: Partial<MessageResponse>) => {
    const queryKey = messageQueryKeys.detail(messageId);
    
    queryClient.setQueryData<MessageResponse>(queryKey, (old) => {
      if (!old) return old;
      return { ...old, ...updates };
    });

    // Also update in lists
    queryClient.setQueriesData<MessageListResponse>(
      { queryKey: messageQueryKeys.lists() },
      (old) => {
        if (!old) return old;
        return {
          ...old,
          messages: old.messages.map((msg) =>
            msg.id === messageId ? { ...msg, ...updates } : msg
          ),
        };
      }
    );
  };

  return { updateMessageOptimistically };
};
