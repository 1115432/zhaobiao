<template>
  <!-- 消息详情：右侧展示选中消息的完整内容 -->
  <div class="msg-detail-wrap">

    <!-- 未选中时的空状态 -->
    <div v-if="!message" class="empty-state">
      <i class="el-icon-chat-dot-square" style="font-size: 48px; color: #ccc;"></i>
      <span class="empty-text">请从左侧选择一条消息查看</span>
    </div>

    <!-- 消息详情内容 -->
    <div v-else class="detail-card">
      <!-- 消息头部：标题 + 元信息 -->
      <div class="detail-top">
        <div class="detail-title">{{ message.title }}</div>
        <div class="detail-meta">
          <el-tag :type="typeColorMap[message.type]" size="mini" effect="plain">
            {{ typeLabelMap[message.type] }}
          </el-tag>
          <span class="meta-item">
            <i class="el-icon-time"></i> {{ message.fullTime }}
          </span>
          <span class="meta-item">
            <i class="el-icon-user"></i> {{ message.sender }}
          </span>
        </div>
      </div>

      <!-- 消息正文 -->
      <div class="detail-body" v-html="sanitize(message.content)"></div>

      <!-- 操作按钮区 -->
      <div class="detail-actions">
        <el-button
          v-if="message.actionLabel"
          type="primary"
          size="small"
          @click="handleAction"
        >{{ message.actionLabel }}</el-button>
        <el-button v-if="!message.read" size="small" @click="$emit('mark-read', message.id)">标为已读</el-button>
      </div>
    </div>

  </div>
</template>

<script>
import { typeColorMap, typeLabelMap } from '../messageTypes'

export default {
  name: 'MessageDetail',
  props: {
    /** 当前选中的消息对象 */
    message: {
      type: Object,
      default: null
    }
  },
  data() {
    return {
      typeColorMap,
      typeLabelMap
    }
  },
  methods: {
    /** 清洗 HTML 内容，移除 script 标签及内联事件，防止 XSS */
    sanitize(html) {
      if (!html) return ''
      return html
        .replace(/<script[\s\S]*?<\/script>/gi, '')
        .replace(/on\w+\s*=\s*"[^"]*"/gi, '')
        .replace(/on\w+\s*=\s*'[^']*'/gi, '')
        .replace(/javascript\s*:/gi, '')
    },

    /** 操作按钮处理：根据消息类型和来源跳转到对应页面 */
    handleAction() {
      const actionType = this.message.actionType
      const sourceId = this.message.sourceId
      const sourceType = this.message.sourceType
      const routeMap = {
        approval: { path: '/approval/detail', queryKey: 'id' },
        project:  { path: '/project/mine', queryKey: 'projectId' },
        collab:   { path: '/collab/edit', queryKey: 'docId' },
        view:     { path: '/project/mine', queryKey: 'projectId' }
      }
      const route = routeMap[actionType]
      if (route && sourceId) {
        this.$router.push({ path: route.path, query: { [route.queryKey]: sourceId } })
      } else if (route) {
        this.$router.push(route.path)
      } else {
        this.$message.info('正在处理...')
      }
    }
  }
}
</script>

<style lang="scss" scoped>
/* 消息详情容器 */
.msg-detail-wrap {
  height: 100%;
  overflow-y: auto;
  padding: 20px 24px;
  background: #f5f6f8;

  &::-webkit-scrollbar { width: 6px; }
  &::-webkit-scrollbar-thumb { background: #ccc; border-radius: 3px; }
}

/* 空状态 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  min-height: 200px;
  color: #ccc;
}

.empty-text {
  font-size: 13px;
  margin-top: 12px;
}

/* 详情卡片 */
.detail-card {
  background: #fff;
  border: 1px solid #e0e6f0;
  border-radius: 4px;
  overflow: hidden;
}

/* 消息头部 */
.detail-top {
  padding: 18px 20px 14px;
  border-bottom: 1px solid #edf0f5;
}

/* 消息标题 */
.detail-title {
  font-size: 15px;
  font-weight: bold;
  color: #1c3a6e;
  margin-bottom: 10px;
  line-height: 1.4;
}

/* 元信息 */
.detail-meta {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12px;
  font-size: 12px;
  color: #888;
}

/* 元信息项 */
.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

/* 消息正文 */
.detail-body {
  padding: 18px 20px;
  font-size: 13px;
  color: #444;
  line-height: 1.8;
}

/* 操作按钮区 */
.detail-actions {
  padding: 12px 20px;
  border-top: 1px solid #edf0f5;
  display: flex;
  gap: 8px;
}
</style>
