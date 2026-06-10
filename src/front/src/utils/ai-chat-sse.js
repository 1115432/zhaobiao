/**
 * AI 助手对话 SSE 流式请求工具
 * 对接 POST /ai-assistant/chat/send，解析 data: {json} 事件流
 */
import { getToken } from '@/utils/auth'

/**
 * 解析 SSE 文本块为事件对象列表
 * @param {string} buffer 原始 SSE 文本缓冲
 * @returns {{ events: Array, rest: string }}
 */
export function parseSseBuffer(buffer) {
  const events = []
  const lines = buffer.split('\n')
  let rest = ''
  for (let i = 0; i < lines.length; i++) {
    const line = lines[i]
    // 最后一行可能不完整，留待下次拼接
    if (i === lines.length - 1 && !buffer.endsWith('\n')) {
      rest = line
      break
    }
    if (!line.startsWith('data:')) continue
    const payload = line.slice(5).trim()
    if (!payload) continue
    try {
      events.push(JSON.parse(payload))
    } catch (e) {
      /* 忽略单行解析失败，避免中断整段流 */
    }
  }
  return { events, rest }
}

/**
 * 发送 AI 对话 SSE 请求并逐事件回调
 * @param {Object} data 请求体（sessionId/projectId/parseResultId/contextMode/modelCode/content）
 * @param {Object} handlers 事件回调 { onStart, onChunk, onDone, onError }
 * @returns {Promise<void>}
 */
export async function streamChatSend(data, handlers = {}) {
  const baseURL = process.env.VUE_APP_BASE_API || '/dev-api'
  const url = `${baseURL}/ai-assistant/chat/send`
  const headers = {
    'Content-Type': 'application/json',
    Accept: 'text/event-stream'
  }
  const token = getToken()
  if (token) {
    headers.Authorization = 'Bearer ' + token
  }

  const response = await fetch(url, {
    method: 'POST',
    headers,
    body: JSON.stringify(data)
  })

  if (!response.ok) {
    throw new Error('SSE 请求失败: HTTP ' + response.status)
  }

  const reader = response.body.getReader()
  const decoder = new TextDecoder('utf-8')
  let buffer = ''

  while (true) {
    const { done, value } = await reader.read()
    if (done) break
    buffer += decoder.decode(value, { stream: true })
    const parsed = parseSseBuffer(buffer)
    buffer = parsed.rest

    for (const event of parsed.events) {
      const type = event.type
      if (type === 'start' && handlers.onStart) {
        handlers.onStart(event)
      } else if (type === 'chunk' && handlers.onChunk) {
        handlers.onChunk(event)
      } else if (type === 'done' && handlers.onDone) {
        handlers.onDone(event)
        return
      } else if (type === 'error' && handlers.onError) {
        handlers.onError(event)
        return
      }
    }
  }

  // 流结束时处理缓冲区内剩余完整行
  if (buffer.trim()) {
    const parsed = parseSseBuffer(buffer + '\n')
    for (const event of parsed.events) {
      const type = event.type
      if (type === 'done' && handlers.onDone) handlers.onDone(event)
      if (type === 'error' && handlers.onError) handlers.onError(event)
    }
  }
}
