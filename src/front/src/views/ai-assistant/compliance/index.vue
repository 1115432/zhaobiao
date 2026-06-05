<template>
  <div class="app-container ai-compliance">
    <div class="page-header">
      <div class="page-title">合规性审查</div>
    </div>
    <el-card shadow="never">
      <el-empty description="请选择项目进行合规性审查" :image-size="80">
        <el-button type="primary" size="small">选择项目</el-button>
      </el-empty>
    </el-card>
  </div>
</template>

<script>
export default {
  name: 'AiCompliance'
}
</script>

<style lang="scss" scoped>
.ai-compliance { background: #f5f6f8; min-height: 100%; }
.page-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 16px; }
.page-title { font-size: 16px; font-weight: bold; color: #1c3a6e; border-left: 4px solid #1c3a6e; padding-left: 10px; }
</style>
