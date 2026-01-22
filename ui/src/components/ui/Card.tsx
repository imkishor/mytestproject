import React from 'react';
import { clsx } from 'clsx';

interface CardProps extends React.HTMLAttributes<HTMLDivElement> {
  variant?: 'default' | 'elevated' | 'outlined' | 'ghost';
  padding?: 'none' | 'sm' | 'md' | 'lg';
  hover?: boolean;
}

interface CardHeaderProps extends React.HTMLAttributes<HTMLDivElement> {
  border?: boolean;
}

interface CardContentProps extends React.HTMLAttributes<HTMLDivElement> {
  // No additional props needed
}

interface CardFooterProps extends React.HTMLAttributes<HTMLDivElement> {
  border?: boolean;
  justify?: 'start' | 'center' | 'end' | 'between';
}

const Card = React.forwardRef<HTMLDivElement, CardProps>(
  ({ children, className, variant = 'default', padding = 'md', hover = false, ...props }, ref) => {
    const baseStyles = [
      'bg-white rounded-lg transition-all duration-200',
    ];

    const variants = {
      default: 'border border-secondary-200 shadow-sm',
      elevated: 'shadow-lg border border-secondary-100',
      outlined: 'border-2 border-secondary-300 shadow-none',
      ghost: 'border-0 shadow-none bg-transparent',
    };

    const paddings = {
      none: '',
      sm: 'p-4',
      md: 'p-6',
      lg: 'p-8',
    };

    const hoverStyles = hover ? [
      'cursor-pointer',
      'hover:shadow-md hover:border-secondary-300',
      'hover:-translate-y-0.5',
      'active:translate-y-0 active:shadow-sm',
    ] : [];

    return (
      <div
        ref={ref}
        className={clsx(
          baseStyles,
          variants[variant],
          paddings[padding],
          hoverStyles,
          className
        )}
        {...props}
      >
        {children}
      </div>
    );
  }
);

const CardHeader = React.forwardRef<HTMLDivElement, CardHeaderProps>(
  ({ children, className, border = true, ...props }, ref) => {
    return (
      <div
        ref={ref}
        className={clsx(
          'flex flex-col space-y-1.5',
          border && 'pb-4 border-b border-secondary-200',
          className
        )}
        {...props}
      >
        {children}
      </div>
    );
  }
);

const CardTitle = React.forwardRef<HTMLHeadingElement, React.HTMLAttributes<HTMLHeadingElement>>(
  ({ children, className, ...props }, ref) => {
    return (
      <h3
        ref={ref}
        className={clsx(
          'text-lg font-semibold leading-none tracking-tight text-secondary-900',
          className
        )}
        {...props}
      >
        {children}
      </h3>
    );
  }
);

const CardDescription = React.forwardRef<HTMLParagraphElement, React.HTMLAttributes<HTMLParagraphElement>>(
  ({ children, className, ...props }, ref) => {
    return (
      <p
        ref={ref}
        className={clsx(
          'text-sm text-secondary-600 leading-relaxed',
          className
        )}
        {...props}
      >
        {children}
      </p>
    );
  }
);

const CardContent = React.forwardRef<HTMLDivElement, CardContentProps>(
  ({ children, className, ...props }, ref) => {
    return (
      <div
        ref={ref}
        className={clsx('pt-4', className)}
        {...props}
      >
        {children}
      </div>
    );
  }
);

const CardFooter = React.forwardRef<HTMLDivElement, CardFooterProps>(
  ({ children, className, border = true, justify = 'end', ...props }, ref) => {
    const justifyClasses = {
      start: 'justify-start',
      center: 'justify-center',
      end: 'justify-end',
      between: 'justify-between',
    };

    return (
      <div
        ref={ref}
        className={clsx(
          'flex items-center gap-3',
          justifyClasses[justify],
          border && 'pt-4 border-t border-secondary-200',
          className
        )}
        {...props}
      >
        {children}
      </div>
    );
  }
);

// Set display names for better debugging
Card.displayName = 'Card';
CardHeader.displayName = 'CardHeader';
CardTitle.displayName = 'CardTitle';
CardDescription.displayName = 'CardDescription';
CardContent.displayName = 'CardContent';
CardFooter.displayName = 'CardFooter';

export { Card, CardHeader, CardTitle, CardDescription, CardContent, CardFooter };