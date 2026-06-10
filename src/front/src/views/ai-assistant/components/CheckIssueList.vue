<template>
  <!-- 检查问题列表：严重程度筛选 + 可展开问题项 -->
  <div class="issue-panel">
    <div class="ip-header">
      <span class="ip-title">{{ title }}（{{ issues.length }}项）</span>
      <div class="ip-filters">
        <el-button
          v-for="f in filters"
          :key="f.key"
          size="mini"
          :type="activeSev === f.key ? 'warning' : ''"
          :style="f.style"
          @click="$emit('filter-sev', f.key)"
        >{{ f.label }}</el-button>
      </div>
    </div>
    <div class="issue-list">
      <div
        v-for="issue in issues"
        :key="issue.id"
        class="issue-item"
        :class="{ active: activeIssue === issue.id }"
        @click="$emit('toggle', issue.id)"
      >
        <div class="ii-header">
          <severity-tag :sev="issue.sev" />
          <span class="ii-desc">{{ issue.desc }}</span>
          <span class="ii-cat">{{ dimNameMap[issue.dim] || issue.dim }}</span>
        </div>
        <div v-if="activeIssue === issue.id" class="ii-body">
          <p v-if="issue.detail"><strong>问题位置/说明：</strong>{{ issue.detail }}</p>
          <p><strong>修复建议：</strong>{{ issue.fix }}</p>
          <div class="ii-action-row">
            <el-button size="mini" :type="issue.acked ? 'success' : ''" @click.stop="$emit('ack', issue)">
              {{ issue.acked ? '已修复' : '标记为已修复' }}
            </el-button>
            <el-button size="mini" @click.stop="$emit('locate', issue)">定位至文档</el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import SeverityTag from './SeverityTag'

/**
 * 文件智能检查 - 问题列表组件
 */
export default {
  name: 'CheckIssueList',
  components: { SeverityTag },
  props: {
    title: { type: String, default: '全部问题' },
    issues: { type: Array, default: () => [] },
    activeIssue: { type: [String, Number], default: null },
    activeSev: { type: String, default: 'all' },
    dimNameMap: { type: Object, default: () => ({}) },
    filters: { type: Array, default: () => [] }
  }
}
</script>

<style lang="scss" scoped>
.issue-panel { flex: 1; display: flex; flex-direction: column; overflow: hidden; }
.ip-header { display: flex; align-items: center; justify-content: space-between; padding: 10px 0 8px; }
.ip-title { font-size: 13px; font-weight: 700; color: #1c3a6e; }
.ip-filters { display: flex; gap: 6px; }
.issue-list { flex: 1; overflow-y: auto; }
.issue-item {
  background: #fff; border: 1px solid #e0e6f0; border-radius: 3px;
  margin-bottom: 8px; overflow: hidden; cursor: pointer; transition: border-color 0.12s;
  &:hover { border-color: #4a7fc1; }
  &.active { border-color: #e07b3a; }
}
.ii-header { padding: 9px 12px; display: flex; align-items: center; gap: 8px; }
.ii-desc { font-size: 12px; color: #333; flex: 1; line-height: 1.4; }
.ii-cat { font-size: 11px; color: #aaa; white-space: nowrap; }
.ii-body {
  padding: 8px 12px; background: #fafbfc; border-top: 1px solid #f0f0f0;
  font-size: 12px; color: #555; line-height: 1.6;
  strong { color: #333; }
}
.ii-action-row { margin-top: 8px; display: flex; gap: 6px; }
</style>
