<template>
  <!-- 协同工具栏组件：项目/文件选择 + 操作按钮 + 在线头像 -->
  <div class="collab-toolbar">
    <label class="toolbar-label">项目：</label>
    <el-select v-model="currentProject" size="small" class="toolbar-select" @change="onProjectChange">
      <!-- 项目列表（BidCollabDocument字段：id/docTitle） -->
      <el-option v-for="p in projects" :key="p.projectId" :label="p.projectName" :value="p.projectId" />
    </el-select>
    <label class="toolbar-label">文件：</label>
    <el-select v-model="currentFile" size="small" class="toolbar-select" @change="onFileChange">
      <!-- 文件列表（BidCollabDocument字段：id/docTitle/docName/currentVersion） -->
      <el-option v-for="f in files" :key="f.id" :label="f.docTitle + '（V' + f.currentVersion + '）'" :value="f.docName" />
    </el-select>
    <div class="t-div"></div>
    <slot name="actions"></slot>
    <!-- 在线头像区域 -->
    <div class="online-bar">
      <span class="online-label">在线：</span>
      <div class="online-avatars">
        <!-- 在线成员（后端返回List<String>，展示用户名） -->
        <el-tooltip v-for="(m, idx) in members" :key="idx" :content="m" placement="top">
          <div class="ava" :style="{ background: getUserColor(m) }">
            {{ m.charAt(0) }}
          </div>
        </el-tooltip>
      </div>
      <span class="online-count">{{ members.length }}人</span>
    </div>
  </div>
</template>

<script>
/**
 * 协同工具栏组件
 * 提供项目/文件选择、操作按钮插槽、在线头像展示
 * 已对接后端BidCollabDocument字段
 */

/** 用户颜色映射 */
const USER_COLORS = [
  '#1c3a6e', '#25aac4', '#3aad6e', '#8a5fc8', '#e07b3a',
  '#c45757', '#4a7fc1', '#2d8c5a', '#d4a843', '#7b6db5'
]

export default {
  name: 'CollabToolbar',
  props: {
    /** 项目列表（BidCollabDocument） */
    projects: { type: Array, default: () => [] },
    /** 文件列表（BidCollabDocument） */
    files: { type: Array, default: () => [] },
    /** 在线成员列表（后端返回List<String>） */
    members: { type: Array, default: () => [] },
    /** 当前选中项目ID（支持Number和String类型，后端返回的projectId为Number） */
    projectId: { type: [String, Number], default: '' },
    /** 当前选中文档docName */
    fileId: { type: [String, Number], default: '' }
  },
  data() {
    return {
      currentProject: this.projectId,
      currentFile: this.fileId
    }
  },
  watch: {
    projectId(val) { this.currentProject = val },
    fileId(val) { this.currentFile = val }
  },
  methods: {
    /** 根据用户名哈希获取颜色 */
    getUserColor(name) {
      let hash = 0
      for (let i = 0; i < name.length; i++) {
        hash = name.charCodeAt(i) + ((hash << 5) - hash)
      }
      return USER_COLORS[Math.abs(hash) % USER_COLORS.length]
    },
    /** 项目切换事件 */
    onProjectChange(val) { this.$emit('project-change', val) },
    /** 文件切换事件（val为docName）
     * 修复：如果父组件取消了切换，需要恢复下拉框的值
     */
    onFileChange(val) { this.$emit('file-change', val) },
    /** 恢复文件选择框到当前值（父组件取消切换时调用） */
    resetFileSelect() {
      this.currentFile = this.fileId
    },
    /** 恢复项目选择框到当前值（父组件取消切换时调用） */
    resetProjectSelect() {
      this.currentProject = this.projectId
    }
  }
}
</script>

<style lang="scss" scoped>
.collab-toolbar {
  background: #fff; border-bottom: 1px solid #dce3ef;
  padding: 8px 16px; display: flex; align-items: center; gap: 8px; flex-shrink: 0;
}
.toolbar-label { font-size: 12px; color: #666; white-space: nowrap; }
.toolbar-select { width: 200px; }
.t-div { width: 1px; height: 20px; background: #e0e6f0; margin: 0 4px; }
.online-bar { display: flex; align-items: center; gap: 5px; margin-left: auto; }
.online-avatars { display: flex; gap: 4px; }
.ava {
  width: 26px; height: 26px; border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  font-size: 11px; font-weight: bold; color: #fff; cursor: pointer;
  position: relative; flex-shrink: 0;
}
.ava.editing::after {
  content: ''; position: absolute; bottom: 0; right: 0;
  width: 8px; height: 8px; border-radius: 50%;
  background: #3aad6e; border: 1.5px solid #fff;
}
.online-label { font-size: 12px; color: #666; }
.online-count { font-size: 12px; color: #666; }
</style>
