import { createContext, useContext, useState, useEffect } from 'react'
import { loginUser, registerUser } from '../api/api'

const AUTH_STORAGE_KEY = 'medicinal_plants_auth'
const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [auth, setAuth] = useState(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    const stored = localStorage.getItem(AUTH_STORAGE_KEY)
    if (stored) {
      try { setAuth(JSON.parse(stored)) }
      catch { localStorage.removeItem(AUTH_STORAGE_KEY) }
    }
    setLoading(false)
  }, [])

  const persist = (data) => {
    localStorage.setItem(AUTH_STORAGE_KEY, JSON.stringify(data))
    setAuth(data)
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