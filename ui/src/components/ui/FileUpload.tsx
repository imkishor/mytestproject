'use client';

import React, { useCallback, useState } from 'react';
import { useDropzone } from 'react-dropzone';
import { clsx } from 'clsx';
import { Upload, File, X, AlertCircle, CheckCircle2 } from 'lucide-react';
import { Button } from './Button';
import { UploadProgress, DocumentType } from '@/types/api';

interface FileUploadProps {
  onFileSelect: (files: File[]) => void;
  acceptedFileTypes?: string[];
  maxFileSize?: number;
  maxFiles?: number;
  multiple?: boolean;
  disabled?: boolean;
  className?: string;
  progress?: Record<string, UploadProgress>;
  allowedDocumentTypes?: DocumentType[];
}

interface FileWithPreview extends File {
  preview?: string;
  id: string;
}

export function FileUpload({
  onFileSelect,
  acceptedFileTypes = ['.pdf', '.doc', '.docx', '.jpg', '.jpeg', '.png'],
  maxFileSize = 10 * 1024 * 1024, // 10MB
  maxFiles = 5,
  multiple = true,
  disabled = false,
  className,
  progress = {},
}: FileUploadProps) {
  const [selectedFiles, setSelectedFiles] = useState<FileWithPreview[]>([]);
  const [errors, setErrors] = useState<string[]>([]);

  const validateFile = useCallback(
    (file: File): string | null => {
      // Check file size
      if (file.size > maxFileSize) {
        return `File "${file.name}" is too large. Maximum size is ${formatFileSize(maxFileSize)}.`;
      }

      // Check file type
      const fileExtension = '.' + file.name.split('.').pop()?.toLowerCase();
      if (!acceptedFileTypes.includes(fileExtension)) {
        return `File "${file.name}" has an unsupported format. Allowed formats: ${acceptedFileTypes.join(', ')}.`;
      }

      return null;
    },
    [acceptedFileTypes, maxFileSize]
  );

  const onDrop = useCallback(
    (acceptedFiles: File[], rejectedFiles: any[]) => {
      const newErrors: string[] = [];
      const validFiles: FileWithPreview[] = [];

      // Handle rejected files
      rejectedFiles.forEach(({ file, errors }) => {
        errors.forEach((error: any) => {
          if (error.code === 'file-too-large') {
            newErrors.push(`File "${file.name}" is too large. Maximum size is ${formatFileSize(maxFileSize)}.`);
          } else if (error.code === 'file-invalid-type') {
            newErrors.push(`File "${file.name}" has an unsupported format.`);
          } else {
            newErrors.push(`File "${file.name}": ${error.message}`);
          }
        });
      });

      // Validate accepted files
      acceptedFiles.forEach((file) => {
        const error = validateFile(file);
        if (error) {
          newErrors.push(error);
        } else {
          const fileWithPreview: FileWithPreview = Object.assign(file, {
            id: `${file.name}-${Date.now()}-${Math.random()}`,
            preview: file.type.startsWith('image/') ? URL.createObjectURL(file) : undefined,
          });
          validFiles.push(fileWithPreview);
        }
      });

      // Check total file count
      const totalFiles = selectedFiles.length + validFiles.length;
      if (totalFiles > maxFiles) {
        newErrors.push(`Cannot upload more than ${maxFiles} files.`);
        setErrors(newErrors);
        return;
      }

      setErrors(newErrors);
      
      if (validFiles.length > 0) {
        const newSelectedFiles = multiple ? [...selectedFiles, ...validFiles] : validFiles;
        setSelectedFiles(newSelectedFiles);
        onFileSelect(newSelectedFiles);
      }
    },
    [selectedFiles, validateFile, maxFiles, multiple, onFileSelect, maxFileSize]
  );

  const removeFile = useCallback(
    (fileId: string) => {
      const newFiles = selectedFiles.filter((file) => file.id !== fileId);
      setSelectedFiles(newFiles);
      onFileSelect(newFiles);
      
      // Clean up preview URL
      const removedFile = selectedFiles.find((file) => file.id === fileId);
      if (removedFile?.preview) {
        URL.revokeObjectURL(removedFile.preview);
      }
    },
    [selectedFiles, onFileSelect]
  );

  const clearAll = useCallback(() => {
    // Clean up preview URLs
    selectedFiles.forEach((file) => {
      if (file.preview) {
        URL.revokeObjectURL(file.preview);
      }
    });
    
    setSelectedFiles([]);
    setErrors([]);
    onFileSelect([]);
  }, [selectedFiles, onFileSelect]);

  const { getRootProps, getInputProps, isDragActive } = useDropzone({
    onDrop,
    accept: acceptedFileTypes.reduce((acc, type) => {
      acc[getMimeType(type)] = [type];
      return acc;
    }, {} as Record<string, string[]>),
    maxSize: maxFileSize,
    multiple,
    disabled,
  });

  const getFileProgress = (fileName: string): UploadProgress | undefined => {
    return Object.values(progress).find(p => p.fileName === fileName);
  };

  const getFileStatus = (fileName: string): 'idle' | 'uploading' | 'processing' | 'completed' | 'error' => {
    const fileProgress = getFileProgress(fileName);
    return fileProgress?.status || 'idle';
  };

  return (
    <div className={clsx('space-y-4', className)}>
      {/* Dropzone */}
      <div
        {...getRootProps()}
        className={clsx(
          'relative border-2 border-dashed rounded-lg p-6 text-center cursor-pointer transition-colors',
          {
            'border-primary-300 bg-primary-50': isDragActive,
            'border-secondary-300 hover:border-secondary-400 hover:bg-secondary-50': !isDragActive && !disabled,
            'border-secondary-200 bg-secondary-50 cursor-not-allowed': disabled,
          }
        )}
      >
        <input {...getInputProps()} aria-label="File upload" />
        
        <div className="space-y-2">
          <Upload className={clsx('mx-auto h-12 w-12', {
            'text-primary-500': isDragActive,
            'text-secondary-400': !isDragActive,
          })} />
          
          <div className="space-y-1">
            <p className="text-sm font-medium text-secondary-900">
              {isDragActive ? 'Drop files here' : 'Drag & drop files here, or click to select'}
            </p>
            <p className="text-xs text-secondary-500">
              Supported formats: {acceptedFileTypes.join(', ')}
            </p>
            <p className="text-xs text-secondary-500">
              Maximum file size: {formatFileSize(maxFileSize)}
              {multiple && ` • Maximum ${maxFiles} files`}
            </p>
          </div>
        </div>
      </div>

      {/* Error Messages */}
      {errors.length > 0 && (
        <div className="rounded-md bg-error-50 p-4">
          <div className="flex">
            <AlertCircle className="h-5 w-5 text-error-400" />
            <div className="ml-3">
              <h3 className="text-sm font-medium text-error-800">Upload Errors</h3>
              <ul className="mt-2 text-sm text-error-700 list-disc list-inside space-y-1">
                {errors.map((error, index) => (
                  <li key={index}>{error}</li>
                ))}
              </ul>
            </div>
          </div>
        </div>
      )}

      {/* Selected Files */}
      {selectedFiles.length > 0 && (
        <div className="space-y-3">
          <div className="flex items-center justify-between">
            <h3 className="text-sm font-medium text-secondary-900">
              Selected Files ({selectedFiles.length})
            </h3>
            <Button variant="ghost" size="sm" onClick={clearAll}>
              Clear All
            </Button>
          </div>
          
          <div className="space-y-2">
            {selectedFiles.map((file) => {
              const fileProgress = getFileProgress(file.name);
              const status = getFileStatus(file.name);
              
              return (
                <FileItem
                  key={file.id}
                  file={file}
                  progress={fileProgress}
                  status={status}
                  onRemove={() => removeFile(file.id)}
                />
              );
            })}
          </div>
        </div>
      )}
    </div>
  );
}

