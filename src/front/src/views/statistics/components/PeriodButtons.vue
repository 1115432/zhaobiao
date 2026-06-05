<template>
  <!-- 周期/粒度按钮组：支持v-model双向绑定当前选中项 -->
  <div class="period-btns">
    <span
      v-for="opt in options"
      :key="opt.key"
      class="period-btn"
      :class="{ active: value === opt.key }"
      @click="$emit('input', opt.key)"
    >{{ opt.label }}</span>
  </div>
</template>

<script>
export default {
  name: 'PeriodButtons',
  props: {
    /** 当前选中项的key，支持v-model */
    value: { type: String, required: true },
    /** 选项列表 [{ key: string, label: string }] */
    options: { type: Array, required: true }
  }
}
</script>

<style lang="scss" scoped>
/* 按钮组容器 */
.period-btns {
  display: flex;
}

/* 单个周期按钮 */
.period-btn {
  padding: 4px 14px;
  font-size: 12px;
  border: 1px solid #ddd;
  cursor: pointer;
  background: #fff;
  color: #555;
  transition: all 0.12s;

  &:first-child { border-radius: 2px 0 0 2px; }
  &:last-child  { border-radius: 0 2px 2px 0; }
  & + .period-btn { border-left: none; }
  &.active { background: #1c3a6e; color: #fff; border-color: #1c3a6e; }
}
</style>
