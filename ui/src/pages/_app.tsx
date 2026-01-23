import { AppProps } from 'next/app';
import { QueryClient, QueryClientProvider } from 'react-query';
import { ReactQueryDevtools } from 'react-query/devtools';
import { useState, useEffect } from 'react';
import { authService } from '../services/authService';
import Layout from '../components/layout/Layout';
import '../styles/globals.css';

function MyApp({ Component, pageProps }: AppProps) {
  const [queryClient] = useState(() => new QueryClient({
    defaultOptions: {
      queries: {
        staleTime: 5 * 60 * 1000, // 5 minutes
        cacheTime: 10 * 60 * 1000, // 10 minutes
        retry: (failureCount, error: any) => {
          // Don't retry on 4xx errors
          if (error?.status >= 400 && error?.status < 500) {
            return false;
          }
          return failureCount < 3;
        },
        refetchOnWindowFocus: false
      },
      mutations: {
        retry: false
      }
    }
  }));

  useEffect(() => {
    // Load auth token on app initialization
    authService.loadAuthToken();

    // Listen for auth events
    const handleAuthUnauthorized = () => {
      // Redirect to login page
      window.location.href = '/login';
    };

    const handleAuthLogin = (event: CustomEvent) => {
      console.log('User logged in:', event.detail.user);
      // Redirect to dashboard or intended page
      const intendedPath = sessionStorage.getItem('intendedPath') || '/dashboard';
      sessionStorage.removeItem('intendedPath');
      window.location.href = intendedPath;
    };

    const handleAuthLogout = () => {
      console.log('User logged out');
      // Redirect to login page
      window.location.href = '/login';
    };

    window.addEventListener('auth:unauthorized', handleAuthUnauthorized);
    window.addEventListener('auth:login', handleAuthLogin as EventListener);
    window.addEventListener('auth:logout', handleAuthLogout);

    return () => {
      window.removeEventListener('auth:unauthorized', handleAuthUnauthorized);
      window.removeEventListener('auth:login', handleAuthLogin as EventListener);
      window.removeEventListener('auth:logout', handleAuthLogout);
    };
  }, []);

  return (
    <QueryClientProvider client={queryClient}>
      <Layout>
        <Component {...pageProps} />
      </Layout>
      {process.env.NODE_ENV === 'development' && (
        <ReactQueryDevtools initialIsOpen={false} />
      )}
    </QueryClientProvider>
  );
}

export default MyApp;