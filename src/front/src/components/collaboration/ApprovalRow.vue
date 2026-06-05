<template>
  <!-- 审批列表行组件 -->
  <div class="ap-row" :class="{ active: selected }" @click="$emit('select', approval)">
    <div class="ap-row-head">
      <span class="ap-row-title">{{ approval.title }}</span>
      <!-- 审批状态（后端status: 0审批中/1已通过/2已退回/3已撤回） -->
      <span class="ap-status" :class="statusClass">{{ statusText }}</span>
    </div>
    <div class="ap-row-meta">
      <!-- 发起人（applicantName）、发起时间（createTime）、项目名（projectName） -->
      <span>{{ approval.applicantName }} 发起</span>
      <span>{{ approval.createTime }}</span>
      <span>{{ approval.projectName }}</span>
    </div>
    <!-- 流程节点缩略展示 -->
    <div class="ap-row-flow">
      <!-- 流程节点缩略（BidApprovalRecord字段：nodeName/approverName/action，records可能为null） -->
      <template v-for="(node, idx) in (approval.records || [])">
        <span :key="'n'+idx" class="flow-node-mini" :class="miniNodeClass(node)">
          {{ node.approverName }}
        </span>
        <span v-if="idx < (approval.records ? approval.records.length : 0) - 1" :key="'a'+idx" class="fn-arrow">→</span>
      </template>
    </div>
  </div>
</template>

<script>
/**
 * 审批列表行组件
 * 展示审批单标题、状态、元信息、流程节点缩略
 * 已对接后端BidApprovalFlow和BidApprovalRecord字段
 */
export default {
  name: 'ApprovalRow',
  props: {
    /** 审批单数据（BidApprovalFlow） */
    approval: { type: Object, required: true },
    /** 是否选中 */
    selected: { type: Boolean, default: false }
  },
  computed: {
    /** 状态样式类（后端status: 0审批中/1已通过/2已退回/3已撤回） */
    statusClass() {
      const map = {
        0: 'st-processing',
        1: 'st-passed',
        2: 'st-rejected',
        3: 'st-recalled'
      }
      return map[this.approval.status] || 'st-pending'
    },
    /** 状态文本 */
    statusText() {
      const map = { 0: '审批中', 1: '已通过', 2: '已退回', 3: '已撤回' }
      return map[this.approval.status] || '未知'
    }
  },
  methods: {
    /** 缩略节点样式（BidApprovalRecord字段：action，pass→done，其他→todo） */
    miniNodeClass(node) {
      if (node.action === 'pass') return 'fn-done'
      if (node.action === 'reject') return 'fn-current'
      return 'fn-todo'
    }
  }
}
</script>

<style lang="scss" scoped>
.ap-row {
  background: #fff; border: 1px solid #e0e6f0; border-radius: 4px;
  margin-bottom: 8px; cursor: pointer; transition: all 0.12s;
}
.ap-row:hover { border-color: #25aac4; box-shadow: 0 1px 6px rgba(37,170,196,0.12); }
.ap-row.active { border-color: #25aac4; background: #f5fdff; box-shadow: 0 1px 6px rgba(37,170,196,0.15); }
.ap-row-head { padding: 10px 14px 6px; display: flex; align-items: flex-start; gap: 10px; }
.ap-row-title { font-size: 13px; font-weight: bold; color: #1c3a6e; flex: 1; line-height: 1.4; }
.ap-status { font-size: 11px; padding: 2px 8px; border-radius: 2px; white-space: nowrap; flex-shrink: 0; margin-top: 2px; }
.st-pending-me { background: #fff8e6; color: #c4a825; border: 1px solid #ffe099; }
.st-processing { background: #e8f3ff; color: #4a7fc1; }
.st-passed { background: #e8f8ef; color: #3aad6e; }
.st-rejected { background: #fdecea; color: #c45757; }
.st-recalled { background: #f0f0f0; color: #999; }
.st-pending { background: #f5f5f5; color: #999; }
.st-overdue { background: #fdecea; color: #c45757; border: 1px solid #f5b8b8; }
.ap-row-meta { padding: 0 14px 10px; display: flex; align-items: center; gap: 16px; font-size: 11px; color: #888; }
.ap-row-flow { padding: 0 14px 10px; display: flex; align-items: center; gap: 4px; flex-wrap: wrap; }
.flow-node-mini { font-size: 10px; padding: 1px 7px; border-radius: 2px; white-space: nowrap; }
.fn-done { background: #e8f8ef; color: #3aad6e; }
.fn-current { background: #fff8e6; color: #c4a825; border: 1px solid #ffe099; }
.fn-todo { background: #f5f5f5; color: #bbb; }
.fn-arrow { color: #ccc; font-size: 10px; }
</style>
