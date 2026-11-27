import { Github, LogOut, Sparkles } from 'lucide-react'
import { useAuth } from '../context/AuthContext'

export default function Navbar({ compact = false }) {
  const { user, login, logout, authenticated } = useAuth()
  return (
    <header className="topbar">
      <a className="brand" href="/" aria-label="GitHub AI Assistant home">
        <span className="brand-mark"><Github size={20} /></span>
        <span>GitHub<span className="brand-accent">AI</span></span>
        <span className="brand-pill">ASSISTANT</span>
      </a>
      {!compact && <div className="topbar-center"><Sparkles size={15} /> Understand your codebase</div>}
      {authenticated ? (
        <div className="user-menu">
          {user?.avatarUrl && <img className="avatar" src={user.avatarUrl} alt="GitHub profile" />}
          <span className="user-name">{user?.username || 'GitHub user'}</span>
          <button className="icon-button" onClick={() => logout().catch(() => window.alert('Logout failed. Please retry.'))} aria-label="Log out" title="Log out"><LogOut size={17} /></button>
        </div>
      ) : <button className="button button-outline button-small" onClick={login}><Github size={16} /> Sign in</button>}
    </header>
  )
}
