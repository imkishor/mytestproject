'use client';

import React, { useState } from 'react';
import { useRouter, useSearchParams } from 'next/navigation';
import { BeneficiaryUploadForm } from '@/components/upload/BeneficiaryUploadForm';
import { Button } from '@/components/ui/Button';
import { ArrowLeft, CheckCircle2 } from 'lucide-react';
import { v4 as uuidv4 } from 'uuid';

export default function BeneficiaryUploadPage() {
  const router = useRouter();
  const searchParams = useSearchParams();
  const [beneficiaryId, setBeneficiaryId] = useState(searchParams.get('beneficiaryId') || '');
  const [showForm, setShowForm] = useState(!!searchParams.get('beneficiaryId'));
  const [uploadComplete, setUploadComplete] = useState(false);

  const handleBeneficiaryIdSubmit = (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    const formData = new FormData(e.currentTarget);
    const id = formData.get('beneficiaryId') as string;
    
    if (id.trim()) {
      setBeneficiaryId(id.trim());
      setShowForm(true);
      // Update URL with beneficiary ID
      router.push(`/upload/beneficiary?beneficiaryId=${encodeURIComponent(id.trim())}`);
    }
  };

  const generateSampleId = () => {
    const sampleId = uuidv4();
    setBeneficiaryId(sampleId);
  };

  const handleUploadSuccess = () => {
    setUploadComplete(true);
  };

  const handleStartOver = () => {
    setBeneficiaryId('');
    setShowForm(false);
    setUploadComplete(false);
    router.push('/upload/beneficiary');
  };

  const handleGoBack = () => {
    if (uploadComplete) {
      handleStartOver();
    } else {
      setShowForm(false);
      router.push('/upload/beneficiary');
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
            Your beneficiary documents have been uploaded successfully for beneficiary ID: <br />
            <code className="bg-secondary-100 px-2 py-1 rounded text-sm">{beneficiaryId}</code>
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
            Beneficiary Document Upload
          </h1>
          <p className="mt-2 text-secondary-600">
            Enter your beneficiary ID to upload verification documents
          </p>
        </div>

        <form onSubmit={handleBeneficiaryIdSubmit} className="space-y-6">
          <div>
            <label htmlFor="beneficiaryId" className="block text-sm font-medium text-secondary-900 mb-2">
              Beneficiary ID <span className="text-error-500">*</span>
            </label>
            <input
              type="text"
              id="beneficiaryId"
              name="beneficiaryId"
              value={beneficiaryId}
              onChange={(e) => setBeneficiaryId(e.target.value)}
              placeholder="Enter beneficiary ID (UUID format)"
              className="block w-full rounded-md border-secondary-300 shadow-sm focus:border-primary-500 focus:ring-primary-500"
              required
              pattern="[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}"
              title="Please enter a valid UUID format beneficiary ID"
            />
            <p className="mt-2 text-sm text-secondary-500">
              Beneficiary ID should be in UUID format (e.g., 123e4567-e89b-12d3-a456-426614174000)
            </p>
          </div>

          <div className="flex flex-col gap-3">
            <Button type="submit" fullWidth disabled={!beneficiaryId.trim()}>
              Continue to Upload
            </Button>
            
            <Button
              type="button"
              variant="outline"
              onClick={generateSampleId}
              fullWidth
            >
              Generate Sample Beneficiary ID
            </Button>
          </div>
        </form>

        <div className="mt-8">
          <div className="bg-primary-50 border border-primary-200 rounded-md p-4">
            <h3 className="text-sm font-medium text-primary-800 mb-2">
              Required Documents
            </h3>
            <ul className="text-sm text-primary-700 space-y-1">
              <li>• Identity Proof (ID, Passport, Driver's License)</li>
              <li>• Address Proof (Utility Bill, Bank Statement)</li>
              <li>• Bank Statement (Recent account statement)</li>
              <li>• Tax Documents (Tax return, certificates)</li>
              <li>• KYC Documents (Verification documents)</li>
            </ul>
          </div>
        </div>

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
          <BeneficiaryUploadForm
            beneficiaryId={beneficiaryId}
            onSuccess={handleUploadSuccess}
            onCancel={handleGoBack}
          />
        </div>
      </div>
    </div>
  );
}