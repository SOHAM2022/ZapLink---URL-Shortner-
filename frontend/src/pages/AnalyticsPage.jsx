import { useState, useEffect } from 'react'
import { useParams, Link } from 'react-router-dom'
import { getAnalytics, deleteUrl, updateExpiry } from '../services/api'
import {
  Chart as ChartJS,
  CategoryScale,
  LinearScale,
  BarElement,
  Title,
  Tooltip,
  Legend,
  ArcElement,
} from 'chart.js'
import { Bar, Doughnut } from 'react-chartjs-2'

ChartJS.register(
  CategoryScale,
  LinearScale,
  BarElement,
  Title,
  Tooltip,
  Legend,
  ArcElement
)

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

function AnalyticsPage() {
  const { shortCode: paramShortCode } = useParams()
  const [shortCode, setShortCode] = useState(paramShortCode || '')
  const [analytics, setAnalytics] = useState(null)
  const [isLoading, setIsLoading] = useState(false)
  const [error, setError] = useState(null)
  const [showUpdateModal, setShowUpdateModal] = useState(false)
  const [newExpiry, setNewExpiry] = useState('')
  const [isUpdating, setIsUpdating] = useState(false)
  const [isDeleting, setIsDeleting] = useState(false)
  const [deleteConfirm, setDeleteConfirm] = useState(false)

  useEffect(() => {
    if (paramShortCode) {
      fetchAnalytics(paramShortCode)
    }
  }, [paramShortCode])

  const fetchAnalytics = async (code) => {
    if (!code.trim()) return
    setIsLoading(true)
    setError(null)

    try {
      const data = await getAnalytics(code.trim())
      setAnalytics(data)
    } catch (err) {
      setError(err.message || 'Failed to fetch analytics')
      setAnalytics(null)
    } finally {
      setIsLoading(false)
    }
  }

  const handleSearch = (e) => {
    e.preventDefault()
    fetchAnalytics(shortCode)
  }

  const handleUpdateExpiry = async () => {
    if (!analytics || !newExpiry) return
    setIsUpdating(true)
    try {
      await updateExpiry(analytics.shortCode, Number(newExpiry))
      await fetchAnalytics(analytics.shortCode)
      setShowUpdateModal(false)
      setNewExpiry('')
    } catch (err) {
      setError(err.message || 'Failed to update expiry')
    } finally {
      setIsUpdating(false)
    }
  }

  const handleDelete = async () => {
    if (!analytics) return
    setIsDeleting(true)
    try {
      await deleteUrl(analytics.shortCode)
      setAnalytics(null)
      setShortCode('')
      setDeleteConfirm(false)
    } catch (err) {
      setError(err.message || 'Failed to delete URL')
    } finally {
      setIsDeleting(false)
    }
  }

  const formatDate = (dateString) => {
    if (!dateString) return 'N/A'
    return new Date(dateString).toLocaleString()
  }

  const formatDuration = (seconds) => {
    if (!seconds) return 'N/A'
    const hours = Math.floor(seconds / 3600)
    const minutes = Math.floor((seconds % 3600) / 60)
    if (hours > 0) return `${hours}h ${minutes}m`
    return `${minutes}m`
  }

  const clickChartData = analytics ? {
    labels: ['Clicks'],
    datasets: [{
      label: 'Clicks',
      data: [analytics.clickCount || 0],
      backgroundColor: '#6366f1',
      borderRadius: 4,
    }],
  } : null

  const statusChartData = analytics ? {
    labels: ['Active', 'Expired'],
    datasets: [{
      data: analytics.isActive ? [1, 0] : [0, 1],
      backgroundColor: ['#22c55e', '#ef4444'],
      borderWidth: 0,
    }],
  } : null

  const chartOptions = {
    responsive: true,
    plugins: { legend: { display: false } },
    scales: {
      y: {
        beginAtZero: true,
        grid: { color: '#2a2a2a' },
        ticks: { color: '#666' },
      },
      x: {
        grid: { display: false },
        ticks: { color: '#666' },
      },
    },
  }

  return (
    <div className="container mx-auto px-4 py-12">
      {/* Header */}
      <div className="text-center mb-10 animate-fade-in">
        <h1 className="text-3xl font-semibold text-neutral-100 mb-2">Analytics</h1>
        <p className="text-neutral-500">Track and manage your links</p>
      </div>

      {/* Search */}
      <div className="max-w-lg mx-auto mb-8">
        <form onSubmit={handleSearch} className="card p-4">
          <div className="flex gap-3">
            <input
              type="text"
              value={shortCode}
              onChange={(e) => setShortCode(e.target.value)}
              placeholder="Enter short code"
              className="input-field flex-1"
            />
            <button
              type="submit"
              disabled={isLoading || !shortCode.trim()}
              className="btn-primary"
            >
              {isLoading ? <span className="spinner"></span> : 'Search'}
            </button>
          </div>
        </form>
      </div>

      {/* Error */}
      {error && (
        <div className="max-w-lg mx-auto mb-8">
          <div className="p-3 bg-red-500/10 border border-red-500/20 rounded-lg text-red-400 text-sm">
            {error}
          </div>
        </div>
      )}

      {/* Results */}
      {analytics && (
        <div className="max-w-3xl mx-auto animate-slide-up">
          {/* Status */}
          <div className="flex items-center justify-between mb-6">
            <div>
              <h2 className="text-xl font-medium text-neutral-100">{analytics.shortCode}</h2>
              <a
                href={analytics.longUrl}
                target="_blank"
                rel="noopener noreferrer"
                className="text-neutral-500 hover:text-indigo-400 text-sm truncate block max-w-md transition-colors"
              >
                {analytics.longUrl}
              </a>
            </div>
            <span className={`px-3 py-1 rounded-full text-xs font-medium ${
              analytics.isActive 
                ? 'bg-green-500/10 text-green-400' 
                : 'bg-red-500/10 text-red-400'
            }`}>
              {analytics.isActive ? 'Active' : 'Expired'}
            </span>
          </div>

          {/* Stats */}
          <div className="grid grid-cols-4 gap-3 mb-6">
            <div className="stat-card">
              <p className="stat-value">{analytics.clickCount || 0}</p>
              <p className="stat-label">Clicks</p>
            </div>
            <div className="stat-card">
              <p className="stat-value text-base">{formatDuration(analytics.activeDurationSeconds)}</p>
              <p className="stat-label">Active</p>
            </div>
            <div className="stat-card">
              <p className="stat-value text-base">{analytics.isCustomAlias ? 'Yes' : 'No'}</p>
              <p className="stat-label">Custom</p>
            </div>
            <div className="stat-card">
              <p className="stat-value text-base">{analytics.isActive ? '✓' : '✗'}</p>
              <p className="stat-label">Status</p>
            </div>
          </div>

          {/* Charts */}
          <div className="grid grid-cols-2 gap-4 mb-6">
            <div className="card p-4">
              <h3 className="text-sm font-medium text-neutral-300 mb-3">Clicks</h3>
              <div className="h-32">
                {clickChartData && <Bar data={clickChartData} options={chartOptions} />}
              </div>
            </div>
            <div className="card p-4">
              <h3 className="text-sm font-medium text-neutral-300 mb-3">Status</h3>
              <div className="h-32 flex items-center justify-center">
                {statusChartData && (
                  <div style={{ width: '100px', height: '100px' }}>
                    <Doughnut 
                      data={statusChartData} 
                      options={{ 
                        plugins: { legend: { display: false } },
                        cutout: '65%',
                      }} 
                    />
                  </div>
                )}
              </div>
            </div>
          </div>

          {/* Details */}
          <div className="card p-4 mb-6">
            <h3 className="text-sm font-medium text-neutral-300 mb-3">Details</h3>
            <div className="grid grid-cols-2 gap-4 text-sm">
              <div>
                <p className="text-neutral-500">Created</p>
                <p className="text-neutral-300">{formatDate(analytics.createdAt)}</p>
              </div>
              <div>
                <p className="text-neutral-500">Expires</p>
                <p className="text-neutral-300">{formatDate(analytics.expiry)}</p>
              </div>
              <div>
                <p className="text-neutral-500">Last accessed</p>
                <p className="text-neutral-300">{formatDate(analytics.lastAccessed)}</p>
              </div>
              <div>
                <p className="text-neutral-500">Original URL</p>
                <p className="text-neutral-300 truncate" title={analytics.longUrl}>{analytics.longUrl}</p>
              </div>
            </div>
          </div>

          {/* Actions */}
          <div className="flex gap-3">
            <button
              onClick={() => setShowUpdateModal(true)}
              className="btn-primary"
              disabled={!analytics.isActive}
            >
              Update Expiry
            </button>
            <button
              onClick={() => setDeleteConfirm(true)}
              className="btn-secondary text-red-400 border-red-500/30 hover:bg-red-500/10"
            >
              Delete
            </button>
            <Link to="/" className="btn-secondary">
              Create New
            </Link>
          </div>
        </div>
      )}

      {/* Empty State */}
      {!analytics && !isLoading && !error && (
        <div className="max-w-lg mx-auto text-center py-12">
          <div className="w-16 h-16 bg-neutral-800 rounded-full flex items-center justify-center mx-auto mb-4">
            <svg className="w-8 h-8 text-neutral-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 19v-6a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2a2 2 0 002-2zm0 0V9a2 2 0 012-2h2a2 2 0 012 2v10m-6 0a2 2 0 002 2h2a2 2 0 002-2m0 0V5a2 2 0 012-2h2a2 2 0 012 2v14a2 2 0 01-2 2h-2a2 2 0 01-2-2z" />
            </svg>
          </div>
          <h3 className="text-lg font-medium text-neutral-100 mb-2">No data</h3>
          <p className="text-neutral-500 mb-6">Enter a short code to view analytics</p>
          <Link to="/" className="btn-primary">Create a link</Link>
        </div>
      )}

      {/* Update Modal */}
      {showUpdateModal && (
        <div className="fixed inset-0 bg-black/60 flex items-center justify-center z-50 p-4">
          <div className="card p-5 max-w-sm w-full animate-slide-up">
            <h3 className="text-lg font-medium text-neutral-100 mb-4">Update Expiry</h3>
            <div className="mb-5">
              <label className="input-label">New Duration</label>
              <select
                value={newExpiry}
                onChange={(e) => setNewExpiry(e.target.value)}
                className="select-field"
              >
                <option value="" disabled>Select duration</option>
                {EXPIRY_OPTIONS.map((opt) => (
                  <option key={opt.value} value={opt.value}>{opt.label}</option>
                ))}
              </select>
            </div>
            <div className="flex gap-3">
              <button
                onClick={handleUpdateExpiry}
                disabled={isUpdating || !newExpiry}
                className="btn-primary flex-1"
              >
                {isUpdating ? 'Updating...' : 'Update'}
              </button>
              <button
                onClick={() => { setShowUpdateModal(false); setNewExpiry(''); }}
                className="btn-secondary"
              >
                Cancel
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Delete Modal */}
      {deleteConfirm && (
        <div className="fixed inset-0 bg-black/60 flex items-center justify-center z-50 p-4">
          <div className="card p-5 max-w-sm w-full animate-slide-up text-center">
            <div className="w-12 h-12 bg-red-500/10 rounded-full flex items-center justify-center mx-auto mb-4">
              <svg className="w-6 h-6 text-red-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z" />
              </svg>
            </div>
            <h3 className="text-lg font-medium text-neutral-100 mb-2">Delete link?</h3>
            <p className="text-neutral-500 text-sm mb-5">This action cannot be undone.</p>
            <div className="flex gap-3">
              <button
                onClick={handleDelete}
                disabled={isDeleting}
                className="btn-primary bg-red-500 hover:bg-red-600 flex-1"
              >
                {isDeleting ? 'Deleting...' : 'Delete'}
              </button>
              <button
                onClick={() => setDeleteConfirm(false)}
                className="btn-secondary flex-1"
              >
                Cancel
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  )
}

export default AnalyticsPage
