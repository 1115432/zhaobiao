<template>
  <!-- AI文档分析系统主布局 -->
  <div class="app">
    <!-- 项目列表按钮+弹窗 -->
    <ProjectList ref="projectListRef" />

    <!-- 文件上传区 -->
    <UploadSection
      ref="uploadRef"
      @file-uploaded="handleFileUploaded"
    />

    <!-- 对话区 -->
    <ChatSection
      ref="chatRef"
      :messages="messages"
      :status-state="statusState"
      :status-text="statusText"
      :show-action-bar="showActionBar"
      :result-count="resultCount"
      :is-typing="isTyping"
      @send="handleSend"
      @save-chat="handleSaveChat"
      @clear-chat="handleClearChat"
      @preview="handlePreview"
      @output-db="handleOutputDb"
    />
  </div>

  <!-- 数据库预览弹窗 -->
  <DbModal
    :visible="showDbModal"
    :data="analysisData?.keyInfo || []"
    @close="showDbModal = false"
    @confirm="handleConfirmDb"
  />

  <!-- 全局Toast通知 -->
  <ToastContainer />
</template>

<script setup>
/**
 * App根组件
 * AI文档分析系统的主入口，协调上传区、对话区、弹窗等子组件
 * 管理全局状态：消息列表、分析数据、AI状态等
 */
import { ref } from 'vue'
import UploadSection from './components/UploadSection.vue'
import ChatSection from './components/ChatSection.vue'
import DbModal from './components/DbModal.vue'
import ToastContainer from './components/ToastContainer.vue'
import ProjectList from './components/ProjectList.vue'
/* 导入后端API封装方法 */
import { upload as apiUpload, analyze as apiAnalyze, chat as apiChat, saveChat as apiSaveChat, extractBusiness as apiExtractBusiness } from './api/docApi.js'
import { showToast } from './composables/useToast.js'
import { escapeHtml, now, confidenceTagClass } from './utils/helpers.js'

/* ══════════════════════════════════════════════════
   响应式状态
   ══════════════════════════════════════════════════ */

/** 对话消息列表 */
const messages = ref([])
/** AI分析结果数据（包含summary和keyInfo） */
const analysisData = ref(null)
/** 状态点样式：ready/busy */
const statusState = ref('ready')
/** 状态文字描述 */
const statusText = ref('就绪 — 请上传 Word 文件开始分析')
/** 是否显示操作栏 */
const showActionBar = ref(false)
/** 已提取信息条数 */
const resultCount = ref(0)
/** 是否正在输入（打字指示器） */
const isTyping = ref(false)
/** 是否显示数据库预览弹窗 */
const showDbModal = ref(false)
/** 当前文档ID（上传成功后由后端返回） */
const docId = ref(null)
/** 当前会话ID（首次对话时生成，格式：sess_{timestamp}_{random}） */
const sessionId = ref('')

/** 子组件引用 */
const uploadRef = ref(null)
const chatRef = ref(null)
const projectListRef = ref(null)

/* ══════════════════════════════════════════════════
   消息操作方法
   ══════════════════════════════════════════════════ */

/**
 * 添加一条消息到对话列表
 * @param {'user'|'assistant'|'system'} role - 消息角色
 * @param {string} content - 消息内容（支持HTML）
 */
function addMessage(role, content) {
  messages.value.push({ role, content, time: now() })
}

/**
 * 更新AI状态显示
 * @param {'ready'|'busy'} state - 状态类型
 * @param {string} text - 状态描述文字
 */
function setStatus(state, text) {
  statusState.value = state
  statusText.value = text
}

/* ══════════════════════════════════════════════════
   文件上传处理
   ══════════════════════════════════════════════════ */

/**
 * 处理文件上传完成事件
 * 调用后端上传接口，成功后自动触发AI分析流程
 * @param {{name: string, size: number, file: File}} fileData - 上传的文件信息（含File原始对象）
 */
