import { useEffect, useRef } from 'react'
import { Send, Sparkles } from 'lucide-react'
import ChatMessage from './ChatMessage'

export default function ChatWindow({ messages, value, onChange, onSend, sending, disabled = false }) {
  const endRef = useRef(null)
  useEffect(() => endRef.current?.scrollIntoView({ behavior: 'smooth' }), [messages])
  return <section className="chat-panel">
    <div className="chat-scroll">
      {messages.length === 0 ? <div className="chat-empty"><div className="empty-spark"><Sparkles size={25}/></div><h2>Ask your codebase anything</h2><p>Ask about project structure, classes, APIs, business logic or how files work together.</p><div className="suggestion-list"><button onClick={() => onChange('Explain the overall architecture of this repository')}>Explain the project architecture</button><button onClick={() => onChange('Where is authentication implemented?')}>Find authentication logic</button><button onClick={() => onChange('Summarize the main services and controllers')}>Summarize services and controllers</button></div></div> : messages.map(m => <ChatMessage key={m.id || `${m.role}-${m.content}`} message={m}/>)}
      <div ref={endRef}/>
    </div>
    <form className="chat-composer" onSubmit={e => { e.preventDefault(); onSend() }}>
      <textarea value={value} onChange={e => onChange(e.target.value)} placeholder={disabled ? 'Select an indexed repository first' : 'Ask a question about your code…'} disabled={disabled || sending} rows={2} onKeyDown={e => { if (e.key === 'Enter' && !e.shiftKey) { e.preventDefault(); onSend() } }}/>
      <button className="button button-primary send-button" disabled={disabled || sending || !value.trim()} aria-label="Send message"><Send size={17}/></button>
      <div className="composer-hint">Enter to send · Shift + Enter for a new line</div>
    </form>
  </section>
}
