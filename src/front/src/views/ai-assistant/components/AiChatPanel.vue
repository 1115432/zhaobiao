<template>

  <!-- AI 对话面板：对接 /ai-assistant/chat 会话与 SSE 流式问答 -->

  <div class="ai-chat-panel" :class="{ open: visible }">

    <div class="acp-hd">

      <span class="acp-title">AI 助手</span>

      <el-select v-model="selectedModel" size="mini" class="model-sel" popper-class="ai-model-popper" @change="handleModelChange">

        <el-option v-for="m in models" :key="m.value" :label="m.label" :value="m.value" />

      </el-select>

      <button type="button" class="acp-btn" @click="handleNewChat">+ 新对话</button>

      <button type="button" class="acp-close" @click="$emit('update:visible', false)">×</button>

    </div>



    <div class="ai-tabs">

      <div

        v-for="tab in tabs"

        :key="tab.key"

        class="ait"

        :class="{ active: activeTab === tab.key }"

        @click="activeTab = tab.key"

      >

        {{ tab.label }}

      </div>

    </div>



    <!-- 无项目 ID 时提示 -->

    <div v-if="!projectId" class="acp-tip">请先选择或关联投标项目后再使用 AI 助手</div>



    <!-- 对话 Tab -->

    <div v-show="activeTab === 'chat'" class="ai-tabp show">

      <div v-if="mountedKbCount === 0 && projectId" class="rag-tip">

        当前项目未挂载知识库，回答仅基于解析结果。

        <a href="javascript:;" @click="goMount">前往挂载 →</a>

      </div>

      <div ref="chatMsgs" class="chat-msgs">

        <div

          v-for="msg in messages"

          :key="msg.id"

          class="cmsg"

          :class="{ user: msg.role === 'user' }"

        >

          <div class="cmsg-av" :class="msg.role === 'user' ? 'av-user' : 'av-bot'">

            <span class="cmsg-av-text">{{ msg.role === 'user' ? '我' : 'AI' }}</span>

          </div>

          <div class="cmsg-body">

            <div class="cmsg-meta">

              <template v-if="msg.role !== 'user'">{{ msg.modelLabel || currentModelLabel }} · {{ msg.time }}</template>

              <template v-else>{{ msg.time }}</template>

            </div>

            <div v-if="msg.role === 'user'" class="cmsg-bubble">{{ msg.content }}</div>
            <div v-else class="cmsg-bubble" v-html="formatContent(msg.content)" />

            <div v-if="msg.ragRefs && msg.ragRefs.length" class="rag-refs">

              <span v-for="(ref, idx) in msg.ragRefs" :key="idx" class="rag-tag" :title="ref.snippet">

                📚 {{ ref.kbName }}<template v-if="ref.sourceFile"> · {{ ref.sourceFile }}</template>

              </span>

            </div>

          </div>

        </div>

      </div>

      <div class="disclaimer">AI 回答仅供参考，关键决策请结合人工判断。</div>

      <div class="chat-ia">

        <div class="chat-ctx">

          <el-select v-model="contextMode" size="mini" style="width:100%">

            <el-option label="全局对话（不关联具体文件）" value="global" />

            <el-option

              :label="fileContextLabel"

              value="file"

              :disabled="!parseResultId"

            />

          </el-select>

        </div>

        <div class="chat-row">

          <textarea

            v-model="inputText"

            class="chat-ta"

            :disabled="!projectId || generating"

            placeholder="输入问题，Ctrl+Enter 发送..."

            @keydown.ctrl.enter.prevent="handleSend"

          />

          <button

            v-if="generating"

            type="button"

            class="chat-stop"

            @click="handleStop"

          >

            停止

          </button>

          <button

            v-else

            type="button"

            class="chat-send"

            :disabled="!projectId"

            @click="handleSend"

          >

            发送

          </button>

        </div>

      </div>

    </div>



    <!-- 历史 Tab -->

    <div v-show="activeTab === 'hist'" class="ai-tabp show">

      <div class="hist-search">

        <input v-model="histSearch" type="text" placeholder="搜索历史对话..." @input="debounceLoadHistory">

      </div>

      <div class="hist-list">

        <div

          v-for="item in history"

          :key="item.id"

          class="hitem"

          :class="{ sel: currentSessionId === item.id }"

          @click="handleRestoreSession(item)"

        >

          <div class="hi-ttl">{{ item.title }}</div>

          <div class="hi-sub">

            <span>{{ modelLabel(item.modelCode) }} · {{ item.messageCount || 0 }}条</span>

            <span>{{ formatDateTime(item.updateTime) }}</span>

          </div>

          <div class="hi-actions" @click.stop>

            <button type="button" class="hi-btn" @click="handleRenameSession(item)">重命名</button>

            <button type="button" class="hi-btn danger" @click="handleDeleteSession(item)">删除</button>

          </div>

        </div>

        <div v-if="!history.length && projectId" class="hist-empty">暂无历史对话</div>

      </div>

    </div>

  </div>

