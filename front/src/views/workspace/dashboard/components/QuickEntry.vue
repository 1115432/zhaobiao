<template>
  <!-- 快捷入口：常用功能快捷操作区 -->
  <panel-block title="快捷入口">
    <div class="quick-grid">
      <div
        v-for="entry in entries"
        :key="entry.key"
        class="quick-btn"
        @click="handleClick(entry)"
      >
        <div class="qb-icon">
          <i :class="entry.icon"></i>
        </div>
        <div class="qb-label">{{ entry.label }}</div>
      </div>
    </div>
  </panel-block>
</template>

<script>
import PanelBlock from '../../components/PanelBlock'

export default {
  name: 'QuickEntry',
  components: { PanelBlock },
  data() {
    return {
      /** 快捷入口配置列表 */
      entries: [
        { key: 'new-project', label: '新建项目', icon: 'el-icon-folder-add' },
        { key: 'upload-file', label: '上传文件', icon: 'el-icon-upload' },
        { key: 'start-approval', label: '发起审批', icon: 'el-icon-s-check' },
        { key: 'file-check', label: '文件检查', icon: 'el-icon-document-checked' }
      ]
    }
  },
  methods: {
    /** 快捷入口点击处理，向父组件发出事件 */
    handleClick(entry) {
      this.$emit('action', entry.key)
    }
  }
}
</script>

<style lang="scss" scoped>
/* 快捷按钮网格 */
.quick-grid {
  padding: 14px;
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
}

/* 快捷按钮 */
.quick-btn {
  padding: 14px 10px;
  border: 1px solid #e0e6f0;
  border-radius: 4px;
  text-align: center;
  cursor: pointer;
  transition: all 0.15s;
  background: #f8f9fc;

  &:hover {
    background: #e8f0fc;
    border-color: #4a7fc1;

    .qb-icon { color: #4a7fc1; }
    .qb-label { color: #1c3a6e; }
  }
}

/* 图标 */
.qb-icon {
  font-size: 20px;
  margin-bottom: 6px;
  color: #666;
  transition: color 0.15s;
}

/* 标签文字 */
.qb-label {
  font-size: 12px;
  color: #555;
  transition: color 0.15s;
}
</style>
