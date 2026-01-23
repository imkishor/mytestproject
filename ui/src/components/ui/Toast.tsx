import React, { createContext, useContext, useState, useCallback } from 'react';
import { toast, Toaster, ToastOptions } from 'react-hot-toast';
import {
  CheckCircleIcon,
  ExclamationTriangleIcon,
  XCircleIcon,
  InformationCircleIcon,
  XMarkIcon,
} from '@heroicons/react/24/outline';
import { clsx } from 'clsx';
import { SeverityLevel } from '@/types/api';

type ToastType = 'success' | 'error' | 'warning' | 'info';

interface ToastData {
  id: string;
  type: ToastType;
  title: string;
  message?: string;
  duration?: number;
  action?: {
    label: string;
    onClick: () => void;
  };
}

interface ToastContextType {
  showToast: (data: Omit<ToastData, 'id'>) => void;
  showMessage: (severity: SeverityLevel, title: string, message?: string) => void;
  dismissToast: (id: string) => void;
  dismissAll: () => void;
}

const ToastContext = createContext<ToastContextType | undefined>(undefined);

// Custom toast component
const CustomToast: React.FC<{
  data: ToastData;
  visible: boolean;
  onDismiss: () => void;
}> = ({ data, visible, onDismiss }) => {
  const { type, title, message, action } = data;

  const icons = {
    success: CheckCircleIcon,
    error: XCircleIcon,
    warning: ExclamationTriangleIcon,
    info: InformationCircleIcon,
  };

  const styles = {
    success: {
      container: 'bg-success-50 border-success-200 dark:bg-success-900/20 dark:border-success-800',
      icon: 'text-success-600 dark:text-success-400',
      title: 'text-success-800 dark:text-success-200',
      message: 'text-success-700 dark:text-success-300',
    },
    error: {
      container: 'bg-error-50 border-error-200 dark:bg-error-900/20 dark:border-error-800',
      icon: 'text-error-600 dark:text-error-400',
      title: 'text-error-800 dark:text-error-200',
      message: 'text-error-700 dark:text-error-300',
    },
    warning: {
      container: 'bg-warning-50 border-warning-200 dark:bg-warning-900/20 dark:border-warning-800',
      icon: 'text-warning-600 dark:text-warning-400',
      title: 'text-warning-800 dark:text-warning-200',
      message: 'text-warning-700 dark:text-warning-300',
    },
    info: {
      container: 'bg-info-50 border-info-200 dark:bg-info-900/20 dark:border-info-800',
      icon: 'text-info-600 dark:text-info-400',
      title: 'text-info-800 dark:text-info-200',
      message: 'text-info-700 dark:text-info-300',
    },
  };

  const Icon = icons[type];
  const style = styles[type];

  return (
    <div
      className={clsx(
        'max-w-sm w-full shadow-lg rounded-lg pointer-events-auto',
        'border transition-all duration-300 ease-in-out',
        style.container,
        visible
          ? 'opacity-100 scale-100 translate-y-0'
          : 'opacity-0 scale-95 translate-y-2'
      )}
      role="alert"
      aria-live="polite"
    >
      <div className="p-4">
        <div className="flex items-start">
          <div className="flex-shrink-0">
            <Icon className={clsx('h-5 w-5', style.icon)} aria-hidden="true" />
          </div>
          
          <div className="ml-3 w-0 flex-1">
            <p className={clsx('text-sm font-medium', style.title)}>
              {title}
            </p>
            {message && (
              <p className={clsx('mt-1 text-sm', style.message)}>
                {message}
              </p>
            )}
            {action && (
              <div className="mt-3">
                <button
                  type="button"
                  className={clsx(
                    'text-sm font-medium underline hover:no-underline',
                    'focus:outline-none focus:ring-2 focus:ring-offset-2 rounded',
                    style.title
                  )}
                  onClick={action.onClick}
                >
                  {action.label}
                </button>
              </div>
            )}
          </div>
          
          <div className="ml-4 flex-shrink-0 flex">
            <button
              type="button"
              className={clsx(
                'rounded-md inline-flex focus:outline-none focus:ring-2 focus:ring-offset-2',
                'hover:opacity-75 transition-opacity',
                style.icon
              )}
              onClick={onDismiss}
              aria-label="Dismiss notification"
            >
              <XMarkIcon className="h-5 w-5" aria-hidden="true" />
            </button>
          </div>
        </div>
      </div>
    </div>
  );
};

