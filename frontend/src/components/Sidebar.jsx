import { NavLink } from 'react-router-dom'
import { LayoutDashboard, FolderGit2, MessageSquare, Settings, Sparkles } from 'lucide-react'

const links = [
  { to: '/dashboard', label: 'Dashboard', icon: LayoutDashboard },
  { to: '/repositories', label: 'Repositories', icon: FolderGit2 },
  { to: '/chat', label: 'AI Chat', icon: MessageSquare },
  { to: '/settings', label: 'Settings', icon: Settings }
]

export default function Sidebar() {
  return <aside className="sidebar">
    <div className="sidebar-label">WORKSPACE</div>
    <nav>{links.map(({ to, label, icon: Icon }) => <NavLink key={to} to={to} className={({ isActive }) => `sidebar-link ${isActive ? 'active' : ''}`}>
      <Icon size={17} /><span>{label}</span>
    </NavLink>)}</nav>
    <div className="sidebar-bottom"><div className="sidebar-tip"><Sparkles size={16}/><strong>AI-powered insights</strong><p>Connect a repository to start exploring its code with AI.</p></div><span className="muted tiny">LOCAL DEVELOPMENT · NO DOCKER</span></div>
  </aside>
}
