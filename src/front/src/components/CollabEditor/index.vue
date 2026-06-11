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
      _initializing: false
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

      // 4. 如果有初始内容，填充到编辑器
      // 使用Quill的dangerouslyPasteHTML方法正确转换HTML为delta，再同步到Yjs
      if (this.initialContent) {
        try {
          // 使用Quill API正确设置HTML内容
          this.Quill.clipboard.dangerouslyPasteHTML(this.initialContent)
          // 从Quill获取delta并同步到Yjs
          const delta = this.Quill.getContents()
          if (delta && delta.ops && this.ydoc) {
            const ytext = this.ydoc.getText('quill')
            if (ytext.length === 0) {
              this.ydoc.transact(() => {
                ytext.applyDelta(delta.ops)
              })
            }
          }
        } catch (e) {
          console.warn('[CollabEditor] 初始化内容失败:', e)
          // 降级方案：直接设置innerHTML
          this.Quill.root.innerHTML = this.initialContent
        }
      }

      // 5. 创建WebSocket连接
      this.provider = new WebsocketProvider(
        this.wsUrl,
        this.docName,
        this.ydoc,
        {
          connect: true,
          params: { token: getToken() }
        }
      )

      // 6. 监听连接状态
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
        }
      }, 5000)

      // 7. 绑定Quill与Yjs
      this.binding = new QuillBinding(ytext, this.Quill, this.provider.awareness)

      // 8. 监听内容变化（初始化阶段不触发，避免覆盖已加载的内容）
      this.ydoc.on('update', () => {
        if (!this._initializing) {
          this.$emit('content-change', this.getHTML())
        }
      })

      this.$emit('ready')

      // 初始化完成，延迟关闭初始化标志，确保内容变化事件能正常触发
      this.$nextTick(() => {
        this._initializing = false
      })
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

    /** 销毁协同连接 */
    destroyCollab() {
      // BUG修复：清除连接超时计时器
      if (this.connectionTimer) {
        clearTimeout(this.connectionTimer)
        this.connectionTimer = null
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

    /** 设置HTML内容 */
    setContent(html) {
      if (!this.Quill) return
      const delta = this.Quill.clipboard.convert(html)
      if (delta) {
        this.Quill.setContents(delta, 'api')
      }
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
