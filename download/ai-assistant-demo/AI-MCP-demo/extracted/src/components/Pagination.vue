<template>
  <!-- 通用翻页组件 -->
  <div class="pagination">
    <button class="btn btn-secondary" :disabled="page <= 1" @click="changePage(page - 1)">上一页</button>
    <span class="page-info">{{ page }} / {{ totalPages || 1 }}</span>
    <button class="btn btn-secondary" :disabled="page >= totalPages" @click="changePage(page + 1)">下一页</button>
    <select class="size-select" :value="size" @change="changeSize($event.target.value)">
      <option v-for="s in sizeOptions" :key="s" :value="s">{{ s }}条/页</option>
    </select>
  </div>
</template>

<script setup>
/**
 * Pagination组件
 * 通用翻页组件，支持上一页/下一页/每页条数切换
 */

/** 组件属性定义 */
const props = defineProps({
  /** 当前页码 */
  page: { type: Number, default: 1 },
  /** 每页条数 */
  size: { type: Number, default: 10 },
  /** 总页数 */
  totalPages: { type: Number, default: 1 }
})

/** 组件事件定义 */
const emit = defineEmits(['change'])

/** 每页条数选项 */
const sizeOptions = [5, 10, 20, 50]

/** 切换页码 */
function changePage(newPage) {
  if (newPage < 1 || newPage > props.totalPages) return
  emit('change', { page: newPage, size: props.size })
}

/** 切换每页条数 */
function changeSize(newSize) {
  emit('change', { page: 1, size: Number(newSize) })
}
</script>

<style scoped>
.pagination {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding: 12px 0;
}

.page-info {
  font-size: 13px;
  color: var(--muted);
  min-width: 60px;
  text-align: center;
}

.size-select {
  padding: 4px 8px;
  border: 1px solid var(--line);
  border-radius: 8px;
  font-size: 13px;
  color: var(--text);
  background: #fff;
  cursor: pointer;
}

.size-select:focus {
  outline: none;
  border-color: var(--blue);
}

button:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}
</style>
