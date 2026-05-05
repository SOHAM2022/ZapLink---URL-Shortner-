import axios from 'axios'

// API base URL - uses Vite proxy in development, direct URL in production
const API_BASE_URL = import.meta.env.VITE_API_URL || ''

const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
  timeout: 10000,
})

// Response interceptor for error handling
apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response) {
      // Server responded with error
      const message = error.response.data?.message || 'An error occurred'
      return Promise.reject(new Error(message))
    } else if (error.request) {
      // No response received
      return Promise.reject(new Error('Unable to connect to server. Please try again.'))
    } else {
      return Promise.reject(new Error('An unexpected error occurred'))
    }
  }
)

/**
 * Create a new short URL
 * @param {string} longUrl - The original URL to shorten
 * @param {string|null} customAlias - Optional custom alias
 * @param {number} expiryMinutes - Expiry time in minutes
 * @returns {Promise<object>} The created URL response
 */
export const createShortUrl = async (longUrl, customAlias, expiryMinutes) => {
  const response = await apiClient.post('/api/url', {
    longUrl,
    customAlias: customAlias || null,
    expiryMinutes,
  })
  return response.data
}

/**
 * Get analytics for a short URL
 * @param {string} shortCode - The short code to get analytics for
 * @returns {Promise<object>} The analytics data
 */
export const getAnalytics = async (shortCode) => {
  const response = await apiClient.get(`/api/url/${shortCode}/analytics`)
  return response.data
}

/**
 * Delete a short URL
 * @param {string} shortCode - The short code to delete
 * @returns {Promise<void>}
 */
export const deleteUrl = async (shortCode) => {
  await apiClient.delete(`/api/url/${shortCode}`)
}

/**
 * Update expiry for a short URL
 * @param {string} shortCode - The short code to update
 * @param {number} expiryMinutes - New expiry time in minutes
 * @returns {Promise<object>} The updated URL response
 */
export const updateExpiry = async (shortCode, expiryMinutes) => {
  const response = await apiClient.patch(`/api/url/${shortCode}/expiry`, {
    expiryMinutes,
  })
  return response.data
}

/**
 * Check API health
 * @returns {Promise<boolean>} True if API is healthy
 */
export const checkHealth = async () => {
  try {
    const response = await apiClient.get('/api/health')
    return response.status === 200
  } catch {
    return false
  }
}

export default apiClient
