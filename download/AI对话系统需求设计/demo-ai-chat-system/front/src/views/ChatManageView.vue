<!--
  ChatManageView.vue - 对话管理页面
  表格展示对话列表，支持创建/继续/详情/重命名/删除/搜索/模型筛选
  已对接后端API，移除mock数据
  字段名已对齐后端ChatVO：id/chatName/modelKey/createTime
-->
<template>
  <div class="chat-manage-layout">
    <!-- 顶部栏 -->
    <header class="topbar">
      <h2>💬 对话管理</h2>
      <div class="topbar-actions">
        <button class="btn btn-primary-green" @click="createNewChat">+ 创建新对话</button>
      </div>
    </header>
    <!-- 内容区 -->
    <div class="content">
      <!-- 筛选栏 -->
      <div class="filter-bar">
        <input class="search-input" type="text" placeholder="搜索对话名称..." v-model="filterText">
        <select class="filter-select" v-model="modelFilter">
          <option value="">全部模型</option>
          <option value="deepseek">DeepSeek</option>
          <option value="glm">GLM（智谱）</option>
          <option value="kimi">Kimi（月之暗面）</option>
        </select>
        <span class="filter-count">共 {{ filteredChats.length }} 个对话</span>
      </div>
      <!-- 对话表格 -->
      <table class="chat-table">
        <thead>
          <tr>
            <th style="width:40px">#</th>
            <th>对话名称</th>
            <th>使用模型</th>
            <th>创建时间</th>
            <th style="width:140px">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="(c, i) in filteredChats" :key="c.id">
            <td>{{ i + 1 }}</td>
            <td>
              <div class="chat-name-cell">
                <!-- 对话名称 - 对应后端chatName -->
                <span class="chat-name" @click="viewDetail(c)">{{ c.chatName }}</span>
              </div>
            </td>
            <!-- 模型标识 - 对应后端modelKey -->
            <td><span :class="['model-tag', 'tag-' + c.modelKey]">{{ modelLabel(c.modelKey) }}</span></td>
            <!-- 创建时间 - 对应后端createTime -->
            <td><span class="time-col">{{ formatTime(c.createTime) }}</span></td>
            <td>
              <div class="action-btns">
                <button class="action-btn" @click="continueChat(c)" title="继续对话">▶️</button>
                <button class="action-btn" @click="viewDetail(c)" title="查看详情">👁️</button>
                <button class="action-btn" @click="renameChat(c)" title="重命名">✏️</button>
                <button class="action-btn danger" @click="deleteChat(c)" title="删除">🗑️</button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
    <!-- 重命名弹窗 -->
    <div v-if="showRenameModal" class="modal-mask" @click.self="showRenameModal = false">
      <div class="modal" style="width:480px">
        <div class="modal-header">
          <h3>✏️ 重命名对话</h3>
          <button class="btn btn-secondary" @click="showRenameModal = false">×</button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>对话名称</label>
            <input v-model="renameName" type="text" placeholder="输入新名称">
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-secondary" @click="showRenameModal = false">取消</button>
          <button class="btn btn-primary-green" @click="confirmRename">确认</button>
        </div>
      </div>
    </div>
    <!-- 详情弹窗 - 展示真实消息列表 -->
    <div v-if="showDetailModal" class="modal-mask" @click.self="showDetailModal = false">
      <div class="modal detail-modal">
        <div class="modal-header">
          <!-- 对话名称 - 对应后端chatName -->
          <h3>💬 {{ detailChat?.chatName }}</h3>
          <button class="btn btn-secondary" @click="showDetailModal = false">×</button>
        </div>
        <div class="modal-body">
          <div class="detail-header-info">
            <!-- 模型标识 - 对应后端modelKey -->
            <span class="detail-info-item">🤖 模型：<span :class="['model-tag', 'tag-' + detailChat?.modelKey]">{{ modelLabel(detailChat?.modelKey) }}</span></span>
            <span class="detail-info-item"> 创建：{{ formatTime(detailChat?.createTime) }}</span>
          </div>
          <!-- 真实消息列表 - 从后端加载 -->
          <div class="detail-msg-list">
            <div v-if="detailMessages.length === 0" style="text-align:center;color:var(--muted);padding:20px">暂无消息</div>
            <div v-for="(msg, i) in detailMessages" :key="i" :class="['detail-msg', msg.role]">
              <div :class="['detail-msg-avatar', msg.role]">{{ msg.role === 'user' ? '你' : 'AI' }}</div>
              <div>
                <div :class="['detail-msg-bubble', msg.role]">{{ msg.content }}</div>
                <div class="detail-msg-time">{{ msg.createTime }}</div>
              </div>
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-secondary" @click="showDetailModal = false">关闭</button>
          <button class="btn btn-primary-green" @click="continueFromDetail">继续对话</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useToast } from '@/composables/useToast'
