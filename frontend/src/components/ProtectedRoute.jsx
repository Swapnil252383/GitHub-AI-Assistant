import { Navigate, Outlet } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

export default function ProtectedRoute() {
  const { authenticated, loading } = useAuth()
  if (loading) return <div className="full-screen-state">Checking your GitHub session…</div>
  return authenticated ? <Outlet /> : <Navigate to="/" replace />
}
