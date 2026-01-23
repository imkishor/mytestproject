import React, { forwardRef } from 'react';
import { clsx } from 'clsx';

export interface InputProps extends React.InputHTMLAttributes<HTMLInputElement> {
  label?: string;
  error?: string;
  helperText?: string;
  leftIcon?: React.ReactNode;
  rightIcon?: React.ReactNode;
  variant?: 'default' | 'filled';
  inputSize?: 'sm' | 'md' | 'lg';
}

const Input = forwardRef<HTMLInputElement, InputProps>(
  (
    {
      className,
      type = 'text',
      label,
      error,
      helperText,
      leftIcon,
      rightIcon,
      variant = 'default',
      inputSize = 'md',
      disabled,
      required,
      id,
      ...props
    },
    ref
  ) => {
    const inputId = id || `input-${Math.random().toString(36).substr(2, 9)}`;
    const hasError = Boolean(error);

    const baseClasses = [
      'w-full rounded-lg border transition-all duration-200 ease-in-out',
      'focus:outline-none focus:ring-2 focus:ring-offset-1',
      'disabled:cursor-not-allowed disabled:opacity-50',
      'placeholder:text-neutral-400 dark:placeholder:text-neutral-500',
    ];

    const variants = {
      default: [
        'bg-white border-neutral-300 text-neutral-900',
        'focus:border-primary-500 focus:ring-primary-500/20',
        'dark:bg-neutral-900 dark:border-neutral-600 dark:text-neutral-100',
        'dark:focus:border-primary-400 dark:focus:ring-primary-400/20',
      ],
      filled: [
        'bg-neutral-50 border-transparent text-neutral-900',
        'focus:bg-white focus:border-primary-500 focus:ring-primary-500/20',
        'dark:bg-neutral-800 dark:text-neutral-100',
        'dark:focus:bg-neutral-900 dark:focus:border-primary-400',
      ],
    };

    const errorClasses = [
      'border-error-300 focus:border-error-500 focus:ring-error-500/20',
      'dark:border-error-400 dark:focus:border-error-400 dark:focus:ring-error-400/20',
    ];

    const sizes = {
      sm: 'px-3 py-2 text-sm',
      md: 'px-4 py-2.5 text-sm',
      lg: 'px-4 py-3 text-base',
    };

    const iconSizes = {
      sm: 'h-4 w-4',
      md: 'h-5 w-5',
      lg: 'h-5 w-5',
    };

    const iconPadding = {
      sm: leftIcon ? 'pl-10' : rightIcon ? 'pr-10' : '',
      md: leftIcon ? 'pl-11' : rightIcon ? 'pr-11' : '',
      lg: leftIcon ? 'pl-12' : rightIcon ? 'pr-12' : '',
    };

    return (
      <div className="w-full">
        {label && (
          <label
            htmlFor={inputId}
            className={clsx(
              'block text-sm font-medium mb-2',
              hasError
                ? 'text-error-700 dark:text-error-400'
                : 'text-neutral-700 dark:text-neutral-300'
            )}
          >
            {label}
            {required && (
              <span className="text-error-500 ml-1" aria-label="required">
                *
              </span>
            )}
          </label>
        )}
        
        <div className="relative">
          {leftIcon && (
            <div
              className={clsx(
                'absolute left-3 top-1/2 -translate-y-1/2 pointer-events-none',
                hasError
                  ? 'text-error-400 dark:text-error-500'
                  : 'text-neutral-400 dark:text-neutral-500',
                iconSizes[inputSize]
              )}
              aria-hidden="true"
            >
              {leftIcon}
            </div>
          )}
          
          <input
            ref={ref}
            type={type}
            id={inputId}
            className={clsx(
              baseClasses,
              hasError ? errorClasses : variants[variant],
              sizes[inputSize],
              iconPadding[inputSize],
              className
            )}
            disabled={disabled}
            required={required}
            aria-invalid={hasError}
            aria-describedby={
              error
                ? `${inputId}-error`
                : helperText
                ? `${inputId}-helper`
                : undefined
            }
            {...props}
          />
          
          {rightIcon && (
            <div
              className={clsx(
                'absolute right-3 top-1/2 -translate-y-1/2 pointer-events-none',
                hasError
                  ? 'text-error-400 dark:text-error-500'
                  : 'text-neutral-400 dark:text-neutral-500',
                iconSizes[inputSize]
              )}
              aria-hidden="true"
            >
              {rightIcon}
            </div>
          )}
        </div>
        
        {error && (
          <p
            id={`${inputId}-error`}
            className="mt-2 text-sm text-error-600 dark:text-error-400"
            role="alert"
          >
            {error}
          </p>
        )}
        
        {helperText && !error && (
          <p
            id={`${inputId}-helper`}
            className="mt-2 text-sm text-neutral-500 dark:text-neutral-400"
          >
            {helperText}
          </p>
        )}
      </div>
    );
  }
);

Input.displayName = 'Input';

export { Input };