interface FileItemProps {
  file: FileWithPreview;
  progress?: UploadProgress;
  status: 'idle' | 'uploading' | 'processing' | 'completed' | 'error';
  onRemove: () => void;
}

function FileItem({ file, progress, status, onRemove }: FileItemProps) {
  const getStatusIcon = () => {
    switch (status) {
      case 'completed':
        return <CheckCircle2 className="h-4 w-4 text-success-500" />;
      case 'error':
        return <AlertCircle className="h-4 w-4 text-error-500" />;
      default:
        return <File className="h-4 w-4 text-secondary-500" />;
    }
  };

  const getStatusText = () => {
    switch (status) {
      case 'uploading':
        return `Uploading... ${progress?.progress || 0}%`;
      case 'processing':
        return 'Processing...';
      case 'completed':
        return 'Uploaded successfully';
      case 'error':
        return progress?.error || 'Upload failed';
      default:
        return 'Ready to upload';
    }
  };

  return (
    <div className="flex items-center space-x-3 p-3 bg-white border border-secondary-200 rounded-lg">
      {/* File icon and preview */}
      <div className="flex-shrink-0">
        {file.preview ? (
          <img
            src={file.preview}
            alt={file.name}
            className="h-10 w-10 object-cover rounded"
          />
        ) : (
          getStatusIcon()
        )}
      </div>
      
      {/* File info */}
      <div className="flex-1 min-w-0">
        <p className="text-sm font-medium text-secondary-900 truncate">
          {file.name}
        </p>
        <div className="flex items-center space-x-2 text-xs text-secondary-500">
          <span>{formatFileSize(file.size)}</span>
          <span>•</span>
          <span className={clsx({
            'text-primary-600': status === 'uploading' || status === 'processing',
            'text-success-600': status === 'completed',
            'text-error-600': status === 'error',
          })}>
            {getStatusText()}
          </span>
        </div>
        
        {/* Progress bar */}
        {(status === 'uploading' || status === 'processing') && (
          <div className="mt-2 w-full bg-secondary-200 rounded-full h-1.5">
            <div
              className="bg-primary-600 h-1.5 rounded-full transition-all duration-300"
              style={{ width: `${progress?.progress || 0}%` }}
            />
          </div>
        )}
      </div>
      
      {/* Remove button */}
      {status !== 'uploading' && status !== 'processing' && (
        <Button
          variant="ghost"
          size="sm"
          onClick={onRemove}
          className="flex-shrink-0 h-8 w-8 p-0"
          aria-label={`Remove ${file.name}`}
        >
          <X className="h-4 w-4" />
        </Button>
      )}
    </div>
  );
}

// Utility functions
function formatFileSize(bytes: number): string {
  if (bytes === 0) return '0 Bytes';
  
  const k = 1024;
  const sizes = ['Bytes', 'KB', 'MB', 'GB'];
  const i = Math.floor(Math.log(bytes) / Math.log(k));
  
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
}

function getMimeType(extension: string): string {
  const mimeTypes: Record<string, string> = {
    '.pdf': 'application/pdf',
    '.doc': 'application/msword',
    '.docx': 'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
    '.jpg': 'image/jpeg',
    '.jpeg': 'image/jpeg',
    '.png': 'image/png',
    '.gif': 'image/gif',
    '.txt': 'text/plain',
  };
  
  return mimeTypes[extension] || 'application/octet-stream';
}