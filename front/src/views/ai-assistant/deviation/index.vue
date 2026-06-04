<template>
  <div class="app-container ai-deviation">
    <div class="page-header">
      <div class="page-title">偏离表自动生成</div>
    </div>
    <el-card shadow="never">
      <el-form :model="form" label-width="100px" size="small">
        <el-form-item label="关联项目">
          <el-select v-model="form.projectId" placeholder="请选择项目" style="width: 100%">
            <el-option label="暂无项目数据" disabled />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleGenerate">生成偏离表</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
export default {
  name: 'AiDeviation',
  data() {
    return {
      form: { projectId: '' }
    }
  },
  methods: {
    handleGenerate() {
      this.$message.info('偏离表生成功能对接中...')
    }
  }
}
</script>

<style lang="scss" scoped>
.ai-deviation { background: #f5f6f8; min-height: 100%; }
.page-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 16px; }
.page-title { font-size: 16px; font-weight: bold; color: #1c3a6e; border-left: 4px solid #1c3a6e; padding-left: 10px; }
</style>
