<template>
  <!-- 消息列表：左侧展示消息条目，支持未读状态标识 -->
  <div class="msg-list-wrap">
    <div
      v-for="msg in messages"
      :key="msg.id"
      class="msg-item"
      :class="{
        'msg-item--unread': !msg.read,
        'msg-item--active': selectedId === msg.id
      }"
      @click="$emit('select', msg)"
    >
      <!-- 未读小圆点 -->
      <div class="unread-dot" :class="{ 'is-hidden': msg.read }"></div>

      <!-- 消息类型图标 -->
      <div class="msg-icon" :class="`msg-icon--${msg.type}`">
        <i :class="typeIconMap[msg.type]"></i>
      </div>

      <!-- 消息内容 -->
      <div class="msg-content">
        <div class="msg-title" :class="{ 'is-unread': !msg.read }">{{ msg.title }}</div>
        <div class="msg-preview">{{ msg.preview }}</div>
        <div class="msg-meta">
          <!-- 消息类型标签 -->
          <el-tag :type="typeColorMap[msg.type]" size="mini" effect="plain">
            {{ typeLabelMap[msg.type] }}
          </el-tag>
          <span class="msg-time">{{ msg.time }}</span>
        </div>
      </div>
    </div>

    <!-- 空状态 -->
    <div v-if="messages.length === 0" class="empty-state">
      <i class="el-icon-bell" style="font-size: 36px; color: #ccc;"></i>
      <span>暂无相关消息</span>
    </div>
  </div>
</template>

<script>
import { typeIconMap, typeColorMap, typeLabelMap } from '../messageTypes'

export default {
  name: 'MessageList',
  props: {
    /** 消息列表数据 */
    messages: {
      type: Array,
      default: () => []
    },
    /** 当前选中消息 ID（Long序列化为String，兼容String/Number） */
    selectedId: {
      type: [String, Number],
      default: null
    }
  },
  data() {
    return {
      typeIconMap,
      typeColorMap,
      typeLabelMap
    }
  }
}
</script>

<style lang="scss" scoped>
/* 消息列表容器 */
.msg-list-wrap {
  height: 100%;
  overflow-y: auto;

  &::-webkit-scrollbar { width: 4px; }
  &::-webkit-scrollbar-thumb { background: #ccc; border-radius: 2px; }
}

/* 消息条目 */
.msg-item {
  padding: 13px 14px;
  border-bottom: 1px solid #f0f3f8;
  display: flex;
  align-items: flex-start;
  gap: 8px;
  cursor: pointer;
  transition: background 0.1s;
  position: relative;

  &:hover { background: #f5f7fc; }

  /* 未读消息蓝色左边框 */
  &--unread {
    border-left: 3px solid #4a7fc1;
    padding-left: 11px;
  }

  /* 选中消息高亮 */
  &--active { background: #eaf0fc; }
}

/* 未读小圆点 */
.unread-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: #4a7fc1;
  flex-shrink: 0;
  margin-top: 5px;

  &.is-hidden { background: transparent; }
}

/* 消息类型图标容器 */
.msg-icon {
  width: 32px;
  height: 32px;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  flex-shrink: 0;

  &--approval { background: #fdecea; color: #c45757; }
  &--warning  { background: #fef3e8; color: #e07b3a; }
  &--collab   { background: #e8f6ef; color: #3aad6e; }
  &--system   { background: #e8f0fc; color: #4a7fc1; }
}

/* 消息内容区 */
.msg-content {
  flex: 1;
  min-width: 0;
}

/* 消息标题 */
.msg-title {
  font-size: 12px;
  color: #555;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-bottom: 3px;

  &.is-unread {
    font-weight: bold;
    color: #222;
  }
}

/* 消息预览文字 */
.msg-preview {
  font-size: 11px;
  color: #aaa;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-bottom: 5px;
}

/* 消息底部元信息 */
.msg-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

/* 消息时间 */
.msg-time {
  font-size: 11px;
  color: #bbb;
}

/* 空状态 */
.empty-state {
  padding: 40px 16px;
  text-align: center;
  color: #ccc;
  font-size: 12px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}
</style>
