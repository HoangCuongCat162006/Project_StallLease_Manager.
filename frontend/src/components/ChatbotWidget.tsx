import { Bot, MessageCircle, Send, X } from 'lucide-react'
import { useState } from 'react'
import type { FormEvent } from 'react'
import { apiErrorMessage, sendChatbotMessage } from '../lib/api'

interface ChatMessage {
  role: 'bot' | 'user'
  text: string
}

const initialSuggestions = ['Thủ tục thuê gian hàng', 'Giấy tờ cần chuẩn bị', 'Tiền cọc và thanh toán']

export function ChatbotWidget() {
  const [open, setOpen] = useState(false)
  const [input, setInput] = useState('')
  const [sending, setSending] = useState(false)
  const [suggestions, setSuggestions] = useState(initialSuggestions)
  const [messages, setMessages] = useState<ChatMessage[]>([
    { role: 'bot', text: 'Xin chào! Mình có thể tư vấn nhanh về gian hàng, hồ sơ, đặt cọc và hợp đồng.' },
  ])

  async function ask(text: string) {
    const question = text.trim()
    if (!question || sending) return
    setMessages((current) => [...current, { role: 'user', text: question }])
    setInput('')
    setSending(true)
    try {
      const response = await sendChatbotMessage(question)
      setMessages((current) => [...current, { role: 'bot', text: response.answer }])
      setSuggestions(response.suggestions)
    } catch (requestError) {
      setMessages((current) => [
        ...current,
        { role: 'bot', text: apiErrorMessage(requestError, 'Chatbot đang bận. Bạn có thể gửi form tư vấn để Staff liên hệ.') },
      ])
    } finally {
      setSending(false)
    }
  }

  function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    void ask(input)
  }

  return (
    <div className={`chatbot-widget ${open ? 'open' : ''}`}>
      {open ? (
        <section className="chatbot-panel" aria-label="Chatbot tư vấn thuê gian">
          <header>
            <span><Bot size={19} /></span>
            <div><strong>StallLease Assistant</strong><small>Tư vấn FAQ tức thời</small></div>
            <button type="button" aria-label="Đóng chatbot" onClick={() => setOpen(false)}><X size={18} /></button>
          </header>
          <div className="chatbot-messages">
            {messages.map((message, index) => (
              <p key={`${message.role}-${index}`} className={`chat-message ${message.role}`}>{message.text}</p>
            ))}
            {sending ? <p className="chat-message bot">Đang tìm câu trả lời...</p> : null}
          </div>
          <div className="chatbot-suggestions">
            {suggestions.slice(0, 3).map((suggestion) => (
              <button key={suggestion} type="button" onClick={() => void ask(suggestion)}>{suggestion}</button>
            ))}
          </div>
          <form onSubmit={handleSubmit}>
            <input value={input} onChange={(event) => setInput(event.target.value)} placeholder="Nhập câu hỏi..." maxLength={500} />
            <button type="submit" aria-label="Gửi câu hỏi" disabled={sending || !input.trim()}><Send size={17} /></button>
          </form>
        </section>
      ) : null}
      <button className="chatbot-toggle" type="button" onClick={() => setOpen((current) => !current)}>
        <MessageCircle size={20} />
        <span>Tư vấn nhanh</span>
      </button>
    </div>
  )
}
