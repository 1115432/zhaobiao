<template>
  <!-- 对话区域面板 -->
  <section class="panel chat-section">
    <!-- 对话区头部：标题 + 操作按钮 -->
    <div class="chat-header">
      <h2>💬 AI 文档分析对话</h2>
      <div class="chat-actions">
        <button class="btn btn-secondary" :disabled="messages.length === 0" @click="$emit('save-chat')">保存记录</button>
        <button class="btn btn-danger" :disabled="messages.length === 0" @click="$emit('clear-chat')">清空对话</button>
      </div>
    </div>

    <!-- 状态栏：显示当前AI状态 -->
    <div class="status-bar">
      <div>
        <span class="status-dot" :class="statusState"></span>
        <span>{{ statusText }}</span>
      </div>
      <div>DeepSeek AI</div>
    </div>

    <!-- 消息列表 -->
    <MessageList :messages="messages" :is-typing="isTyping" />

    <!-- 操作栏：数据预览和输出到数据库 -->
    <ActionBar
      :visible="showActionBar"
      :result-count="resultCount"
      @preview="$emit('preview')"
      @output-db="$emit('output-db')"
    />

    <!-- 输入区域 -->
    <Composer ref="composerRef" @send="$emit('send', $event)" />
  </section>
</template>

<script setup>
/**
 * ChatSection组件
 * AI文档分析对话主区域
 * 包含消息列表、状态栏、操作栏和输入框
 * 协调各子组件的交互和数据流
 */
import { ref } from 'vue'
import MessageList from './MessageList.vue'
import ActionBar from './ActionBar.vue'
import Composer from './Composer.vue'

/** 组件属性定义 */
const props = defineProps({
  /** 对话消息列表 */
  messages: { type: Array, default: () => [] },
  /** 状态点样式：ready/busy */
  statusState: { type: String, default: 'ready' },
  /** 状态文字描述 */
  statusText: { type: String, default: '就绪 — 请上传 Word 文件开始分析' },
  /** 是否显示操作栏 */
  showActionBar: { type: Boolean, default: false },
  /** 已提取信息条数 */
  resultCount: { type: Number, default: 0 },
  /** 是否正在输入（显示打字指示器） */
  isTyping: { type: Boolean, default: false }
})

/** 组件事件定义 */
defineEmits(['send', 'save-chat', 'clear-chat', 'preview', 'output-db'])

/** Composer组件引用 */
const composerRef = ref(null)

/**
 * 聚焦输入框（供父组件调用）
 */
function focusComposer() {
  composerRef.value?.focus()
}

defineExpose({ focusComposer })
</script>

<style scoped>
/* 对话区域：占据剩余空间 */
.chat-section {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-height: 0;
}

/* 对话区头部布局 */
.chat-header {
  padding: 14px 20px;
  border-bottom: 1px solid var(--line);
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.chat-header h2 {
  font-size: 16px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.chat-actions { display: flex; gap: 8px; }
.chat-actions button:disabled { opacity: 0.4; cursor: not-allowed; }

/* 状态栏 */
.status-bar {
  padding: 8px 20px;
  border-bottom: 1px solid var(--line);
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 12px;
  color: var(--muted);
}

/* 状态指示点 */
.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  display: inline-block;
  margin-right: 6px;
  background: #e2e8f0;
  transition: background 0.3s;
}

/* 就绪状态 - 绿色 */
.status-dot.ready { background: var(--green); }
/* 忙碌状态 - 蓝色闪烁 */
.status-dot.busy { background: var(--blue); animation: pulse 0.8s infinite; }

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.4; }
}
</style>
