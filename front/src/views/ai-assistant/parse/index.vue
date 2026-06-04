<template>
  <div class="app-container ai-parse">
    <div class="page-header">
      <div class="page-title">招标文件解析</div>
    </div>
    <el-card shadow="never">
      <el-upload drag action="#" :auto-upload="false" :on-change="handleFileChange" accept=".pdf,.doc,.docx">
        <i class="el-icon-upload2"></i>
        <div class="el-upload__text">将招标文件拖到此处，或<em>点击上传</em></div>
        <div slot="tip" class="el-upload__tip">支持 PDF、Word 格式，单文件不超过 50MB</div>
      </el-upload>
      <div v-if="parseResult" class="parse-result">
        <el-descriptions title="解析结果" :column="2" border size="medium">
          <el-descriptions-item label="项目名称">{{ parseResult.projectName }}</el-descriptions-item>
          <el-descriptions-item label="招标编号">{{ parseResult.bidNo }}</el-descriptions-item>
          <el-descriptions-item label="截止日期">{{ parseResult.deadline }}</el-descriptions-item>
          <el-descriptions-item label="预算金额">{{ parseResult.budget }}</el-descriptions-item>
        </el-descriptions>
      </div>
    </el-card>
  </div>
</template>

<script>
export default {
  name: 'AiParse',
  data() {
    return {
      parseResult: null
    }
  },
  methods: {
    handleFileChange(file) {
      this.$message.info('文件已选择，AI解析功能对接中...')
    }
  }
}
</script>

<style lang="scss" scoped>
.ai-parse { background: #f5f6f8; min-height: 100%; }
.page-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 16px; }
.page-title { font-size: 16px; font-weight: bold; color: #1c3a6e; border-left: 4px solid #1c3a6e; padding-left: 10px; }
.parse-result { margin-top: 20px; }
</style>
