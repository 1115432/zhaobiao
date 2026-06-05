<template>
  <!-- 通用面板块：工作台各区块统一的白色卡片容器 -->
  <div class="panel-block">
    <div class="panel-header">
      <span class="panel-title">{{ title }}</span>
      <div v-if="$slots.actions" class="panel-actions">
        <slot name="actions" />
      </div>
    </div>
    <slot />
  </div>
</template>

<script>
export default {
  name: 'PanelBlock',
  props: {
    /** 面板标题 */
    title: { type: String, required: true }
  }
}
</script>

<style lang="scss" scoped>
/* 面板容器 */
.panel-block {
  background: #fff;
  border: 1px solid #e0e6f0;
  border-radius: 4px;
  overflow: hidden;
}

/* 面板头部 */
.panel-header {
  padding: 10px 16px;
  border-bottom: 1px solid #edf0f5;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

/* 面板标题 */
.panel-title {
  font-size: 13px;
  font-weight: bold;
  color: #1c3a6e;
  border-left: 3px solid #1c3a6e;
  padding-left: 8px;
}
</style>
