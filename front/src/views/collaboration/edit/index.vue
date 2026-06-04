<template>
  <div class="app-container collab-edit">
    <div class="page-header">
      <div class="page-title">协同编辑</div>
    </div>
    <el-card shadow="never">
      <el-empty description="选择项目文档开始协同编辑" :image-size="80">
        <el-button type="primary" size="small">选择文档</el-button>
      </el-empty>
    </el-card>
  </div>
</template>

<script>
export default {
  name: 'CollabEdit'
}
</script>

<style lang="scss" scoped>
.collab-edit { background: #f5f6f8; min-height: 100%; }
.page-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 16px; }
.page-title { font-size: 16px; font-weight: bold; color: #1c3a6e; border-left: 4px solid #1c3a6e; padding-left: 10px; }
</style>
