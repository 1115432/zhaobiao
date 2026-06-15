<template>
  <div class="collab-editor">
    <div ref="editor" :style="styles"></div>
    <div v-if="statusText" class="collab-status" :class="statusClass">{{ statusText }}</div>
  </div>
</template>

<script>
import * as Y from 'yjs'
import { WebsocketProvider } from 'y-websocket'
import { QuillBinding } from 'y-quill'
import Quill from 'quill'
import 'quill/dist/quill.snow.css'
import { getToken } from '@/utils/auth'

/** 用户头像颜色池（与协同编辑页 Demo 保持一致） */
const USER_COLORS = [
  '#1c3a6e', '#25aac4', '#3aad6e', '#8a5fc8', '#e07b3a',
  '#c45757', '#4a7fc1', '#2d8c5a', '#d4a843', '#7b6db5'
]

/**
 * 根据用户名哈希生成固定头像颜色
 * BUG修复：Awareness 需要为每个在线用户附带 color 字段，供工具栏头像展示
 */
function getUserColor(name) {
  let hash = 0
  for (let i = 0; i < name.length; i++) {
    hash = name.charCodeAt(i) + ((hash << 5) - hash)
  }
  return USER_COLORS[Math.abs(hash) % USER_COLORS.length]
}

export default {
  name: 'CollabEditor',
  props: {
    /* 文档唯一标识（对应Yjs room名） */
    docName: {
      type: String,
      default: ''
    },
    /* WebSocket服务地址 */
    wsUrl: {
      type: String,
      default: 'ws://localhost:1234'
    },
    /* 高度 */
    height: {
      type: Number,
      default: null
    },
    /* 最小高度 */
    minHeight: {
      type: Number,
      default: 500
    },
    /* 只读 */
    readOnly: {
      type: Boolean,
      default: false
    },
    /* 初始HTML内容（仅文档首次加载时使用） */
    initialContent: {
      type: String,
      default: ''
    }
  },
  data() {
    return {
      Quill: null,
      ydoc: null,
      provider: null,
      binding: null,
      statusText: '',
      statusClass: '',
      connected: false,
      connectionTimer: null,
      fallbackMode: false,
      /* 初始化阶段标志，防止初始化时的内容变化事件覆盖已加载的内容 */
      _initializing: false,
      /* WS 同步完成后是否已写入 DB 内容，防止重复覆盖 */
      _contentApplied: false,
      /* sync 事件回调引用，销毁时需解绑 */
      _syncHandler: null,
      /* Awareness 变化回调引用，销毁时需解绑 */
      _awarenessChangeHandler: null
    }
  },
  computed: {
    styles() {
      let style = {}
      if (this.minHeight) {
        style.minHeight = `${this.minHeight}px`
      }
      if (this.height) {
        style.height = `${this.height}px`
      }
      return style
    }
  },
  watch: {
    docName(newVal, oldVal) {
      if (newVal !== oldVal) {
        this.reconnect(newVal)
      }
    }
  },
  mounted() {
    if (this.docName) {
      this.initCollab()
    }
  },
  beforeDestroy() {
    this.destroyCollab()
  },
  methods: {
    /** 初始化协同编辑 */
    initCollab() {
      if (!this.docName) {
        this.statusText = '请先选择文档'
        this.statusClass = 'status-warning'
        return
      }

      // 标记初始化开始，防止content-change事件覆盖已加载的内容
      this._initializing = true

      // BUG修复：清空编辑器DOM，防止切换文档时Quill工具栏嵌套
      // Quill的toolbar是作为ref元素的兄弟节点创建的，需要清理父元素下的所有旧DOM
      const editorEl = this.$refs.editor
      if (editorEl && editorEl.parentNode) {
        // 移除父元素下除ref元素和status元素外的所有旧Quill DOM
        const parent = editorEl.parentNode
        const children = Array.from(parent.children)
        children.forEach(child => {
          // 保留当前ref元素和状态显示元素
          if (child !== editorEl && !child.classList.contains('collab-status')) {
            parent.removeChild(child)
          }
        })
        // 清空ref元素自身的内容
        editorEl.innerHTML = ''
        editorEl.className = ''
      }

      // 1. 创建Yjs文档
      this.ydoc = new Y.Doc()

      // 2. 创建Quill编辑器
      this.Quill = new Quill(editorEl, {
        theme: 'snow',
        placeholder: '开始协同编辑...',
        readOnly: this.readOnly,
        modules: {
          toolbar: [
            ['bold', 'italic', 'underline', 'strike'],
            ['blockquote', 'code-block'],
            [{ list: 'ordered' }, { list: 'bullet' }],
            [{ indent: '-1' }, { indent: '+1' }],
            [{ size: ['small', false, 'large', 'huge'] }],
            [{ header: [1, 2, 3, 4, 5, 6, false] }],
            [{ color: [] }, { background: [] }],
            [{ align: [] }],
            ['clean'],
            ['link', 'image']
          ]
        }
      })

      // 3. 获取Yjs共享文本类型
      const ytext = this.ydoc.getText('quill')

      // 4. 创建WebSocket连接（不在连接前注入 initialContent，避免与服务端 room 残留状态 CRDT 合并）
      this.provider = new WebsocketProvider(
        this.wsUrl,
        this.docName,
        this.ydoc,
        {
          connect: true,
          params: { token: getToken() }
        }
      )

      // 6. 接入 Yjs Awareness：在线成员由 WebSocket 会话实时同步，不依赖后端 HTTP 接口
      this.setupAwareness()

      // 7. 监听连接状态
      this.provider.on('status', ({ status }) => {
        this.connected = status === 'connected'
        // BUG修复：连接成功后清除超时计时器
        if (status === 'connected' && this.connectionTimer) {
          clearTimeout(this.connectionTimer)
          this.connectionTimer = null
        }
        switch (status) {
          case 'connected':
            this.fallbackMode = false
            this.statusText = '已连接 - 实时协同中'
            this.statusClass = 'status-connected'
            // 连接成功后设置本地 Awareness 用户信息，触发在线人数更新
            this.setLocalAwarenessUser()
            break
          case 'connecting':
            this.statusText = '连接中...'
            this.statusClass = 'status-connecting'
            break
          case 'disconnected':
            if (!this.fallbackMode) {
              this.statusText = '已断开 - 离线模式'
              this.statusClass = 'status-disconnected'
            }
            // 断开后清空在线成员列表
            this.$emit('members-change', [])
            break
        }
        this.$emit('connection-change', status)
      })

      // BUG修复：WebSocket连接超时5秒后自动降级为离线编辑模式
      this.connectionTimer = setTimeout(() => {
        if (!this.connected && this.provider) {
          this.fallbackMode = true
          this.provider.disconnect()
          this.statusText = '离线编辑模式'
          this.statusClass = 'status-disconnected'
          this.$emit('connection-change', 'disconnected')
          // 离线模式下可能收不到 sync，仍需用 DB 内容覆盖编辑器
          this.finishInitialization()
        }
      }, 5000)

      // 8. 绑定Quill与Yjs
      this.binding = new QuillBinding(ytext, this.Quill, this.provider.awareness)

      // 9. 监听内容变化（初始化阶段不触发，避免覆盖已加载的内容）
      this.ydoc.on('update', () => {
        if (!this._initializing) {
          this.$emit('content-change', this.getHTML())
        }
      })

      // 10. WS 同步完成后再写入 DB 内容，整量替换而非 CRDT 合并
      this._contentApplied = false
      this._syncHandler = (isSynced) => {
        if (isSynced) {
          this.finishInitialization()
        }
      }
      this.provider.on('sync', this._syncHandler)
      if (this.provider.synced) {
        this.finishInitialization()
      }
    },

    /**
     * WS 同步完成后一次性写入数据库内容
     * BUG修复：切回同一 docName 时服务端 Yjs room 有残留，必须在 synced 后整量覆盖
     */
    finishInitialization() {
      if (this._contentApplied || !this.Quill) return
      this._contentApplied = true
      this.applyContentOverlay(this.initialContent)
      this.$emit('ready')
    },

    /**
     * 整量替换编辑器与 Yjs 共享文本，避免 CRDT 合并导致内容倍增
     * BUG修复：ytext.delete + setContents 实现覆盖语义，禁止 applyDelta 合并写入
     */
    applyContentOverlay(html) {
      if (!this.Quill || !this.ydoc) return
      const ytext = this.ydoc.getText('quill')
      this._initializing = true
      try {
        // 先清空 Yjs 共享文本，断开与服务端残留状态的合并链路
        if (ytext.length > 0) {
          this.ydoc.transact(() => {
            ytext.delete(0, ytext.length)
          })
        }
        // 整量写入数据库内容，silent 避免中间态触发 content-change
        if (html) {
          const delta = this.Quill.clipboard.convert(html)
          if (delta) {
            this.Quill.setContents(delta, 'silent')
          }
        } else {
          this.Quill.setContents({ ops: [{ insert: '\n' }] }, 'silent')
        }
      } catch (e) {
        console.warn('[CollabEditor] 覆盖内容失败:', e)
      } finally {
        this._initializing = false
      }
    },

    /** 重新连接到新文档 */
    reconnect(docName) {
      this.destroyCollab()
      this.$nextTick(() => {
        if (docName) {
          this.initCollab()
        }
      })
    },

    /**
     * 初始化 Awareness 监听
     * BUG修复：原在线人数依赖后端空接口，改为通过 Yjs Awareness 实时同步同房间在线用户
     */
    setupAwareness() {
      if (!this.provider || !this.provider.awareness) return
      this._awarenessChangeHandler = () => {
        this.emitOnlineMembers()
      }
      this.provider.awareness.on('change', this._awarenessChangeHandler)
      // 设置本地用户状态并立即推送一次成员列表
      this.setLocalAwarenessUser()
    },

    /** 将当前登录用户写入 Awareness 本地状态 */
    setLocalAwarenessUser() {
      if (!this.provider || !this.provider.awareness) return
      const name = this.$store.getters.nickName || this.$store.getters.name || '当前用户'
      this.provider.awareness.setLocalStateField('user', {
        name,
        color: getUserColor(name)
      })
      this.emitOnlineMembers()
    },

    /**
     * 遍历 Awareness 状态收集在线用户名并通知父组件
     * 同名用户去重，避免同一用户多标签页重复计数
     */
    emitOnlineMembers() {
      if (!this.provider || !this.provider.awareness) {
        this.$emit('members-change', [])
        return
      }
      const nameSet = new Set()
      this.provider.awareness.getStates().forEach((state) => {
        if (state && state.user && state.user.name) {
          nameSet.add(state.user.name)
        }
      })
      this.$emit('members-change', Array.from(nameSet))
    },

    /** 销毁协同连接 */
    destroyCollab() {
      // BUG修复：清除连接超时计时器
      if (this.connectionTimer) {
        clearTimeout(this.connectionTimer)
        this.connectionTimer = null
      }
      // 移除 sync 监听，防止切换文档后旧回调写入内容
      if (this.provider && this._syncHandler) {
        this.provider.off('sync', this._syncHandler)
        this._syncHandler = null
      }
      // 移除 Awareness 监听，防止组件销毁后仍触发回调
      if (this.provider && this.provider.awareness && this._awarenessChangeHandler) {
        this.provider.awareness.off('change', this._awarenessChangeHandler)
        this._awarenessChangeHandler = null
      }
      if (this.binding) {
        this.binding.destroy()
        this.binding = null
      }
      if (this.provider) {
        this.provider.destroy()
        this.provider = null
      }
      if (this.ydoc) {
        this.ydoc.destroy()
        this.ydoc = null
      }
      this.Quill = null
      this.connected = false
      this.fallbackMode = false
      this._initializing = false
      this._contentApplied = false
      this.statusText = ''
    },

    /** 获取HTML内容 */
    getHTML() {
      if (!this.Quill) return ''
      return this.Quill.root.innerHTML
    },

    /** 获取纯文本内容 */
    getText() {
      if (!this.Quill) return ''
      return this.Quill.getText()
    },

    /** 设置HTML内容（整量覆盖，写 Quill 前先清空 Yjs 避免 CRDT 合并） */
    setContent(html) {
      this.applyContentOverlay(html)
    },

    /** 设置只读 */
    setReadOnly(val) {
      if (this.Quill) {
        this.Quill.enable(!val)
      }
    },

    /** 手动断开 */
    disconnect() {
      if (this.provider) {
        this.provider.disconnect()
      }
    },

    /** 手动重连 */
    connect() {
      if (this.provider) {
        this.provider.connect()
      }
    }
  }
}
</script>

<style scoped>
.collab-editor {
  position: relative;
  display: flex;
  flex-direction: column;
}
.collab-editor >>> .ql-container {
  min-height: inherit;
  font-size: 14px;
}
.collab-editor >>> .ql-editor {
  min-height: inherit;
}
.collab-status {
  position: absolute;
  top: 8px;
  right: 12px;
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 10px;
  z-index: 10;
  pointer-events: none;
}
.status-connected {
  background: #e8f5e9;
  color: #2e7d32;
}
.status-connecting {
  background: #fff3e0;
  color: #e65100;
}
.status-disconnected {
  background: #fce4ec;
  color: #c62828;
}
.status-warning {
  background: #fff8e1;
  color: #f57f17;
}
</style>
