import ReactMarkdown from 'react-markdown'
import remarkGfm from 'remark-gfm'
import { Bot, UserRound, FileCode2 } from 'lucide-react'

export default function ChatMessage({ message }) {
  const isUser = message.role === 'USER'
  return <div className={`chat-message-row ${isUser ? 'user' : 'assistant'}`}>
    <div className="message-avatar">{isUser ? <UserRound size={17}/> : <Bot size={17}/>}</div>
    <div className="message-body"><div className="message-label">{isUser ? 'You' : 'GitHub AI Assistant'}</div>
      <div className="markdown-content"><ReactMarkdown remarkPlugins={[remarkGfm]}>{message.content || ''}</ReactMarkdown></div>
      {!!message.sources?.length && <div className="sources"><strong>Sources</strong>{message.sources.map((s, i) => <span key={`${s.filePath}-${i}`}><FileCode2 size={13}/>{s.filePath}:{s.startLine}-{s.endLine}</span>)}</div>}
    </div>
  </div>
}
