<template>
  <div class="app-container ai-generate">
    <div class="page-header">
      <div class="page-title">投标文件生成</div>
    </div>
    <el-card shadow="never">
      <el-form :model="form" label-width="100px" size="small">
        <el-form-item label="关联项目">
          <el-select v-model="form.projectId" placeholder="请选择项目" style="width: 100%">
            <el-option label="暂无项目数据" disabled />
          </el-select>
        </el-form-item>
        <el-form-item label="文件类型">
          <el-select v-model="form.docType" placeholder="请选择类型" style="width: 100%">
            <el-option label="技术标" value="technical" />
            <el-option label="商务标" value="business" />
            <el-option label="资格标" value="qualification" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleGenerate">AI 生成文件</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
export default {
  name: 'AiGenerate',
  data() {
    return {
      form: { projectId: '', docType: '' }
    }
  },
  methods: {
    handleGenerate() {
      this.$message.info('AI文件生成功能对接中...')
    }
  }
}
</script>

<style lang="scss" scoped>
.ai-generate { background: #f5f6f8; min-height: 100%; }
.page-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 16px; }
.page-title { font-size: 16px; font-weight: bold; color: #1c3a6e; border-left: 4px solid #1c3a6e; padding-left: 10px; }
</style>
