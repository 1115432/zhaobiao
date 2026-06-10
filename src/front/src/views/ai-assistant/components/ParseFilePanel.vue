<template>
  <!-- 左侧招标文件列表面板 -->
  <div class="file-panel">
    <div class="fp-header">
      <span class="fp-title">文件列表</span>
      <span class="fp-count">{{ files.length }} 个</span>
    </div>
    <div class="fp-search">
      <el-input
        :value="searchKey"
        placeholder="搜索文件名..."
        size="mini"
        prefix-icon="el-icon-search"
        clearable
        @input="$emit('update:searchKey', $event)"
      />
    </div>
    <div class="file-list">
      <div
        v-for="file in files"
        :key="file.id"
        class="file-item"
        :class="{ active: activeFile && activeFile.id === file.id }"
        @click="$emit('select', file)"
      >
        <div class="fi-name">{{ file.name }}</div>
        <div class="fi-meta">
          <span class="fi-date">{{ file.date }}</span>
          <file-status-tag :status="file.status" />
        </div>
      </div>
      <empty-state v-if="!files.length" icon="el-icon-document" description="暂无招标文件" />
    </div>
  </div>
</template>

<script>
import FileStatusTag from './FileStatusTag'
import EmptyState from './EmptyState'

/**
 * 招标文件列表面板组件
 * 展示可搜索的文件列表并支持选中切换
 */
export default {
  name: 'ParseFilePanel',
  components: { FileStatusTag, EmptyState },
  props: {
    /** 过滤后的文件列表 */
    files: { type: Array, default: () => [] },
    /** 当前选中文件 */
    activeFile: { type: Object, default: null },
    /** 搜索关键词 */
    searchKey: { type: String, default: '' }
  }
}
</script>

<style lang="scss" scoped>
.file-panel {
  width: 272px;
  flex-shrink: 0;
  border-right: 1px solid #dce3ef;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}
.fp-header {
  padding: 11px 14px;
  border-bottom: 1px solid #e8edf5;
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.fp-title { font-size: 13px; font-weight: 700; color: #1c3a6e; }
.fp-count { font-size: 11px; color: #aaa; }
.fp-search { padding: 8px 12px; border-bottom: 1px solid #f0f0f0; }
.file-list {
  flex: 1;
  overflow-y: auto;
  &::-webkit-scrollbar { width: 4px; }
  &::-webkit-scrollbar-thumb { background: #ccc; border-radius: 2px; }
  &::-webkit-scrollbar-track { background: transparent; }
}
.file-item {
  padding: 10px 14px;
  border-bottom: 1px solid #f5f5f5;
  cursor: pointer;
  transition: background 0.12s;
  &:hover { background: #f7f9fc; }
  &.active { background: #eaf0fc; border-left: 3px solid #e07b3a; padding-left: 11px; }
}
.fi-name { font-size: 12px; color: #333; font-weight: 500; margin-bottom: 5px; line-height: 1.4; }
.fi-meta { display: flex; align-items: center; justify-content: space-between; }
.fi-date { font-size: 11px; color: #aaa; }
</style>