import { MODEL_MAP } from '@/utils/helpers'
import { chatApi } from '@/api/chatApi'

const router = useRouter()
const { showToast } = useToast()

/**
 * 格式化时间 - 将ISO时间转为中文本地化格式
 * @param {string} t - ISO时间字符串
 * @returns {string} 格式化后的时间
 */
function formatTime(t) {
  if (!t) return ''
  return new Date(t).toLocaleString('zh-CN', { hour12: false })
}

/* 对话列表 - 从后端加载 */
const chats = ref([])
/* 搜索关键词 */
const filterText = ref('')
/* 模型筛选 */
const modelFilter = ref('')
/* 重命名弹窗控制 */
const showRenameModal = ref(false)
const renameName = ref('')
const renameTarget = ref(null)
/* 详情弹窗控制 */
const showDetailModal = ref(false)
const detailChat = ref(null)
/* 详情弹窗的消息列表 - 从后端加载 */
const detailMessages = ref([])

/**
 * 模型名称映射
 * @param {string} key - 模型标识
 * @returns {string} 模型名称
 */
function modelLabel(key) { return MODEL_MAP[key]?.name || key }

/**
 * 加载对话列表 - 从后端分页查询
 */
async function loadChats() {
  try {
    const res = await chatApi.list({ pageNum: 1, pageSize: 100 })
    chats.value = res.data.list || []
  } catch (e) {
    console.error('加载对话列表失败:', e)
  }
}

/* 过滤后的对话列表 - 按名称搜索和模型筛选 */
const filteredChats = computed(() => {
  return chats.value.filter(c => {
    const matchName = !filterText.value || (c.chatName || '').toLowerCase().includes(filterText.value.toLowerCase())
    const matchModel = !modelFilter.value || c.modelKey === modelFilter.value
    return matchName && matchModel
  }).sort((a, b) => (b.createTime || '').localeCompare(a.createTime || ''))
})

/**
 * 创建新对话 - 调用后端创建接口
 */
async function createNewChat() {
  try {
    const res = await chatApi.create()
    chats.value.unshift(res.data)
    showToast('已创建新对话')
  } catch (e) {
    showToast('创建对话失败：' + e.message, 'err')
  }
}

/**
 * 继续对话 - 跳转到对话页面
 * @param {Object} c - 对话对象
 */
function continueChat(c) {
  showToast('继续对话：' + c.chatName)
  router.push('/chat')
}

/**
 * 查看对话详情 - 加载该对话的真实消息列表
 * @param {Object} c - 对话对象
 */
async function viewDetail(c) {
  detailChat.value = c
  showDetailModal.value = true
  /* 从后端加载消息列表 */
  try {
    const res = await chatApi.messageList({ chatId: c.id, pageNum: 1, pageSize: 100 })
    detailMessages.value = res.data.list || []
  } catch (e) {
    console.error('加载消息失败:', e)
    detailMessages.value = []
  }
}

/**
 * 从详情弹窗继续对话
 */
function continueFromDetail() {
  showDetailModal.value = false
  if (detailChat.value) continueChat(detailChat.value)
}

/**
 * 重命名对话 - 打开弹窗
 * @param {Object} c - 对话对象
 */
