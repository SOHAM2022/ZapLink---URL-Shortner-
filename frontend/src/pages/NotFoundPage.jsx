import { Link } from 'react-router-dom'

function NotFoundPage() {
  return (
    <div className="container mx-auto px-4 py-20 flex items-center justify-center">
      <div className="text-center animate-fade-in">
        {/* 404 */}
        <div className="text-8xl font-bold text-neutral-800 mb-6">404</div>

        {/* Message */}
        <h1 className="text-2xl font-semibold text-neutral-100 mb-3">
          Link not found
        </h1>
        <p className="text-neutral-500 mb-8 max-w-sm mx-auto">
          This link doesn't exist, may have expired, or was deleted.
        </p>

        {/* Actions */}
        <div className="flex gap-3 justify-center">
          <Link to="/" className="btn-primary">
            Create a link
          </Link>
          <Link to="/analytics" className="btn-secondary">
            Check analytics
          </Link>
        </div>
      </div>
    </div>
  )
}

export default NotFoundPage
