<template>
  <div class="ai-chat-page">
    <div class="ai-chat-container">
      <!-- 左侧会话列表 -->
      <div class="session-panel">
        <div class="session-header">
          <h3>🤖 AI助手</h3>
          <el-button size="small" type="primary" circle @click="newSession">
            <el-icon><Plus /></el-icon>
          </el-button>
        </div>
        <div class="session-list">
          <div
            v-for="session in sessions"
            :key="session.id"
            class="session-item"
            :class="{ active: currentSessionId === session.id }"
            @click="switchSession(session)"
          >
            <div class="session-title">{{ session.title }}</div>
            <div class="session-time">{{ session.time }}</div>
          </div>
          <div v-if="sessions.length === 0" class="empty-sessions">
            开始新对话吧
          </div>
        </div>
        <div class="session-footer">
          <el-switch v-model="ragMode" size="small" active-text="知识库" />
        </div>
      </div>

      <!-- 右侧对话区域 -->
      <div class="chat-panel">
        <div class="chat-header">
          <span class="chat-title">{{ currentSession?.title || 'AI智能助手' }}</span>
          <div class="chat-header-actions">
            <el-tag v-if="ragMode" size="small" type="success">RAG增强</el-tag>
            <el-tag v-if="streaming" size="small" type="warning">回复中...</el-tag>
          </div>
        </div>

        <div class="message-list" ref="messageListRef">
          <!-- 欢迎信息 -->
          <div v-if="messages.length === 0" class="welcome-area">
            <div class="welcome-icon">🏠</div>
            <h2>您好，我是社区智能助手"小社"</h2>
            <p>我可以帮您处理以下事务：</p>
            <div class="quick-actions">
              <div class="quick-action" @click="sendQuick('我要报修水管漏水')">
                🔧 提交报修
              </div>
              <div class="quick-action" @click="sendQuick('帮我预约访客')">
                👤 访客预约
              </div>
              <div class="quick-action" @click="sendQuick('查看社区最新公告')">
                📢 社区公告
              </div>
              <div class="quick-action" @click="sendQuick('小区停车怎么收费？')">
                ❓ 常见问题
              </div>
              <div class="quick-action" @click="sendQuick('分析最近报修数据趋势')">
                📊 数据分析
              </div>
              <div class="quick-action" @click="sendQuick('小区绿化改造什么时候开始？')">
                🏗️ 社区动态
              </div>
            </div>
          </div>

          <!-- 消息列表 -->
          <div
            v-for="(msg, idx) in messages"
            :key="idx"
            class="message-item"
            :class="{ 'message-user': msg.role === 'user', 'message-ai': msg.role === 'assistant' }"
          >
            <div class="message-avatar">
              {{ msg.role === 'user' ? (userName?.charAt(0) || '我') : '🤖' }}
            </div>
            <div class="message-body">
              <div class="message-header">
                <span class="message-sender">{{ msg.role === 'user' ? (userName || '我') : 'AI助手' }}</span>
                <span class="message-time">{{ msg.time || '' }}</span>
              </div>
              <div class="message-content" v-html="formatContent(msg.content)"></div>
              <!-- Function Call 结果展示 -->
              <div v-if="msg.functionCalls && msg.functionCalls.length > 0" class="function-call-result">
                <el-alert
                  v-for="fc in msg.functionCalls"
                  :key="fc.name"
                  type="success"
                  :title="getFunctionLabel(fc.name)"
                  :description="fc.result"
                  show-icon
                  :closable="false"
                />
              </div>
            </div>
          </div>

          <!-- 流式输出中的临时消息 -->
          <div v-if="streamingContent" class="message-item message-ai">
            <div class="message-avatar">🤖</div>
            <div class="message-body">
              <div class="message-header">
                <span class="message-sender">AI助手</span>
                <span class="message-time typing">输入中...</span>
              </div>
              <div class="message-content" v-html="formatContent(streamingContent)"></div>
              <span class="cursor-blink">|</span>
            </div>
          </div>
        </div>

        <!-- 输入区域 -->
        <div class="input-area">
          <el-input
            v-model="inputText"
            type="textarea"
            :rows="2"
            placeholder="输入您的问题，按Enter发送..."
            :disabled="streaming"
            @keydown.enter.exact.prevent="handleSend"
          />
          <div class="input-actions">
            <div class="input-hints">
              <span class="hint">💡 试试："帮我报修"、"小区停车规定"、"数据分析"</span>
            </div>
            <div class="input-buttons">
              <el-button
                v-if="streaming"
                type="danger"
                size="small"
                @click="stopStreaming"
              >
                停止
              </el-button>
              <el-button
                type="primary"
                :disabled="!inputText.trim() || streaming"
                @click="handleSend"
              >
                发送
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { useAuthStore } from '../../stores/auth'
import { aiChat, aiChatStream, aiChatRag, getAiConversationHistory } from '../../api/ai'

