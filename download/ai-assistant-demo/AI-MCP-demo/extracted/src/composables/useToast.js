/**
 * Toast通知组合式函数
 * 提供全局Toast消息提示能力，支持成功/错误/警告三种类型
 */
import { ref } from 'vue'

/** Toast消息列表（响应式） */
const toasts = ref([])

/** 自增ID，用于唯一标识每条Toast */
let toastId = 0

/**
 * 显示Toast通知
 * @param {string} message - 通知内容
 * @param {'ok'|'err'|'warn'} type - 通知类型：ok=成功，err=错误，warn=警告
 */
export function showToast(message, type = 'ok') {
  const id = ++toastId
  toasts.value.push({ id, message, type })
  /* 3.2秒后自动移除 */
  setTimeout(() => {
    toasts.value = toasts.value.filter(t => t.id !== id)
  }, 3200)
}

/**
 * 获取Toast列表的响应式引用
 * @returns {import('vue').Ref<Array>} Toast列表
 */
export function useToasts() {
  return toasts
}