</template>



<script>

import {

  CHAT_MODELS,

  listChatSessions,

  createChatSession,

  renameChatSession,

  deleteChatSession,

  getChatMessages,

  stopChatGeneration

} from '@/api/ai-assistant'

import { streamChatSend } from '@/utils/ai-chat-sse'



/** localStorage 键：记住用户上次选用的模型 */

const MODEL_STORAGE_KEY = 'ai_chat_model'



/** 欢迎引导文案（新建对话时展示） */

const WELCOME_HTML = '您好！我可以帮您：<br>• 废标风险分析<br>• 评分标准详解<br>• 资质要求查询<br>• 投标策略建议<br><br>请问您想了解哪方面？'



/**

 * AI 对话面板组件

 * 对接后端 /ai-assistant/chat 全套接口，SSE 流式渲染 AI 回复

 */

export default {

  name: 'AiChatPanel',

  props: {

    /** 面板是否展开 */

    visible: { type: Boolean, default: true },

    /** 当前投标项目 ID */

    projectId: { type: String, default: '' },

    /** 当前选中解析文件 ID（parseResultId） */

    parseResultId: { type: String, default: '' },

    /** 解析状态：parsed / parsing / failed */

    parseStatus: { type: String, default: '' },

    /** 当前选中文件名，用于上下文下拉展示 */

    activeFileName: { type: String, default: '' },

    /** 已挂载知识库数量，0 时展示 RAG 降级提示 */

    mountedKbCount: { type: Number, default: 0 }

  },

  data() {

    return {

      models: CHAT_MODELS,

      selectedModel: localStorage.getItem(MODEL_STORAGE_KEY) || 'deepseek',

      tabs: [

        { key: 'chat', label: '对话' },

        { key: 'hist', label: '历史' }

      ],

      activeTab: 'chat',

      messages: [],

      contextMode: 'file',

      inputText: '',

      history: [],

      currentSessionId: '',

      histSearch: '',

      generating: false,

      currentTaskId: '',

      histDebounceTimer: null

    }

  },

  computed: {

    /**

     * 当前模型显示名

     * @returns {string}

     */

    currentModelLabel() {

      return this.modelLabel(this.selectedModel)

    },

    /**

     * 文件上下文下拉标签文案

     * @returns {string}

     */

    fileContextLabel() {

      if (!this.activeFileName) return '当前解析文件（请先选择文件）'

      return '当前解析文件：' + this.activeFileName

    }

  },

  watch: {

    /** 项目切换时重置并加载历史 */

    projectId(val) {

      if (val) {

        this.loadHistory()

      } else {

        this.history = []

      }

    },

    /** 文件切换时默认关联当前文件上下文 */

    parseResultId(val) {

      if (val) {

        this.contextMode = 'file'

      }

    },

    /** 切换到历史 Tab 时刷新列表 */

    activeTab(val) {

      if (val === 'hist' && this.projectId) {

        this.loadHistory()

      }

    }

  },

  mounted() {

    if (this.projectId) {

      this.loadHistory()

    }

    this.resetToWelcome()

  },

  methods: {

    /**

     * 根据 modelCode 获取展示标签

     * @param {string} code 模型编码

     * @returns {string}

     */

    modelLabel(code) {

      const m = this.models.find(item => item.value === code)

      return m ? m.label : (code || '')

    },



    /**

     * 格式化消息内容为 HTML（保留换行）

     * @param {string} text 原始文本

     * @returns {string}

     */

    formatContent(text) {

      if (!text) return ''
      let html = String(text)
      // 先将现有的 <br> 或 <br/> 替换为 \n 统一处理
      html = html.replace(/<br\s*\/?>/gi, '\n')
      // 转义 HTML
      html = html.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')
      // 代码块 ```...```
      html = html.replace(/```([\s\S]*?)```/g, function(m, code) {
        return '<pre class="md-code-block"><code>' + code.replace(/^\n|\n$/g, '') + '</code></pre>'
      })
      // 行内代码 `...`
      html = html.replace(/`([^`]+)`/g, '<code class="md-inline-code">$1</code>')
      // 标题 ### / ## / #
      html = html.replace(/^### (.+)$/gm, '<div class="md-h3">$1</div>')
      html = html.replace(/^## (.+)$/gm, '<div class="md-h2">$1</div>')
      html = html.replace(/^# (.+)$/gm, '<div class="md-h1">$1</div>')
      // 粗体 **...**
      html = html.replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>')
      // 斜体 *...*
      html = html.replace(/\*(.+?)\*/g, '<em>$1</em>')
      // 无序列表 - ...
      html = html.replace(/^- (.+)$/gm, '<div class="md-li">• $1</div>')
      // 有序列表 1. ...
      html = html.replace(/^\d+\. (.+)$/gm, '<div class="md-li-ol">$1</div>')
      // 分隔线 ---
      html = html.replace(/^---+$/gm, '<hr class="md-hr">')
      // 表格简单支持
      html = html.replace(/^(\|.+)\|$/gm, function(m, row) {
        const cells = row.split('|').map(c => c.trim())
        return '<div class="md-table-row">' + cells.map(c => '<span class="md-table-cell">' + c + '</span>').join('') + '</div>'
      })
      // 换行
      html = html.replace(/\n/g, '<br>')
      // 清理 pre 内多余 br
      html = html.replace(/<pre class="md-code-block">([\s\S]*?)<\/pre>/g, function(m, inner) {
        return '<pre class="md-code-block"><code>' + inner.replace(/<br>/g, '\n') + '</code></pre>'
      })
      return html

    },



    /**

     * 格式化日期时间为 MM-DD HH:mm

     * @param {string} dateStr 后端时间字符串

     * @returns {string}

     */

    formatDateTime(dateStr) {

      if (!dateStr) return ''

      const d = new Date(dateStr.replace(/-/g, '/'))

      if (isNaN(d.getTime())) return dateStr

      const mm = String(d.getMonth() + 1).padStart(2, '0')

      const dd = String(d.getDate()).padStart(2, '0')

      const hh = String(d.getHours()).padStart(2, '0')

      const mi = String(d.getMinutes()).padStart(2, '0')

      return mm + '-' + dd + ' ' + hh + ':' + mi

    },



    /**

     * 格式化当前时间为 HH:mm

     * @returns {string}

     */

    formatTime() {

      const d = new Date()

      return String(d.getHours()).padStart(2, '0') + ':' + String(d.getMinutes()).padStart(2, '0')

    },



    /**

     * 将后端消息 VO 转为面板展示结构

     * @param {Object} msg 后端消息

     * @returns {Object}

     */

    normalizeMessage(msg) {

      return {

        id: String(msg.id),

        role: msg.role === 'user' ? 'user' : 'bot',

        content: msg.content || '',

        modelLabel: this.modelLabel(msg.modelCode),

        ragRefs: msg.ragRefs || [],

        time: this.formatDateTime(msg.createTime) || this.formatTime()

      }

    },



    /**

     * 重置为欢迎引导消息（新建对话）

     */

    resetToWelcome() {

      this.currentSessionId = ''

      this.messages = [{

        id: 'welcome',

        role: 'bot',

        modelLabel: this.currentModelLabel,

        time: this.formatTime(),

        content: WELCOME_HTML

      }]

    },



    /**

     * 模型切换写入 localStorage（BR-004：仅影响后续发送）

     */

    handleModelChange() {

      localStorage.setItem(MODEL_STORAGE_KEY, this.selectedModel)

    },



    /**

     * 新建对话：调用后端创建会话并展示欢迎语

     */

    async handleNewChat() {

      if (!this.projectId) {

        this.$message.warning('请先关联投标项目')

        return

      }

      try {

        const res = await createChatSession({

          projectId: this.projectId,

          parseResultId: this.contextMode === 'file' ? this.parseResultId || undefined : undefined,

          contextMode: this.contextMode,

          modelCode: this.selectedModel,

          title: '新对话'

        })

        this.currentSessionId = res.data != null ? String(res.data) : ''

        this.resetToWelcome()

        this.inputText = ''

        this.activeTab = 'chat'

        this.loadHistory()

      } catch (e) {

        this.$message.error('新建对话失败')

      }

    },



    /**

     * 加载历史会话列表

     */

    async loadHistory() {

      if (!this.projectId) return

      try {

        const res = await listChatSessions({

          projectId: this.projectId,

          keyword: this.histSearch.trim() || undefined

        })

        this.history = (res.data || []).map(item => ({

          ...item,

          id: String(item.id)

        }))

      } catch (e) {

        this.history = []

      }

    },



    /**

     * 历史搜索防抖

     */

    debounceLoadHistory() {

      if (this.histDebounceTimer) clearTimeout(this.histDebounceTimer)

      this.histDebounceTimer = setTimeout(() => this.loadHistory(), 400)

    },



    /**

     * 恢复历史会话消息

     * @param {Object} item 会话项

     */

    async handleRestoreSession(item) {

      this.currentSessionId = item.id

      this.selectedModel = item.modelCode || this.selectedModel

      this.contextMode = item.contextMode || 'global'

      this.activeTab = 'chat'

      try {

        const res = await getChatMessages(item.id)

        const rows = res.data || []

        this.messages = rows.map(m => this.normalizeMessage(m))

        if (!this.messages.length) {

          this.resetToWelcome()

        }

        this.$nextTick(() => this.scrollToBottom())

      } catch (e) {

        this.$message.error('加载历史消息失败')

      }

    },



    /**

     * 重命名历史会话

     * @param {Object} item 会话项

     */

    handleRenameSession(item) {

      this.$prompt('请输入新标题', '重命名对话', {

        confirmButtonText: '确定',

        cancelButtonText: '取消',

        inputValue: item.title,

        inputPlaceholder: '对话标题'

      }).then(async ({ value }) => {

        if (!value || !value.trim()) return

        await renameChatSession(item.id, value.trim())

        this.$message.success('重命名成功')

        this.loadHistory()

      }).catch(() => {})

    },



    /**

     * 删除历史会话（需确认）

     * @param {Object} item 会话项

     */

    handleDeleteSession(item) {

      this.$confirm('确定删除该对话？删除后不可恢复。', '删除确认', {

        type: 'warning'

      }).then(async () => {

        await deleteChatSession(item.id)

        if (this.currentSessionId === item.id) {

          this.resetToWelcome()

        }

        this.$message.success('已删除')

        this.loadHistory()

      }).catch(() => {})

    },



    /**

     * 发送用户消息并通过 SSE 接收 AI 流式回复

     */

    async handleSend() {

      const text = this.inputText.trim()

      if (!text || !this.projectId || this.generating) return



      // BR-002：file 模式且未解析完成时前端预提示

      if (this.contextMode === 'file' && this.parseStatus && this.parseStatus !== 'parsed') {

        this.$message.warning('请先完成文件解析，或切换为全局对话模式')

        return

      }

      if (this.contextMode === 'file' && !this.parseResultId) {

        this.$message.warning('请先选择已解析文件，或切换为全局对话')

        return

      }



      const userMsg = {

        id: 'u-' + Date.now(),

        role: 'user',

        time: this.formatTime(),

        content: text

      }

      this.messages.push(userMsg)

      this.inputText = ''

      this.generating = true

      this.currentTaskId = ''

      this.$nextTick(() => this.scrollToBottom())



      const assistantId = 'a-' + Date.now()

      let assistantContent = ''

      this.messages.push({

        id: assistantId,

        role: 'bot',

        modelLabel: this.currentModelLabel,

        time: this.formatTime(),

        content: '...'

      })



      const payload = {

        sessionId: this.currentSessionId || undefined,

        projectId: this.projectId,

        parseResultId: this.contextMode === 'file' ? this.parseResultId : undefined,

        contextMode: this.contextMode,

        modelCode: this.selectedModel,

        content: text

      }



      try {

        await streamChatSend(payload, {

          onStart: (event) => {

            this.currentTaskId = event.taskId ? String(event.taskId) : ''

          },

          onChunk: (event) => {

            assistantContent += event.content || ''

            this.updateStreamingAssistant(assistantId, assistantContent)

          },

          onDone: async (event) => {

            this.generating = false

            this.currentTaskId = ''

            if (event.messageId) {

              this.finalizeAssistantMessage(assistantId, assistantContent, event.ragRefs || [])

            }

            if (!this.currentSessionId) {

              await this.syncSessionIdAfterSend()

            }

            this.loadHistory()

          },

          onError: (event) => {

            this.generating = false

            this.currentTaskId = ''

            this.$message.warning(event.msg || '发送失败')

            this.removeMessageById(assistantId)

          }

        })

      } catch (e) {

        this.generating = false

        this.$message.error('对话请求失败，请稍后重试')

      } finally {

        this.generating = false

        this.$nextTick(() => this.scrollToBottom())

      }

    },



    /**

     * 流式更新 assistant 占位消息

     * @param {string} id 临时消息 ID

     * @param {string} content 累积内容

     */

    updateStreamingAssistant(id, content) {

      const idx = this.messages.findIndex(m => m.id === id)

      const row = {

        id,

        role: 'bot',

        modelLabel: this.currentModelLabel,

        time: this.formatTime(),

        content: content || '...'

      }

      if (idx >= 0) {

        this.$set(this.messages, idx, row)

      } else {

        this.messages.push(row)

      }

      this.$nextTick(() => this.scrollToBottom())

    },



    /**

     * SSE 完成后固化 assistant 消息（含 ragRefs）

     * @param {string} tempId 临时 ID

     * @param {string} content 完整内容

     * @param {Array} ragRefs 知识引用

     */

    finalizeAssistantMessage(tempId, content, ragRefs) {

      const idx = this.messages.findIndex(m => m.id === tempId)

      const row = {

        id: tempId,

        role: 'bot',

        modelLabel: this.currentModelLabel,

        time: this.formatTime(),

        content,

        ragRefs

      }

      if (idx >= 0) {

        this.$set(this.messages, idx, row)

      } else {

        this.messages.push(row)

      }

    },



    /**

     * 按 ID 移除消息（错误回滚用）

     * @param {string} id 消息 ID

     */

    removeMessageById(id) {

      this.messages = this.messages.filter(m => m.id !== id)

    },



    /**

     * 中止当前 SSE 生成任务

     */

    async handleStop() {

      if (!this.currentTaskId) return

      try {

        await stopChatGeneration(this.currentTaskId)

        this.$message.info('已停止生成')

      } catch (e) {

        this.$message.error('停止失败')

      } finally {

        this.generating = false

        this.currentTaskId = ''

      }

    },



    /**

     * 滚动消息区到底部

     */

    scrollToBottom() {

      const el = this.$refs.chatMsgs

      if (el) el.scrollTop = el.scrollHeight

    },



    /**

     * 首次发送后同步自动创建的 sessionId

     */

    async syncSessionIdAfterSend() {

      try {

        const res = await listChatSessions({ projectId: this.projectId })

        const rows = res.data || []

        if (rows.length) {

          this.currentSessionId = String(rows[0].id)

        }

      } catch (e) {

        /* 同步失败不影响对话展示 */

      }

    },



    /**

     * 跳转知识库挂载管理页

     */

    goMount() {

      this.$router.push('/knowledge/mount')

    }

  }

}

</script>



<style lang="scss" scoped>

.ai-chat-panel {

  width: 0;

  flex-shrink: 0;

  background: #fff;

  border-left: 1px solid #dce3ef;

  display: flex;

  flex-direction: column;

  overflow: hidden;

  transition: width 0.2s ease;

  &.open { width: 380px; }

}

.acp-hd {

  background: #1c3a6e;

  color: #fff;

  padding: 10px 12px;

  display: flex;

  align-items: center;

  gap: 8px;

  flex-shrink: 0;

}

.acp-title { font-size: 13px; font-weight: 700; flex: 1; white-space: nowrap; }

.acp-tip {

  padding: 12px;

  font-size: 12px;

  color: #999;

  text-align: center;

}

.model-sel {

  max-width: 110px;

  ::v-deep .el-input__inner {

    background: rgba(255, 255, 255, 0.15);

    border-color: rgba(255, 255, 255, 0.3);

    color: #fff;

    font-size: 11px;

    height: 24px;

    line-height: 24px;

  }

  ::v-deep .el-input__icon { color: #fff; }

}

.acp-btn {

  background: rgba(255, 255, 255, 0.15);

  border: 1px solid rgba(255, 255, 255, 0.3);

  color: #fff;

  border-radius: 2px;

  padding: 3px 8px;

  font-size: 11px;

  cursor: pointer;

  white-space: nowrap;

  &:hover { background: rgba(255, 255, 255, 0.25); }

}

.acp-close {

  background: none;

  border: none;

  color: #fff;

  font-size: 20px;

  cursor: pointer;

  line-height: 1;

  padding: 0 2px;

}

.ai-tabs {

  display: flex;

  border-bottom: 1px solid #e0e6f0;

  background: #f9fafb;

  flex-shrink: 0;

}

.ait {

  flex: 1;

  padding: 8px 0;

  text-align: center;

  font-size: 12px;

  color: #777;

  cursor: pointer;

  border-bottom: 2px solid transparent;

  &.active { color: #1c3a6e; font-weight: 700; border-bottom-color: #e07b3a; }

}

.ai-tabp {

  flex: 1;

  flex-direction: column;

  overflow: hidden;

  display: flex;

}

.rag-tip {

  padding: 6px 12px;

  font-size: 11px;

  color: #8a5fc8;

  background: #f9f5ff;

  border-bottom: 1px solid #e8dff5;

  a { color: #4a7fc1; margin-left: 4px; }

}

.disclaimer {

  padding: 4px 12px;

  font-size: 10px;

  color: #aaa;

  border-top: 1px solid #f0f0f0;

  flex-shrink: 0;

}

.chat-msgs {

  flex: 1;

  overflow-y: auto;

  padding: 10px 12px;

  &::-webkit-scrollbar { width: 4px; }

  &::-webkit-scrollbar-thumb { background: #ddd; border-radius: 2px; }

}

.cmsg {

  margin-bottom: 10px;

  display: flex;

  gap: 8px;

  align-items: flex-start;

  &.user { flex-direction: row-reverse; }

}

.cmsg-av {

  width: 28px;

  height: 28px;

  min-width: 28px;

  min-height: 28px;

  border-radius: 50%;

  display: flex;

  align-items: center;

  justify-content: center;

  flex-shrink: 0;

  overflow: hidden;

  box-sizing: border-box;

}

.cmsg-av-text {

  font-size: 9px;

  font-weight: 700;

  line-height: 1;

  letter-spacing: -0.3px;

  white-space: nowrap;

}

.av-bot { background: #e07b3a; color: #fff; }

.av-user { background: #1c3a6e; color: #fff; }

.cmsg-body { max-width: 82%; }

.cmsg-meta { font-size: 10px; color: #bbb; margin-bottom: 3px; }

.cmsg.user .cmsg-meta { text-align: right; }

.cmsg-bubble {

  background: #f5f7fc;

  border-radius: 6px;

  padding: 10px 12px;

  font-size: 13px;

  line-height: 1.7;

  color: #333;

  max-height: 320px;

  overflow-y: auto;

  word-break: break-word;

  &::-webkit-scrollbar { width: 4px; }
  &::-webkit-scrollbar-thumb { background: #ccc; border-radius: 2px; }
  &::-webkit-scrollbar-track { background: transparent; }

  &.typing { color: #999; font-style: italic; }

  // Markdown 渲染样式
  .md-h1 { font-size: 15px; font-weight: 700; color: #1c3a6e; margin: 8px 0 4px; }
  .md-h2 { font-size: 14px; font-weight: 700; color: #2a5ab8; margin: 6px 0 3px; }
  .md-h3 { font-size: 13px; font-weight: 600; color: #3a6fcf; margin: 5px 0 2px; }
  .md-li { padding-left: 6px; margin: 2px 0; }
  .md-li-ol { padding-left: 6px; margin: 2px 0; }
  .md-hr { border: none; border-top: 1px solid #e0e6f0; margin: 8px 0; }
  .md-inline-code {
    background: #eef1f8; color: #c45757; padding: 1px 4px; border-radius: 3px; font-size: 12px;
    font-family: Consolas, Monaco, monospace;
  }
  .md-code-block {
    background: #1e1e2e; color: #cdd6f4; border-radius: 4px; padding: 10px 12px;
    margin: 6px 0; font-size: 12px; line-height: 1.5; overflow-x: auto;
    font-family: Consolas, Monaco, monospace;
    code { background: none; color: inherit; padding: 0; font-size: inherit; }
  }
  .md-table-row { display: flex; gap: 0; border-bottom: 1px solid #e8edf5; }
  .md-table-cell {
    flex: 1; padding: 4px 8px; font-size: 12px; min-width: 60px;
    border-right: 1px solid #e8edf5;
    &:last-child { border-right: none; }
  }
  strong { color: #1c3a6e; }
  em { color: #666; }

}

.cmsg.user .cmsg-bubble { background: #1c3a6e; color: #fff; max-height: 160px; }

.rag-refs {

  margin-top: 4px;

  display: flex;

  flex-wrap: wrap;

  gap: 4px;

}

.rag-tag {

  font-size: 10px;

  padding: 2px 6px;

  background: #f3eeff;

  color: #8a5fc8;

  border-radius: 2px;

  border: 1px solid #e0d4f5;

}

.chat-ia {

  padding: 8px 12px;

  border-top: 1px solid #e0e6f0;

  flex-shrink: 0;

}

.chat-ctx { margin-bottom: 6px; }

.chat-row { display: flex; gap: 6px; }

.chat-ta {

  flex: 1;

  border: 1px solid #ccc;

  border-radius: 2px;

  padding: 6px 8px;

  font-size: 12px;

  outline: none;

  resize: none;

  height: 56px;

  font-family: inherit;

  &:focus { border-color: #4a7fc1; }

  &:disabled { background: #f5f5f5; }

}

.chat-send {

  background: #1c3a6e;

  color: #fff;

  border: none;

  border-radius: 2px;

  padding: 0 14px;

  font-size: 12px;

  cursor: pointer;

  white-space: nowrap;

  &:hover { background: #254d91; }

  &:disabled { opacity: 0.5; cursor: not-allowed; }

}

.chat-stop {

  background: #c45757;

  color: #fff;

  border: none;

  border-radius: 2px;

  padding: 0 14px;

  font-size: 12px;

  cursor: pointer;

  white-space: nowrap;

  &:hover { background: #a04040; }

}

.hist-search {

  padding: 8px 12px;

  border-bottom: 1px solid #f0f0f0;

  flex-shrink: 0;

  input {

    width: 100%;

    border: 1px solid #ddd;

    border-radius: 2px;

    padding: 4px 8px;

    font-size: 12px;

    outline: none;

  }

}

.hist-list { flex: 1; overflow-y: auto; }

.hist-empty {

  padding: 20px;

  text-align: center;

  font-size: 12px;

  color: #aaa;

}

.hitem {

  padding: 9px 14px;

  border-bottom: 1px solid #f5f5f5;

  cursor: pointer;

  border-left: 3px solid transparent;

  &:hover { background: #f7f9fc; }

  &.sel { background: #eaf0fc; border-left-color: #e07b3a; padding-left: 11px; }

}

.hi-ttl { font-size: 12px; font-weight: 600; color: #333; margin-bottom: 3px; line-height: 1.4; }

.hi-sub { font-size: 11px; color: #aaa; display: flex; justify-content: space-between; }

.hi-actions {

  margin-top: 4px;

  display: flex;

  gap: 8px;

}

.hi-btn {

  background: none;

  border: none;

  font-size: 10px;

  color: #4a7fc1;

  cursor: pointer;

  padding: 0;

  &.danger { color: #c45757; }

}

</style>

