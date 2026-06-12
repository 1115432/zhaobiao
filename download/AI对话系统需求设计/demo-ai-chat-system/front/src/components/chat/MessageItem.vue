<!--
  MessageItem.vue - 单条消息组件
  支持用户/助手/系统三种角色，AI消息支持富文本
-->
<template>
  <div :class="['msg', message.role]">
    <!-- 头像 -->
    <div :class="['msg-avatar', message.role]">{{ avatarLabel }}</div>
    <!-- 消息体 -->
    <div class="msg-body">
      <div class="msg-meta">
        <span>{{ roleLabel }}</span>
        <span v-if="message.role === 'assistant' && modelInfo" :class="['msg-model-tag', 'tag', modelInfo.tagCls]">{{ modelInfo.desc }}</span>
        <span>{{ formatTime(message.time) }}</span>
        <!-- 删除按钮，hover时显示 -->
        <button class="msg-del-btn" title="删除消息" @click.stop="showConfirm = true">
          <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polyline points="3 6 5 6 21 6"/><path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/></svg>
        </button>
      </div>
      <div class="msg-bubble" v-html="bubbleHtml"></div>
    </div>
    <!-- 删除确认弹窗 -->
    <ConfirmModal v-if="showConfirm" title="删除消息" message="确定删除该消息吗？删除后不可恢复。" type="danger" @confirm="onConfirmDelete" @cancel="showConfirm = false" />
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { escapeHtml, MODEL_MAP, formatTime } from '@/utils/helpers'
import { marked } from 'marked'
import DOMPurify from 'dompurify'
import ConfirmModal from '@/components/common/ConfirmModal.vue'

const props = defineProps({
  /** 消息对象 { id, role, content, time, model } */
  message: { type: Object, required: true }
})

const emit = defineEmits(['delete'])

/* 角色标签映射 */
const roleMap = { user: '你', assistant: 'AI 助手', system: '系统' }
const avatarMap = { user: '你', assistant: 'AI', system: '📌' }

const roleLabel = computed(() => roleMap[props.message.role] || '?')
const avatarLabel = computed(() => avatarMap[props.message.role] || '?')

/* 模型信息 - 仅助手消息显示 */
const modelInfo = computed(() => {
  if (props.message.role === 'assistant' && props.message.model) {
    return MODEL_MAP[props.message.model]
  }
  return null
})

/* 删除确认弹窗控制 */
const showConfirm = ref(false)

/* 确认删除 - 触发delete事件 */
function onConfirmDelete() {
  showConfirm.value = false
  emit('delete', props.message)
}

/* 气泡内容 - AI消息渲染Markdown，其他消息纯文本防XSS */
const bubbleHtml = computed(() => {
  const content = props.message.content || ''
  if (props.message.role === 'assistant') {
    /* AI消息：Markdown解析 + DOMPurify防XSS */
    const rawHtml = marked.parse(content, { breaks: true })
    return DOMPurify.sanitize(rawHtml)
  }
  /* 用户/系统消息：纯文本转义 */
  return escapeHtml(content)
})
</script>

<style scoped>
.msg { display: flex; gap: 12px; animation: fadeUp .25s ease; max-width: 800px; }
.msg.user { flex-direction: row-reverse; margin-left: auto; }
.msg.system { margin: 0 auto; }
.msg-avatar { width: 36px; height: 36px; border-radius: 12px; display: flex; align-items: center; justify-content: center; font-weight: 700; font-size: 13px; flex-shrink: 0; }
.msg-avatar.user { background: #dbeafe; color: var(--blue); }
.msg-avatar.assistant { background: #d1fae5; color: var(--green); }
.msg-avatar.system { background: #fef3c7; color: var(--amber); }
.msg-body { max-width: 75%; min-width: 0; display: flex; flex-direction: column; gap: 4px; }
.msg-meta { font-size: 11px; color: var(--muted); display: flex; gap: 8px; align-items: center; }
.msg.user .msg-meta { justify-content: flex-end; }
.msg-model-tag { display: inline-block; padding: 1px 6px; border-radius: 4px; font-size: 10px; font-weight: 600; }
.msg-bubble { padding: 12px 16px; border-radius: 16px; line-height: 1.7; font-size: 14px; background: var(--panel); border: 1px solid var(--line); overflow-wrap: break-word; word-break: break-word; overflow-x: auto; max-width: 100%; }
.msg.user .msg-bubble { background: var(--blue-light); border-color: var(--blue-border); }
.msg.assistant .msg-bubble { background: var(--green-light); border-color: var(--green-border); }
.msg.system .msg-bubble { background: var(--amber-light); border-color: var(--amber-border); font-size: 13px; }
.msg-bubble :deep(code) { background: #f1f5f9; padding: 1px 5px; border-radius: 4px; font-size: 13px; font-family: Consolas, monospace; }
.msg-bubble :deep(pre) { background: #f1f5f9; padding: 12px; border-radius: 8px; overflow-x: auto; font-size: 13px; }
.msg-bubble :deep(pre code) { background: none; padding: 0; }
.msg-bubble :deep(table) { border-collapse: collapse; margin: 8px 0; font-size: 13px; }
.msg-bubble :deep(th), .msg-bubble :deep(td) { border: 1px solid var(--line); padding: 6px 10px; }
.msg-bubble :deep(th) { background: #f1f5f9; font-weight: 600; }
.msg-bubble :deep(ul), .msg-bubble :deep(ol) { padding-left: 20px; margin: 4px 0; }
.msg-bubble :deep(blockquote) { border-left: 3px solid var(--blue); padding-left: 12px; color: var(--muted); margin: 8px 0; }
.msg-bubble :deep(hr) { border: none; border-top: 1px solid var(--line); margin: 12px 0; }
.msg-bubble :deep(p) { margin: 4px 0; }
.msg-bubble :deep(h1), .msg-bubble :deep(h2), .msg-bubble :deep(h3) { margin: 12px 0 4px; }
.msg-bubble :deep(.mcp-tool-call) { margin-top: 8px; padding: 8px 12px; background: #f8fafc; border: 1px solid var(--line); border-radius: 8px; font-size: 12px; }
.msg-bubble :deep(.tool-name) { font-weight: 600; color: var(--violet); }
.msg-bubble :deep(.tool-result) { color: var(--muted); margin-top: 4px; }
/* 删除按钮 - 默认隐藏，hover时显示 */
.msg-del-btn { display: none; background: rgba(241,245,249,.8); border: 1px solid var(--line); color: #94a3b8; font-size: 12px; cursor: pointer; padding: 2px 4px; border-radius: 6px; line-height: 1; transition: all .15s; }
.msg-del-btn:hover { color: #ef4444; background: #fef2f2; border-color: #fecaca; }
.msg:hover .msg-del-btn { display: inline-flex; align-items: center; justify-content: center; }
</style>