async function handleFileUploaded(fileData) {
  /* 系统消息：已接收文件 */
  addMessage('system', `📎 已接收文件：<strong>${escapeHtml(fileData.name)}</strong>，正在上传至服务器...`)
  setStatus('busy', '正在上传文档...')

  try {
    /* 调用后端上传接口 */
    const uploadResult = await apiUpload(fileData.file)
    const data = uploadResult.data

    /* 保存文档ID和全文内容，供后续接口使用 */
    docId.value = data.docId
    /* 系统消息：上传成功 */
    addMessage('system', `✅ 文档上传成功，共识别 <strong>${data.pageCount}</strong> 页，开始 AI 智能分析...`)
    setStatus('busy', '正在分析文档...')

    /* 调用后端AI分析接口 */
    const analyzeResult = await apiAnalyze(data.docId, data.content)
    const analysis = analyzeResult.data

    /* 保存分析结果数据 */
    analysisData.value = analysis
    const html = buildAnalysisHtml(analysis)
    addMessage('assistant', html)
    setStatus('ready', '分析完成 — 可继续提问或输出到数据库')
    showActionBar.value = true
    resultCount.value = analysis.keyInfo.length
    chatRef.value?.focusComposer()
  } catch (err) {
    /* 上传或分析失败时提示用户 */
    setStatus('ready', '分析失败 — 请重新上传')
    addMessage('system', `❌ 操作失败：${escapeHtml(err.message)}`)
    showToast(err.message || '文件上传或分析失败', 'error')
  }
}

/**
 * 构建AI分析结果的HTML内容
 * 包含文档摘要和关键信息提取表格
 * @param {Object} data - 分析结果数据
 * @returns {string} 格式化后的HTML字符串
 */
function buildAnalysisHtml(data) {
  let html = `<h4>📋 文档分析结果</h4>`
  html += `<p>${escapeHtml(data.summary)}</p>`
  html += `<h4>🔑 提取的关键信息</h4>`
  html += `<table><thead><tr><th>序号</th><th>类别</th><th>提取内容</th><th>来源章节</th><th>页码</th><th>置信度</th></tr></thead><tbody>`
  data.keyInfo.forEach(item => {
    const tagClass = confidenceTagClass(item.confidence)
    const source = item.source ? escapeHtml(item.source) : '<span style="color:var(--muted)">—</span>'
    const page   = item.page   ? `<code>${escapeHtml(item.page)}</code>` : '<span style="color:var(--muted)">—</span>'
    html += `<tr><td>${item.id}</td><td>${escapeHtml(item.category)}</td><td>${escapeHtml(item.value)}</td><td style="font-size:12px;color:var(--muted)">${source}</td><td>${page}</td><td><span class="tag ${tagClass}">${escapeHtml(item.confidence)}</span></td></tr>`
  })
  html += `</tbody></table>`
  html += `<p style="margin-top:10px;color:var(--muted);font-size:13px">💡 如需调整提取范围或追问细节，请在下方输入框继续提问。</p>`
  return html
}

/* ══════════════════════════════════════════════════
   对话交互处理
   ══════════════════════════════════════════════════ */

/**
 * 处理用户发送消息
 * 添加用户消息后调用后端对话接口获取AI回复
 * @param {string} text - 用户输入的文本
 */
async function handleSend(text) {
  /* 先构建对话消息列表（仅含role和content，与后端ChatRequest.messages格式一致） */
  const chatMessages = messages.value
    .filter(m => m.role === 'user' || m.role === 'assistant')
    .map(m => ({ role: m.role, content: m.content }))
  /* 追加当前用户消息到请求列表 */
  chatMessages.push({ role: 'user', content: text })

  /* 将用户消息添加到UI消息列表 */
  addMessage('user', text)
  setStatus('busy', 'AI 思考中...')
  isTyping.value = true

  try {

    /* 调用后端对话接口，传入docId注入文档上下文 */
    const result = await apiChat(chatMessages, docId.value)
    const replyData = result.data

    isTyping.value = false

    /* 取展示用增量消息中的AI回复内容，存储原始文本（Markdown在MessageItem展示时转换） */
    const aiRaw = replyData.displayMessages?.[0]?.content || '暂无回复'
    addMessage('assistant', aiRaw)
    setStatus('ready', '分析完成 — 可继续提问')
  } catch (err) {
    isTyping.value = false
    addMessage('system', `❌ 对话失败：${escapeHtml(err.message)}`)
    setStatus('ready', '对话失败 — 可重新提问')
    showToast(err.message || '对话请求失败', 'error')
  }
}

/* ══════════════════════════════════════════════════
   数据库操作处理
   ══════════════════════════════════════════════════ */

/**
 * 处理预览数据按钮点击
 * 打开数据库预览弹窗
 */
function handlePreview() {
  if (!analysisData.value) {
    showToast('暂无分析数据', 'warn')
    return
  }
  showDbModal.value = true
}

/**
 * 处理输出到数据库按钮点击
 * 打开弹窗展示业务信息结构说明，让用户确认
 */
