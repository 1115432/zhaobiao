<template>
  <!-- KPI指标卡片：展示单项统计数值，左侧色条标识类型 -->
  <div class="kpi-card" :class="`c-${color}`">
    <div class="kpi-label">{{ label }}</div>
    <div class="kpi-value">
      {{ displayValue }}
      <span class="kpi-unit">{{ unit }}</span>
    </div>
    <!-- 较上期变化提示 -->
    <div v-if="change !== null && change !== undefined" class="kpi-sub">
      较上期
      <span :class="change >= 0 ? 'up' : 'down'">
        {{ change >= 0 ? '↑' : '↓' }} {{ Math.abs(change) }} {{ unit }}
      </span>
    </div>
  </div>
</template>

<script>
export default {
  name: 'StatKpiCard',
  props: {
    /** 指标标签 */
    label: { type: String, required: true },
    /** 指标数值 */
    value: { type: [Number, String], default: 0 },
    /** 数值单位，如"个"、"%"、"万" */
    unit: { type: String, default: '' },
    /** 颜色主题：blue/teal/green/gold/purple/navy */
    color: { type: String, default: 'blue' },
    /** 较上期变化值，null则不显示 */
    change: { type: Number, default: null }
  },
  computed: {
    /** 格式化显示数值（千分位） */
    displayValue() {
      const v = Number(this.value)
      if (isNaN(v)) return this.value
      // 整数千分位，小数保留1位
      if (Number.isInteger(v)) {
        return v.toLocaleString('zh-CN')
      }
      return v.toLocaleString('zh-CN', { maximumFractionDigits: 1 })
    }
  }
}
</script>

<style lang="scss" scoped>
/* KPI卡片整体 */
.kpi-card {
  background: #fff;
  border: 1px solid #e0e6f0;
  border-radius: 4px;
  padding: 14px 16px;
  position: relative;
  overflow: hidden;

  /* 左侧色条 */
  &::before {
    content: '';
    position: absolute;
    left: 0;
    top: 0;
    bottom: 0;
    width: 4px;
  }

  /* 各颜色主题的色条 */
  &.c-blue::before   { background: #4a7fc1; }
  &.c-teal::before   { background: #25aac4; }
  &.c-green::before  { background: #3aad6e; }
  &.c-gold::before   { background: #c4a825; }
  &.c-purple::before { background: #8a5fc8; }
  &.c-navy::before   { background: #1c3a6e; }
}

/* 指标标签 */
.kpi-label {
  font-size: 11px;
  color: #888;
  margin-bottom: 6px;
}

/* 指标数值 */
.kpi-value {
  font-size: 22px;
  font-weight: bold;
  color: #1c3a6e;
  line-height: 1.2;
}

/* 数值单位 */
.kpi-unit {
  font-size: 12px;
  font-weight: normal;
  color: #888;
  margin-left: 2px;
}

/* 较上期变化 */
.kpi-sub {
  font-size: 11px;
  color: #aaa;
  margin-top: 5px;

  .up   { color: #3aad6e; }
  .down { color: #e05757; }
}
</style>
