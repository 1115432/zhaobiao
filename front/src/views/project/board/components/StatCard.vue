<template>
  <!-- 看板统计卡片：展示单项统计数值，支持选中高亮 -->
  <div class="stat-card" :class="{ active: active }" @click="$emit('click')">
    <div class="stat-icon" :class="`stat-icon--${color}`">
      <i :class="icon"></i>
    </div>
    <div class="stat-info">
      <div class="stat-num" :class="`stat-num--${color}`">{{ value }}</div>
      <div class="stat-label">{{ label }}</div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'BoardStatCard',
  props: {
    /** 统计标签 */
    label: { type: String, required: true },
    /** 统计数值 */
    value: { type: [Number, String], default: 0 },
    /** Element-UI 图标类名 */
    icon: { type: String, default: 'el-icon-data-line' },
    /** 颜色主题：blue/primary/success/warning/info */
    color: { type: String, default: 'blue' },
    /** 是否选中高亮 */
    active: { type: Boolean, default: false }
  }
}
</script>

<style lang="scss" scoped>
/* 卡片整体 */
.stat-card {
  background: #fff;
  border: 1px solid #e0e6f0;
  border-radius: 4px;
  padding: 14px 16px;
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  transition: box-shadow 0.15s;

  &:hover {
    box-shadow: 0 2px 8px rgba(28, 58, 110, 0.10);
  }

  /* 选中状态 */
  &.active {
    border-color: #4a7fc1;
    box-shadow: 0 0 0 2px rgba(74, 127, 193, 0.18);
  }
}

/* 图标区域 */
.stat-icon {
  width: 44px;
  height: 44px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  flex-shrink: 0;

  &--blue    { background: #e8f0fb; color: #1c3a6e; }
  &--primary { background: #e6f7ff; color: #1890ff; }
  &--success { background: #f6ffed; color: #52c41a; }
  &--warning { background: #fff7e6; color: #fa8c16; }
  &--info    { background: #f9f0ff; color: #722ed1; }
}

/* 数值 */
.stat-num {
  font-size: 26px;
  font-weight: bold;
  line-height: 1;

  &--blue    { color: #1c3a6e; }
  &--primary { color: #1890ff; }
  &--success { color: #52c41a; }
  &--warning { color: #fa8c16; }
  &--info    { color: #722ed1; }
}

/* 标签 */
.stat-label {
  font-size: 12px;
  color: #888;
  margin-top: 4px;
}
</style>
