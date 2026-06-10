<template>
  <!-- 检查维度卡片网格 -->
  <div class="dim-grid">
    <div
      v-for="dim in dimensions"
      :key="dim.key"
      class="dim-card"
      :class="{ active: activeDim === dim.key }"
      @click="$emit('select', dim.key)"
    >
      <div class="dc-top">
        <span class="dc-icon">{{ dimIcons[dim.key] || '📋' }}</span>
        <span class="dc-score-badge" :class="dim.status">{{ dim.score }}</span>
      </div>
      <div class="dc-title">{{ dim.name }}</div>
      <div class="dc-status" :class="dim.status">{{ dimStatusText(dim) }}</div>
      <div class="dc-progress">
        <div class="dc-progress-fill" :class="dim.status" :style="{ width: dim.score + '%' }" />
      </div>
    </div>
  </div>
</template>

<script>
/**
 * 文件智能检查 - 维度卡片网格
 */
export default {
  name: 'CheckDimGrid',
  props: {
    dimensions: { type: Array, default: () => [] },
    activeDim: { type: String, default: 'all' }
  },
  data() {
    return {
      dimIcons: {
        all: '📋',
        complete: '✅',
        consist: '🔗',
        error: '🔍',
        comply: '⚖️',
        sensitive: '🔒'
      }
    }
  },
  methods: {
    /**
     * 维度状态描述文案
     * @param {Object} dim 维度项
     * @returns {string}
     */
    dimStatusText(dim) {
      if (dim.issueCount != null) {
        if (dim.issueCount === 0) return '未发现异常'
        return dim.issueCount + '项问题'
      }
      const map = { ok: '通过', warn: '警告', fail: '不通过' }
      return map[dim.status] || ''
    }
  }
}
</script>

<style lang="scss" scoped>
.dim-grid { display: grid; grid-template-columns: 1fr 1fr 1fr; gap: 10px; margin-bottom: 16px; }
.dim-card {
  background: #fff; border: 1px solid #e0e6f0; border-radius: 3px;
  padding: 12px 14px; cursor: pointer; transition: border-color 0.15s, box-shadow 0.15s;
  &:hover { border-color: #4a7fc1; box-shadow: 0 2px 8px rgba(74,127,193,0.1); }
  &.active { border-color: #e07b3a; box-shadow: 0 2px 8px rgba(224,123,58,0.15); }
  &.active .dc-title { color: #e07b3a; }
}
.dc-top { display: flex; align-items: center; justify-content: space-between; margin-bottom: 8px; }
.dc-icon { font-size: 16px; }
.dc-score-badge { font-size: 13px; font-weight: 700; }
.dc-score-badge.ok { color: #27a65a; }
.dc-score-badge.warn { color: #e07b3a; }
.dc-score-badge.fail { color: #c45757; }
.dc-title { font-size: 12px; font-weight: 600; color: #333; margin-bottom: 4px; }
.dc-status { font-size: 11px; }
.dc-status.ok { color: #27a65a; }
.dc-status.warn { color: #e07b3a; }
.dc-status.fail { color: #c45757; }
.dc-progress { height: 4px; background: #f0f0f0; border-radius: 2px; margin-top: 8px; }
.dc-progress-fill { height: 4px; border-radius: 2px; }
.dc-progress-fill.ok { background: #27a65a; }
.dc-progress-fill.warn { background: #e07b3a; }
.dc-progress-fill.fail { background: #c45757; }
</style>
