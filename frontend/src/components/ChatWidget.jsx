import { useEffect, useRef, useState } from 'react'
import { Link } from 'react-router-dom'
import { chatApi } from '../api/endpoints'

function formatVND(value) {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value)
}

export default function ChatWidget() {
  const [open, setOpen] = useState(false)
  const [input, setInput] = useState('')
  const [sending, setSending] = useState(false)
  const [messages, setMessages] = useState([
    {
      role: 'assistant',
      text: 'Chào bạn! Mình là Lumi Assistant. Bạn đang tìm sản phẩm cho loại da nào?',
      quickReplies: ['Tìm sản phẩm', 'Sản phẩm cho da dầu', 'Cách đặt hàng']
    }
  ])
  const scrollRef = useRef(null)

  useEffect(() => {
    scrollRef.current?.scrollTo({
      top: scrollRef.current.scrollHeight,
      behavior: 'smooth'
    })
  }, [messages, open])

  const sendMessage = async (message) => {
    const text = message?.trim()
    if (!text || sending) return

    setInput('')
    setMessages((current) => [
      ...current,
      { role: 'user', text }
    ])
    setSending(true)

    try {
      const { data } = await chatApi.sendMessage(text)
      setMessages((current) => [
        ...current,
        {
          role: 'assistant',
          text: data.reply,
          products: data.products || [],
          quickReplies: data.quickReplies || []
        }
      ])
    } catch (error) {
      setMessages((current) => [
        ...current,
        {
          role: 'assistant',
          text: error.message || 'Chưa thể kết nối với Lumi Assistant. Bạn vui lòng thử lại.',
          quickReplies: ['Thử lại']
        }
      ])
    } finally {
      setSending(false)
    }
  }

  const submit = (event) => {
    event.preventDefault()
    sendMessage(input)
  }

  return (
    <div className={`chat-widget${open ? ' chat-widget-open' : ''}`}>
      {open && (
        <section className="chat-panel" aria-label="Lumi Assistant">
          <header className="chat-header">
            <div>
              <span className="chat-status-dot" aria-hidden="true" />
              <strong>Lumi Assistant</strong>
              <small>Hỗ trợ chọn mỹ phẩm</small>
            </div>
            <button type="button" className="chat-close" aria-label="Đóng chatbot" onClick={() => setOpen(false)}>
              ×
            </button>
          </header>

          <div className="chat-messages" ref={scrollRef}>
            {messages.map((message, index) => (
              <div key={`${message.role}-${index}`} className={`chat-message chat-message-${message.role}`}>
                <div className="chat-bubble">
                  <p>{message.text}</p>
                  {message.products?.length > 0 && (
                    <div className="chat-products">
                      {message.products.map((product) => (
                        <Link key={product.id} className="chat-product" to={`/products/${product.id}`} onClick={() => setOpen(false)}>
                          <img
                            src={product.imageUrl || '/cosmetic-placeholder.svg'}
                            alt=""
                            onError={(event) => {
                              event.currentTarget.onerror = null
                              event.currentTarget.src = '/cosmetic-placeholder.svg'
                            }}
                          />
                          <span className="chat-product-copy">
                            <strong>{product.name}</strong>
                            <small>{product.categoryName || 'Lumi Beauty'} · {product.quantity > 0 ? 'Còn hàng' : 'Hết hàng'}</small>
                            <b>{formatVND(product.price)}</b>
                          </span>
                        </Link>
                      ))}
                    </div>
                  )}
                  {message.quickReplies?.length > 0 && (
                    <div className="chat-quick-replies">
                      {message.quickReplies.map((reply) => (
                        <button type="button" key={reply} onClick={() => sendMessage(reply)}>
                          {reply}
                        </button>
                      ))}
                    </div>
                  )}
                </div>
              </div>
            ))}
            {sending && (
              <div className="chat-message chat-message-assistant">
                <div className="chat-bubble chat-typing" aria-label="Đang soạn trả lời">
                  <span /><span /><span />
                </div>
              </div>
            )}
          </div>

          <form className="chat-compose" onSubmit={submit}>
            <input
              value={input}
              onChange={(event) => setInput(event.target.value)}
              placeholder="Nhập câu hỏi..."
              aria-label="Tin nhắn cho Lumi Assistant"
              maxLength={500}
            />
            <button type="submit" disabled={!input.trim() || sending} aria-label="Gửi tin nhắn">➤</button>
          </form>
        </section>
      )}

      <button
        type="button"
        className="chat-launcher"
        aria-label={open ? 'Đóng Lumi Assistant' : 'Mở Lumi Assistant'}
        aria-expanded={open}
        onClick={() => setOpen((current) => !current)}
      >
        {open ? '×' : (
          <>
            <span className="chat-launcher-icon" aria-hidden="true">✦</span>
            <span>Hỏi Lumi</span>
          </>
        )}
      </button>
    </div>
  )
}
