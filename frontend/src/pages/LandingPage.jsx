import { ArrowRight, Bot, Code2, FileSearch, Github, GitBranch, ShieldCheck, Sparkles, Zap } from 'lucide-react'
import Navbar from '../components/Navbar'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

const features = [
  { icon: GitBranch, title: 'Connect repositories', text: 'Bring your GitHub projects into one workspace and sync the code you want to explore.' },
  { icon: FileSearch, title: 'Understand every file', text: 'Index source files and retrieve relevant code snippets instead of searching manually.' },
  { icon: Bot, title: 'Ask questions with AI', text: 'Get code-aware explanations grounded in your repository with source citations.' }
]

export default function LandingPage() {
  const { login, authenticated, loading } = useAuth()
  const navigate = useNavigate()
  return <div className="landing-page"><Navbar/>
    <main>
      <section className="hero container">
        <div className="hero-copy"><div className="eyebrow"><Sparkles size={14}/> YOUR CODEBASE, UNDERSTOOD</div>
          <h1>Understand your codebase <span>with AI.</span></h1>
          <p className="hero-subtitle">Connect a GitHub repository, explore its architecture, and ask practical questions about your code — with answers grounded in real files.</p>
          <div className="hero-actions"><button className="button button-primary button-large" onClick={() => authenticated ? navigate('/dashboard') : login()} disabled={loading}>{authenticated ? 'Open dashboard' : <><Github size={18}/> Continue with GitHub</>}</button><a href="#features" className="learn-link">Explore features <ArrowRight size={15}/></a></div>
          <div className="trust-line"><ShieldCheck size={15}/> Your GitHub access token stays on the backend.</div>
        </div>
        <div className="hero-visual"><div className="glow-orb"/><div className="code-window"><div className="window-top"><span/><span/><span/><label>RagChatService.java</label></div><div className="code-lines"><div><i>01</i><b className="token-purple">@Service</b></div><div><i>02</i><b className="token-blue">public class</b> RagChatService {'{'}</div><div><i>03</i>&nbsp;&nbsp;<b className="token-blue">public</b> Answer ask(String question) {'{'}</div><div><i>04</i>&nbsp;&nbsp;&nbsp;&nbsp;<b className="token-purple">var</b> sources = vectorSearch(question);</div><div><i>05</i>&nbsp;&nbsp;&nbsp;&nbsp;<b className="token-purple">return</b> gemini.answer(sources);</div><div><i>06</i>&nbsp;&nbsp;{'}'}</div><div><i>07</i>{'}'}</div></div><div className="ai-insight"><div><Sparkles size={15}/> AI insight</div><p>This service retrieves relevant repository context before generating an answer.</p><span>RagChatService.java · lines 3–5</span></div></div></div>
      </section>
      <section id="features" className="features-section container"><div className="section-kicker">BUILT FOR DEVELOPERS</div><h2>Go from code to clarity.</h2><p className="section-intro">A practical workflow for understanding repositories without reading every file by hand.</p>
        <div className="feature-grid">{features.map(({icon: Icon,title,text}) => <article className="feature-card" key={title}><div className="feature-icon"><Icon size={20}/></div><h3>{title}</h3><p>{text}</p></article>)}</div>
      </section>
      <section className="how-section container"><div className="how-card"><div><div className="section-kicker">SIMPLE WORKFLOW</div><h2>From GitHub to answers in three steps.</h2></div><div className="how-steps"><div><span>01</span><strong>Connect</strong><p>Sign in with GitHub and choose a repository.</p></div><div><span>02</span><strong>Index</strong><p>Clone and index source code securely on the backend.</p></div><div><span>03</span><strong>Ask</strong><p>Ask questions and inspect the cited source files.</p></div></div></div></section>
    </main>
    <footer className="footer container"><a className="brand" href="/"><span className="brand-mark"><Github size={18}/></span>GitHub<span className="brand-accent">AI</span></a><span>Built as a learning project · Java + React + Spring AI</span></footer>
  </div>
}
