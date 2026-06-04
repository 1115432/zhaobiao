<template>
  <div class="app-container collab-version">
    <div class="page-header">
      <div class="page-title">版本管理</div>
    </div>
    <el-card shadow="never">
      <el-empty description="暂无版本记录" :image-size="80" />
    </el-card>
  </div>
</template>

<script>
export default {
  name: 'CollabVersion'
}
</script>

<style lang="scss" scoped>
.collab-version { background: #f5f6f8; min-height: 100%; }
.page-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 16px; }
.page-title { font-size: 16px; font-weight: bold; color: #1c3a6e; border-left: 4px solid #1c3a6e; padding-left: 10px; }
</style>
