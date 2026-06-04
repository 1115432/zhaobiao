<template>
  <!-- 案例详情弹窗：查看案例完整信息 -->
  <el-dialog title="案例详情" :visible.sync="dialogVisible" width="720px" @close="handleClose">
    <div v-if="caseData" class="detail-content">
      <!-- 基本信息，字段对齐后端BidKnowledgeItem -->
      <div class="section">
        <h4 class="section-title">基本信息</h4>
        <div class="info-grid">
          <div class="info-item"><span class="info-label">案例名称</span><span class="info-value">{{ caseData.title }}</span></div>
          <div class="info-item"><span class="info-label">所属行业</span><span class="info-value">{{ caseData.industry }}</span></div>
          <div class="info-item"><span class="info-label">引用次数</span><span class="info-value">{{ caseData.refCount }}</span></div>
          <div class="info-item"><span class="info-label">入库时间</span><span class="info-value">{{ caseData.createTime }}</span></div>
        </div>
      </div>

      <!-- 案例亮点说明 -->
      <div class="section">
        <h4 class="section-title">案例亮点说明</h4>
        <p class="section-text">{{ caseData.highlight }}</p>
      </div>

      <!-- 关联文件 -->
      <div class="section">
        <h4 class="section-title">关联文件</h4>
        <div class="file-list">
          <span v-if="caseData.fileName" class="file-btn" @click="handleDownload(caseData.fileName)">
            <i class="el-icon-document" /> {{ caseData.fileName }}
          </span>
          <span v-else class="no-file">暂无关联文件</span>
        </div>
      </div>
    </div>
    <div slot="footer">
      <el-button size="small" @click="handleClose">关闭</el-button>
    </div>
  </el-dialog>
</template>

<script>
export default {
  name: 'CaseDetailDialog',
  props: {
    /** 弹窗是否可见 */
    visible: { type: Boolean, default: false },
    /** 案例数据对象 */
    caseData: { type: Object, default: null }
  },
  computed: {
    dialogVisible: {
      get() { return this.visible },
      set(val) { this.$emit('update:visible', val) }
    }
  },
  methods: {
    /** 关闭弹窗 */
    handleClose() { this.dialogVisible = false },
    /** 下载文件 */
    handleDownload(fileName) { this.$message.info(`正在下载：${fileName}`) }
  }
}
</script>

<style lang="scss" scoped>
.detail-content { padding: 0 4px; }
.info-grid { display: grid; grid-template-columns: 110px 1fr 110px 1fr; gap: 6px 0; }
.info-item { display: contents; .info-label { font-size: 12px; color: #999; padding: 4px 0; } .info-value { font-size: 12px; color: #333; padding: 4px 12px 4px 0; } }
.section { margin-bottom: 14px; }
.section-title { font-size: 13px; color: #1c3a6e; border-bottom: 1px solid #e8edf5; padding-bottom: 5px; margin-bottom: 9px; }
.section-text { font-size: 12px; color: #444; line-height: 1.8; }
.file-list { display: flex; flex-wrap: wrap; gap: 6px; }
.file-btn { display: inline-flex; align-items: center; gap: 4px; padding: 4px 10px; border: 1px solid #d9d9d9; border-radius: 2px; font-size: 12px; color: #555; cursor: pointer; background: #fafafa; &:hover { border-color: #8a5fc8; color: #8a5fc8; } }
</style>
