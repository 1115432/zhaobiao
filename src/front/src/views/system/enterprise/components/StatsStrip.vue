<template>
  <!-- 统计信息条组件：展示列表统计摘要信息 -->
  <div class="stats-strip">
    <span v-for="item in items" :key="item.label" class="stats-item">
      {{ item.label }}：<strong :style="{ color: item.color || '#1c3a6e' }">{{ item.value }}</strong>
    </span>
  </div>
</template>

<script>
export default {
  name: 'StatsStrip',
  props: {
    /** 统计项数组，每项包含label/value/color */
    items: { type: Array, required: true }
  }
}
</script>

<style lang="scss" scoped>
/* 统计条容器 */
.stats-strip {
  background: #fff;
  border-bottom: 1px solid #e0e6f0;
  padding: 8px 20px;
  display: flex;
  gap: 24px;
  align-items: center;
  font-size: 12px;
  color: #666;
}
</style>
