<template>
  <!-- 表格卡片：统一封装表格标题栏+内容区，减少重复结构 -->
  <div class="table-card">
    <div class="table-header">
      <div class="table-header-title">{{ title }}</div>
      <slot name="action"></slot>
    </div>
    <slot></slot>
  </div>
</template>

<script>
export default {
  name: 'TableCard',
  props: {
    /** 表格标题文字 */
    title: { type: String, required: true }
  }
}
</script>

<style lang="scss" scoped>
/* 表格卡片 */
.table-card {
  background: #fff;
  border: 1px solid #e0e6f0;
  border-radius: 4px;
  overflow: hidden;
}

/* 表格头部 */
.table-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  border-bottom: 1px solid #e0e6f0;
}

/* 表格标题 */
.table-header-title {
  font-size: 13px;
  font-weight: bold;
  color: #1c3a6e;
  display: flex;
  align-items: center;
  gap: 8px;

  &::before {
    content: '';
    display: inline-block;
    width: 3px;
    height: 14px;
    background: #c4a825;
    border-radius: 2px;
  }
}
</style>