// Toast Provider Component
export const ToastProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [toasts, setToasts] = useState<Map<string, ToastData>>(new Map());

  const showToast = useCallback((data: Omit<ToastData, 'id'>) => {
    const id = Math.random().toString(36).substr(2, 9);
    const toastData: ToastData = { ...data, id };
    
    setToasts(prev => new Map(prev.set(id, toastData)));

    toast.custom(
      (t) => (
        <CustomToast
          data={toastData}
          visible={t.visible}
          onDismiss={() => toast.dismiss(t.id)}
        />
      ),
      {
        id,
        duration: data.duration || 5000,
        position: 'top-right',
      } as ToastOptions
    );

    return id;
  }, []);

  const showMessage = useCallback((severity: SeverityLevel, title: string, message?: string) => {
    const typeMap: Record<SeverityLevel, ToastType> = {
      SUCCESS: 'success',
      INFO: 'info',
      WARNING: 'warning',
      ERROR: 'error',
      CRITICAL: 'error',
    };

    const durationMap: Record<SeverityLevel, number> = {
      SUCCESS: 4000,
      INFO: 5000,
      WARNING: 6000,
      ERROR: 8000,
      CRITICAL: 10000,
    };

    showToast({
      type: typeMap[severity],
      title,
      message,
      duration: durationMap[severity],
    });
  }, [showToast]);

  const dismissToast = useCallback((id: string) => {
    toast.dismiss(id);
    setToasts(prev => {
      const newToasts = new Map(prev);
      newToasts.delete(id);
      return newToasts;
    });
  }, []);

  const dismissAll = useCallback(() => {
    toast.dismiss();
    setToasts(new Map());
  }, []);

  const contextValue: ToastContextType = {
    showToast,
    showMessage,
    dismissToast,
    dismissAll,
  };

  return (
    <ToastContext.Provider value={contextValue}>
      {children}
      <Toaster
        position="top-right"
        gutter={8}
        containerClassName="z-50"
        toastOptions={{
          className: 'bg-transparent shadow-none',
          style: {
            background: 'transparent',
            boxShadow: 'none',
            padding: 0,
            margin: 0,
          },
        }}
      />
    </ToastContext.Provider>
  );
};

// Hook to use toast context
export const useToast = (): ToastContextType => {
  const context = useContext(ToastContext);
  if (context === undefined) {
    throw new Error('useToast must be used within a ToastProvider');
  }
  return context;
};

// Convenience functions for common toast types
export const showSuccessToast = (title: string, message?: string) => {
  toast.custom((t) => (
    <CustomToast
      data={{ id: t.id, type: 'success', title, message }}
      visible={t.visible}
      onDismiss={() => toast.dismiss(t.id)}
    />
  ));
};

export const showErrorToast = (title: string, message?: string) => {
  toast.custom((t) => (
    <CustomToast
      data={{ id: t.id, type: 'error', title, message }}
      visible={t.visible}
      onDismiss={() => toast.dismiss(t.id)}
    />
  ));
};

export const showWarningToast = (title: string, message?: string) => {
  toast.custom((t) => (
    <CustomToast
      data={{ id: t.id, type: 'warning', title, message }}
      visible={t.visible}
      onDismiss={() => toast.dismiss(t.id)}
    />
  ));
};

export const showInfoToast = (title: string, message?: string) => {
  toast.custom((t) => (
    <CustomToast
      data={{ id: t.id, type: 'info', title, message }}
      visible={t.visible}
      onDismiss={() => toast.dismiss(t.id)}
    />
  ));
};
