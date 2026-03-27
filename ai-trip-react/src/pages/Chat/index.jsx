import { useState, useEffect, useRef } from 'react'
import { useNavigate } from 'react-router-dom'
import { Card, Input, Button, Avatar } from 'antd'
import { createChatSession, sendChatMessage, closeChatSession } from '@/api/chat'
import useStore from '@/store'
import './index.css'

const Chat = () => {
  const navigate = useNavigate()
  const { token } = useStore()
  const [sessionId, setSessionId] = useState(null)
  const [messages, setMessages] = useState([])
  const [inputMessage, setInputMessage] = useState('')
  const [loading, setLoading] = useState(false)
  const messagesEndRef = useRef(null)

  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' })
  }, [messages])

  useEffect(() => {
    initSession()
    return () => {
      if (sessionId) {
        closeChatSession(sessionId).catch(() => {})
      }
    }
  }, [])

  const initSession = async () => {
    try {
      const res = await createChatSession({})
      setSessionId(res.data.sessionId)
      setMessages([
        { type: 'system', content: '您好！我是AI旅行助手，有什么可以帮助您的吗？' }
      ])
    } catch (error) {
      console.error('创建会话失败:', error)
    }
  }

  const handleSend = async () => {
    if (!inputMessage.trim() || loading) return
    
    const userMessage = inputMessage.trim()
    setInputMessage('')
    setMessages(prev => [...prev, { type: 'user', content: userMessage }])
    setLoading(true)

    try {
      const res = await sendChatMessage({
        sessionId,
        message: userMessage
      })
      setMessages(prev => [...prev, { type: 'assistant', content: res.data.reply }])
    } catch (error) {
      console.error('发送消息失败:', error)
      setMessages(prev => [...prev, { type: 'system', content: '抱歉，请稍后重试' }])
    } finally {
      setLoading(false)
    }
  }

  const quickQuestions = [
    '如何预订酒店？',
    '有哪些热门景点？',
    '如何申请成为商家？',
    '订单如何支付？'
  ]

  return (
    <div className="chat-page">
      <div className="chat-container">
        <div className="chat-header">
          <div className="header-info">
            <Avatar size={40} src="https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png" />
            <div className="header-text">
              <h3>AI旅行助手</h3>
              <span className="status">在线</span>
            </div>
          </div>
        </div>

        <div className="chat-messages">
          {messages.map((msg, index) => (
            <div key={index} className={`message ${msg.type}`}>
              {msg.type === 'assistant' && (
                <Avatar size={36} src="https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png" />
              )}
              <div className="message-content">
                {msg.content}
              </div>
              {msg.type === 'user' && (
                <Avatar size={36}>{token ? '用' : '游'}</Avatar>
              )}
            </div>
          ))}
          {loading && (
            <div className="message assistant">
              <Avatar size={36} src="https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png" />
              <div className="message-content loading">
                <span className="dot"></span>
                <span className="dot"></span>
                <span className="dot"></span>
              </div>
            </div>
          )}
          <div ref={messagesEndRef} />
        </div>

        {messages.length <= 1 && (
          <div className="quick-questions">
            {quickQuestions.map((q, index) => (
              <Button key={index} size="small" onClick={() => {
                setInputMessage(q)
              }}>
                {q}
              </Button>
            ))}
          </div>
        )}

        <div className="chat-input">
          <Input
            value={inputMessage}
            placeholder="请输入您的问题..."
            onPressEnter={handleSend}
            onChange={(e) => setInputMessage(e.target.value)}
          />
          <Button type="primary" onClick={handleSend} loading={loading}>
            发送
          </Button>
        </div>
      </div>
    </div>
  )
}

export default Chat
