import { useState } from 'react'
import { Link, useLocation } from 'react-router-dom'
import './Navbar.css'

function Navbar() {
  const location = useLocation()
  const [menuOpen, setMenuOpen] = useState(false)

  const links = [
    { path: '/',         label: 'Начало' },
    { path: '/plants',   label: 'Растения' },
    { path: '/search',   label: 'Търсене' },
    { path: '/recommend',label: 'Препоръки' },
    { path: '/manage',   label: 'Управление' },
  ]

  const handleLinkClick = () => setMenuOpen(false)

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