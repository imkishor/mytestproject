import { Button } from '@/components/ui/Button';
import { Upload, FileText, Shield, Zap } from 'lucide-react';
import Link from 'next/link';

export default function HomePage() {
  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
      {/* Hero Section */}
      <div className="text-center mb-16">
        <h1 className="text-4xl font-bold text-secondary-900 sm:text-5xl md:text-6xl">
          Secure Document Upload
        </h1>
        <p className="mt-3 max-w-md mx-auto text-base text-secondary-500 sm:text-lg md:mt-5 md:text-xl md:max-w-3xl">
          Upload payment and beneficiary documents securely with our banking-grade file upload platform.
        </p>
        <div className="mt-5 max-w-md mx-auto sm:flex sm:justify-center md:mt-8">
          <div className="rounded-md shadow">
            <Link href="/upload/payment">
              <Button size="lg" className="w-full sm:w-auto">
                <Upload className="h-5 w-5 mr-2" />
                Upload Payment Documents
              </Button>
            </Link>
          </div>
          <div className="mt-3 rounded-md shadow sm:mt-0 sm:ml-3">
            <Link href="/upload/beneficiary">
              <Button variant="outline" size="lg" className="w-full sm:w-auto">
                <FileText className="h-5 w-5 mr-2" />
                Upload Beneficiary Documents
              </Button>
            </Link>
          </div>
        </div>
      </div>

      {/* Features Section */}
      <div className="py-12">
        <div className="max-w-xl mx-auto px-4 sm:px-6 lg:max-w-7xl lg:px-8">
          <h2 className="sr-only">Features</h2>
          <dl className="space-y-10 lg:space-y-0 lg:grid lg:grid-cols-3 lg:gap-8">
            <div>
              <dt>
                <div className="flex items-center justify-center h-12 w-12 rounded-md bg-primary-500 text-white">
                  <Shield className="h-6 w-6" aria-hidden="true" />
                </div>
                <p className="mt-5 text-lg leading-6 font-medium text-secondary-900">
                  Bank-Grade Security
                </p>
              </dt>
              <dd className="mt-2 text-base text-secondary-500">
                All uploads are encrypted in transit and at rest. Virus scanning and validation ensure your documents are safe.
              </dd>
            </div>

            <div>
              <dt>
                <div className="flex items-center justify-center h-12 w-12 rounded-md bg-primary-500 text-white">
                  <Zap className="h-6 w-6" aria-hidden="true" />
                </div>
                <p className="mt-5 text-lg leading-6 font-medium text-secondary-900">
                  Fast & Reliable
                </p>
              </dt>
              <dd className="mt-2 text-base text-secondary-500">
                Optimized upload process with progress tracking, automatic retries, and real-time status updates.
              </dd>
            </div>

            <div>
              <dt>
                <div className="flex items-center justify-center h-12 w-12 rounded-md bg-primary-500 text-white">
                  <FileText className="h-6 w-6" aria-hidden="true" />
                </div>
                <p className="mt-5 text-lg leading-6 font-medium text-secondary-900">
                  Context-Aware
                </p>
              </dt>
              <dd className="mt-2 text-base text-secondary-500">
                Smart document categorization with context-specific validation rules for payment and beneficiary workflows.
              </dd>
            </div>
          </dl>
        </div>
      </div>

      {/* Supported File Types */}
      <div className="bg-white rounded-lg shadow px-6 py-8 sm:px-8">
        <h3 className="text-lg font-medium text-secondary-900 mb-4">
          Supported File Types
        </h3>
        <div className="grid grid-cols-2 sm:grid-cols-4 gap-4 text-sm text-secondary-600">
          <div className="flex items-center">
            <div className="w-2 h-2 bg-success-500 rounded-full mr-2"></div>
            PDF Documents
          </div>
          <div className="flex items-center">
            <div className="w-2 h-2 bg-success-500 rounded-full mr-2"></div>
            Word Documents
          </div>
          <div className="flex items-center">
            <div className="w-2 h-2 bg-success-500 rounded-full mr-2"></div>
            JPEG Images
          </div>
          <div className="flex items-center">
            <div className="w-2 h-2 bg-success-500 rounded-full mr-2"></div>
            PNG Images
          </div>
        </div>
        <p className="mt-4 text-sm text-secondary-500">
          Maximum file size: 10MB per file. Up to 5 files per upload.
        </p>
      </div>

      {/* Quick Start Guide */}
      <div className="mt-12 bg-secondary-50 rounded-lg px-6 py-8 sm:px-8">
        <h3 className="text-lg font-medium text-secondary-900 mb-6">
          Quick Start Guide
        </h3>
        <div className="grid grid-cols-1 md:grid-cols-2 gap-8">
          <div>
            <h4 className="font-medium text-secondary-900 mb-3">Payment Documents</h4>
            <ol className="list-decimal list-inside space-y-2 text-sm text-secondary-600">
              <li>Navigate to Payment Upload</li>
              <li>Enter your Payment ID</li>
              <li>Select document type (Invoice, Receipt, etc.)</li>
              <li>Drag & drop or select your files</li>
              <li>Add optional description and upload</li>
            </ol>
          </div>
          <div>
            <h4 className="font-medium text-secondary-900 mb-3">Beneficiary Documents</h4>
            <ol className="list-decimal list-inside space-y-2 text-sm text-secondary-600">
              <li>Navigate to Beneficiary Upload</li>
              <li>Enter your Beneficiary ID</li>
              <li>Select document type (Identity, Address, etc.)</li>
              <li>Set expiry date if required</li>
              <li>Upload your verification documents</li>
            </ol>
          </div>
        </div>
      </div>
    </div>
  );
}