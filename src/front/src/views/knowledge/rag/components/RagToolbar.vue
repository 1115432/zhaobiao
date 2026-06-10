<template>
  <!-- RAG 页面通用工具栏容器 -->
  <div class="rag-toolbar">
    <slot />
  </div>
</template>

<script>
export default {
  name: 'RagToolbar'
}
</script>

<style lang="scss" scoped>
.rag-toolbar {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
  flex-wrap: wrap;
}

::v-deep .rag-toolbar-sep {
  width: 1px;
  height: 20px;
  background: #e0e6f0;
  margin: 0 4px;
  flex-shrink: 0;
}
</style>
