import React from 'react';
import { StandardMessage, MessageType, MessageCode } from '../../types/api';
import { AlertCircle, CheckCircle, XCircle, Info, Shield, AlertTriangle } from 'lucide-react';
import { cn } from '../../lib/utils';

interface MessageDisplayProps {
  message: StandardMessage;
  className?: string;
  showIcon?: boolean;
  showTimestamp?: boolean;
  onDismiss?: () => void;
}

const MessageDisplay: React.FC<MessageDisplayProps> = ({
  message,
  className,
  showIcon = true,
  showTimestamp = false,
  onDismiss
}) => {
  const getMessageStyle = (messageType: MessageType, code: MessageCode) => {
    switch (messageType) {
      case MessageType.AUTHENTICATION:
        return code === MessageCode.AUTH_SUCCESS
          ? 'bg-green-50 border-green-200 text-green-800'
          : 'bg-red-50 border-red-200 text-red-800';
      
      case MessageType.AUTHORIZATION:
        return 'bg-yellow-50 border-yellow-200 text-yellow-800';
      
      case MessageType.VALIDATION:
        return 'bg-red-50 border-red-200 text-red-800';
      
      case MessageType.OPERATION_SUCCESS:
        return 'bg-green-50 border-green-200 text-green-800';
      
      case MessageType.ENTITY_STATE:
        if (code === MessageCode.ENTITY_NOT_FOUND) {
          return 'bg-yellow-50 border-yellow-200 text-yellow-800';
        }
        return 'bg-blue-50 border-blue-200 text-blue-800';
      
      case MessageType.SYSTEM_ERROR:
      default:
        return 'bg-red-50 border-red-200 text-red-800';
    }
  };

  const getIcon = (messageType: MessageType, code: MessageCode) => {
    switch (messageType) {
      case MessageType.AUTHENTICATION:
        return code === MessageCode.AUTH_SUCCESS ? CheckCircle : XCircle;
      
      case MessageType.AUTHORIZATION:
        return Shield;
      
      case MessageType.VALIDATION:
        return AlertCircle;
      
      case MessageType.OPERATION_SUCCESS:
        return CheckCircle;
      
      case MessageType.ENTITY_STATE:
        if (code === MessageCode.ENTITY_NOT_FOUND) {
          return AlertTriangle;
        }
        return Info;
      
      case MessageType.SYSTEM_ERROR:
      default:
        return XCircle;
    }
  };

  const Icon = getIcon(message.messageType, message.code);
  const styleClasses = getMessageStyle(message.messageType, message.code);

  return (
    <div className={cn(
      'border rounded-lg p-4 flex items-start space-x-3',
      styleClasses,
      className
    )}>
      {showIcon && (
        <Icon className="h-5 w-5 flex-shrink-0 mt-0.5" />
      )}
      
      <div className="flex-1 min-w-0">
        <div className="flex items-start justify-between">
          <div>
            <p className="font-medium text-sm">
              {message.message}
            </p>
            
            {message.details && Object.keys(message.details).length > 0 && (
              <div className="mt-2 text-xs opacity-80">
                <details>
                  <summary className="cursor-pointer hover:opacity-100">
                    View details
                  </summary>
                  <pre className="mt-1 whitespace-pre-wrap">
                    {JSON.stringify(message.details, null, 2)}
                  </pre>
                </details>
              </div>
            )}
            
            {showTimestamp && (
              <p className="mt-1 text-xs opacity-70">
                {new Date(message.timestamp).toLocaleString()}
              </p>
            )}
          </div>
          
          {onDismiss && (
            <button
              onClick={onDismiss}
              className="ml-4 flex-shrink-0 text-current opacity-50 hover:opacity-100 transition-opacity"
              aria-label="Dismiss message"
            >
              <XCircle className="h-4 w-4" />
            </button>
          )}
        </div>
      </div>
    </div>
  );
};

export default MessageDisplay;