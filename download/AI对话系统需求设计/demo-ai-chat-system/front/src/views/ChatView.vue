<!--
  ChatView.vue - 多模型对话页面
  包含模型选择器、对话列表侧边栏、消息区、输入框
  支持模型切换、消息发送、对话管理
  已对接后端API，移除mock数据
-->
<template>
  <div class="chat-layout">
    <!-- 左侧对话列表 -->
    <aside class="chat-sidebar">
      <div class="chat-sidebar-header">
        <span>对话列表</span>
        <!-- 新建对话按钮 -->
        <button class="btn btn-primary-blue" @click="newChat" style="padding:4px 10px;font-size:12px">+ 新建</button>
      </div>
      <div class="chat-sidebar-list">
        <!-- 对话列表项，高亮当前活跃对话 -->
        <div
          v-for="c in chatList"
          :key="c.id"
          :class="['chat-sidebar-item', { active: activeChatId === c.id }]"
          @click="switchChat(c)"
        >
          <span class="chat-sidebar-name">{{ c.chatName }}</span>
          <span class="chat-sidebar-model">{{ modelShortName(c.modelKey) }}</span>
          <button class="chat-sidebar-del" title="删除对话" @click.stop="deleteChat(c)">✕</button>
        </div>
      </div>
    </aside>
    <!-- 右侧主对话区 -->
    <div class="chat-main">
      <!-- 顶部栏：模型选择器 + 操作按钮 -->
      <header class="topbar">
        <div class="topbar-left">
          <ModelSelector v-model="currentModel" @change="onModelChange" />
        </div>
        <div class="topbar-right">
          <button class="btn btn-secondary" @click="exportChat">导出</button>
          <button class="btn btn-danger" @click="clearChat">清空</button>
        </div>
      </header>
      <!-- 消息列表区域 -->
      <MessageList :messages="messages" :is-typing="isTyping" @selectModel="onSelectModel" @deleteMessage="onDeleteMessage" />
      <!-- 输入框组件 -->
      <Composer @send="onSend" />
    </div>
    <!-- 通用确认弹窗 -->
    <ConfirmModal v-if="confirmState.show" :title="confirmState.title" :message="confirmState.message" :type="confirmState.type" @confirm="confirmState.onConfirm?.()" @cancel="confirmState.show = false" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useToast } from '@/composables/useToast'
import { formatNow, MODEL_MAP } from '@/utils/helpers'
import { chatApi } from '@/api/chatApi'
import ModelSelector from '@/components/chat/ModelSelector.vue'
import MessageList from '@/components/chat/MessageList.vue'
import Composer from '@/components/chat/Composer.vue'
import ConfirmModal from '@/components/common/ConfirmModal.vue'

const { showToast } = useToast()

/* 当前选择的模型标识 */
const currentModel = ref('deepseek')
/* 消息列表 - 存储当前对话的全部消息 */
const messages = ref([])
/* 是否正在等待AI回复 */
const isTyping = ref(false)
/* 对话列表 - 从后端加载 */
const chatList = ref([])
/* 当前活跃对话ID */
const activeChatId = ref(null)
/* 确认弹窗状态 */
const confirmState = ref({ show: false, title: '', message: '', type: 'danger', onConfirm: null })

/**
 * 加载对话列表 - 从后端分页查询
 * 查询第一页数据用于侧边栏展示
 */
async function loadChatList() {
  try {
    const res = await chatApi.list({ pageNum: 1, pageSize: 50 })
    chatList.value = res.data.list || []
  } catch (e) {
    /* 加载失败时静默处理，不影响页面使用 */
    console.error('加载对话列表失败:', e)
  }
}

/**
 * 加载指定对话的消息列表
 * @param {string} chatId - 对话ID
 */
async function loadMessages(chatId) {
  try {
    const res = await chatApi.messageList({ chatId, pageNum: 1, pageSize: 100 })
    const list = res.data.list || []
    /* 将后端字段映射为前端消息格式，过滤掉tool中间结果 */
    messages.value = list
      .filter(m => m.role === 'user' || (m.role === 'assistant' && (!m.toolCalls || m.toolCalls === '[]' || m.toolCalls === '')))
      .map(m => ({
      id: m.id,
      role: m.role,
      content: m.content,
      time: m.createTime,
      model: m.modelKey,
      toolName: m.toolName,
      toolCallId: m.toolCallId
    }))
  } catch (e) {
    console.error('加载消息失败:', e)
    messages.value = []
  }
}

