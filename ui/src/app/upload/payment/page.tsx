'use client';

import React, { useState } from 'react';
import { useRouter, useSearchParams } from 'next/navigation';
import { PaymentUploadForm } from '@/components/upload/PaymentUploadForm';
import { Button } from '@/components/ui/Button';
import { ArrowLeft, CheckCircle2 } from 'lucide-react';
import { v4 as uuidv4 } from 'uuid';

export default function PaymentUploadPage() {
  const router = useRouter();
  const searchParams = useSearchParams();
  const [paymentId, setPaymentId] = useState(searchParams.get('paymentId') || '');
  const [showForm, setShowForm] = useState(!!searchParams.get('paymentId'));
  const [uploadComplete, setUploadComplete] = useState(false);

  const handlePaymentIdSubmit = (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    const formData = new FormData(e.currentTarget);
    const id = formData.get('paymentId') as string;
    
    if (id.trim()) {
      setPaymentId(id.trim());
      setShowForm(true);
      // Update URL with payment ID
      router.push(`/upload/payment?paymentId=${encodeURIComponent(id.trim())}`);
    }
  };

  const generateSampleId = () => {
    const sampleId = uuidv4();
    setPaymentId(sampleId);
  };

  const handleUploadSuccess = () => {
    setUploadComplete(true);
  };

  const handleStartOver = () => {
    setPaymentId('');
    setShowForm(false);
    setUploadComplete(false);
    router.push('/upload/payment');
  };

  const handleGoBack = () => {
    if (uploadComplete) {
      handleStartOver();
    } else {
      setShowForm(false);
      router.push('/upload/payment');
    }
  };

  if (uploadComplete) {
    return (
      <div className="max-w-2xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
        <div className="text-center">
          <CheckCircle2 className="mx-auto h-16 w-16 text-success-500" />
          <h1 className="mt-4 text-2xl font-bold text-secondary-900">
            Upload Successful!
          </h1>
          <p className="mt-2 text-secondary-600">
            Your payment documents have been uploaded successfully for payment ID: <br />
            <code className="bg-secondary-100 px-2 py-1 rounded text-sm">{paymentId}</code>
          </p>
          <div className="mt-8 flex flex-col sm:flex-row gap-3 justify-center">
            <Button onClick={handleStartOver}>
              Upload More Documents
            </Button>
            <Button variant="outline" onClick={() => router.push('/')}>
              Back to Home
            </Button>
          </div>
        </div>
      </div>
    );
  }

  if (!showForm) {
    return (
      <div className="max-w-md mx-auto px-4 sm:px-6 lg:px-8 py-12">
        <div className="text-center mb-8">
          <h1 className="text-2xl font-bold text-secondary-900">
            Payment Document Upload
          </h1>
          <p className="mt-2 text-secondary-600">
            Enter your payment ID to upload related documents
          </p>
        </div>

        <form onSubmit={handlePaymentIdSubmit} className="space-y-6">
          <div>
            <label htmlFor="paymentId" className="block text-sm font-medium text-secondary-900 mb-2">
              Payment ID <span className="text-error-500">*</span>
            </label>
            <input
              type="text"
              id="paymentId"
              name="paymentId"
              value={paymentId}
              onChange={(e) => setPaymentId(e.target.value)}
              placeholder="Enter payment ID (UUID format)"
              className="block w-full rounded-md border-secondary-300 shadow-sm focus:border-primary-500 focus:ring-primary-500"
              required
              pattern="[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}"
              title="Please enter a valid UUID format payment ID"
            />
            <p className="mt-2 text-sm text-secondary-500">
              Payment ID should be in UUID format (e.g., 123e4567-e89b-12d3-a456-426614174000)
            </p>
          </div>

          <div className="flex flex-col gap-3">
            <Button type="submit" fullWidth disabled={!paymentId.trim()}>
              Continue to Upload
            </Button>
            
            <Button
              type="button"
              variant="outline"
              onClick={generateSampleId}
              fullWidth
            >
              Generate Sample Payment ID
            </Button>
          </div>
        </form>

        <div className="mt-8 text-center">
          <Button
            variant="ghost"
            onClick={() => router.push('/')}
            leftIcon={<ArrowLeft className="h-4 w-4" />}
          >
            Back to Home
          </Button>
        </div>
      </div>
    );
  }

  return (
    <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <div className="mb-6">
        <Button
          variant="ghost"
          onClick={handleGoBack}
          leftIcon={<ArrowLeft className="h-4 w-4" />}
        >
          Back
        </Button>
      </div>

      <div className="bg-white rounded-lg shadow">
        <div className="px-6 py-8">
          <PaymentUploadForm
            paymentId={paymentId}
            onSuccess={handleUploadSuccess}
            onCancel={handleGoBack}
          />
        </div>
      </div>
    </div>
  );
}