function handleOutputDb() {
  if (!docId.value) {
    showToast('请先上传文档', 'warn')
    return
  }
  if (!messages.value.length) {
    showToast('暂无对话内容', 'warn')
    return
  }
  showDbModal.value = true
}

/**
 * 处理确认写入数据库
 * 调用后端extractBusiness接口，由LLM分析对话后提取业务信息入库
 */
async function handleConfirmDb() {
  showDbModal.value = false
  setStatus('busy', '正在通过AI提取业务信息并写入数据库...')

  try {
    /* 把页面已有分析结果和对话上下文传给后端，后端再结合文档原文做全量Tab提取 */
    const chatMessages = buildExtractMessages()

    /* 调用后端业务信息提取入库接口（后端自动读取文档原文，分4步提取） */
    const result = await apiExtractBusiness(docId.value, chatMessages)
    const d = result.data

    /* 构建4步结果消息 */
    const stepIcon = (s) => s && s.startsWith('ok') ? '✅' : (s && s.startsWith('warn') ? '⚠️' : (s ? '❌' : '⏭️'))
    const stepLine = (label, s) => `<div style="margin:4px 0">${stepIcon(s)} <strong>${label}</strong>：${escapeHtml(s || '未执行')}</div>`
    const detailHtml = [
      stepLine('Step1 项目基础信息', d.basicResult),
      stepLine('Step2 实质性条款', d.clauseResult),
      stepLine('Step3 商务资质要求', d.bizResult),
      stepLine('Step4 评分细则', d.scoreResult),
    ].join('')

    const hasOk = [d.basicResult, d.clauseResult, d.bizResult, d.scoreResult].some(s => s && s.startsWith('ok'))
    const hasError = [d.basicResult, d.clauseResult, d.bizResult, d.scoreResult].some(s => s && s.startsWith('error'))
    const hasWarn = [d.basicResult, d.clauseResult, d.bizResult, d.scoreResult].some(s => s && s.startsWith('warn'))
    const summaryIcon = hasError ? (hasOk ? '⚠️' : '❌') : (hasWarn ? '⚠️' : '✅')

    showToast(`${summaryIcon} 入库完成：条款${d.clauseCount || 0}条，资质${d.bizCount || 0}条，评分${d.scoreCount || 0}条`)
    setStatus('ready', '业务信息入库完成')
    addMessage('system', `${summaryIcon} 投标业务信息入库结果（项目ID=<strong>${d.projectId}</strong>）：\n${detailHtml}`)
    /* 刷新项目列表 */
    projectListRef.value?.loadProjects()
  } catch (err) {
    setStatus('ready', '入库失败')
    addMessage('system', `❌ 入库失败：${escapeHtml(err.message)}`)
    showToast(err.message || '业务信息入库失败', 'error')
  }
}

/**
 * 构建输出到数据库时传给后端的上下文。
 * 文档原文由后端按docId读取，这里只补充页面分析结果和用户后续追问。
 */
function buildExtractMessages() {
  const chatMessages = []
  if (analysisData.value) {
    chatMessages.push({
      role: 'assistant',
      content: `页面初始分析结果：\n摘要：${analysisData.value.summary || ''}\n关键信息：${JSON.stringify(analysisData.value.keyInfo || [])}`
    })
  }

  messages.value
    .filter(m => m.role === 'user' || m.role === 'assistant')
    .forEach(m => {
      const content = cleanMessageContent(m.content)
      if (content) {
        chatMessages.push({ role: m.role, content })
      }
    })

  if (chatMessages.length === 0) {
    chatMessages.push({ role: 'user', content: '请完整提取招标文件全部业务信息并写入所有Tab对应数据表。' })
  }
  return chatMessages
}

/**
 * 清理HTML实体和标签，保留可读文本给后端LLM使用。
 */
function cleanMessageContent(content) {
  if (!content) return ''
  return String(content)
    .replace(/<[^>]*>/g, '')
    .replace(/&nbsp;/g, ' ')
    .replace(/&lt;/g, '<')
    .replace(/&gt;/g, '>')
    .replace(/&amp;/g, '&')
    .trim()
}

/* ══════════════════════════════════════════════════
   其他操作处理
   ══════════════════════════════════════════════════ */

/**
 * 处理保存对话记录
 * 调用后端saveChat接口将对话历史写入数据库
 */