const authStore = useAuthStore()
const userName = ref(authStore.user?.realName || authStore.user?.username)

const messages = ref([])
const inputText = ref('')
const streaming = ref(false)
const streamingContent = ref('')
const ragMode = ref(false)
const currentSessionId = ref('')
const messageListRef = ref(null)

const sessions = ref([])

const currentSession = ref(null)

// 初始化
onMounted(() => {
  loadSessions()
})

const loadSessions = () => {
  const saved = localStorage.getItem('ai_sessions')
  if (saved) {
    try {
      sessions.value = JSON.parse(saved)
    } catch {}
  }
}

const saveSessions = () => {
  localStorage.setItem('ai_sessions', JSON.stringify(sessions.value))
}

// 新建会话
const newSession = () => {
  const session = {
    id: 'session_' + Date.now(),
    title: '新对话',
    time: new Date().toLocaleString()
  }
  sessions.value.unshift(session)
  saveSessions()
  switchSession(session)
}

// 切换会话
const switchSession = async (session) => {
  currentSessionId.value = session.id
  currentSession.value = session
  messages.value = []
  streamingContent.value = ''

  // 加载历史
  try {
    const res = await getAiConversationHistory(session.id)
    if (res.code === 200 && res.data) {
      messages.value = res.data.map(m => ({
        role: m.role,
        content: m.content,
        time: formatTimeStr(m.createTime)
      }))
      await scrollToBottom()
    }
  } catch {
    // 无历史记录忽略
  }
}

// 快速发送
const sendQuick = (text) => {
  inputText.value = text
  handleSend()
}

// 发送消息
const handleSend = async () => {
  const text = inputText.value.trim()
  if (!text || streaming.value) return

  const userMsg = {
    role: 'user',
    content: text,
    time: formatTime(new Date())
  }
  messages.value.push(userMsg)
  inputText.value = ''
  await scrollToBottom()

  // 更新会话标题
  if (currentSession.value && currentSession.value.title === '新对话') {
    currentSession.value.title = text.length > 20 ? text.substring(0, 20) + '...' : text
    currentSession.value.time = new Date().toLocaleString()
    saveSessions()
  }

  streaming.value = true
  streamingContent.value = ''

  const requestData = {
    userId: String(authStore.user?.id || 'anonymous'),
    sessionId: currentSessionId.value,
    message: text,
    stream: true
  }

  if (ragMode.value) {
    // RAG模式 - 先用非流式获取，后续可优化为流式
    try {
      const res = await aiChatRag(requestData)
      if (res.code === 200 && res.data) {
        messages.value.push({
          role: 'assistant',
          content: res.data.content,
          functionCalls: res.data.functionCalls,
          time: formatTime(new Date())
        })
      }
    } catch (e) {
      messages.value.push({
        role: 'assistant',
        content: '抱歉，AI服务暂时不可用：' + (e.message || '网络错误'),
        time: formatTime(new Date())
      })
    }
    streaming.value = false
    streamingContent.value = ''
    await scrollToBottom()
  } else {
    // 流式模式
    let fullContent = ''
    aiChatStream(
      requestData,
      // onMessage
      (content) => {
        fullContent += content
        streamingContent.value = fullContent
        scrollToBottom()
      },
      // onDone
      () => {
        messages.value.push({
          role: 'assistant',
          content: fullContent,
          time: formatTime(new Date())
        })
        streamingContent.value = ''
        streaming.value = false
        scrollToBottom()
      },
      // onError
      (error) => {
        if (fullContent) {
          messages.value.push({
            role: 'assistant',
            content: fullContent,
            time: formatTime(new Date())
          })
        } else {
          messages.value.push({
            role: 'assistant',
            content: '抱歉，服务暂时不可用：' + error,
            time: formatTime(new Date())
          })
        }
        streamingContent.value = ''
        streaming.value = false
        scrollToBottom()
      }
    )
  }

  if (!currentSessionId.value) {
    currentSessionId.value = 'session_' + Date.now()
    const session = {
      id: currentSessionId.value,
      title: text.length > 20 ? text.substring(0, 20) + '...' : text,
      time: new Date().toLocaleString()
    }
    sessions.value.unshift(session)
    currentSession.value = session
    saveSessions()
  }
}

const stopStreaming = () => {
  streaming.value = false
  if (streamingContent.value) {
    messages.value.push({
      role: 'assistant',
      content: streamingContent.value + ' [已停止]',
      time: formatTime(new Date())
    })
    streamingContent.value = ''
  }
}

// 格式化消息内容（简单Markdown支持）
const formatContent = (text) => {
  if (!text) return ''
  return text
    .replace(/\n/g, '<br>')
    .replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>')
    .replace(/`([^`]+)`/g, '<code>$1</code>')
}

const getFunctionLabel = (name) => {
  const labels = {
    'submit_repair': '🔧 报修处理',
    'query_repair_status': '📋 查询报修',
    'query_announcements': '📢 公告查询',
    'apply_visitor': '👤 访客预约'
  }
  return labels[name] || name
}

const formatTime = (date) => {
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${hours}:${minutes}`;   // 使用反引号 ` 而不是单引号 '
}

