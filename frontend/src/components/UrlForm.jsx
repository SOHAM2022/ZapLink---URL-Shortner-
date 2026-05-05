import { useState } from 'react'

const EXPIRY_OPTIONS = [
  { value: 1, label: '1 minute' },
  { value: 5, label: '5 minutes' },
  { value: 10, label: '10 minutes' },
  { value: 30, label: '30 minutes' },
  { value: 60, label: '1 hour' },
  { value: 360, label: '6 hours' },
  { value: 720, label: '12 hours' },
  { value: 1080, label: '18 hours' },
  { value: 1440, label: '24 hours' },
]

function UrlForm({ onSubmit, isLoading }) {
  const [longUrl, setLongUrl] = useState('')
  const [customAlias, setCustomAlias] = useState('')
  const [expiryMinutes, setExpiryMinutes] = useState('')
  const [errors, setErrors] = useState({})

  const urlPattern = /^https?:\/\/.+/i
  const aliasPattern = /^[a-zA-Z0-9_-]{3,20}$/

  const validate = () => {
    const newErrors = {}

    if (!longUrl.trim()) {
      newErrors.longUrl = 'URL is required'
    } else if (!urlPattern.test(longUrl)) {
      newErrors.longUrl = 'Enter a valid URL starting with http:// or https://'
    }

    if (customAlias.trim()) {
      if (customAlias.length < 3) {
        newErrors.customAlias = 'Alias must be at least 3 characters'
      } else if (customAlias.length > 20) {
        newErrors.customAlias = 'Alias must not exceed 20 characters'
      } else if (!aliasPattern.test(customAlias)) {
        newErrors.customAlias = 'Letters, numbers, underscores, and hyphens only'
      }
    }

    if (!expiryMinutes) {
      newErrors.expiryMinutes = 'Please select an expiry duration'
    }

    setErrors(newErrors)
    return Object.keys(newErrors).length === 0
  }

  const handleSubmit = (e) => {
    e.preventDefault()
    if (validate()) {
      onSubmit({
        longUrl: longUrl.trim(),
        customAlias: customAlias.trim() || null,
        expiryMinutes: Number(expiryMinutes),
      })
    }
  }

  const handleReset = () => {
    setLongUrl('')
    setCustomAlias('')
    setExpiryMinutes('')
    setErrors({})
  }

  return (
    <form onSubmit={handleSubmit} className="space-y-5">
      {/* Long URL */}
      <div>
        <label htmlFor="longUrl" className="input-label">
          Long URL <span className="text-red-400">*</span>
        </label>
        <input
          type="text"
          id="longUrl"
          value={longUrl}
          onChange={(e) => setLongUrl(e.target.value)}
          placeholder="https://example.com/page"
          className={`input-field ${errors.longUrl ? 'border-red-500' : ''}`}
          disabled={isLoading}
        />
        {errors.longUrl && <p className="error-text">{errors.longUrl}</p>}
      </div>

      {/* Custom Alias */}
      <div>
        <label htmlFor="customAlias" className="input-label">
          Custom alias <span className="text-neutral-500">(optional)</span>
        </label>
        <input
          type="text"
          id="customAlias"
          value={customAlias}
          onChange={(e) => setCustomAlias(e.target.value)}
          placeholder="my-custom-alias"
          className={`input-field ${errors.customAlias ? 'border-red-500' : ''}`}
          disabled={isLoading}
        />
        {errors.customAlias && <p className="error-text">{errors.customAlias}</p>}
        <p className="text-xs text-neutral-500 mt-1">3-20 characters</p>
      </div>

      {/* Expiry */}
      <div>
        <label htmlFor="expiryMinutes" className="input-label">
          Expiry <span className="text-red-400">*</span>
        </label>
        <select
          id="expiryMinutes"
          value={expiryMinutes}
          onChange={(e) => setExpiryMinutes(e.target.value)}
          className={`select-field ${errors.expiryMinutes ? 'border-red-500' : ''}`}
          disabled={isLoading}
        >
          <option value="" disabled>Select duration</option>
          {EXPIRY_OPTIONS.map((opt) => (
            <option key={opt.value} value={opt.value}>{opt.label}</option>
          ))}
        </select>
        {errors.expiryMinutes && <p className="error-text">{errors.expiryMinutes}</p>}
      </div>

      {/* Buttons */}
      <div className="flex gap-3 pt-2">
        <button
          type="submit"
          disabled={isLoading}
          className="btn-primary flex-1 flex items-center justify-center gap-2"
        >
          {isLoading ? (
            <>
              <span className="spinner"></span>
              Creating...
            </>
          ) : (
            'Shorten URL'
          )}
        </button>
        <button
          type="button"
          onClick={handleReset}
          disabled={isLoading}
          className="btn-secondary"
        >
          Reset
        </button>
      </div>
    </form>
  )
}

export default UrlForm
