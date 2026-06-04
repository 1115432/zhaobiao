<template>
  <div class="app-container ai-risk">
    <div class="page-header">
      <div class="page-title">风险点预警</div>
    </div>
    <el-card shadow="never">
      <el-empty description="暂无风险预警数据" :image-size="80" />
    </el-card>
  </div>
</template>

<script>
export default {
  name: 'AiRisk'
}
</script>

<style lang="scss" scoped>
.ai-risk { background: #f5f6f8; min-height: 100%; }
.page-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 16px; }
.page-title { font-size: 16px; font-weight: bold; color: #1c3a6e; border-left: 4px solid #1c3a6e; padding-left: 10px; }
</style>