const formatTimeStr = (dateStr) => {
  if (!dateStr) return ''
  try {
    return formatTime(new Date(dateStr))
  } catch { return '' }
}
const scrollToBottom = async () => {
  await nextTick()
  if (messageListRef.value) {
    messageListRef.value.scrollTop = messageListRef.value.scrollHeight
  }
}
</script>

<style scoped>
.ai-chat-page {
  height: calc(100vh - 100px);
  padding: 0;
}

.ai-chat-container {
  display: flex;
  height: 100%;
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
}

/* 左侧会话面板 */
.session-panel {
  width: 240px;
  border-right: 1px solid #ebeef5;
  display: flex;
  flex-direction: column;
  background: #fafbfc;
}

.session-header {
  padding: 14px 16px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid #ebeef5;
}

.session-header h3 {
  margin: 0;
  font-size: 15px;
  color: #303133;
}

.session-list {
  flex: 1;
  overflow-y: auto;
}

.session-item {
  padding: 12px 16px;
  cursor: pointer;
  border-bottom: 1px solid #f0f0f0;
  transition: background 0.2s;
}

.session-item:hover {
  background: #f0f5ff;
}

.session-item.active {
  background: #e6f0ff;
  border-left: 3px solid #409eff;
}

.session-title {
  font-size: 13px;
  color: #303133;
  margin-bottom: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.session-time {
  font-size: 11px;
  color: #c0c4cc;
}

.empty-sessions {
  text-align: center;
  padding: 40px 16px;
  color: #c0c4cc;
  font-size: 13px;
}

.session-footer {
  padding: 10px 16px;
  border-top: 1px solid #ebeef5;
}

/* 右侧对话面板 */
.chat-panel {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.chat-header {
  padding: 14px 20px;
  border-bottom: 1px solid #ebeef5;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chat-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.chat-header-actions {
  display: flex;
  gap: 8px;
}

/* 消息列表 */
.message-list {
  flex: 1;
  overflow-y: auto;
  padding: 16px 20px;
  background: #fafafa;
}

.welcome-area {
  text-align: center;
  padding: 40px 20px;
}

.welcome-icon {
  font-size: 48px;
  margin-bottom: 12px;
}

.welcome-area h2 {
  font-size: 20px;
  color: #303133;
  margin: 0 0 8px 0;
}

.welcome-area p {
  font-size: 14px;
  color: #909399;
  margin: 0 0 20px 0;
}

.quick-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  justify-content: center;
}

.quick-action {
  padding: 10px 16px;
  background: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 20px;
  font-size: 13px;
  color: #606266;
  cursor: pointer;
  transition: all 0.2s;
}

.quick-action:hover {
  background: #ecf5ff;
  border-color: #409eff;
  color: #409eff;
}

.message-item {
  display: flex;
  margin-bottom: 16px;
  align-items: flex-start;
}

.message-user {
  flex-direction: row-reverse;
}

.message-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  flex-shrink: 0;
}

.message-user .message-avatar {
  background: #409eff;
  color: #fff;
  margin-left: 10px;
}

.message-ai .message-avatar {
  background: #f0f5ff;
  margin-right: 10px;
}

.message-body {
  max-width: 70%;
}

.message-header {
  margin-bottom: 4px;
}

.message-sender {
  font-size: 12px;
  color: #909399;
  margin-right: 8px;
}

.message-time {
  font-size: 11px;
  color: #c0c4cc;
}

.message-time.typing {
  color: #409eff;
}

.message-content {
  padding: 10px 14px;
  border-radius: 8px;
  font-size: 14px;
  line-height: 1.6;
  word-break: break-word;
}

.message-user .message-content {
  background: #409eff;
  color: #fff;
  border-bottom-right-radius: 2px;
}

.message-ai .message-content {
  background: #fff;
  color: #303133;
  border-bottom-left-radius: 2px;
  box-shadow: 0 1px 2px rgba(0,0,0,0.05);
}

.message-content :deep(code) {
  background: rgba(0,0,0,0.06);
  padding: 2px 6px;
  border-radius: 3px;
  font-size: 13px;
}

.message-content :deep(strong) {
  font-weight: 600;
}

.function-call-result {
  margin-top: 8px;
}

.cursor-blink {
  animation: blink 1s infinite;
  color: #409eff;
  font-weight: bold;
}

@keyframes blink {
  0%, 50% { opacity: 1; }
  51%, 100% { opacity: 0; }
}

/* 输入区 */
.input-area {
  padding: 12px 20px;
  border-top: 1px solid #ebeef5;
  background: #fff;
}

.input-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 8px;
}

.hint {
  font-size: 12px;
  color: #c0c4cc;
}

.input-buttons {
  display: flex;
  gap: 8px;
}
</style>