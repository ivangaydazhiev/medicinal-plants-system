import { createContext, useContext, useState, useEffect, useRef } from 'react'
import { loginUser, registerUser } from '../api/api'
import { isTokenExpired, msUntilExpiry } from '../utils/jwt'

const AUTH_STORAGE_KEY = 'medicinal_plants_auth'
const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [auth, setAuth] = useState(null)
  const [loading, setLoading] = useState(true)
  const expiryTimerRef = useRef(null)

  const clearExpiryTimer = () => {
    if (expiryTimerRef.current) {
      clearTimeout(expiryTimerRef.current)
      expiryTimerRef.current = null
    }
  }

  const scheduleAutoLogout = (token) => {
    clearExpiryTimer()
    const delay = msUntilExpiry(token)
    if (delay <= 0) return
   
    expiryTimerRef.current = setTimeout(() => {
      logout()
    }, delay)
  }

  useEffect(() => {
    const stored = localStorage.getItem(AUTH_STORAGE_KEY)
    if (stored) {
      try {
        const parsed = JSON.parse(stored)
        if (parsed?.token && !isTokenExpired(parsed.token)) {
          setAuth(parsed)
          scheduleAutoLogout(parsed.token)
        } else {
          localStorage.removeItem(AUTH_STORAGE_KEY)
        }
      } catch {
        localStorage.removeItem(AUTH_STORAGE_KEY)
      }
    }
    setLoading(false)

    return () => clearExpiryTimer()
   
  }, [])

  const persist = (data) => {
    localStorage.setItem(AUTH_STORAGE_KEY, JSON.stringify(data))
    setAuth(data)
    scheduleAutoLogout(data.token)
  }

  const login = async (username, password) => {
    const res = await loginUser(username, password)
    persist(res.data)
    return res.data
  }

  const register = async (username, email, password) => {
    const res = await registerUser(username, email, password)
    persist(res.data)
    return res.data
  }

  const logout = () => {
    clearExpiryTimer()
    localStorage.removeItem(AUTH_STORAGE_KEY)
    setAuth(null)
  }

  const value = {
    user: auth,
    isAuthenticated: !!auth?.token,
    isAdmin: auth?.role === 'ADMIN',
    loading,
    login,
    register,
    logout,
  }

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuth трябва да се използва вътре в AuthProvider')
  return ctx
}