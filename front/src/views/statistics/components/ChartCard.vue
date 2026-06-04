<template>
  <!-- 图表卡片：统一封装图表标题栏+内容区，减少重复结构 -->
  <div class="chart-card">
    <div class="chart-title">
      <div class="chart-title-left">{{ title }}</div>
      <slot name="action"></slot>
    </div>
    <slot></slot>
  </div>
</template>

<script>
export default {
  name: 'ChartCard',
  props: {
    /** 图表标题文字 */
    title: { type: String, required: true }
  }
}
</script>

<style lang="scss" scoped>
/* 图表卡片 */
.chart-card {
  background: #fff;
  border: 1px solid #e0e6f0;
  border-radius: 4px;
  padding: 14px 16px;
}

/* 图表标题 */
.chart-title {
  font-size: 13px;
  font-weight: bold;
  color: #1c3a6e;
  margin-bottom: 12px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

/* 标题左侧装饰条 */
.chart-title-left {
  display: flex;
  align-items: center;
  gap: 8px;

  &::before {
    content: '';
    display: inline-block;
    width: 3px;
    height: 14px;
    background: #1c3a6e;
    border-radius: 2px;
    flex-shrink: 0;
  }
}
</style>
