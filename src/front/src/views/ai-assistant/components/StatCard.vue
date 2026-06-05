<template>
  <!-- 统计卡片组件：数值 + 标签 -->
  <div class="stat-card">
    <span class="sc-num" :class="status">{{ value }}</span>
    <span class="sc-label">{{ label }}</span>
  </div>
</template>

<script>
/**
 * 统计卡片组件
 * 用于展示统计数值，支持不同状态颜色
 */
export default {
  name: 'StatCard',
  props: {
    /** 统计数值 */
    value: { type: [Number, String], default: 0 },
    /** 标签文本 */
    label: { type: String, default: '' },
    /** 状态：ok-通过/成功, warn-警告, fail-失败/不通过, pos-正偏离, neg-负偏离 */
    status: { type: String, default: 'ok' }
  }
}
</script>

<style lang="scss" scoped>
.stat-card { text-align: center; }
.sc-num { font-size: 24px; font-weight: 700; display: block; }
.sc-num.ok { color: #27a65a; }
.sc-num.warn { color: #e07b3a; }
.sc-num.fail { color: #c45757; }
.sc-num.pos { color: #4a7fc1; }
.sc-num.neg { color: #e07b3a; }
.sc-label { font-size: 12px; color: #888; margin-top: 2px; display: block; }
</style>
