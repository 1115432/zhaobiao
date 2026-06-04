<template>
  <div class="app-container ai-check">
    <div class="page-header">
      <div class="page-title">文件智能检查</div>
    </div>
    <el-card shadow="never">
      <el-upload drag action="#" :auto-upload="false" :on-change="handleFileChange" accept=".pdf,.doc,.docx">
        <i class="el-icon-document-checked"></i>
        <div class="el-upload__text">将投标文件拖到此处进行智能检查</div>
      </el-upload>
      <div v-if="checkResults.length" class="check-results">
        <el-table :data="checkResults" border size="small" style="margin-top: 16px">
          <el-table-column prop="item" label="检查项" width="200" />
          <el-table-column prop="status" label="状态" width="100">
            <template slot-scope="{ row }">
              <el-tag :type="row.status === '通过' ? 'success' : 'danger'" size="mini">{{ row.status }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="detail" label="详情" />
        </el-table>
      </div>
    </el-card>
  </div>
</template>

<script>
export default {
  name: 'AiCheck',
  data() {
    return {
      checkResults: []
    }
  },
  methods: {
    handleFileChange(file) {
      this.$message.info('文件已选择，AI检查功能对接中...')
    }
  }
}
</script>

<style lang="scss" scoped>
.ai-check { background: #f5f6f8; min-height: 100%; }
.page-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 16px; }
.page-title { font-size: 16px; font-weight: bold; color: #1c3a6e; border-left: 4px solid #1c3a6e; padding-left: 10px; }
</style>
