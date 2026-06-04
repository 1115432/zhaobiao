<template>
  <!-- 历史成本详情弹窗：查看项目成本明细 -->
  <el-dialog title="历史成本详情" :visible.sync="dialogVisible" width="640px" @close="handleClose">
    <div v-if="costData" class="detail-content">
      <div class="info-grid">
        <div class="info-item"><span class="info-label">项目名称</span><span class="info-value name-value">{{ costData.name }}</span></div>
        <div class="info-item"><span class="info-label">所属行业</span><span class="info-value">{{ costData.industry }}</span></div>
        <div class="info-item"><span class="info-label">总成本</span><span class="info-value">{{ costData.totalCost }} 万</span></div>
        <div class="info-item"><span class="info-label">归档时间</span><span class="info-value">{{ costData.archiveDate }}</span></div>
      </div>

      <div class="section">
        <h4 class="section-title">成本明细</h4>
        <el-table :data="costData.items" size="mini" border style="width:100%">
          <el-table-column prop="name" label="项目" min-width="140" />
          <el-table-column prop="unit" label="单位" width="70" />
          <el-table-column prop="qty" label="数量" width="70" align="center" />
          <el-table-column prop="price" label="单价(万)" width="100" align="right" />
        </el-table>
      </div>
    </div>
    <div slot="footer">
      <el-button size="small" @click="handleClose">关闭</el-button>
    </div>
  </el-dialog>
</template>

<script>
export default {
  name: 'HistoryCostDetailDialog',
  props: {
    /** 弹窗是否可见 */
    visible: { type: Boolean, default: false },
    /** 历史成本数据对象 */
    costData: { type: Object, default: null }
  },
  computed: {
    /** 双向绑定visible */
    dialogVisible: { get() { return this.visible }, set(val) { this.$emit('update:visible', val) } }
  },
  methods: {
    /** 关闭弹窗 */
    handleClose() { this.dialogVisible = false }
  }
}
</script>

<style lang="scss" scoped>
.detail-content { padding: 0 4px; }
.info-grid { display: grid; grid-template-columns: 110px 1fr 110px 1fr; gap: 6px 0; margin-bottom: 16px; }
.info-item { display: contents; .info-label { font-size: 12px; color: #999; padding: 4px 0; } .info-value { font-size: 12px; color: #333; padding: 4px 12px 4px 0; &.name-value { font-size: 14px; font-weight: bold; color: #1c3a6e; } } }
.section { margin-bottom: 14px; }
.section-title { font-size: 13px; color: #1c3a6e; border-bottom: 1px solid #e8edf5; padding-bottom: 5px; margin-bottom: 9px; }
</style>
