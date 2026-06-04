<template>
  <div class="app-container ai-train">
    <div class="page-header">
      <div class="page-title">自学习模型训练</div>
    </div>
    <el-card shadow="never">
      <el-empty description="模型训练功能开发中" :image-size="80" />
    </el-card>
  </div>
</template>

<script>
export default {
  name: 'AiTrain'
}
</script>

<style lang="scss" scoped>
.ai-train { background: #f5f6f8; min-height: 100%; }
.page-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 16px; }
.page-title { font-size: 16px; font-weight: bold; color: #1c3a6e; border-left: 4px solid #1c3a6e; padding-left: 10px; }
</style>
