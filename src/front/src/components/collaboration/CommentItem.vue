<template>
  <!-- 评论批注项组件 -->
  <!-- 评论批注项组件（BidCollabComment字段：id/docName/userName/content/status/createTime） -->
  <div class="comment-item" :style="{ borderLeftColor: getUserColor(comment.userName) }">
    <div class="c-head">
      <div class="c-ava" :style="{ background: getUserColor(comment.userName) }">{{ comment.userName.charAt(0) }}</div>
      <span class="c-name">{{ comment.userName }}</span>
      <span class="c-time">{{ comment.createTime }}</span>
    </div>
    <div class="c-text">{{ comment.content }}</div>
    <!-- 状态标签（后端status: 0待解决/1已解决），可点击切换 -->
    <span class="c-tag" :class="comment.status === 1 ? 'tag-resolved' : 'tag-pending'" @click="toggleStatus">
      {{ comment.status === 1 ? '已解决' : '待解决' }}
    </span>
  </div>
</template>

<script>
/**
 * 评论批注项组件
 * 展示单条评论信息，支持状态切换
 * 已对接后端BidCollabComment字段
 */

/** 用户颜色映射 */
const USER_COLORS = [
  '#1c3a6e', '#25aac4', '#3aad6e', '#8a5fc8', '#e07b3a',
  '#c45757', '#4a7fc1', '#2d8c5a', '#d4a843', '#7b6db5'
]

export default {
  name: 'CommentItem',
  props: {
    /** 评论数据对象（BidCollabComment） */
    comment: { type: Object, required: true }
  },
  methods: {
    /** 根据用户名哈希获取颜色 */
    getUserColor(name) {
      let hash = 0
      for (let i = 0; i < name.length; i++) {
        hash = name.charCodeAt(i) + ((hash << 5) - hash)
      }
      return USER_COLORS[Math.abs(hash) % USER_COLORS.length]
    },
    /** 切换评论解决状态（后端status: 0待解决→1已解决） */
    toggleStatus() {
      const newStatus = this.comment.status === 1 ? 0 : 1
      this.$emit('toggle-status', this.comment.id, newStatus)
    }
  }
}
</script>

<style lang="scss" scoped>
.comment-item {
  padding: 10px; border: 1px solid #e8edf5; border-left: 3px solid;
  border-radius: 4px; margin-bottom: 8px;
}
.c-head { display: flex; align-items: center; gap: 6px; margin-bottom: 5px; }
.c-ava {
  width: 22px; height: 22px; border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  font-size: 10px; font-weight: bold; color: #fff; flex-shrink: 0;
}
.c-name { font-size: 12px; font-weight: bold; color: #333; }
.c-time { font-size: 11px; color: #bbb; margin-left: auto; }
.c-loc { font-size: 11px; color: #888; margin-bottom: 4px; }
.c-text { font-size: 12px; color: #444; line-height: 1.6; }
.c-tag {
  display: inline-block; font-size: 10px; padding: 1px 6px;
  border-radius: 2px; margin-top: 5px; cursor: pointer;
}
.tag-pending { background: #fff8e6; color: #c4a825; }
.tag-resolved { background: #e8f8ef; color: #3aad6e; }
.c-reply {
  font-size: 11px; color: #555; margin-top: 6px; padding: 5px 8px;
  background: #f8f9fc; border-radius: 3px; border-left: 2px solid #ddd;
}
.reply-name { font-weight: bold; margin-right: 6px; }
.reply-time { color: #bbb; }
.reply-text { margin-top: 3px; line-height: 1.5; }
</style>
