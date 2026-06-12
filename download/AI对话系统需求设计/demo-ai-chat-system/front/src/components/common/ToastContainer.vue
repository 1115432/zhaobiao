<!--
  ToastContainer.vue - Toast通知容器
  显示成功/错误/警告消息，3.2秒后自动消失
-->
<template>
  <div class="toastbox">
    <div
      v-for="t in toasts"
      :key="t.id"
      :class="['toast', t.type]"
      @click="removeToast(t.id)"
    >
      {{ t.msg }}
    </div>
  </div>
</template>

<script setup>
import { useToast } from '@/composables/useToast'
const { toasts, removeToast } = useToast()
</script>

<style scoped>
.toastbox { position: fixed; bottom: 20px; right: 20px; display: grid; gap: 8px; z-index: 9999; }
.toast { padding: 10px 16px; border-radius: 12px; font-size: 13px; animation: fadeUp .2s; cursor: pointer; }
.toast.ok { background: #dcfce7; color: #166534; }
.toast.err { background: #fee2e2; color: #991b1b; }
.toast.warn { background: #fef3c7; color: #92400e; }
</style>
