<template>
  <!-- 页面头部组件：标题 + 操作区 -->
  <div class="page-header">
    <div class="page-title">{{ title }}</div>
    <div class="page-actions">
      <slot />
    </div>
  </div>
</template>

<script>
/**
 * 页面头部组件
 * 统一页面标题和操作按钮区域的布局
 */
export default {
  name: 'PageHeader',
  props: {
    /** 页面标题 */
    title: { type: String, default: '' }
  }
}
</script>

<style lang="scss" scoped>
.page-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 16px; }
.page-title { font-size: 16px; font-weight: bold; color: #1c3a6e; border-left: 4px solid #1c3a6e; padding-left: 10px; }
.page-actions { display: flex; align-items: center; }
</style>
