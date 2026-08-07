import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import './AuthPage.css'

export default function RegisterPage() {
  const { register } = useAuth()
  const navigate = useNavigate()

  const [form, setForm] = useState({ username: '', email: '', password: '', confirmPassword: '' })
  const [error, setError] = useState(null)
  const [loading, setLoading] = useState(false)

  const update = (key) => (e) => setForm(prev => ({ ...prev, [key]: e.target.value }))

  const handleSubmit = async (e) => {
    e.preventDefault()
    setError(null)

    if (!form.username.trim() || !form.email.trim() || !form.password) {
      setError('Моля, попълни всички полета.')
      return
    }
    if (form.password.length < 6) {
      setError('Паролата трябва да е поне 6 символа.')
      return
    }
    if (form.password !== form.confirmPassword) {
      setError('Паролите не съвпадат.')
      return
    }

    setLoading(true)
    try {
      await register(form.username.trim(), form.email.trim(), form.password)
      navigate('/')
    } catch (err) {
      setError(err.response?.data || 'Възникна грешка при регистрацията.')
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
            Присъедини се
          </div>
          <h1>Създай <em>профил</em></h1>
          <p>Регистрирай се, за да оставяш коментари и оценки на растенията.</p>
        </div>
      </div>

      <div className="auth-page">
        <div className="auth-card">
          <form onSubmit={handleSubmit} className="auth-form">

            <div className="auth-field">
              <label className="auth-label">Потребителско име</label>
              <input
                type="text"
                placeholder="Напр. ivan92"
                value={form.username}
                onChange={update('username')}
                autoComplete="username"
              />
            </div>

            <div className="auth-field">
              <label className="auth-label">Имейл</label>
              <input
                type="email"
                placeholder="you@example.com"
                value={form.email}
                onChange={update('email')}
                autoComplete="email"
              />
            </div>

            <div className="auth-field">
              <label className="auth-label">Парола</label>
              <input
                type="password"
                placeholder="Поне 6 символа"
                value={form.password}
                onChange={update('password')}
                autoComplete="new-password"
              />
            </div>

            <div className="auth-field">
              <label className="auth-label">Потвърди парола</label>
              <input
                type="password"
                placeholder="Повтори паролата"
                value={form.confirmPassword}
                onChange={update('confirmPassword')}
                autoComplete="new-password"
              />
            </div>

            {error && <div className="auth-result auth-result-err">❌ {error}</div>}

            <button className="btn-primary auth-submit-btn" type="submit" disabled={loading}>
              {loading ? <><span className="auth-spinner" /> Регистрация...</> : 'Регистрирай се'}
            </button>

          </form>

          <p className="auth-switch">
            Вече имаш профил? <Link to="/login">Влез оттук</Link>
          </p>
        </div>
      </div>
    </div>
  )
}