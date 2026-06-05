<template>
  <!-- 审批流程图组件：展示审批节点纵向流程 -->
  <div class="flow-chart">
    <h5 class="flow-chart-title">审批流程</h5>
    <div class="flow-nodes">
      <div v-for="(node, idx) in nodes" :key="idx" class="flow-node-wrap">
        <!-- 左侧圆圈+连线 -->
        <div class="flow-node-line-col">
          <!-- 节点圆圈（BidApprovalRecord字段：nodeOrder） -->
          <div class="fn-circle" :style="{ background: circleColor(node) }">{{ node.nodeOrder }}</div>
          <div v-if="idx < nodes.length - 1" class="fn-line" :class="lineClass(node, nodes[idx+1])"></div>
        </div>
        <!-- 右侧节点卡片 -->
        <div class="flow-node-content" :style="{ paddingBottom: idx < nodes.length - 1 ? '16px' : '4px' }">
          <div class="fn-card" :class="cardClass(node)">
            <!-- 节点名称（BidApprovalRecord字段：nodeOrder/approverName） -->
            <div class="fn-name">
              {{ node.nodeOrder }} {{ node.nodeName }}
              &nbsp;
              <span class="fn-badge" :class="badgeClass(node)">{{ badgeText(node) }}</span>
            </div>
            <div class="fn-role">{{ node.approverName }}</div>
            <!-- 已处理节点显示审批意见（BidApprovalRecord字段：comment） -->
            <div v-if="node.action && node.comment" class="fn-comment">
              {{ node.comment }}
            </div>
            <!-- 已处理节点显示结果（BidApprovalRecord字段：action/actionTime） -->
            <div v-if="node.action" class="fn-result">
              <span class="fn-badge" :class="node.action === 'pass' ? 'fb-passed' : 'fb-rejected'">
                {{ node.action === 'pass' ? '通过' : '退回' }}
              </span>
              <span class="fn-time">{{ node.actionTime }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
/**
 * 审批流程图组件
 * 纵向展示审批节点，含状态标识、审批意见、时间
 * 已对接后端BidApprovalRecord字段
 */
export default {
  name: 'FlowChart',
  props: {
    /** 审批节点数组（BidApprovalRecord列表） */
    nodes: { type: Array, required: true }
  },
  methods: {
    /** 圆圈颜色（根据action判断：pass→绿，reject→红，无action→灰） */
    circleColor(node) {
      if (node.action === 'pass') return '#3aad6e'
      if (node.action === 'reject') return '#c45757'
      return '#ccc'
    },
    /** 连线样式类 */
    lineClass(current, next) {
      if (current.action === 'pass' && next.action === 'pass') return 'done'
      if (current.action === 'pass' && !next.action) return 'current'
      return ''
    },
    /** 卡片样式类 */
    cardClass(node) {
      if (node.action === 'reject') return 'rejected'
      if (node.action === 'pass') return 'done'
      return 'todo'
    },
    /** 徽章样式类 */
    badgeClass(node) {
      if (node.action === 'pass') return 'fb-passed'
      if (node.action === 'reject') return 'fb-rejected'
      return 'fb-todo'
    },
    /** 徽章文本 */
    badgeText(node) {
      if (node.action === 'pass') return '已通过'
      if (node.action === 'reject') return '已退回'
      return '待审批'
    }
  }
}
</script>

<style lang="scss" scoped>
.flow-chart { padding: 14px 16px; }
.flow-chart-title { font-size: 12px; color: #999; margin-bottom: 12px; font-weight: normal; }
.flow-nodes { display: flex; flex-direction: column; }
.flow-node-wrap { display: flex; align-items: stretch; }
.flow-node-line-col { display: flex; flex-direction: column; align-items: center; width: 28px; flex-shrink: 0; }
.fn-circle {
  width: 24px; height: 24px; border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  font-size: 10px; font-weight: bold; color: #fff; flex-shrink: 0; z-index: 1;
}
.fn-line { flex: 1; width: 2px; background: #e0e6f0; }
.fn-line.done { background: #3aad6e; }
.fn-line.current { background: linear-gradient(#3aad6e, #e0e6f0); }
.flow-node-content { flex: 1; padding-left: 10px; }
.fn-card { border: 1px solid #e0e6f0; border-radius: 4px; padding: 10px 12px; }
.fn-card.done { border-color: #b8e8cc; background: #f5fff9; }
.fn-card.current { border-color: #ffe099; background: #fffdf0; }
.fn-card.todo { background: #fafafa; }
.fn-card.rejected { border-color: #f5b8b8; background: #fff5f5; }
.fn-name { font-size: 13px; font-weight: bold; color: #333; margin-bottom: 4px; }
.fn-role { font-size: 11px; color: #888; }
.fn-badge { padding: 1px 6px; border-radius: 2px; font-size: 10px; font-weight: bold; }
.fb-passed { background: #e8f8ef; color: #3aad6e; }
.fb-pending { background: #fff8e6; color: #c4a825; }
.fb-todo { background: #f5f5f5; color: #bbb; }
.fb-rejected { background: #fdecea; color: #c45757; }
.fn-comment { margin-top: 6px; font-size: 11px; color: #555; background: #f8f9fc; padding: 5px 8px; border-radius: 3px; border-left: 2px solid #ddd; line-height: 1.5; }
.fn-result { display: flex; align-items: center; gap: 6px; margin-top: 6px; font-size: 11px; }
.fn-time { color: #888; }
</style>
