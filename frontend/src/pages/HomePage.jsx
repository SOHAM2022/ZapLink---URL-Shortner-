import { useState } from 'react'
import { createShortUrl } from '../services/api'
import UrlForm from '../components/UrlForm'
import ResultCard from '../components/ResultCard'

function HomePage() {
  const [result, setResult] = useState(null)
  const [isLoading, setIsLoading] = useState(false)
  const [error, setError] = useState(null)

  const handleSubmit = async (formData) => {
    setIsLoading(true)
    setError(null)

    try {
      const response = await createShortUrl(
        formData.longUrl,
        formData.customAlias,
        formData.expiryMinutes
      )
      setResult(response)
    } catch (err) {
      setError(err.message || 'Failed to create short URL')
    } finally {
      setIsLoading(false)
    }
  }

  const handleReset = () => {
    setResult(null)
    setError(null)
  }

  return (
    <div className="container mx-auto px-4 py-12">
      {/* Header */}
      <div className="text-center mb-10 animate-fade-in">
        <h1 className="text-3xl font-semibold text-neutral-100 mb-2">
          Shorten your links
        </h1>
        <p className="text-neutral-500">
          Create short, trackable links in seconds
        </p>
      </div>

      {/* Main Card */}
      <div className="max-w-lg mx-auto">
        <div className="card p-6">
          {/* Error */}
          {error && (
            <div className="mb-5 p-3 bg-red-500/10 border border-red-500/20 rounded-lg flex items-start gap-3 animate-slide-up">
              <svg className="w-5 h-5 text-red-400 flex-shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 8v4m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
              </svg>
              <p className="text-red-400 text-sm">{error}</p>
              <button onClick={() => setError(null)} className="ml-auto text-red-400 hover:text-red-300">
                <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
                </svg>
              </button>
            </div>
          )}

          {result ? (
            <ResultCard result={result} onReset={handleReset} />
          ) : (
            <UrlForm onSubmit={handleSubmit} isLoading={isLoading} />
          )}
        </div>

        {/* Features */}
        <div className="grid grid-cols-3 gap-4 mt-10">
          <div className="text-center">
            <div className="w-10 h-10 bg-neutral-800 rounded-lg flex items-center justify-center mx-auto mb-3">
              <svg className="w-5 h-5 text-neutral-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M13 10V3L4 14h7v7l9-11h-7z" />
              </svg>
            </div>
            <p className="text-sm font-medium text-neutral-300">Fast</p>
            <p className="text-xs text-neutral-500 mt-1">Instant redirects</p>
          </div>
          <div className="text-center">
            <div className="w-10 h-10 bg-neutral-800 rounded-lg flex items-center justify-center mx-auto mb-3">
              <svg className="w-5 h-5 text-neutral-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 19v-6a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2a2 2 0 002-2zm0 0V9a2 2 0 012-2h2a2 2 0 012 2v10m-6 0a2 2 0 002 2h2a2 2 0 002-2m0 0V5a2 2 0 012-2h2a2 2 0 012 2v14a2 2 0 01-2 2h-2a2 2 0 01-2-2z" />
              </svg>
            </div>
            <p className="text-sm font-medium text-neutral-300">Analytics</p>
            <p className="text-xs text-neutral-500 mt-1">Track clicks</p>
          </div>
          <div className="text-center">
            <div className="w-10 h-10 bg-neutral-800 rounded-lg flex items-center justify-center mx-auto mb-3">
              <svg className="w-5 h-5 text-neutral-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 15v2m-6 4h12a2 2 0 002-2v-6a2 2 0 00-2-2H6a2 2 0 00-2 2v6a2 2 0 002 2zm10-10V7a4 4 0 00-8 0v4h8z" />
              </svg>
            </div>
            <p className="text-sm font-medium text-neutral-300">Secure</p>
            <p className="text-xs text-neutral-500 mt-1">Auto-expiry</p>
          </div>
        </div>
      </div>
    </div>
  )
}

export default HomePage
