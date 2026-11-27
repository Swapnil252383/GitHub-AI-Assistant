import { useEffect, useState } from 'react'
import { MessageSquare, Plus, FolderGit2, AlertCircle } from 'lucide-react'
import { useSearchParams } from 'react-router-dom'
import Navbar from '../components/Navbar'
import Sidebar from '../components/Sidebar'
import ChatWindow from '../components/ChatWindow'
import api, { initializeCsrf } from '../api/axios'

export default function ChatPage() {
  const [params] = useSearchParams()
  const [repositories, setRepositories] = useState([])
  const [repoId, setRepoId] = useState(params.get('repoId') || '')
  const [sessions, setSessions] = useState([])
  const [sessionId, setSessionId] = useState('')
  const [messages, setMessages] = useState([])
  const [input, setInput] = useState('')
  const [sending, setSending] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => { api.get('/api/repositories').then(r => setRepositories(r.data || [])).catch(() => setError('Could not load connected repositories.')) }, [])
  useEffect(() => {
    if (!repoId) { setSessions([]); setSessionId(''); return }
    api.get(`/api/repositories/${repoId}/sessions`).then(r => { setSessions(r.data || []); setSessionId('') }).catch(err => setError(err.response?.data?.message || 'Could not load chat sessions.'))
  }, [repoId])
  useEffect(() => {
    if (!sessionId) { setMessages([]); return }
    api.get(`/api/sessions/${sessionId}/messages`).then(r => setMessages(r.data || [])).catch(() => setError('Could not load message history.'))
  }, [sessionId])

  async function newSession() {
    if (!repoId) return
    try {
      await initializeCsrf()
      const response = await api.post(`/api/repositories/${repoId}/sessions`, { title: 'New chat' })
      setSessions(current => [response.data, ...current])
      setSessionId(String(response.data.id))
      setMessages([])
    } catch (err) { setError(err.response?.data?.message || 'Could not create a chat session. Ensure the repository is indexed and READY.') }
  }

  async function send() {
    if (!input.trim() || !sessionId || sending) return
    const question = input.trim()
    setInput('')
    setSending(true)
    setError('')
    const userMessage = { id: `local-${Date.now()}`, role: 'USER', content: question }
    setMessages(current => [...current, userMessage])
    try {
      await initializeCsrf()
      const response = await fetch(`${api.defaults.baseURL}/api/sessions/${sessionId}/messages/stream`, {
        method: 'POST', credentials: 'include',
        headers: { 'Content-Type': 'application/json', 'X-XSRF-TOKEN': readCookie('XSRF-TOKEN') },
        body: JSON.stringify({ message: question })
      })
      if (!response.ok || !response.body) throw new Error(`Chat request failed (${response.status})`)
      const reader = response.body.getReader()
      const decoder = new TextDecoder()
      let buffer = ''
      let assistantText = ''
      const assistantId = `assistant-${Date.now()}`
      setMessages(current => [...current, { id: assistantId, role: 'ASSISTANT', content: '', sources: [] }])
      while (true) {
        const { value, done } = await reader.read()
        if (done) break
        buffer += decoder.decode(value, { stream: true })
        const events = buffer.split('\n\n')
        buffer = events.pop() || ''
        for (const eventText of events) {
          const eventName = eventText.match(/^event:\s*(.+)$/m)?.[1]?.trim()
          const dataLines = [...eventText.matchAll(/^data:\s?(.*)$/gm)].map(m => m[1])
          const data = dataLines.join('\n')
          if (eventName === 'token') {
            assistantText += data
            setMessages(current => current.map(m => m.id === assistantId ? { ...m, content: assistantText } : m))
          } else if (eventName === 'sources') {
            try { const sources = JSON.parse(data); setMessages(current => current.map(m => m.id === assistantId ? { ...m, sources } : m)) } catch { /* ignore malformed source event */ }
          }
        }
      }
    } catch (err) { setError(err.message || 'Could not send your question.') }
    finally { setSending(false) }
  }

  const readyRepositories = repositories.filter(r => r.status === 'READY')
  return <div className="app-shell"><Navbar/><div className="app-layout"><Sidebar/><main className="main-content chat-page-content">
    <div className="page-heading"><div><div className="section-kicker">REPOSITORY ASSISTANT</div><h1>AI Chat</h1><p>Ask questions about an indexed repository.</p></div></div>
    {error && <div className="alert alert-error"><AlertCircle size={16}/>{error}<button onClick={() => setError('')}>×</button></div>}
    <div className="chat-toolbar"><label><FolderGit2 size={16}/> Repository</label><select value={repoId} onChange={e => setRepoId(e.target.value)}><option value="">Select an indexed repository</option>{readyRepositories.map(r => <option value={r.githubRepoId} key={r.githubRepoId}>{r.fullName}</option>)}</select><button className="button button-outline button-small" disabled={!repoId} onClick={newSession}><Plus size={15}/> New chat</button></div>
    <div className="chat-workspace"><aside className="chat-history"><h3><MessageSquare size={15}/> Recent chats</h3>{sessions.map(s => <button key={s.id} className={`history-item ${String(s.id) === String(sessionId) ? 'selected' : ''}`} onClick={() => setSessionId(String(s.id))}>{s.title}</button>)}{sessions.length === 0 && <p className="muted tiny">No chat sessions yet.</p>}</aside>
      <ChatWindow messages={messages} value={input} onChange={setInput} onSend={send} sending={sending} disabled={!sessionId}/>
    </div>
  </main></div></div>
}

function readCookie(name) {
  const match = document.cookie.split('; ').find(row => row.startsWith(`${name}=`))
  return match ? decodeURIComponent(match.split('=').slice(1).join('=')) : ''
}
