import React from 'react';
import { renderHook, waitFor } from '@testing-library/react';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { useMessages, useCreateMessage } from '@/hooks/useMessages';
import { ToastProvider } from '@/components/ui/Toast';

// Test wrapper component
const createWrapper = () => {
  const queryClient = new QueryClient({
    defaultOptions: {
      queries: {
        retry: false,
      },
      mutations: {
        retry: false,
      },
    },
  });
  
  return ({ children }: { children: React.ReactNode }) => (
    <QueryClientProvider client={queryClient}>
      <ToastProvider>
        {children}
      </ToastProvider>
    </QueryClientProvider>
  );
};

describe('useMessages', () => {
  it('fetches messages successfully', async () => {
    const { result } = renderHook(() => useMessages(), {
      wrapper: createWrapper(),
    });

    await waitFor(() => {
      expect(result.current.isLoading).toBe(false);
    });

    expect(result.current.data).toBeDefined();
    expect(result.current.data?.messages).toBeInstanceOf(Array);
    expect(result.current.error).toBeNull();
  });

  it('applies filters correctly', async () => {
    const filters = {
      type: 'AUTHENTICATION' as const,
      severity: 'SUCCESS' as const,
    };
    
    const { result } = renderHook(() => useMessages(filters), {
      wrapper: createWrapper(),
    });

    await waitFor(() => {
      expect(result.current.isLoading).toBe(false);
    });

    expect(result.current.data).toBeDefined();
    // The mock should return filtered results
    if (result.current.data?.messages) {
      result.current.data.messages.forEach(message => {
        expect(message.type).toBe('AUTHENTICATION');
        expect(message.severity).toBe('SUCCESS');
      });
    }
  });

  it('handles pagination', async () => {
    const filters = {
      page: 0,
      size: 5,
    };
    
    const { result } = renderHook(() => useMessages(filters), {
      wrapper: createWrapper(),
    });

    await waitFor(() => {
      expect(result.current.isLoading).toBe(false);
    });

    expect(result.current.data).toBeDefined();
    expect(result.current.data?.pageSize).toBe(5);
    expect(result.current.data?.currentPage).toBe(0);
  });
});

describe('useCreateMessage', () => {
  it('creates a message successfully', async () => {
    const { result } = renderHook(() => useCreateMessage(), {
      wrapper: createWrapper(),
    });

    const messageData = {
      type: 'USER_NOTIFICATION' as const,
      severity: 'INFO' as const,
      operation: 'PROFILE_UPDATE' as const,
      title: 'Test Message',
      content: 'This is a test message',
    };

    result.current.mutate(messageData);

    await waitFor(() => {
      expect(result.current.isSuccess).toBe(true);
    });

    expect(result.current.data).toBeDefined();
    expect(result.current.data?.title).toBe('Test Message');
    expect(result.current.error).toBeNull();
  });

  it('handles validation errors', async () => {
    const { result } = renderHook(() => useCreateMessage(), {
      wrapper: createWrapper(),
    });

    // Invalid message data (missing required fields)
    const invalidData = {
      type: 'USER_NOTIFICATION' as const,
      // Missing other required fields
    } as any;

    result.current.mutate(invalidData);

    await waitFor(() => {
      expect(result.current.isError).toBe(true);
    });

    expect(result.current.error).toBeDefined();
  });
});
