<template>
  <!-- 操作栏：显示提取信息计数和操作按钮 -->
  <div v-if="visible" class="action-bar">
    <div class="left">
      <!-- 已提取信息条数 -->
      <span class="result-count">已提取 {{ resultCount }} 条信息</span>
    </div>
    <div class="right">
      <!-- 预览数据按钮 -->
      <button class="btn btn-amber" @click="$emit('preview')">📊 预览数据</button>
      <!-- 输出到数据库按钮 -->
      <button class="btn btn-success" @click="$emit('output-db')">💾 输出到数据库</button>
    </div>
  </div>
</template>

<script setup>
/**
 * ActionBar组件
 * 分析完成后的操作栏，显示提取信息数量
 * 提供数据预览和输出到数据库两个操作按钮
 */

/** 组件属性定义 */
defineProps({
  /** 是否显示操作栏 */
  visible: { type: Boolean, default: false },
  /** 已提取的信息条数 */
  resultCount: { type: Number, default: 0 }
})

/** 组件事件定义 */
defineEmits(['preview', 'output-db'])
</script>

<style scoped>
/* 操作栏布局 */
.action-bar {
  padding: 10px 20px;
  border-top: 1px solid var(--line);
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fafbfd;
}

.left { display: flex; gap: 8px; align-items: center; }
.right { display: flex; gap: 8px; }

/* 结果计数标签 */
.result-count {
  font-size: 12px;
  color: var(--muted);
  padding: 4px 10px;
  background: #f1f5f9;
  border-radius: 8px;
}
</style>
