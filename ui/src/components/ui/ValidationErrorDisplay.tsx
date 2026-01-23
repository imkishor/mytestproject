import React from 'react';
import { ValidationErrorResponse, ValidationError } from '../../types/api';
import { AlertCircle } from 'lucide-react';
import { cn } from '../../lib/utils';

interface ValidationErrorDisplayProps {
  errorResponse: ValidationErrorResponse;
  className?: string;
}

const ValidationErrorDisplay: React.FC<ValidationErrorDisplayProps> = ({
  errorResponse,
  className
}) => {
  return (
    <div className={cn(
      'bg-red-50 border border-red-200 rounded-lg p-4',
      className
    )}>
      <div className="flex items-start space-x-3">
        <AlertCircle className="h-5 w-5 text-red-600 flex-shrink-0 mt-0.5" />
        
        <div className="flex-1 min-w-0">
          <h3 className="text-sm font-medium text-red-800">
            {errorResponse.message}
          </h3>
          
          {errorResponse.errors && errorResponse.errors.length > 0 && (
            <div className="mt-3">
              <ul className="space-y-2">
                {errorResponse.errors.map((error: ValidationError, index: number) => (
                  <li key={index} className="text-sm text-red-700">
                    <span className="font-medium">{error.field}:</span> {error.message}
                    {error.rejectedValue && (
                      <span className="text-xs text-red-600 ml-2">
                        (rejected: "{error.rejectedValue}")
                      </span>
                    )}
                  </li>
                ))}
              </ul>
            </div>
          )}
          
          {errorResponse.timestamp && (
            <p className="mt-2 text-xs text-red-600">
              {new Date(errorResponse.timestamp).toLocaleString()}
            </p>
          )}
        </div>
      </div>
    </div>
  );
};

export default ValidationErrorDisplay;