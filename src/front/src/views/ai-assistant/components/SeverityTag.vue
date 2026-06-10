<template>
  <!-- 严重程度标签组件 -->
  <span class="sev-tag" :class="sev">{{ label }}</span>
</template>

<script>
/**
 * 严重程度标签组件
 * 用于文件智能检查的问题严重程度标记
 */
export default {
  name: 'SeverityTag',
  props: {
    /** 严重程度：high-严重, med-中等, low-提示 */
    sev: { type: String, default: 'low' }
  },
  computed: {
    /** 标签文本 */
    label() {
      const map = { high: '高危', med: '警告', low: '提示' }
      return map[this.sev] || '提示'
    }
  }
}
</script>

<style lang="scss" scoped>
.sev-tag {
  display: inline-block;
  padding: 2px 7px;
  border-radius: 2px;
  font-size: 11px;
  font-weight: 600;
  white-space: nowrap;
  &.high { background: #fde8e8; color: #c45757; }
  &.med { background: #fff4e6; color: #e07b3a; }
  &.low { background: #e8f6ee; color: #27a65a; }
}
</style>
