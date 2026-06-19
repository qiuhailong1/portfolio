import apiClient from './client'

// 普通AI对话
export const aiChat = async (data) => {
  const response = await apiClient.post('/api/ai/chat', data)
  return response.data
}

// 流式AI对话 - 返回SSE连接
export const aiChatStream = (data, onMessage, onDone, onError) => {
  const token = localStorage.getItem('token')
  const baseUrl = import.meta.env.VITE_API_BASE || 'http://localhost:8080'

  const fetchSSE = () => {
    fetch(`${baseUrl}/api/ai/chat/stream`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': token ? `Bearer ${token}` : ''
      },
      body: JSON.stringify(data)
    }).then(response => {
      if (!response.ok) {
        throw new Error(`HTTP ${response.status}`)
      }
      const reader = response.body.getReader()
      const decoder = new TextDecoder()
      let buffer = ''
      let finished = false

      const read = () => {
        reader.read().then(({ done, value }) => {
          if (done || finished) {
            if (onDone) onDone()
            return
          }
          buffer += decoder.decode(value, { stream: true })
          const lines = buffer.split('\n')
          buffer = lines.pop() || ''

          for (const rawLine of lines) {
            const line = rawLine.replace(/\r$/, '')
            if (!line) continue
            if (line.startsWith('event:')) {
              // 事件行：event:done / event:error 等
              const evt = line.substring(6).trim()
              if (evt === 'error' && onError) onError('AI 服务异常')
              continue
            }
            if (line.startsWith('data:')) {
              const eventData = line.substring(5).trim()
              if (eventData === '[DONE]') {
                finished = true
                if (onDone) onDone()
                return
              }
              if (eventData.startsWith('ERROR:')) {
                if (onError) onError(eventData.substring(6))
                continue
              }
              if (onMessage) onMessage(eventData)
            }
          }
          read()
        }).catch(err => {
          if (onError) onError(err.message)
        })
      }
      read()
    }).catch(err => {
      if (onError) onError(err.message)
    })
  }
  fetchSSE()
}

// RAG检索增强对话
export const aiChatRag = async (data) => {
  const response = await apiClient.post('/api/ai/chat/rag', data)
  return response.data
}

// 知识库搜索
export const searchKnowledge = async (data) => {
  const response = await apiClient.post('/api/ai/knowledge/search', data)
  return response.data
}

// 业务数据分析
export const analyzeBusiness = async (data) => {
  const response = await apiClient.post('/api/ai/analyze', data)
  return response.data
}

// 获取会话历史
export const getAiConversationHistory = async (sessionId) => {
  const response = await apiClient.get(`/api/ai/conversation/${sessionId}`)
  return response.data
}
