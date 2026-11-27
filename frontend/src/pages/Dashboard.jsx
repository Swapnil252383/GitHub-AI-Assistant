import { useCallback, useEffect, useMemo, useState } from 'react'
import { AlertCircle, Boxes, CheckCircle2, FolderGit2, RefreshCw, Search, Sparkles } from 'lucide-react'
import { Link } from 'react-router-dom'
import api, { initializeCsrf } from '../api/axios'
import Navbar from '../components/Navbar'
import Sidebar from '../components/Sidebar'
import RepoCard from '../components/RepoCard'
import { useAuth } from '../context/AuthContext'

export default function Dashboard() {
  const { user } = useAuth()
  const [repos, setRepos] = useState([])
  const [connected, setConnected] = useState([])
  const [loading, setLoading] = useState(true)
  const [refreshing, setRefreshing] = useState(false)
  const [error, setError] = useState('')
  const [query, setQuery] = useState('')
  const [busyIds, setBusyIds] = useState([])

  const load = useCallback(async (quiet = false) => {
    quiet ? setRefreshing(true) : setLoading(true)
    setError('')
    try {
      const [remote, local] = await Promise.all([api.get('/api/github/repos'), api.get('/api/repositories')])
      setRepos(remote.data || [])
      setConnected(local.data || [])
    } catch (err) {
      if (err.response?.status === 401) setError('Your GitHub session has expired. Please sign in again.')
      else setError(err.response?.data?.message || 'Could not load repositories. Check that the backend is running and GitHub is authorized.')
    } finally { setLoading(false); setRefreshing(false) }
  }, [])

  useEffect(() => { load() }, [load])
  const connectedById = useMemo(() => new Map(connected.map(r => [String(r.githubRepoId), r])), [connected])
  const filtered = repos.filter(r => `${r.name} ${r.fullName} ${r.description || ''}`.toLowerCase().includes(query.toLowerCase()))

  async function sync(id) {
    setBusyIds(ids => [...ids, String(id)])
    setError('')
    try {
      await initializeCsrf()
      await api.post(`/api/repositories/${id}/sync`)
      await load(true)
    } catch (err) { setError(err.response?.data?.message || 'Repository sync request failed.') }
    finally { setBusyIds(ids => ids.filter(v => v !== String(id))) }
  }

  async function indexRepo(id) {
    setBusyIds(ids => [...ids, String(id)])
    setError('')
    try {
      await initializeCsrf()
      await api.post(`/api/repositories/${id}/index`)
      await load(true)
    } catch (err) { setError(err.response?.data?.message || 'Indexing request failed.') }
    finally { setBusyIds(ids => ids.filter(v => v !== String(id))) }
  }

  useEffect(() => {
    const active = connected.filter(r => ['CLONING','INDEXING'].includes(r.status))
    if (!active.length) return undefined
    const timer = window.setInterval(() => load(true), 3000)
    return () => window.clearInterval(timer)
  }, [connected, load])

  return <div className="app-shell"><Navbar/><div className="app-layout"><Sidebar/><main className="main-content">
    <div className="page-heading"><div><div className="section-kicker">WORKSPACE OVERVIEW</div><h1>Welcome back, {user?.username || 'developer'}</h1><p>Your GitHub repositories, connected in one place.</p></div><button className="button button-outline" onClick={() => load(true)} disabled={refreshing}><RefreshCw size={15} className={refreshing ? 'spin' : ''}/> Refresh</button></div>
    <div className="stats-grid"><div className="stat-card"><span>Accessible repositories</span><strong>{repos.length}</strong><small><FolderGit2 size={13}/> From GitHub</small></div><div className="stat-card"><span>Connected repositories</span><strong>{connected.length}</strong><small><Boxes size={13}/> Saved in your workspace</small></div><div className="stat-card"><span>Indexed and ready</span><strong>{connected.filter(r => r.status === 'READY').length}</strong><small><CheckCircle2 size={13}/> Available for AI chat</small></div></div>
    {error && <div className="alert alert-error"><AlertCircle size={17}/>{error}<button onClick={() => setError('')} aria-label="Dismiss">×</button></div>}
    <div className="section-heading"><div><h2>Your GitHub repositories</h2><p>Select a repository to sync it locally.</p></div><div className="search-box"><Search size={16}/><input value={query} onChange={e => setQuery(e.target.value)} placeholder="Search repositories"/></div></div>
    {loading ? <div className="loading-card">Loading repositories…</div> : filtered.length === 0 ? <div className="empty-card"><FolderGit2 size={28}/><h3>No repositories found</h3><p>Try another search or refresh your GitHub repository list.</p><button className="button button-outline" onClick={() => load(true)}>Refresh repositories</button></div> : <div className="repo-grid">{filtered.map(repo => <RepoCard key={repo.id} repo={repo} connected={connectedById.get(String(repo.id))} busy={busyIds.includes(String(repo.id))} onSync={sync} onIndex={indexRepo}/>)}</div>}
    <div className="phase-note"><Sparkles size={17}/><div><strong>Next: ask questions about your code</strong><p>Sync a repository, index it, then open the AI Chat page.</p></div><Link to="/chat" className="text-link">Open chat →</Link></div>
  </main></div></div>
}
