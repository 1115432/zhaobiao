<template>
  <!-- 协同任务项组件 -->
  <div class="task-item" @click="$emit('click', task)">
    <div class="t-head">
      <span class="t-title">{{ task.title }}</span>
      <span class="t-status" :class="statusClass">{{ statusText }}</span>
    </div>
    <div class="t-meta">
      <!-- 指派人（BidCollabTask字段：assigneeName）和截止时间（deadline） -->
      <span>👤 {{ task.assigneeName }}</span>
      <span>📅 {{ task.deadline }}</span>
    </div>
  </div>
</template>

<script>
/**
 * 协同任务项组件
 * 展示任务标题、状态、负责人和截止日期
 */
export default {
  name: 'TaskItem',
  props: {
    /** 任务数据对象 */
    task: { type: Object, required: true }
  },
  computed: {
    /** 状态样式类（后端status: 0待处理/1已完成/2已逾期） */
    statusClass() {
      const map = { 0: 'ts-pending', 1: 'ts-done', 2: 'ts-overdue' }
      return map[this.task.status] || 'ts-pending'
    },
    /** 状态文本 */
    statusText() {
      const map = { 0: '待处理', 1: '已完成', 2: '已逾期' }
      return map[this.task.status] || '待处理'
    }
  }
}
</script>

<style lang="scss" scoped>
.task-item {
  padding: 9px 10px; border: 1px solid #e8edf5; border-radius: 4px;
  margin-bottom: 7px; cursor: pointer; transition: all 0.12s;
}
.task-item:hover { border-color: #25aac4; background: #f5fdff; }
.t-head { display: flex; align-items: flex-start; gap: 6px; margin-bottom: 5px; }
.t-title { font-size: 12px; font-weight: bold; color: #333; flex: 1; line-height: 1.4; }
.t-status { font-size: 10px; padding: 1px 6px; border-radius: 2px; white-space: nowrap; flex-shrink: 0; }
.ts-doing { background: #e8f3ff; color: #4a7fc1; }
.ts-done { background: #e8f8ef; color: #3aad6e; }
.ts-pending { background: #f5f5f5; color: #999; }
.ts-overdue { background: #fdecea; color: #c45757; }
.t-meta { font-size: 11px; color: #888; display: flex; gap: 12px; }
</style>
