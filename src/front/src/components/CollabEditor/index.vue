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
      connected: false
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

      // 1. 创建Yjs文档
      this.ydoc = new Y.Doc()

      // 2. 创建Quill编辑器
      const editorEl = this.$refs.editor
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

      // 4. 如果有初始内容且Yjs文档为空，填充初始内容
      if (this.initialContent && ytext.length === 0) {
        const delta = this.Quill.clipboard.convert(this.initialContent)
        if (delta) {
          this.ydoc.transact(() => {
            ytext.applyDelta(delta.ops || delta)
          })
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
        switch (status) {
          case 'connected':
            this.statusText = '已连接 - 实时协同中'
            this.statusClass = 'status-connected'
            break
          case 'connecting':
            this.statusText = '连接中...'
            this.statusClass = 'status-connecting'
            break
          case 'disconnected':
            this.statusText = '已断开 - 离线模式'
            this.statusClass = 'status-disconnected'
            break
        }
        this.$emit('connection-change', status)
      })

      // 7. 绑定Quill与Yjs
      this.binding = new QuillBinding(ytext, this.Quill, this.provider.awareness)

      // 8. 监听内容变化
      this.ydoc.on('update', () => {
        this.$emit('content-change', this.getHTML())
      })

      this.$emit('ready')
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
