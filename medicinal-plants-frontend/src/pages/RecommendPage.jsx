import { useState, useEffect, useRef } from 'react'
import { Link } from 'react-router-dom'
import { agentRecommend } from '../api/api'
import './RecommendPage.css'

const QUICK_SYMPTOMS = [
  'Кашлица',
  'Главоболие',
  'Безсъние',
  'Тревожност',
  'Гастрит',
  'Температура',
]

function parseResult(text) {
  if (!text) return []
  return text.split('\n')
    .filter(line => line.startsWith('•'))
    .map(line => {
      const clean    = line.replace('• ', '')
      const parts    = clean.split(' — ')
      const namePart = parts[0] || ''
      const dosePart = parts.find(p => p.startsWith('доза:'))  || ''
      const prepPart = parts.find(p => p.startsWith('начин:')) || ''
      const latinMatch = namePart.match(/\(([^)]+)\)\s*$/)
      const latinName  = latinMatch ? latinMatch[1].trim() : ''
      const name = latinName
        ? namePart.slice(0, namePart.lastIndexOf('(')).trim()
        : namePart.trim()
      return {
        name, latinName,
        dosage:       dosePart.replace('доза: ', ''),
        preparations: prepPart.replace('начин: ', ''),
      }
    })
}

export default function RecommendPage() {
  const [messages, setMessages] = useState([
    {
      role: 'agent',
      type: 'welcome',
      text: 'Здравей! Аз съм ботанически агент. Напиши симптомите си и ще намеря подходящите лечебни растения за теб.',
    }
  ])
  const [input,   setInput]   = useState('')
  const [loading, setLoading] = useState(false)

 
  const messagesContainerRef = useRef(null)

  
  const scrollChatToBottom = () => {
    const el = messagesContainerRef.current
    if (el) el.scrollTop = el.scrollHeight
  }

  useEffect(() => {
    
    if (messages.length > 1) scrollChatToBottom()
  }, [messages])

  useEffect(() => {
    if (loading) scrollChatToBottom()
  }, [loading])

  const sendMessage = (symptomText) => {
    const query = (symptomText ?? input).trim()
    if (!query || loading) return

    setMessages(prev => [...prev, { role: 'user', type: 'text', text: query }])
    setInput('')
    setLoading(true)

    agentRecommend(query)
      .then(res => {
        const plants  = parseResult(res.data)
        const warning = res.data?.includes('Внимание')
        setMessages(prev => [
          ...prev,
          {
            role: 'agent',
            type: 'result',
            symptom: query,
            plants,
            warning,
            empty: plants.length === 0,
          }
        ])
      })
      .catch(() => {
        setMessages(prev => [
          ...prev,
          { role: 'agent', type: 'error', text: 'Възникна грешка. Опитай отново.' }
        ])
      })
      .finally(() => setLoading(false))
  }

  return (
    <div className="fade-up recommend-page-wrap">

      
      <div className="recommend-hero">
        <div className="recommend-hero-inner">
          <div className="recommend-hero-eyebrow">
            <span className="recommend-hero-dot" />
            Интелигентен агент
          </div>
          <h1>Ботанически<br /><em>асистент</em></h1>
          <p>Опиши симптомите си и получи персонализирани препоръки от агента</p>
        </div>
      </div>

      <div className="recommend-page">

        
        <div className="chat-window">

          
          <div className="chat-messages" ref={messagesContainerRef}>
            {messages.map((msg, i) => (
              <div key={i} className={`chat-row chat-row-${msg.role}`}>

                {msg.role === 'agent' && (
                  <div className="chat-avatar">🌿</div>
                )}

                <div className={`chat-bubble chat-bubble-${msg.role}`}>

                 
                  {msg.type === 'welcome' && (
                    <>
                      <p className="chat-text">{msg.text}</p>
                      <div className="chat-chips">
                        <p className="chat-chips-label">Бързи симптоми:</p>
                        <div className="chat-chips-row">
                          {QUICK_SYMPTOMS.map(symptom => (
                            <button
                              key={symptom}
                              className="chat-chip"
                              onClick={() => sendMessage(symptom)}
                              disabled={loading}
                            >
                              {symptom}
                            </button>
                          ))}
                        </div>
                      </div>
                    </>
                  )}

                 
                  {msg.type === 'text' && msg.role === 'user' && (
                    <p className="chat-text">{msg.text}</p>
                  )}

                  
                  {msg.type === 'error' && (
                    <p className="chat-text chat-error">{msg.text}</p>
                  )}

               
                  {msg.type === 'result' && (
                    <>
                      {msg.empty ? (
                        <p className="chat-text">Не намерих растения за „{msg.symptom}". Опитай с друг симптом.</p>
                      ) : (
                        <>
                          <p className="chat-result-intro">
                            Намерих <strong>{msg.plants.length}</strong> растения за „{msg.symptom}":
                          </p>
                          <div className="chat-result-cards">
                            {msg.plants.map((plant, pi) => (
                              <Link
                                key={pi}
                                to={`/plants/${encodeURIComponent(plant.name)}`}
                                className="chat-plant-card"
                              >
                                <div className="chat-plant-num">{String(pi + 1).padStart(2, '0')}</div>
                                <div className="chat-plant-body">
                                  <h4>{plant.name}</h4>
                                  {plant.latinName && (
                                    <p className="chat-plant-latin">{plant.latinName}</p>
                                  )}
                                  <div className="chat-plant-meta">
                                    {plant.dosage && (
                                      <span className="chat-plant-tag">💊 {plant.dosage}</span>
                                    )}
                                    {plant.preparations && (
                                      <span className="chat-plant-tag">🍵 {plant.preparations}</span>
                                    )}
                                  </div>
                                </div>
                                <span className="chat-plant-arrow">→</span>
                              </Link>
                            ))}
                          </div>
                          {msg.warning && (
                            <div className="chat-warning">
                              ⚠️ Консултирайте се с лекар преди употреба!
                            </div>
                          )}
                        </>
                      )}
                    </>
                  )}
                </div>

                {msg.role === 'user' && (
                  <div className="chat-avatar chat-avatar-user">👤</div>
                )}
              </div>
            ))}

           
            {loading && (
              <div className="chat-row chat-row-agent">
                <div className="chat-avatar">🌿</div>
                <div className="chat-bubble chat-bubble-agent chat-bubble-loading">
                  <span className="chat-dot" />
                  <span className="chat-dot" />
                  <span className="chat-dot" />
                </div>
              </div>
            )}
          </div>

         
          <div className="chat-input-bar">
            <div className="chat-input-wrap">
              <input
                type="text"
                placeholder="Опиши симптом или болест..."
                value={input}
                onChange={e => setInput(e.target.value)}
                onKeyDown={e => e.key === 'Enter' && sendMessage()}
                disabled={loading}
              />
              <button
                className="chat-send-btn"
                onClick={() => sendMessage()}
                disabled={!input.trim() || loading}
                title="Изпрати"
              >
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.5" strokeLinecap="round" strokeLinejoin="round">
                  <line x1="22" y1="2" x2="11" y2="13"/>
                  <polygon points="22 2 15 22 11 13 2 9 22 2"/>
                </svg>
              </button>
            </div>
            <p className="chat-input-hint">Натисни Enter или бутона за изпращане</p>
          </div>

        </div>
      </div>
    </div>
  )
}