import { useState } from 'react'
import { GitBranch, LockKeyhole, Globe, RefreshCw, FolderGit2, Sparkles, AlertCircle } from 'lucide-react'

function StatusBadge({ status }) {
  const tone = status === 'READY' || status === 'CLONED' ? 'success' : status === 'FAILED' ? 'danger' : ['CLONING','INDEXING'].includes(status) ? 'info' : 'neutral'
  return <span className={`status-badge ${tone}`}>{status || 'NOT_SYNCED'}</span>
}

export default function RepoCard({ repo, connected, onSync, onIndex, busy }) {
  const status = connected?.status || 'NOT_SYNCED'
  const [expanded, setExpanded] = useState(false)
  const canSync = !['CLONING','INDEXING'].includes(status) && status !== 'READY'
  const canIndex = status === 'CLONED'
  return <article className="repo-card">
    <div className="repo-card-top"><div className="repo-icon"><FolderGit2 size={21}/></div><StatusBadge status={status}/></div>
    <a className="repo-name" href={repo.htmlUrl || '#'} target="_blank" rel="noreferrer">{repo.name}</a>
    <p className="repo-fullname">{repo.fullName}</p>
    <p className="repo-description">{repo.description || 'No description provided.'}</p>
    <div className="repo-meta">
      <span><GitBranch size={14}/>{repo.language || 'Unknown'}</span>
      <span>{repo.isPrivate ? <LockKeyhole size={14}/> : <Globe size={14}/>} {repo.isPrivate ? 'Private' : 'Public'}</span>
    </div>
    <div className="repo-actions">
      <button className="button button-primary button-small" disabled={!canSync || busy} onClick={() => onSync(repo.id)}>
        <RefreshCw size={14} className={busy || status === 'CLONING' ? 'spin' : ''}/>{status === 'CLONING' ? 'Cloning…' : status === 'CLONED' || status === 'READY' ? 'Cloned' : 'Sync repository'}
      </button>
      <button className="button button-outline button-small" disabled={!canIndex || busy} onClick={() => onIndex(repo.id)}><Sparkles size={14}/> Index</button>
    </div>
    {connected?.errorMessage && status === 'FAILED' && <div className="repo-error"><AlertCircle size={14}/>{connected.errorMessage}</div>}
    {expanded && <pre className="repo-details">Default branch: {repo.defaultBranch || 'unknown'}\nSize: {repo.sizeKb ?? 0} KB</pre>}
    <button className="text-button" onClick={() => setExpanded(v => !v)}>{expanded ? 'Hide details' : 'Details'}</button>
  </article>
}
