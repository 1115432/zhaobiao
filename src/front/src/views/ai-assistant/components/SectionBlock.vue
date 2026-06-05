<template>
  <!-- 区块组件：标题 + 内容区 -->
  <div class="sec">
    <div class="sec-hd">
      {{ title }}
      <slot name="header-extra" />
    </div>
    <div class="sec-bd">
      <slot />
    </div>
  </div>
</template>

<script>
/**
 * 区块组件
 * 统一内容区块的标题和内容布局
 */
export default {
  name: 'SectionBlock',
  props: {
    /** 区块标题 */
    title: { type: String, default: '' }
  }
}
</script>

<style lang="scss" scoped>
.sec {
  background: #fff;
  border: 1px solid #e0e6f0;
  border-radius: 3px;
  margin-bottom: 14px;
  overflow: hidden;
}
.sec-hd {
  background: #f5f7fc;
  border-bottom: 1px solid #e0e6f0;
  padding: 8px 14px;
  font-size: 13px;
  font-weight: 600;
  color: #1c3a6e;
  display: flex;
  align-items: center;
  gap: 8px;
}
.sec-bd { padding: 12px 14px; }
</style>
