import { useState } from 'react'
import { Link } from 'react-router-dom'

function ResultCard({ result, onReset }) {
  const [copied, setCopied] = useState(false)

  const handleCopy = async () => {
    try {
      await navigator.clipboard.writeText(result.shortUrl)
      setCopied(true)
      setTimeout(() => setCopied(false), 2000)
    } catch (err) {
      console.error('Failed to copy:', err)
    }
  }

  const formatDate = (dateString) => {
    if (!dateString) return 'N/A'
    return new Date(dateString).toLocaleString()
  }

  return (
    <div className="animate-slide-up space-y-5">
      {/* Success Header */}
      <div className="flex items-center gap-3">
        <div className="w-10 h-10 bg-green-500/10 rounded-lg flex items-center justify-center">
          <svg className="w-5 h-5 text-green-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M5 13l4 4L19 7" />
          </svg>
        </div>
        <div>
          <h3 className="text-base font-medium text-neutral-100">Link created</h3>
          <p className="text-sm text-neutral-500">Your short link is ready</p>
        </div>
      </div>

      {/* Short URL */}
      <div className="bg-neutral-900 rounded-lg p-4 border border-neutral-800">
        <div className="flex items-center gap-3">
          <a 
            href={result.shortUrl} 
            target="_blank" 
            rel="noopener noreferrer"
            className="flex-1 text-indigo-400 hover:text-indigo-300 font-medium truncate transition-colors"
          >
            {result.shortUrl}
          </a>
          <button
            onClick={handleCopy}
            className={`btn-secondary text-sm py-2 px-3 ${copied ? 'text-green-400 border-green-500/30' : ''}`}
          >
            {copied ? 'Copied!' : 'Copy'}
          </button>
        </div>
      </div>

      {/* Details */}
      <div className="grid grid-cols-2 gap-3 text-sm">
        <div className="bg-neutral-900 rounded-lg p-3 border border-neutral-800">
          <p className="text-neutral-500 text-xs">Original URL</p>
          <p className="text-neutral-300 truncate mt-1" title={result.longUrl}>
            {result.longUrl}
          </p>
        </div>
        <div className="bg-neutral-900 rounded-lg p-3 border border-neutral-800">
          <p className="text-neutral-500 text-xs">Short Code</p>
          <p className="text-neutral-300 mt-1">{result.shortCode}</p>
        </div>
        <div className="bg-neutral-900 rounded-lg p-3 border border-neutral-800">
          <p className="text-neutral-500 text-xs">Created</p>
          <p className="text-neutral-300 mt-1">{formatDate(result.createdAt)}</p>
        </div>
        <div className="bg-neutral-900 rounded-lg p-3 border border-neutral-800">
          <p className="text-neutral-500 text-xs">Expires</p>
          <p className="text-neutral-300 mt-1">{formatDate(result.expiry)}</p>
        </div>
      </div>

      {/* Actions */}
      <div className="flex gap-3 pt-2">
        <button onClick={onReset} className="btn-primary flex-1">
          Create Another
        </button>
        <Link to={`/analytics/${result.shortCode}`} className="btn-secondary">
          View Analytics
        </Link>
      </div>
    </div>
  )
}

export default ResultCard
