<template>
  <!-- Toast通知容器，固定在页面右下角 -->
  <div class="toastbox">
    <div
      v-for="t in toasts"
      :key="t.id"
      class="toast"
      :class="t.type"
    >
      {{ t.message }}
    </div>
  </div>
</template>

<script setup>
/**
 * ToastContainer组件
 * 全局Toast通知渲染容器，显示在页面右下角
 * 自动从useToast组合式函数获取消息列表
 */
import { useToasts } from '@/composables/useToast'

/** 获取响应式Toast列表 */
const toasts = useToasts()
</script>

<style scoped>
/* Toast容器：固定定位在右下角 */
.toastbox {
  position: fixed;
  bottom: 20px;
  right: 20px;
  display: grid;
  gap: 8px;
  z-index: 9999;
}

/* 单条Toast样式 */
.toast {
  padding: 10px 16px;
  border-radius: 12px;
  font-size: 13px;
  animation: fadeUp 0.2s ease;
}

/* 成功提示 - 绿色 */
.toast.ok { background: #dcfce7; color: #166534; }
/* 错误提示 - 红色 */
.toast.err { background: #fee2e2; color: #991b1b; }
/* 警告提示 - 橙色 */
.toast.warn { background: #fef3c7; color: #92400e; }

/* 从下方淡入动画 */
@keyframes fadeUp {
  from { opacity: 0; transform: translateY(8px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>
