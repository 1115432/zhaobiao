<!--
  ConfirmModal.vue - 通用确认弹窗
  替代原生confirm()，支持自定义标题和提示内容
  点击遮罩层可关闭
-->
<template>
  <div class="modal-mask" @click.self="$emit('cancel')">
    <div class="confirm-modal">
      <div class="confirm-icon">{{ type === 'danger' ? '⚠️' : '❓' }}</div>
      <h3 class="confirm-title">{{ title }}</h3>
      <p class="confirm-desc">{{ message }}</p>
      <div class="confirm-actions">
        <button class="btn btn-secondary" @click="$emit('cancel')">取消</button>
        <button :class="['btn', type === 'danger' ? 'btn-danger' : 'btn-primary-blue']" @click="$emit('confirm')">确定</button>
      </div>
    </div>
  </div>
</template>

<script setup>
defineProps({
  /** 弹窗标题 */
  title: { type: String, default: '确认操作' },
  /** 提示内容 */
  message: { type: String, default: '确定执行此操作吗？' },
  /** 类型：danger显示红色按钮 */
  type: { type: String, default: 'danger' }
})

defineEmits(['confirm', 'cancel'])
</script>

<style scoped>
.confirm-modal { background: #fff; border-radius: 18px; box-shadow: 0 20px 60px rgba(15,23,42,.2); width: 380px; padding: 28px 24px 20px; text-align: center; animation: fadeUp .2s; }
.confirm-icon { font-size: 36px; margin-bottom: 12px; }
.confirm-title { font-size: 16px; font-weight: 700; color: var(--text); margin-bottom: 8px; }
.confirm-desc { font-size: 13px; color: var(--muted); margin-bottom: 20px; line-height: 1.6; }
.confirm-actions { display: flex; justify-content: center; gap: 12px; }
.confirm-actions .btn { min-width: 80px; }
</style>