function renameChat(c) {
  renameTarget.value = c
  renameName.value = c.chatName || ''
  showRenameModal.value = true
}

/**
 * 确认重命名 - 调用后端重命名接口
 */
async function confirmRename() {
  const name = renameName.value.trim()
  if (!name) return
  try {
    await chatApi.rename(renameTarget.value.id, name)
    showToast('对话已重命名')
    await loadChats()
  } catch (e) {
    showToast('重命名失败：' + e.message, 'err')
  }
  showRenameModal.value = false
}

/**
 * 删除对话 - 需二次确认，调用后端删除接口
 * @param {Object} c - 对话对象
 */
async function deleteChat(c) {
  if (!confirm('确定删除该对话吗？此操作不可恢复。')) return
  try {
    await chatApi.delete(c.id)
    showToast('对话已删除')
    await loadChats()
  } catch (e) {
    showToast('删除失败：' + e.message, 'err')
  }
}

/* 页面挂载时加载对话列表 */
onMounted(() => {
  loadChats()
})
</script>

<style scoped>
.chat-manage-layout { flex: 1; display: flex; flex-direction: column; min-height: 0; }
.topbar { padding: 14px 24px; border-bottom: 1px solid var(--line); background: var(--panel); display: flex; align-items: center; justify-content: space-between; }
.topbar h2 { font-size: 16px; display: flex; align-items: center; gap: 8px; }
.topbar-actions { display: flex; gap: 8px; }
.content { flex: 1; padding: 24px; overflow-y: auto; }
.filter-bar { display: flex; align-items: center; gap: 12px; margin-bottom: 20px; flex-wrap: wrap; }
.filter-count { font-size: 12px; color: var(--muted); }
.filter-select { padding: 8px 12px; border: 1px solid var(--line); border-radius: 10px; font-size: 13px; outline: none; background: #fff; }
.chat-table { width: 100%; border-collapse: collapse; background: var(--panel); border-radius: 14px; overflow: hidden; box-shadow: 0 4px 16px rgba(15,23,42,.06); }
.chat-table th, .chat-table td { padding: 12px 16px; text-align: left; border-bottom: 1px solid var(--line); font-size: 13px; }
.chat-table th { background: #f8fafc; font-weight: 600; color: #475569; font-size: 12px; text-transform: uppercase; letter-spacing: .3px; }
.chat-table tr:hover td { background: #fafbfe; }
.chat-table tr:last-child td { border-bottom: none; }
.chat-name-cell { display: flex; align-items: center; gap: 8px; }
.chat-name { font-weight: 600; color: var(--text); cursor: pointer; }
.chat-name:hover { color: var(--blue); }
.msg-count { font-size: 12px; color: var(--muted); }
.time-col { font-size: 12px; color: var(--muted); white-space: nowrap; }
/* 详情弹窗 */
.detail-modal { width: 640px; }
.detail-header-info { display: flex; gap: 12px; margin-bottom: 16px; flex-wrap: wrap; }
.detail-info-item { font-size: 12px; color: var(--muted); display: flex; align-items: center; gap: 4px; }
.detail-msg-list { max-height: 400px; overflow-y: auto; display: flex; flex-direction: column; gap: 12px; }
.detail-msg { display: flex; gap: 10px; }
.detail-msg.user { flex-direction: row-reverse; }
.detail-msg-avatar { width: 30px; height: 30px; border-radius: 8px; display: flex; align-items: center; justify-content: center; font-size: 12px; font-weight: 700; flex-shrink: 0; }
.detail-msg-avatar.user { background: #dbeafe; color: var(--blue); }
.detail-msg-avatar.assistant { background: #d1fae5; color: var(--green); }
.detail-msg-bubble { padding: 10px 14px; border-radius: 12px; font-size: 13px; line-height: 1.6; max-width: 80%; }
.detail-msg-bubble.user { background: var(--blue-light); border: 1px solid var(--blue-border); }
.detail-msg-bubble.assistant { background: var(--green-light); border: 1px solid var(--green-border); }
.detail-msg-time { font-size: 10px; color: var(--muted); margin-top: 2px; }
</style>
