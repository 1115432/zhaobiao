<template>
  <!-- 单条消息渲染 -->
  <div class="msg" :class="message.role">
    <!-- 消息头像 -->
    <div class="msg-avatar">{{ avatarLabel }}</div>
    <!-- 消息主体 -->
    <div class="msg-body">
      <!-- 消息元信息：角色标签 + 时间 -->
      <div class="msg-meta">
        <span>{{ roleLabel }}</span>
        <span>{{ message.time }}</span>
      </div>
      <!-- 消息气泡内容 -->
      <div class="msg-bubble" v-html="bubbleContent"></div>
    </div>
  </div>
</template>

<script setup>
/**
 * MessageItem组件
 * 渲染单条对话消息，支持用户/助手/系统三种角色
 * 用户消息进行HTML转义，助手和系统消息支持富文本HTML渲染
 */
import { computed } from 'vue'
import { escapeHtml, markdownToHtml } from '@/utils/helpers'

/** 组件属性定义 */
const props = defineProps({
  /** 消息对象，包含role/content/time字段 */
  message: {
    type: Object,
    required: true
  }
})

/** 头像显示文字，根据角色映射 */
const avatarLabel = computed(() => {
  const map = { user: '你', assistant: 'AI', system: '📌' }
  return map[props.message.role] || '?'
})

/** 角色标签文字 */
const roleLabel = computed(() => {
  const map = { user: '你', assistant: 'AI 助手', system: '系统' }
  return map[props.message.role] || ''
})

/** 气泡内容：用户消息转义防XSS，助手消息Markdown渲染，系统消息直接渲染HTML */
const bubbleContent = computed(() => {
  if (props.message.role === 'user') {
    /* 用户输入转义，防止XSS */
    return escapeHtml(props.message.content)
  }
  if (props.message.role === 'assistant') {
    /* AI回复存储的是原始Markdown/HTML，此处统一渲染 */
    const content = props.message.content
    /* 如果已是HTML（来自buildAnalysisHtml），直接展示；否则按Markdown渲染 */
    return content.trimStart().startsWith('<') ? content : markdownToHtml(content)
  }
  return props.message.content
})
</script>

<style scoped>
/* 消息行布局 */
.msg {
  display: flex;
  gap: 12px;
  animation: fadeUp 0.25s ease;
}

/* 用户消息右对齐 */
.msg.user {
  flex-direction: row-reverse;
}

/* 消息头像 */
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
}

/* 各角色头像颜色 */
.msg.user .msg-avatar { background: #dbeafe; color: var(--blue); }
.msg.assistant .msg-avatar { background: #d1fae5; color: var(--green); }
.msg.system .msg-avatar { background: #fef3c7; color: var(--amber); }

/* 消息主体 */
.msg-body {
  max-width: 75%;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

/* 消息元信息 */
.msg-meta {
  font-size: 11px;
  color: var(--muted);
  display: flex;
  gap: 8px;
}

.msg.user .msg-meta { justify-content: flex-end; }

/* 消息气泡 */
.msg-bubble {
  padding: 12px 16px;
  border-radius: 16px;
  line-height: 1.7;
  font-size: 14px;
  background: #f8fafc;
  border: 1px solid var(--line);
}

/* 各角色气泡颜色 */
.msg.user .msg-bubble { background: var(--blue-light); border-color: var(--blue-border); }
.msg.assistant .msg-bubble { background: var(--green-light); border-color: var(--green-border); }
.msg.system .msg-bubble { background: var(--amber-light); border-color: var(--amber-border); font-size: 13px; }

/* 气泡内富文本样式 */
.msg-bubble :deep(h2) { margin: 10px 0 6px; font-size: 15px; border-bottom: 1px solid var(--line); padding-bottom: 4px; }
.msg-bubble :deep(h3) { margin: 10px 0 5px; font-size: 14px; color: var(--blue); }
.msg-bubble :deep(h4) { margin: 8px 0 4px; font-size: 14px; }
.msg-bubble :deep(p) { margin: 4px 0; }
.msg-bubble :deep(hr) { border: none; border-top: 1px solid var(--line); margin: 8px 0; }
.msg-bubble :deep(ul), .msg-bubble :deep(ol) { padding-left: 20px; margin: 6px 0; }
.msg-bubble :deep(li) { margin: 3px 0; }
.msg-bubble :deep(table) { width: 100%; border-collapse: collapse; margin: 8px 0; font-size: 13px; }
.msg-bubble :deep(table th), .msg-bubble :deep(table td) { padding: 6px 10px; border: 1px solid var(--line); text-align: left; }
.msg-bubble :deep(table th) { background: #f1f5f9; font-weight: 600; }
.msg-bubble :deep(code) { background: #f1f5f9; padding: 1px 5px; border-radius: 4px; font-size: 13px; font-family: Consolas, monospace; }

/* 置信度标签样式 */
.msg-bubble :deep(.tag) { display: inline-block; padding: 2px 8px; border-radius: 6px; font-size: 11px; font-weight: 600; margin: 2px 4px 2px 0; }
.msg-bubble :deep(.tag-green) { background: #d1fae5; color: #065f46; }
.msg-bubble :deep(.tag-amber) { background: #fef3c7; color: #92400e; }
.msg-bubble :deep(.tag-blue) { background: #dbeafe; color: #1e40af; }

/* 消息淡入动画 */
@keyframes fadeUp {
  from { opacity: 0; transform: translateY(8px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>
