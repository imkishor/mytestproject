import { QueryClient } from '@tanstack/react-query';

// Create a client
export const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      // Stale time: how long data is considered fresh
      staleTime: 5 * 60 * 1000, // 5 minutes
      
      // Cache time: how long data stays in cache after being unused
      gcTime: 10 * 60 * 1000, // 10 minutes (formerly cacheTime)
      
      // Retry configuration
      retry: (failureCount, error: any) => {
        // Don't retry on 4xx errors (client errors)
        if (error?.status >= 400 && error?.status < 500) {
          return false;
        }
        // Retry up to 3 times for other errors
        return failureCount < 3;
      },
      
      // Retry delay with exponential backoff
      retryDelay: (attemptIndex) => Math.min(1000 * 2 ** attemptIndex, 30000),
      
      // Refetch on window focus
      refetchOnWindowFocus: false,
      
      // Refetch on reconnect
      refetchOnReconnect: true,
      
      // Background refetch interval
      refetchInterval: false,
    },
    mutations: {
      // Retry mutations on network errors
      retry: (failureCount, error: any) => {
        // Don't retry on 4xx errors
        if (error?.status >= 400 && error?.status < 500) {
          return false;
        }
        // Retry up to 2 times for other errors
        return failureCount < 2;
      },
      
      // Retry delay for mutations
      retryDelay: (attemptIndex) => Math.min(1000 * 2 ** attemptIndex, 10000),
    },
  },
});

// Error boundary handler
queryClient.setMutationDefaults(['messages'], {
  mutationFn: async (variables: any) => {
    // This is a placeholder - actual mutation functions are defined in hooks
    throw new Error('Mutation function not implemented');
  },
  onError: (error: any, variables: any, context: any) => {
    console.error('Mutation error:', {
      error,
      variables,
      context,
    });
  },
});

// Global error handler for queries
queryClient.setQueryDefaults(['messages'], {
  queryFn: async ({ queryKey }) => {
    // This is a placeholder - actual query functions are defined in hooks
    throw new Error(`Query function not implemented for key: ${JSON.stringify(queryKey)}`);
  },
  onError: (error: any) => {
    console.error('Query error:', error);
  },
});

// Utility functions for cache management
export const clearMessageCache = () => {
  queryClient.removeQueries({ queryKey: ['messages'] });
};

export const invalidateMessages = () => {
  queryClient.invalidateQueries({ queryKey: ['messages'] });
};

export const prefetchMessages = (filters?: any) => {
  return queryClient.prefetchQuery({
    queryKey: ['messages', 'list', filters],
    queryFn: () => {
      // This would be implemented in the actual hook
      throw new Error('Prefetch function not implemented');
    },
  });
};

// Cache persistence (optional)
if (typeof window !== 'undefined') {
  // Enable persistence for offline support
  const persistOptions = {
    maxAge: 24 * 60 * 60 * 1000, // 24 hours
    buster: process.env.NEXT_PUBLIC_APP_VERSION || '1.0.0',
  };
  
  // You can implement cache persistence here using libraries like
  // @tanstack/query-sync-storage-persister or similar
}

// Development tools
if (process.env.NODE_ENV === 'development') {
  // Enable query devtools in development
  queryClient.setDefaultOptions({
    queries: {
      ...queryClient.getDefaultOptions().queries,
      // More aggressive refetching in development
      staleTime: 0,
      refetchOnWindowFocus: true,
    },
  });
}

export default queryClient;
