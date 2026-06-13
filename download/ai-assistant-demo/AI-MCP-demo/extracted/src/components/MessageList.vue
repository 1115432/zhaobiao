<template>
  <!-- 消息列表区域，可滚动 -->
  <div ref="listRef" class="msg-list">
    <!-- 无消息时显示欢迎提示 -->
    <div v-if="messages.length === 0" class="welcome">
      <div class="icon-welcome">🔍</div>
      <h3>AI 文档分析系统</h3>
      <p>
        上传 Word 文件后，AI 将自动分析文档内容并提取关键信息。<br/>
        您可以针对分析结果继续提问，进行多轮对话。
      </p>
    </div>
    <!-- 消息列表渲染 -->
    <MessageItem
      v-for="(msg, index) in messages"
      :key="index"
      :message="msg"
    />
    <!-- AI正在输入的打字指示器 -->
    <div v-if="isTyping" class="msg assistant">
      <div class="msg-avatar">AI</div>
      <div class="msg-body">
        <div class="msg-meta"><span>AI 助手</span><span>正在输入...</span></div>
        <div class="msg-bubble">
          <div class="typing-indicator">
            <span></span><span></span><span></span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
/**
 * MessageList组件
 * 渲染对话消息列表，支持自动滚动到底部
 * 包含欢迎提示和AI打字指示器
 */
import { ref, watch, nextTick } from 'vue'
import MessageItem from './MessageItem.vue'

/** 组件属性定义 */
const props = defineProps({
  /** 消息数组 */
  messages: { type: Array, default: () => [] },
  /** 是否正在输入（显示打字指示器） */
  isTyping: { type: Boolean, default: false }
})

/** 消息列表DOM引用 */
const listRef = ref(null)

/**
 * 滚动到消息列表底部
 * 在消息变化或打字状态变化时自动调用
 */
function scrollToBottom() {
  nextTick(() => {
    if (listRef.value) {
      listRef.value.scrollTop = listRef.value.scrollHeight
    }
  })
}

/* 监听消息列表和打字状态变化，自动滚动到底部 */
watch(() => [props.messages.length, props.isTyping], () => {
  scrollToBottom()
})
</script>

<style scoped>
/* 消息列表：可滚动区域 */
.msg-list {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

/* 欢迎提示区域 */
.welcome {
  text-align: center;
  padding: 40px 20px;
  color: var(--muted);
}

.icon-welcome {
  font-size: 48px;
  color: var(--blue);
  opacity: 0.3;
  margin-bottom: 16px;
}

.welcome h3 { color: var(--text); margin-bottom: 8px; }

/* AI打字指示器中的消息样式 */
.msg {
  display: flex;
  gap: 12px;
}

.msg.assistant { /* 保持一致 */ }

.msg-avatar {
  width: 36px;
  height: 36px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  font-size: 13px;
  flex-shrink: 0;
  background: #d1fae5;
  color: var(--green);
}

.msg-body {
  max-width: 75%;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.msg-meta {
  font-size: 11px;
  color: var(--muted);
  display: flex;
  gap: 8px;
}

.msg-bubble {
  padding: 12px 16px;
  border-radius: 16px;
  line-height: 1.7;
  font-size: 14px;
  background: var(--green-light);
  border-color: var(--green-border);
  border: 1px solid var(--green-border);
}

/* 打字指示器动画：三个跳动圆点 */
.typing-indicator {
  display: flex;
  gap: 4px;
  padding: 4px 0;
}

.typing-indicator span {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: var(--blue);
  animation: typing 1.2s infinite;
}

.typing-indicator span:nth-child(2) { animation-delay: 0.2s; }
.typing-indicator span:nth-child(3) { animation-delay: 0.4s; }

@keyframes typing {
  0%, 60%, 100% { opacity: 0.3; transform: translateY(0); }
  30% { opacity: 1; transform: translateY(-4px); }
}
</style>
