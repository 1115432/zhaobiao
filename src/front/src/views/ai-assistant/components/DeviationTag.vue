<template>
  <!-- 偏离标签组件 -->
  <span class="dev-tag" :class="devClass">{{ deviation }}</span>
</template>

<script>
/**
 * 偏离标签组件
 * 显示偏离情况标签（完全响应/正偏离/负偏离/未响应）
 */
export default {
  name: 'DeviationTag',
  props: {
    /** 偏离情况文本 */
    deviation: { type: String, default: '完全响应' }
  },
  computed: {
    devClass() {
      const map = { '完全响应': 'ok', '正偏离': 'pos', '负偏离': 'neg', '未响应': 'fail' }
      return map[this.deviation] || ''
    }
  }
}
</script>

<style lang="scss" scoped>
.dev-tag {
  display: inline-block; padding: 2px 8px; border-radius: 2px;
  font-size: 11px; font-weight: 600;
  &.ok { background: #e8f6ee; color: #27a65a; }
  &.pos { background: #eaf0fc; color: #4a7fc1; }
  &.neg { background: #fff4e6; color: #e07b3a; }
  &.fail { background: #fde8e8; color: #c45757; }
}
</style>
