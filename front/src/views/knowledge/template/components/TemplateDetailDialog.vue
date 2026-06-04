<template>
  <!-- 模板详情弹窗，字段对齐后端BidTemplate -->
  <el-dialog title="模板详情" :visible.sync="dialogVisible" width="680px" @close="handleClose">
    <div v-if="templateData" class="detail-content">
      <div class="info-grid">
        <div class="info-item"><span class="info-label">模板名称</span><span class="info-value name-value">{{ templateData.templateName }}</span></div>
        <div class="info-item"><span class="info-label">模板分类</span><span class="info-value">{{ templateData.categoryName }}</span></div>
        <div class="info-item"><span class="info-label">模板类型</span><span class="info-value"><el-tag :type="templateData.templateType === '案例模板' ? 'warning' : ''" size="mini">{{ templateData.templateType }}</el-tag></span></div>
        <div class="info-item"><span class="info-label">状态</span><span class="info-value"><el-tag :type="templateData.status === 'ACTIVE' ? 'success' : 'info'" size="mini">{{ templateData.status === 'ACTIVE' ? '启用' : '停用' }}</el-tag></span></div>
        <div class="info-item"><span class="info-label">创建人</span><span class="info-value">{{ templateData.createBy }}</span></div>
        <div class="info-item"><span class="info-label">更新时间</span><span class="info-value">{{ templateData.updateTime }}</span></div>
        <div class="info-item"><span class="info-label">引用次数</span><span class="info-value">{{ templateData.refCount }}</span></div>
      </div>
      <div class="section">
        <h4 class="section-title">模板说明</h4>
        <p class="section-text">{{ templateData.description }}</p>
      </div>
      <div class="section">
        <h4 class="section-title">模板文件</h4>
        <span v-if="templateData.fileName" class="file-btn" @click="handleDownload"><i class="el-icon-document" /> {{ templateData.fileName }}</span>
        <span v-else class="no-file">暂无关联文件</span>
      </div>
    </div>
    <div slot="footer">
      <el-button type="primary" size="small" @click="handleReference">引用模板</el-button>
      <el-button size="small" @click="handleEdit">编辑</el-button>
      <el-button size="small" @click="handleClose">关闭</el-button>
    </div>
  </el-dialog>
</template>

<script>
export default {
  name: 'TemplateDetailDialog',
  props: {
    /** 弹窗是否可见 */
    visible: { type: Boolean, default: false },
    /** 模板数据对象 */
    templateData: { type: Object, default: null }
  },
  computed: {
    /** 双向绑定visible */
    dialogVisible: { get() { return this.visible }, set(val) { this.$emit('update:visible', val) } }
  },
  methods: {
    /** 关闭弹窗 */
    handleClose() { this.dialogVisible = false },
    /** 编辑按钮 */
    handleEdit() { this.dialogVisible = false; this.$emit('edit', this.templateData) },
    /** 引用模板按钮 */
    handleReference() { this.$emit('reference', this.templateData) },
    /** 下载模板文件 */
    handleDownload() { this.$message.info(`正在下载：${this.templateData.fileName}`) }
  }
}
</script>

<style lang="scss" scoped>
.detail-content { padding: 0 4px; }
.info-grid { display: grid; grid-template-columns: 110px 1fr 110px 1fr; gap: 6px 0; margin-bottom: 16px; }
.info-item { display: contents; .info-label { font-size: 12px; color: #999; padding: 4px 0; } .info-value { font-size: 12px; color: #333; padding: 4px 12px 4px 0; &.name-value { font-size: 14px; font-weight: bold; color: #1c3a6e; } } }
.section { margin-bottom: 14px; }
.section-title { font-size: 13px; color: #1c3a6e; border-bottom: 1px solid #e8edf5; padding-bottom: 5px; margin-bottom: 9px; }
.section-text { font-size: 12px; color: #444; line-height: 1.8; }
.file-btn { display: inline-flex; align-items: center; gap: 4px; padding: 4px 10px; border: 1px solid #d9d9d9; border-radius: 2px; font-size: 12px; color: #555; cursor: pointer; background: #fafafa; &:hover { border-color: #e6a23c; color: #e6a23c; } }
</style>
