import type { Metadata } from 'next';
import { Inter } from 'next/font/google';
import './globals.css';
import { Providers } from './providers';

const inter = Inter({ subsets: ['latin'] });

export const metadata: Metadata = {
  title: 'Banking File Upload Platform',
  description: 'Secure file upload platform for banking documents',
  keywords: ['banking', 'file upload', 'documents', 'payments', 'beneficiary'],
  authors: [{ name: 'Banking Platform Team' }],
  robots: {
    index: false, // Banking apps should not be indexed
    follow: false,
  },
  viewport: {
    width: 'device-width',
    initialScale: 1,
    maximumScale: 1,
  },
};

export default function RootLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  return (
    <html lang="en" className="h-full">
      <body className={`${inter.className} h-full bg-secondary-50 antialiased`}>
        <Providers>
          <div className="min-h-full">
            <header className="bg-white shadow-sm border-b border-secondary-200">
              <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
                <div className="flex justify-between items-center h-16">
                  <div className="flex items-center">
                    <h1 className="text-xl font-semibold text-secondary-900">
                      Banking Platform
                    </h1>
                  </div>
                  <nav className="flex space-x-4">
                    <a
                      href="/upload/payment"
                      className="text-secondary-600 hover:text-secondary-900 px-3 py-2 rounded-md text-sm font-medium"
                    >
                      Payment Upload
                    </a>
                    <a
                      href="/upload/beneficiary"
                      className="text-secondary-600 hover:text-secondary-900 px-3 py-2 rounded-md text-sm font-medium"
                    >
                      Beneficiary Upload
                    </a>
                  </nav>
                </div>
              </div>
            </header>
            
            <main className="flex-1">
              {children}
            </main>
            
            <footer className="bg-white border-t border-secondary-200 mt-auto">
              <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-4">
                <p className="text-center text-sm text-secondary-500">
                  © 2024 Banking Platform. All rights reserved.
                </p>
              </div>
            </footer>
          </div>
        </Providers>
      </body>
    </html>
  );
}