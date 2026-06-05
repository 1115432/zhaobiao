<template>
  <!-- 空状态组件：图标 + 描述 + 操作按钮 -->
  <div class="empty-state">
    <i :class="icon" />
    <p>{{ description }}</p>
    <el-button v-if="actionText" :type="actionType" size="small" @click="$emit('action')">{{ actionText }}</el-button>
  </div>
</template>

<script>
/**
 * 空状态组件
 * 用于无数据或待操作状态的展示
 */
export default {
  name: 'EmptyState',
  props: {
    /** 图标类名 */
    icon: { type: String, default: 'el-icon-folder-opened' },
    /** 描述文本 */
    description: { type: String, default: '暂无数据' },
    /** 操作按钮文本 */
    actionText: { type: String, default: '' },
    /** 操作按钮类型 */
    actionType: { type: String, default: 'primary' }
  }
}
</script>

<style lang="scss" scoped>
.empty-state {
  padding: 80px 20px;
  text-align: center;
  color: #bbb;
  i { font-size: 48px; margin-bottom: 12px; display: block; }
  p { font-size: 13px; margin-bottom: 16px; }
}
</style>
