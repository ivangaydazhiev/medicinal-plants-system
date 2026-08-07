import { useState } from 'react'
import { Link, useNavigate, useLocation } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import './AuthPage.css'

export default function LoginPage() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const from = location.state?.from?.pathname || '/'

  const [form, setForm] = useState({ username: '', password: '' })
  const [error, setError] = useState(null)
  const [loading, setLoading] = useState(false)

  const update = (key) => (e) => setForm(prev => ({ ...prev, [key]: e.target.value }))

  const handleSubmit = async (e) => {
    e.preventDefault()
    setError(null)

    if (!form.username.trim() || !form.password) {
      setError('Моля, въведи потребителско име и парола.')
      return
    }

    setLoading(true)
    try {
      await login(form.username.trim(), form.password)
      navigate(from, { replace: true })
    } catch (err) {
      setError(err.response?.data || 'Невалидно потребителско име или парола.')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="fade-up">
      <div className="auth-hero">
        <div className="auth-hero-inner">
          <div className="auth-hero-eyebrow">
            <span className="auth-hero-dot" />
            Добре дошъл отново
          </div>
          <h1>Влез в <em>профила</em></h1>
          <p>Влез, за да управляваш онтологията и да оставяш коментари.</p>
        </div>
      </div>

      <div className="auth-page">
        <div className="auth-card">
          <form onSubmit={handleSubmit} className="auth-form">

            <div className="auth-field">
              <label className="auth-label">Потребителско име</label>
              <input
                type="text"
                placeholder="Твоето потребителско име"
                value={form.username}
                onChange={update('username')}
                autoComplete="username"
              />
            </div>

            <div className="auth-field">
              <label className="auth-label">Парола</label>
              <input
                type="password"
                placeholder="Твоята парола"
                value={form.password}
                onChange={update('password')}
                autoComplete="current-password"
              />
            </div>

            {error && <div className="auth-result auth-result-err">❌ {error}</div>}

            <button className="btn-primary auth-submit-btn" type="submit" disabled={loading}>
              {loading ? <><span className="auth-spinner" /> Влизане...</> : 'Влез'}
            </button>

          </form>

          <p className="auth-switch">
            Нямаш профил? <Link to="/register">Регистрирай се</Link>
          </p>
        </div>
      </div>
    </div>
  )
}