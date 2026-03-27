import request from './index'

/**
 * AI客服模块API
 * 对应后端: trip-chat模块
 */

// 创建会话
export const createChatSession = (userId) => {
  return request({
    url: '/chat/session/create',
    method: 'POST',
    params: { userId }
  })
}

// 获取会话
export const getChatSession = (sessionId) => {
  return request({
    url: `/chat/session/${sessionId}`,
    method: 'GET'
  })
}

// 关闭会话
export const closeChatSession = (sessionId) => {
  return request({
    url: `/chat/session/${sessionId}/close`,
    method: 'POST'
  })
}

// 发送消息
export const sendChatMessage = (sessionId, message) => {
  return request({
    url: '/chat/send',
    method: 'POST',
    params: { sessionId, message }
  })
}
