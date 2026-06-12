<template>
  <!-- 消息输入区域 -->
  <div class="composer">
    <div class="composer-box">
      <!-- 多行文本输入框 -->
      <textarea
        ref="inputRef"
        v-model="inputText"
        class="composer-input"
        placeholder="输入问题，Enter 发送，Shift+Enter 换行"
        rows="1"
        @keydown="handleKeydown"
        @input="autoResize"
      ></textarea>
      <!-- 发送按钮 -->
      <button class="btn btn-primary" @click="handleSend">发送</button>
    </div>
    <div class="composer-hint">AI 分析结果支持多轮追问，可要求调整提取范围或格式</div>
  </div>
</template>

<script setup>
/**
 * Composer组件
 * 对话输入区域，支持文本输入和发送
 * Enter发送消息，Shift+Enter换行
 */
import { ref } from 'vue'

/** 组件事件定义 */
const emit = defineEmits(['send'])

/** 输入框文本内容 */
const inputText = ref('')
/** 输入框DOM引用 */
const inputRef = ref(null)

/**
 * 处理发送消息
 * 校验输入非空后触发send事件，并清空输入框
 */
function handleSend() {
  const text = inputText.value.trim()
  if (!text) return
  emit('send', text)
  inputText.value = ''
  resetHeight()
}

function autoResize() {
  const el = inputRef.value
  if (!el) return
  el.style.height = 'auto'
  el.style.height = Math.min(el.scrollHeight, 120) + 'px'
}

function resetHeight() {
  const el = inputRef.value
  if (el) el.style.height = 'auto'
}

/**
 * 处理键盘事件
 * Enter键发送消息（Shift+Enter换行）
 * @param {KeyboardEvent} e - 键盘事件
 */
function handleKeydown(e) {
  if (e.key === 'Enter' && !e.shiftKey) {
    e.preventDefault()
    handleSend()
  }
}

/**
 * 聚焦输入框（供父组件调用）
 */
function focus() {
  inputRef.value?.focus()
}

defineExpose({ focus })
</script>

<style scoped>
/* 输入区域容器 */
.composer {
  padding: 14px 20px;
  border-top: 1px solid var(--line);
}

/* 输入框+按钮行布局 */
.composer-box {
  display: flex;
  gap: 10px;
  align-items: flex-end;
}

/* 文本输入框样式 */
.composer-input {
  flex: 1;
  padding: 10px 14px;
  border: 1px solid var(--line);
  border-radius: 14px;
  outline: none;
  resize: none;
  min-height: 44px;
  max-height: 120px;
  line-height: 1.6;
  font-size: 14px;
  background: #fff;
  font-family: inherit;
}

/* 输入框聚焦高亮 */
.composer-input:focus {
  border-color: #8bb2ff;
  box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.1);
}

/* 底部提示文字 */
.composer-hint {
  font-size: 11px;
  color: var(--muted);
  margin-top: 6px;
}
</style>
