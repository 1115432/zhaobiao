<!--
  MessageList.vue - 消息列表组件
  渲染消息列表、欢迎提示、打字指示器，自动滚动到底部
-->
<template>
  <div ref="listRef" class="msg-list">
    <!-- 欢迎提示（无消息时显示） -->
    <div v-if="messages.length === 0" class="welcome">
      <div class="icon-welcome">🤖</div>
      <h3>AI 对话系统</h3>
      <p>选择一个大语言模型开始对话，支持多轮交互与MCP工具调用。<br>切换模型时对话上下文不会丢失。</p>
      <div class="model-cards">
        <div v-for="(m, key) in MODEL_MAP" :key="key" class="model-card" @click="$emit('selectModel', key)">
          <div class="mc-icon">{{ m.icon === 'DS' ? '🔵' : m.icon === 'GL' ? '🟢' : '🟣' }}</div>
          <div class="mc-name">{{ m.name.split('（')[0] }}</div>
        </div>
      </div>
    </div>
    <!-- 消息列表 -->
    <MessageItem v-for="(msg, i) in messages" :key="i" :message="msg" @delete="$emit('deleteMessage', $event)" />
    <!-- 打字指示器 -->
    <div v-if="isTyping" class="msg assistant">
      <div class="msg-avatar assistant">AI</div>
      <div class="msg-body">
        <div class="msg-meta"><span>AI 助手</span><span>正在输入...</span></div>
        <div class="msg-bubble"><div class="typing-indicator"><span></span><span></span><span></span></div></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, watch, nextTick } from 'vue'
import { MODEL_MAP } from '@/utils/helpers'
import MessageItem from './MessageItem.vue'

const props = defineProps({
  /** 消息列表 */
  messages: { type: Array, default: () => [] },
  /** 是否正在打字 */
  isTyping: { type: Boolean, default: false }
})

defineEmits(['selectModel', 'deleteMessage'])

const listRef = ref(null)

/* 消息变化时自动滚动到底部 */
watch(() => [props.messages.length, props.isTyping], () => {
  nextTick(() => {
    if (listRef.value) {
      listRef.value.scrollTop = listRef.value.scrollHeight
    }
  })
})
</script>

<style scoped>
.msg-list { flex: 1; overflow-y: auto; padding: 20px 24px; display: flex; flex-direction: column; gap: 16px; background: var(--bg); }
.welcome { text-align: center; padding: 60px 20px; color: var(--muted); max-width: 500px; margin: 0 auto; }
.welcome .icon-welcome { font-size: 48px; color: var(--blue); opacity: .3; margin-bottom: 16px; }
.welcome h3 { color: var(--text); margin-bottom: 8px; font-size: 18px; }
.welcome p { font-size: 13px; line-height: 1.6; }
.model-cards { display: flex; gap: 12px; margin-top: 24px; justify-content: center; }
.model-card { padding: 16px; border-radius: 12px; border: 1px solid var(--line); background: var(--panel); width: 140px; text-align: center; cursor: pointer; transition: all .2s; }
.model-card:hover { border-color: var(--blue); box-shadow: 0 4px 12px rgba(37,99,235,.1); }
.mc-icon { font-size: 24px; margin-bottom: 8px; }
.mc-name { font-size: 13px; font-weight: 600; color: var(--text); }
/* 打字指示器动画 */
.typing-indicator { display: flex; gap: 4px; padding: 4px 0; }
.typing-indicator span { width: 8px; height: 8px; border-radius: 50%; background: var(--muted); animation: typingBounce .6s infinite; }
.typing-indicator span:nth-child(2) { animation-delay: .15s; }
.typing-indicator span:nth-child(3) { animation-delay: .3s; }
@keyframes typingBounce { 0%, 100% { opacity: .3; transform: translateY(0); } 50% { opacity: 1; transform: translateY(-4px); } }
/* 头像样式（打字指示器内） */
.msg-avatar.assistant { width: 36px; height: 36px; border-radius: 12px; display: flex; align-items: center; justify-content: center; font-weight: 700; font-size: 13px; flex-shrink: 0; background: #d1fae5; color: var(--green); }
.msg-body { max-width: 75%; display: flex; flex-direction: column; gap: 4px; }
.msg-meta { font-size: 11px; color: var(--muted); display: flex; gap: 8px; align-items: center; }
.msg-bubble { padding: 12px 16px; border-radius: 16px; line-height: 1.7; font-size: 14px; background: var(--green-light); border: 1px solid var(--green-border); }
</style>