/**
 * 模型切换回调 - 调用后端切换模型接口
 * @param {string} key - 新模型标识
 */
async function onModelChange(key) {
  if (!activeChatId.value) return
  try {
    await chatApi.switchModel(activeChatId.value, key)
    showToast('模型已切换为 ' + (MODEL_MAP[key]?.name || key))
  } catch (e) {
    showToast('切换模型失败：' + e.message, 'err')
  }
}

/**
 * 从欢迎页选择模型
 * @param {string} key - 模型标识
 */
async function onSelectModel(key) {
  currentModel.value = key
  showToast('已选择 ' + (MODEL_MAP[key]?.name || key))
  /* 同步后端模型切换 */
  if (activeChatId.value) {
    try {
      await chatApi.switchModel(activeChatId.value, key)
    } catch (e) {
      showToast('切换模型失败：' + e.message, 'err')
    }
  }
}

/**
 * 发送消息 - 调用后端发送接口获取AI回复
 * @param {string} text - 用户输入文本
 */
async function onSend(text) {
  /* 无活跃对话时自动创建 */
  if (!activeChatId.value) {
    await newChat()
  }

  /* 添加用户消息到界面（即时显示） */
  messages.value.push({
    role: 'user',
    content: text,
    time: formatNow(),
    model: currentModel.value
  })

  /* 显示打字指示器 */
  isTyping.value = true

  try {
    /* 调用后端发送消息接口 */
    const res = await chatApi.send({ chatId: activeChatId.value, content: text })
    const replyList = res.data || []
    /* 将后端返回的AI回复消息添加到界面，过滤掉tool中间结果 */
    replyList
      .filter(m => m.role === 'user' || (m.role === 'assistant' && (!m.toolCalls || m.toolCalls === '[]' || m.toolCalls === '')))
      .forEach(m => {
      messages.value.push({
        id: m.id,
        role: m.role,
        content: m.content,
        time: m.createTime || formatNow(),
        model: m.modelKey || currentModel.value,
        toolName: m.toolName,
        toolCallId: m.toolCallId
      })
    })
    /* 首次发送消息后，更新对话列表标题为用户问题内容 */
    const chat = chatList.value.find(c => c.id === activeChatId.value)
    if (chat && chat.chatName === '新对话') {
      chat.chatName = text.length > 30 ? text.substring(0, 30) + '...' : text
    }
  } catch (e) {
    /* 发送失败时显示错误提示 */
    showToast('发送失败：' + e.message, 'err')
  } finally {
    isTyping.value = false
  }
}

/**
 * 模型简称映射 - 截取模型名称括号前部分
 * @param {string} key - 模型标识
 * @returns {string} 模型简称
 */
function modelShortName(key) {
  return MODEL_MAP[key]?.name?.split('（')[0] || key
}

/**
 * 删除单条消息 - 调用后端删除接口并从界面移除
 * @param {object} msg - 消息对象
 */
async function onDeleteMessage(msg) {
  if (!msg.id) {
    /* 无id的消息仅从界面移除（如即时发送的用户消息） */
    messages.value = messages.value.filter(m => m !== msg)
    return
  }
  try {
    await chatApi.deleteMessage(msg.id)
    messages.value = messages.value.filter(m => m.id !== msg.id)
    showToast('消息已删除')
  } catch (e) {
    showToast('删除失败：' + e.message, 'err')
  }
}

/**
 * 切换对话 - 加载该对话的消息列表
 * @param {object} c - 对话对象
 */
async function switchChat(c) {
  activeChatId.value = c.id
  currentModel.value = c.modelKey || 'deepseek'
  /* 加载该对话的历史消息 */
  await loadMessages(c.id)
  showToast('切换至：' + c.chatName)
}

/**
 * 删除对话 - 调用后端逻辑删除接口
 * @param {object} c - 对话对象
 */
