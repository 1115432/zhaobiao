<template>
  <!-- 统计卡片：展示单项统计数值 -->
  <div class="stat-card" @click="$emit('click')">
    <div class="stat-icon" :class="iconClass">
      <i :class="icon"></i>
    </div>
    <div class="stat-info">
      <div class="stat-num" :class="numClass">{{ value }}</div>
      <div class="stat-label">{{ label }}</div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'StatCard',
  props: {
    /** 统计标签 */
    label: { type: String, required: true },
    /** 统计数值 */
    value: { type: [Number, String], default: 0 },
    /** Element-UI 图标类名 */
    icon: { type: String, default: 'el-icon-data-line' },
    /** 颜色主题：blue | orange | red | purple */
    color: { type: String, default: 'blue' }
  },
  computed: {
    /** 图标背景色 class */
    iconClass() {
      return `stat-icon--${this.color}`
    },
    /** 数值颜色 class */
    numClass() {
      return `stat-num--${this.color}`
    }
  }
}
</script>

<style lang="scss" scoped>
/* 卡片整体 */
.stat-card {
  background: #fff;
  border: 1px solid #e0e6f0;
  border-radius: 4px;
  padding: 16px 18px;
  display: flex;
  align-items: center;
  gap: 14px;
  cursor: pointer;
  transition: box-shadow 0.15s;

  &:hover {
    box-shadow: 0 2px 8px rgba(28, 58, 110, 0.08);
  }
}

/* 图标区域 */
.stat-icon {
  width: 46px;
  height: 46px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  flex-shrink: 0;

  &--blue   { background: #e8f0fc; color: #4a7fc1; }
  &--orange { background: #fef3e8; color: #e07b3a; }
  &--red    { background: #fdecea; color: #c45757; }
  &--purple { background: #f3eefb; color: #8a5fc8; }
}

/* 数值 */
.stat-num {
  font-size: 26px;
  font-weight: bold;
  line-height: 1;

  &--blue   { color: #4a7fc1; }
  &--orange { color: #e07b3a; }
  &--red    { color: #c45757; }
  &--purple { color: #8a5fc8; }
}

/* 标签 */
.stat-label {
  font-size: 12px;
  color: #888;
  margin-top: 4px;
}
</style>
