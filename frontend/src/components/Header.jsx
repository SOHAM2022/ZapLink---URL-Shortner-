import { Link, useLocation } from 'react-router-dom'

function Header() {
  const location = useLocation()
  const isActive = (path) => location.pathname === path

  return (
    <header className="border-b border-neutral-800">
      <div className="container mx-auto px-4">
        <nav className="flex items-center justify-between h-14">
          {/* Logo */}
          <Link to="/" className="flex items-center gap-2">
            <div className="w-7 h-7 bg-indigo-500 rounded-md flex items-center justify-center">
              <svg 
                className="w-4 h-4 text-white" 
                fill="none" 
                stroke="currentColor" 
                viewBox="0 0 24 24"
              >
                <path 
                  strokeLinecap="round" 
                  strokeLinejoin="round" 
                  strokeWidth={2} 
                  d="M13.828 10.172a4 4 0 00-5.656 0l-4 4a4 4 0 105.656 5.656l1.102-1.101m-.758-4.899a4 4 0 005.656 0l4-4a4 4 0 00-5.656-5.656l-1.1 1.1" 
                />
              </svg>
            </div>
            <span className="text-base font-semibold text-neutral-100">ZapLink</span>
          </Link>

          {/* Navigation */}
          <div className="flex items-center gap-6">
            <Link 
              to="/" 
              className={`nav-link ${isActive('/') ? 'nav-link-active' : ''}`}
            >
              Home
            </Link>
            <Link 
              to="/analytics" 
              className={`nav-link ${isActive('/analytics') ? 'nav-link-active' : ''}`}
            >
              Analytics
            </Link>
          </div>
        </nav>
      </div>
    </header>
  )
}

export default Header
