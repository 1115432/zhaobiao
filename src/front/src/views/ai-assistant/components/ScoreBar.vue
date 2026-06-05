<template>
  <!-- 评分进度条组件 -->
  <div class="score-bar-wrap">
    <div class="score-bar-bg">
      <div class="score-bar-fill" :class="statusClass" :style="{ width: percentage + '%' }" />
    </div>
    <span class="score-bar-val" :class="statusClass">{{ score }} / {{ total }}</span>
  </div>
</template>

<script>
/**
 * 评分进度条组件
 * 根据分数显示不同颜色的进度条
 */
export default {
  name: 'ScoreBar',
  props: {
    /** 得分 */
    score: { type: Number, default: 0 },
    /** 满分 */
    total: { type: Number, default: 100 }
  },
  computed: {
    /** 百分比 */
    percentage() {
      return this.total > 0 ? Math.round((this.score / this.total) * 100) : 0
    },
    /** 状态样式类 */
    statusClass() {
      const pct = this.percentage
      if (pct >= 90) return 'ok'
      if (pct >= 70) return 'warn'
      return 'fail'
    }
  }
}
</script>

<style lang="scss" scoped>
.score-bar-wrap {
  display: flex;
  align-items: center;
  gap: 8px;
}
.score-bar-bg {
  flex: 1;
  background: #f0f0f0;
  border-radius: 2px;
  height: 6px;
}
.score-bar-fill {
  height: 6px;
  border-radius: 2px;
  &.ok { background: #27a65a; }
  &.warn { background: #e07b3a; }
  &.fail { background: #c45757; }
}
.score-bar-val {
  font-size: 12px;
  font-weight: 700;
  white-space: nowrap;
  &.ok { color: #27a65a; }
  &.warn { color: #e07b3a; }
  &.fail { color: #c45757; }
}
</style>