async function handleSaveChat() {
  if (!messages.value.length) {
    showToast('暂无对话记录', 'warn')
    return
  }
  setStatus('busy', '正在保存对话记录到数据库...')

  try {
    /* 若sessionId不存在，自动生成（规则：sess_{timestamp}_{random}） */
    if (!sessionId.value) {
      const ts = Date.now()
      const rand = Math.random().toString(36).substring(2, 8)
      sessionId.value = `sess_${ts}_${rand}`
    }

    /* 将消息列表转换为后端SaveChatRequest.messages格式 */
    const chatMessages = messages.value
      .filter(m => m.role === 'user' || m.role === 'assistant')
      .map(m => ({ role: m.role, content: m.content }))

    /* 调用后端保存对话接口 */
    const result = await apiSaveChat(sessionId.value, chatMessages)
    const count = result.data.count

    setStatus('ready', '对话记录已保存')
    addMessage('system', `✅ 已成功将 <strong>${count}</strong> 条对话记录保存到数据库表 <code>chat_history</code>。`)
    showToast('对话记录已保存到数据库')
  } catch (err) {
    setStatus('ready', '保存失败')
    addMessage('system', `❌ 保存失败：${escapeHtml(err.message)}`)
    showToast(err.message || '保存对话记录失败', 'error')
  }
}

/**
 * 处理清空对话
 * 重置所有状态，恢复初始界面
 */
function handleClearChat() {
  if (!confirm('确定清空当前对话吗？')) return
  messages.value = []
  analysisData.value = null
  showActionBar.value = false
  resultCount.value = 0
  /* 重置文档相关状态 */
  docId.value = null
  sessionId.value = ''
  /* 重置上传区 */
  uploadRef.value?.reset()
  setStatus('ready', '就绪 — 请上传 Word 文件开始分析')
  showToast('对话已清空')
}
</script>

<style>
/* ══════════════════════════════════════════════════
   全局CSS变量与基础样式
   ══════════════════════════════════════════════════ */
:root {
  --bg: #f4f7fb;
  --panel: #fff;
  --line: #e2e8f0;
  --text: #0f172a;
  --muted: #64748b;
  --blue: #2563eb;
  --blue-light: #eff6ff;
  --blue-border: #bfdbfe;
  --green: #059669;
  --green-light: #ecfdf5;
  --green-border: #bbf7d0;
  --danger: #dc2626;
  --violet: #7c3aed;
  --amber: #d97706;
  --amber-light: #fffbeb;
  --amber-border: #fde68a;
  --radius: 14px;
}

* { box-sizing: border-box; margin: 0; padding: 0; }

html, body {
  height: 100%;
  font-family: "Microsoft YaHei", "PingFang SC", -apple-system, sans-serif;
  background: linear-gradient(180deg, #eef4ff, var(--bg) 35%);
  color: var(--text);
  font-size: 14px;
  line-height: 1.6;
}

button, input, textarea, select { font: inherit; }
button { cursor: pointer; border: none; }

/* ══════════════════════════════════════════════════
   主布局
   ══════════════════════════════════════════════════ */
.app {
  height: 100%;
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 14px;
  max-width: 960px;
  margin: 0 auto;
}

/* 通用面板样式 */
.panel {
  background: var(--panel);
  border: 1px solid #dde5ef;
  border-radius: 18px;
  box-shadow: 0 14px 32px rgba(15, 23, 42, 0.08);
  overflow: hidden;
}

/* ══════════════════════════════════════════════════
   通用按钮样式
   ══════════════════════════════════════════════════ */
.btn {
  padding: 8px 16px;
  border-radius: 12px;
  font-size: 13px;
  font-weight: 600;
  transition: all 0.15s;
}

/* 主要按钮 - 蓝色 */
.btn-primary { background: var(--blue); color: #fff; }
.btn-primary:hover { background: #1d4ed8; }

/* 次要按钮 - 浅蓝 */
.btn-secondary { background: var(--blue-light); color: var(--blue); }
.btn-secondary:hover { background: #dbeafe; }

/* 成功按钮 - 绿色 */
.btn-success { background: var(--green-light); color: var(--green); border: 1px solid var(--green-border); }
.btn-success:hover { background: #d1fae5; }

/* 危险按钮 - 红色 */
.btn-danger { background: #fef2f2; color: var(--danger); }
.btn-danger:hover { background: #fee2e2; }

/* 警告按钮 - 橙色 */
.btn-amber { background: var(--amber-light); color: var(--amber); border: 1px solid var(--amber-border); }
.btn-amber:hover { background: #fef3c7; }
</style>
