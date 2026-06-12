<!--
  Composer.vue - 输入框组件
  Enter发送消息，Shift+Enter换行
-->
<template>
  <div class="composer">
    <div class="composer-box">
      <textarea
        ref="inputRef"
        v-model="inputText"
        class="composer-input"
        placeholder="输入消息，Enter 发送，Shift+Enter 换行"
        @keydown="handleKeydown"
      ></textarea>
      <button class="btn btn-primary-blue" @click="sendMsg">发送</button>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'

const emit = defineEmits(['send'])

const inputRef = ref(null)
const inputText = ref('')

/**
 * 键盘事件处理 - Enter发送，Shift+Enter换行
 */
function handleKeydown(e) {
  if (e.key === 'Enter' && !e.shiftKey) {
    e.preventDefault()
    sendMsg()
  }
}

/**
 * 发送消息 - 通知父组件，清空输入框
 */
function sendMsg() {
  const text = inputText.value.trim()
  if (!text) return
  emit('send', text)
  inputText.value = ''
}
</script>

<style scoped>
.composer { padding: 14px 24px 20px; background: var(--panel); border-top: 1px solid var(--line); }
.composer-box { display: flex; gap: 10px; align-items: flex-end; max-width: 800px; margin: 0 auto; }
.composer-input { flex: 1; padding: 10px 14px; border: 1px solid var(--line); border-radius: 14px; outline: none; resize: none; min-height: 44px; max-height: 120px; line-height: 1.6; font-size: 14px; background: #fff; }
.composer-input:focus { border-color: #8bb2ff; box-shadow: 0 0 0 3px rgba(37,99,235,.1); }
</style>
