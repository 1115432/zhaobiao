<template>
  <!-- 风险等级标签组件 -->
  <span class="risk-tag" :class="level">{{ label }}</span>
</template>

<script>
/**
 * 风险等级标签组件
 * 显示高风险/中风险/低风险标签
 */
export default {
  name: 'RiskLevelTag',
  props: {
    /** 风险等级：high-高, med-中, low-低 */
    level: { type: String, default: 'low' }
  },
  computed: {
    /** 标签文本 */
    label() {
      const map = { high: '高风险', medium: '中风险', med: '中风险', low: '低风险' }
      return map[this.level] || '低风险'
    }
  }
}
</script>

<style lang="scss" scoped>
.risk-tag {
  display: inline-block;
  padding: 2px 7px;
  border-radius: 2px;
  font-size: 11px;
  font-weight: 600;
  white-space: nowrap;
  &.high { background: #fde8e8; color: #c45757; }
  &.medium, &.med { background: #fff4e6; color: #e07b3a; }
  &.low { background: #e8f6ee; color: #27a65a; }
}
</style>
