<template>
  <div class="knowledge-page-container" :class="pageClass">
    <div class="page-header">
      <div class="page-title" :style="{ borderLeftColor: accentColor }">{{ title }}</div>
      <div v-if="$slots['header-actions']" class="page-actions">
        <slot name="header-actions" />
      </div>
    </div>
    <div class="page-body" :class="bodyClass">
      <slot />
    </div>
  </div>
</template>

<script>
export default {
  name: 'KnowledgePageContainer',
  props: {
    /** 页面标题 */
    title: { type: String, required: true },
    /** 标题左侧色块颜色 */
    accentColor: { type: String, default: '#1c3a6e' },
    /** 外层容器附加 class */
    pageClass: { type: [String, Array, Object], default: '' },
    /** 内容区域附加 class */
    bodyClass: { type: [String, Array, Object], default: '' }
  }
}
</script>

<style lang="scss" scoped>
.knowledge-page-container {
  background: #f5f6f8;
  min-height: 100%;
  padding: 0 20px 20px;

  .page-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 12px 0;
  }

  .page-title {
    font-size: 16px;
    font-weight: bold;
    color: #1c3a6e;
    border-left: 4px solid #1c3a6e;
    padding-left: 10px;
  }

  .page-actions {
    display: flex;
    align-items: center;
    gap: 12px;
  }

  .page-body {
    margin-top: 0;
  }
}
</style>
