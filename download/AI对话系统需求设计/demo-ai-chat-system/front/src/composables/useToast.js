/**
 * Toast组合式函数 - 提供全局消息提示能力
 * 支持成功(ok)、错误(err)、警告(warn)三种类型
 */
import { ref } from 'vue'

/* 全局toast列表 */
const toasts = ref([])

let toastId = 0

/**
 * 显示toast消息
 * @param {string} msg - 消息内容
 * @param {string} type - 消息类型：ok/err/warn
 */
function showToast(msg, type = 'ok') {
  const id = ++toastId
  toasts.value.push({ id, msg, type })
  /* 3.2秒后自动移除 */
  setTimeout(() => {
    toasts.value = toasts.value.filter(t => t.id !== id)
  }, 3200)
}

/**
 * 移除指定toast
 * @param {number} id - toast唯一标识
 */
function removeToast(id) {
  toasts.value = toasts.value.filter(t => t.id !== id)
}

export function useToast() {
  return { toasts, showToast, removeToast }
}
