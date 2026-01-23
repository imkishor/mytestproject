import React from 'react';
import { clsx } from 'clsx';
import { format } from 'date-fns';
import {
  CheckCircleIcon,
  ExclamationTriangleIcon,
  XCircleIcon,
  InformationCircleIcon,
  ClockIcon,
  UserIcon,
  TagIcon,
} from '@heroicons/react/24/outline';
import { MessageResponse, SeverityLevel, MessageType, OperationType } from '@/types/api';
import { Button } from '@/components/ui/Button';

export interface MessageDisplayProps {
  message: MessageResponse;
  onAcknowledge?: (messageId: string) => void;
  onDismiss?: (messageId: string) => void;
  showActions?: boolean;
  compact?: boolean;
  className?: string;
}

const MessageDisplay: React.FC<MessageDisplayProps> = ({
  message,
  onAcknowledge,
  onDismiss,
  showActions = true,
  compact = false,
  className,
}) => {
  const getSeverityConfig = (severity: SeverityLevel) => {
    const configs = {
      INFO: {
        icon: InformationCircleIcon,
        bgColor: 'bg-info-50 dark:bg-info-900/20',
        borderColor: 'border-info-200 dark:border-info-800',
        iconColor: 'text-info-600 dark:text-info-400',
        titleColor: 'text-info-800 dark:text-info-200',
        textColor: 'text-info-700 dark:text-info-300',
      },
      SUCCESS: {
        icon: CheckCircleIcon,
        bgColor: 'bg-success-50 dark:bg-success-900/20',
        borderColor: 'border-success-200 dark:border-success-800',
        iconColor: 'text-success-600 dark:text-success-400',
        titleColor: 'text-success-800 dark:text-success-200',
        textColor: 'text-success-700 dark:text-success-300',
      },
      WARNING: {
        icon: ExclamationTriangleIcon,
        bgColor: 'bg-warning-50 dark:bg-warning-900/20',
        borderColor: 'border-warning-200 dark:border-warning-800',
        iconColor: 'text-warning-600 dark:text-warning-400',
        titleColor: 'text-warning-800 dark:text-warning-200',
        textColor: 'text-warning-700 dark:text-warning-300',
      },
      ERROR: {
        icon: XCircleIcon,
        bgColor: 'bg-error-50 dark:bg-error-900/20',
        borderColor: 'border-error-200 dark:border-error-800',
        iconColor: 'text-error-600 dark:text-error-400',
        titleColor: 'text-error-800 dark:text-error-200',
        textColor: 'text-error-700 dark:text-error-300',
      },
      CRITICAL: {
        icon: XCircleIcon,
        bgColor: 'bg-error-50 dark:bg-error-900/20',
        borderColor: 'border-error-200 dark:border-error-800',
        iconColor: 'text-error-600 dark:text-error-400',
        titleColor: 'text-error-800 dark:text-error-200',
        textColor: 'text-error-700 dark:text-error-300',
      },
    };
    return configs[severity];
  };

  const getTypeLabel = (type: MessageType): string => {
    const labels: Record<MessageType, string> = {
      AUTHENTICATION: 'Authentication',
      AUTHORIZATION: 'Authorization',
      VALIDATION: 'Validation',
      OPERATION_CONFIRMATION: 'Operation',
      ENTITY_STATE_NOTIFICATION: 'Entity State',
      SYSTEM_NOTIFICATION: 'System',
      USER_NOTIFICATION: 'User',
    };
    return labels[type];
  };

  const getOperationLabel = (operation: OperationType): string => {
    const labels: Record<OperationType, string> = {
      ACCOUNT_CREATION: 'Account Creation',
      ACCOUNT_UPDATE: 'Account Update',
      TRANSACTION_PROCESSING: 'Transaction',
      TRANSFER: 'Transfer',
      PAYMENT: 'Payment',
      LOGIN: 'Login',
      LOGOUT: 'Logout',
      PASSWORD_CHANGE: 'Password Change',
      PROFILE_UPDATE: 'Profile Update',
      BALANCE_INQUIRY: 'Balance Inquiry',
      STATEMENT_GENERATION: 'Statement',
    };
    return labels[operation];
  };

  const config = getSeverityConfig(message.severity);
  const Icon = config.icon;
  const formattedTimestamp = format(new Date(message.timestamp), 'MMM d, yyyy HH:mm');

  const canAcknowledge = message.status === 'ACTIVE' && onAcknowledge;
  const canDismiss = message.status === 'ACTIVE' && onDismiss;

  if (compact) {
    return (
      <div
        className={clsx(
          'flex items-center gap-3 p-3 rounded-lg border',
          config.bgColor,
          config.borderColor,
          className
        )}
        role="alert"
        aria-live="polite"
      >
        <Icon className={clsx('h-5 w-5 flex-shrink-0', config.iconColor)} aria-hidden="true" />
        <div className="flex-1 min-w-0">
          <p className={clsx('text-sm font-medium truncate', config.titleColor)}>
            {message.title}
          </p>
          <p className={clsx('text-xs truncate', config.textColor)}>
            {getTypeLabel(message.type)} • {formattedTimestamp}
          </p>
        </div>
        {showActions && (canAcknowledge || canDismiss) && (
          <div className="flex gap-2">
            {canAcknowledge && (
              <Button
                size="sm"
                variant="ghost"
                onClick={() => onAcknowledge(message.id)}
                className="text-xs"
              >
                Acknowledge
              </Button>
            )}
            {canDismiss && (
              <Button
                size="sm"
                variant="ghost"
                onClick={() => onDismiss(message.id)}
                className="text-xs"
              >
                Dismiss
              </Button>
            )}
          </div>
        )}
      </div>
    );
  }

  return (
    <div
      className={clsx(
        'rounded-lg border shadow-sm',
        config.bgColor,
        config.borderColor,
        className
      )}
      role="alert"
      aria-live="polite"
    >
      <div className="p-4">
        {/* Header */}
        <div className="flex items-start gap-3">
          <Icon className={clsx('h-6 w-6 flex-shrink-0 mt-0.5', config.iconColor)} aria-hidden="true" />
          
          <div className="flex-1 min-w-0">
            <div className="flex items-center justify-between gap-4 mb-2">
              <h3 className={clsx('text-lg font-semibold', config.titleColor)}>
                {message.title}
              </h3>
              
              <div className="flex items-center gap-2 text-xs text-neutral-500 dark:text-neutral-400">
                <span className={clsx('px-2 py-1 rounded-full', config.bgColor, config.textColor)}>
                  {message.severity}
                </span>
                <span className="text-neutral-400">•</span>
                <span>{message.status}</span>
              </div>
            </div>
            
            {/* Content */}
            <div className={clsx('text-sm mb-4', config.textColor)}>
              <p>{message.content}</p>
            </div>
            
            {/* Metadata */}
            <div className="flex flex-wrap items-center gap-4 text-xs text-neutral-500 dark:text-neutral-400 mb-4">
              <div className="flex items-center gap-1">
                <TagIcon className="h-4 w-4" aria-hidden="true" />
                <span>{getTypeLabel(message.type)}</span>
              </div>
              
              <div className="flex items-center gap-1">
                <ClockIcon className="h-4 w-4" aria-hidden="true" />
                <span>{getOperationLabel(message.operation)}</span>
              </div>
              
              <div className="flex items-center gap-1">
                <ClockIcon className="h-4 w-4" aria-hidden="true" />
                <time dateTime={message.timestamp}>{formattedTimestamp}</time>
              </div>
              
              {message.userId && (
                <div className="flex items-center gap-1">
                  <UserIcon className="h-4 w-4" aria-hidden="true" />
                  <span>User: {message.userId.slice(-8)}</span>
                </div>
              )}
              
              {message.correlationId && (
                <div className="flex items-center gap-1">
                  <span>Ref: {message.correlationId.slice(-8)}</span>
                </div>
              )}
            </div>
            
            {/* Additional Metadata */}
            {message.metadata && Object.keys(message.metadata).length > 0 && (
              <details className="mb-4">
                <summary className={clsx('cursor-pointer text-sm font-medium', config.titleColor)}>
                  Additional Details
                </summary>
                <div className="mt-2 p-3 bg-neutral-50 dark:bg-neutral-800 rounded border">
                  <pre className="text-xs text-neutral-600 dark:text-neutral-400 whitespace-pre-wrap">
                    {JSON.stringify(message.metadata, null, 2)}
                  </pre>
                </div>
              </details>
            )}
            
            {/* Actions */}
            {showActions && (canAcknowledge || canDismiss) && (
              <div className="flex gap-3">
                {canAcknowledge && (
                  <Button
                    size="sm"
                    variant="outline"
                    onClick={() => onAcknowledge(message.id)}
                  >
                    Acknowledge
                  </Button>
                )}
                {canDismiss && (
                  <Button
                    size="sm"
                    variant="ghost"
                    onClick={() => onDismiss(message.id)}
                  >
                    Dismiss
                  </Button>
                )}
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

export { MessageDisplay };
