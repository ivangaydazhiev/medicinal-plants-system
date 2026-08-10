import { useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import './Navbar.css'

function Navbar() {
  const location = useLocation()
  const navigate = useNavigate()
  const [menuOpen, setMenuOpen] = useState(false)
  const { isAuthenticated, isAdmin, user, logout } = useAuth()

  const links = [
    { path: '/', label: 'Начало' },
    { path: '/plants', label: 'Растения' },
    { path: '/search', label: 'Търсене' },
    { path: '/recommend', label: 'Препоръки' },
    ...(isAdmin ? [{ path: '/manage', label: 'Управление' }] : []),
  ]

  const handleLinkClick = () => setMenuOpen(false)

  const handleLogout = () => {
    logout()
    handleLinkClick()
    navigate('/')
  }

  return (
    <nav className="navbar">
      <Link to="/" className="navbar-brand" onClick={handleLinkClick}>
        <div className="navbar-brand-emblem">🌿</div>
        <div className="navbar-brand-wordmark">
          <span className="navbar-brand-title">Лечебни Растения</span>
          <span className="navbar-brand-sub">Botanical Atlas · България</span>
        </div>
      </Link>

      <div className={`navbar-links ${menuOpen ? 'open' : ''}`}>
        {links.map(link => (
          <Link
            key={link.path}
            to={link.path}
            className={location.pathname === link.path ? 'navbar-link active' : 'navbar-link'}
            onClick={handleLinkClick}
          >
            {link.label}
          </Link>
        ))}

        <div className="navbar-auth">
          {isAuthenticated ? (
            <>
              <Link to="/profile" className="navbar-user" onClick={handleLinkClick}>
                👤 {user.username}
              </Link>
              <button className="navbar-logout-btn" onClick={handleLogout}>
                Изход
              </button>
            </>
          ) : (
            <>
              <Link to="/login" className="navbar-link" onClick={handleLinkClick}>
                Вход
              </Link>
              <Link to="/register" className="navbar-register-btn" onClick={handleLinkClick}>
                Регистрация
              </Link>
            </>
          )}
        </div>
      </div>

      <button
        className={`navbar-hamburger ${menuOpen ? 'open' : ''}`}
        onClick={() => setMenuOpen(prev => !prev)}
        aria-label="Отвори менюто"
      >
        <span /><span /><span />
      </button>
    </nav>
  )
}

export default Navbar