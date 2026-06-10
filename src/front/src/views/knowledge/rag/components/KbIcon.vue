<template>
  <!-- 知识库图标：emoji + 背景色 -->
  <span class="kb-icon" :style="{ background: color }">{{ icon }}</span>
</template>

<script>
export default {
  name: 'KbIcon',
  props: {
    /** 图标 emoji */
    icon: { type: String, default: '📚' },
    /** 背景色 */
    color: { type: String, default: '#8a5fc8' }
  }
}
</script>

<style lang="scss" scoped>
.kb-icon {
  display: inline-flex;
  width: 28px;
  height: 28px;
  border-radius: 6px;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 14px;
}
</style>
