import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import api, { initializeCsrf } from '../api/axios'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const refreshUser = useCallback(async () => {
    setLoading(true)
    setError('')
    try {
      await initializeCsrf()
      const response = await api.get('/api/me')
      setUser(response.data)
      return response.data
    } catch (err) {
      if (err.response?.status === 401) {
        setUser(null)
        return null
      }
      setError(err.response?.data?.message || 'Could not connect to the backend.')
      setUser(null)
      return null
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => { refreshUser() }, [refreshUser])

  const login = useCallback(() => {
    window.location.href = `${api.defaults.baseURL}/oauth2/authorization/github`
  }, [])

  const logout = useCallback(async () => {
    await initializeCsrf()
    await api.post('/api/logout')
    setUser(null)
    setError('')
    window.location.assign('/')
  }, [])

  const value = useMemo(() => ({ user, loading, error, authenticated: Boolean(user), login, logout, refreshUser }),
    [user, loading, error, login, logout, refreshUser])

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const value = useContext(AuthContext)
  if (!value) throw new Error('useAuth must be used inside AuthProvider')
  return value
}
