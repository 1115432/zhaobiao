<template>
  <!-- 竞争对手详情弹窗，字段对齐后端BidCompetitor -->
  <el-dialog title="竞争对手档案详情" :visible.sync="dialogVisible" width="600px" @close="handleClose">
    <div v-if="rival" class="detail-content">
      <div class="section">
        <h4 class="section-title">基本信息</h4>
        <div class="info-grid">
          <div class="info-item"><span class="info-label">企业名称</span><span class="info-value">{{ rival.companyName }}</span></div>
          <div class="info-item"><span class="info-label">所属行业</span><span class="info-value">{{ rival.industry }}</span></div>
          <div class="info-item"><span class="info-label">竞争关系类型</span><span class="info-value">{{ rival.competitionType }}</span></div>
          <div class="info-item"><span class="info-label">企业性质</span><span class="info-value">{{ rival.companyNature }}</span></div>
          <div class="info-item"><span class="info-label">历史参标次数</span><span class="info-value">{{ rival.totalBidTimes }}</span></div>
          <div class="info-item"><span class="info-label">历史中标次数</span><span class="info-value">{{ rival.totalWinTimes }}</span></div>
          <div class="info-item"><span class="info-label">最近更新时间</span><span class="info-value">{{ rival.updateTime }}</span></div>
        </div>
      </div>
      <div class="section">
        <h4 class="section-title">竞争优势</h4>
        <p class="section-text">{{ rival.advantage }}</p>
      </div>
      <div class="section">
        <h4 class="section-title">竞争劣势</h4>
        <p class="section-text">{{ rival.weakness }}</p>
      </div>
    </div>
    <div slot="footer">
      <el-button type="primary" size="small" @click="handleEdit">编辑</el-button>
      <el-button size="small" @click="handleClose">关闭</el-button>
    </div>
  </el-dialog>
</template>

<script>
export default {
  name: 'RivalDetailDialog',
  props: {
    visible: { type: Boolean, default: false },
    rival: { type: Object, default: null }
  },
  computed: {
    dialogVisible: { get() { return this.visible }, set(val) { this.$emit('update:visible', val) } }
  },
  methods: {
    handleClose() { this.dialogVisible = false },
    handleEdit() { this.dialogVisible = false; this.$emit('edit', this.rival) }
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
</style>