async function deleteChat(c) {
  confirmState.value = {
    show: true,
    title: '删除对话',
    message: `确定删除对话"${c.chatName}"吗？此操作不可恢复。`,
    type: 'danger',
    onConfirm: async () => {
      confirmState.value.show = false
      try {
        await chatApi.delete(c.id)
        chatList.value = chatList.value.filter(item => item.id !== c.id)
        if (activeChatId.value === c.id) {
          activeChatId.value = null
          messages.value = []
        }
        showToast('对话已删除')
      } catch (e) {
        showToast('删除失败：' + e.message, 'err')
      }
    }
  }
}

/**
 * 新建对话 - 调用后端创建接口
 */
async function newChat() {
  try {
    const res = await chatApi.create()
    const chat = res.data
    /* 将新对话添加到列表顶部 */
    chatList.value.unshift(chat)
    activeChatId.value = chat.id
    currentModel.value = chat.modelKey || 'deepseek'
    messages.value = []
    showToast('已创建新对话')
  } catch (e) {
    showToast('创建对话失败：' + e.message, 'err')
  }
}

/**
 * 导出对话记录 - 下载为文本文件
 */
function exportChat() {
  if (!messages.value.length) {
    showToast('暂无对话记录', 'warn')
    return
  }
  /* 拼接对话文本，AI消息去除HTML标签 */
  const text = messages.value.map(m => `[${m.role === 'user' ? '你' : 'AI'}] ${m.time}\n${m.role === 'user' ? m.content : m.content.replace(/<[^>]+>/g, '')}`).join('\n\n')
  const blob = new Blob([text], { type: 'text/plain;charset=utf-8' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = '对话记录_' + new Date().toLocaleDateString('zh-CN').replace(/\//g, '-') + '.txt'
  a.click()
  URL.revokeObjectURL(url)
  showToast('对话记录已导出')
}

/**
 * 清空当前对话 - 仅清空界面消息，不调用后端删除
 */
function clearChat() {
  if (!messages.value.length) return
  confirmState.value = {
    show: true,
    title: '清空对话',
    message: '确定清空当前对话吗？此操作不可恢复。',
    type: 'danger',
    onConfirm: () => {
      confirmState.value.show = false
      messages.value = []
      showToast('对话已清空')
    }
  }
}

/* 页面挂载时加载对话列表 */
onMounted(() => {
  loadChatList()
})
</script>

<style scoped>
.chat-layout { flex: 1; display: flex; min-height: 0; }
/* 左侧对话列表 */
.chat-sidebar { width: 220px; background: #f8fafc; border-right: 1px solid var(--line); display: flex; flex-direction: column; flex-shrink: 0; }
.chat-sidebar-header { padding: 12px 14px; border-bottom: 1px solid var(--line); display: flex; align-items: center; justify-content: space-between; font-size: 13px; font-weight: 600; color: var(--text); }
.chat-sidebar-list { flex: 1; overflow-y: auto; padding: 6px 0; }
.chat-sidebar-item { padding: 10px 14px; display: flex; align-items: center; justify-content: space-between; cursor: pointer; transition: background .15s; font-size: 13px; color: var(--muted); }
.chat-sidebar-item:hover { background: #eef2f7; color: var(--text); }
.chat-sidebar-item.active { background: var(--blue-light); color: var(--blue); font-weight: 600; }
.chat-sidebar-name { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; flex: 1; }
.chat-sidebar-model { font-size: 11px; padding: 1px 6px; border-radius: 4px; background: #e2e8f0; color: var(--muted); margin-left: 6px; flex-shrink: 0; }
.chat-sidebar-del { display: none; background: none; border: none; color: #94a3b8; font-size: 12px; cursor: pointer; padding: 0 2px; margin-left: 4px; flex-shrink: 0; line-height: 1; }
.chat-sidebar-del:hover { color: #ef4444; }
.chat-sidebar-item:hover .chat-sidebar-del { display: inline-block; }
/* 右侧主对话区 */
.chat-main { flex: 1; display: flex; flex-direction: column; min-width: 0; }
.topbar { padding: 12px 20px; border-bottom: 1px solid var(--line); background: var(--panel); display: flex; align-items: center; justify-content: space-between; gap: 16px; }
.topbar-left { display: flex; align-items: center; gap: 12px; }
.topbar-right { display: flex; align-items: center; gap: 8px; }
</style>
