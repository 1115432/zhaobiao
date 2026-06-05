<template>
  <!-- 成本报告Tab：生成和导出成本分析报告 -->
  <div class="report-tab">
    <!-- 工具栏 -->
    <div class="toolbar">
      <el-select v-model="projectName" placeholder="选择项目" size="small" style="width:220px">
        <el-option v-for="p in projectOptions" :key="p" :label="p" :value="p" />
      </el-select>
      <el-button type="primary" size="small" @click="handleGenerate">生成报告</el-button>
      <el-button size="small" @click="handleExport">导出PDF</el-button>
    </div>

    <!-- 报告预览区域 -->
    <div v-if="reportData" class="report-preview">
      <h3 class="report-title">{{ reportData.title }}</h3>
      <p class="report-meta">生成时间：{{ reportData.generateTime }} | 关联项目：{{ reportData.projectName }}</p>

      <!-- 报告摘要 -->
      <div class="report-section">
        <h4>一、成本摘要</h4>
        <el-row :gutter="12">
          <el-col :span="6">
            <div class="rp-card"><div class="rp-label">总报价</div><div class="rp-value">{{ reportData.totalCost }} 万</div></div>
          </el-col>
          <el-col :span="6">
            <div class="rp-card"><div class="rp-label">预算限额</div><div class="rp-value">{{ reportData.budgetLimit }} 万</div></div>
          </el-col>
          <el-col :span="6">
            <div class="rp-card"><div class="rp-label">差额</div><div class="rp-value" :class="{ 'over': reportData.diff < 0 }">{{ reportData.diff }} 万</div></div>
          </el-col>
          <el-col :span="6">
            <div class="rp-card"><div class="rp-label">超限条目</div><div class="rp-value" :class="{ 'over': reportData.overCount > 0 }">{{ reportData.overCount }} 项</div></div>
          </el-col>
        </el-row>
      </div>

      <!-- 成本明细 -->
      <div class="report-section">
        <h4>二、成本明细</h4>
        <el-table :data="reportData.items" size="mini" border style="width:100%">
          <el-table-column prop="name" label="项目" min-width="140" />
          <el-table-column prop="unit" label="单位" width="70" />
          <el-table-column prop="qty" label="数量" width="70" align="center" />
          <el-table-column prop="price" label="单价(万)" width="100" align="right" />
          <el-table-column prop="limit" label="限额(万)" width="100" align="right" />
          <el-table-column label="小计(万)" width="100" align="right">
            <template slot-scope="{ row }">{{ (row.qty * row.price).toFixed(1) }}</template>
          </el-table-column>
          <el-table-column label="状态" width="80" align="center">
            <template slot-scope="{ row }">
              <el-tag :type="row.price > row.limit ? 'danger' : 'success'" size="mini">{{ row.price > row.limit ? '超限' : '正常' }}</el-tag>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <!-- 建议说明 -->
      <div class="report-section">
        <h4>三、成本优化建议</h4>
        <ul class="suggestion-list">
          <li v-for="(s, i) in reportData.suggestions" :key="i">{{ s }}</li>
        </ul>
      </div>
    </div>

    <!-- 空状态 -->
    <div v-else class="empty-state">
      <i class="el-icon-document" />
      <p>请选择项目并点击"生成报告"按钮</p>
    </div>
  </div>
</template>

<script>
/** 成本分析模块暂无后端Controller，以下为本地mock常量，待后续对接 */
const BUDGET_LIMIT = 500
const mockProjectOptions = ['智慧城市综合管理平台', '医保基金监管系统', '政务大数据中心', 'AI辅助诊疗平台']
const mockBomItems = [
  { id: 1, name: '项目管理与实施', unit: '项', qty: 1, price: 85, limit: 80 },
  { id: 2, name: '软件开发', unit: '人月', qty: 12, price: 3.5, limit: 3.8 },
  { id: 3, name: '硬件采购', unit: '批', qty: 1, price: 120, limit: 150 },
  { id: 4, name: '系统集成', unit: '项', qty: 1, price: 45, limit: 50 },
  { id: 5, name: '运维服务', unit: '年', qty: 3, price: 28, limit: 30 },
  { id: 6, name: '培训', unit: '次', qty: 2, price: 8, limit: 10 }
]

export default {
  name: 'ReportTab',
  data() {
    return {
      /** 当前选择的项目名称 */
      projectName: '',
      /** 项目选项列表 */
      projectOptions: mockProjectOptions,
      /** 报告数据对象 */
      reportData: null
    }
  },
  methods: {
    /** 生成成本分析报告（暂用本地mock，待后端对接） */
    handleGenerate() {
      if (!this.projectName) { this.$message.warning('请选择项目'); return }
      const totalCost = mockBomItems.reduce((s, r) => s + r.qty * r.price, 0)
      const overCount = mockBomItems.filter(r => r.price > r.limit).length
      const diff = (BUDGET_LIMIT - totalCost).toFixed(1)

      this.reportData = {
        title: '成本分析报告',
        projectName: this.projectName,
        generateTime: new Date().toLocaleString('zh-CN'),
        totalCost: totalCost.toFixed(1),
        budgetLimit: BUDGET_LIMIT,
        diff: diff,
        overCount: overCount,
        items: [...mockBomItems],
        suggestions: [
          '项目管理与实施费用超出限额，建议优化实施计划，减少非必要人力投入。',
          '软件开发费用略高于均值，建议评估是否可复用已有组件降低开发量。',
          '硬件采购、运维服务、培训等项均在限额内，可维持当前报价。',
          '总体报价未超出预算限额，成本控制整体良好。'
        ]
      }
      this.$message.success('报告已生成')
    },
    /** 导出PDF报告 */
    handleExport() {
      if (!this.reportData) { this.$message.warning('请先生成报告'); return }
      this.$message.info('正在导出PDF报告...')
    }
  }
}
</script>

<style lang="scss" scoped>
.toolbar { display: flex; align-items: center; gap: 8px; margin-bottom: 14px; }

/* 报告预览 */
.report-preview {
  border: 1px solid #e0e6f0;
  border-radius: 4px;
  padding: 20px 24px;
  background: #fafbfc;
}

.report-title {
  font-size: 18px;
  color: #1c3a6e;
  margin-bottom: 4px;
}

.report-meta {
  font-size: 12px;
  color: #999;
  margin-bottom: 16px;
}

.report-section {
  margin-bottom: 18px;

  h4 {
    font-size: 13px;
    color: #1c3a6e;
    border-bottom: 1px solid #e8edf5;
    padding-bottom: 5px;
    margin-bottom: 10px;
  }
}

.rp-card {
  text-align: center;
  padding: 8px;
  border: 1px solid #e0e6f0;
  border-radius: 4px;
  background: #fff;

  .rp-label { font-size: 12px; color: #999; margin-bottom: 2px; }
  .rp-value { font-size: 16px; font-weight: bold; color: #1c3a6e; &.over { color: #f56c6c; } }
}

.suggestion-list {
  padding-left: 18px;
  font-size: 12px;
  color: #444;
  line-height: 2;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 60px 0;
  color: #c0c4cc;

  i { font-size: 48px; margin-bottom: 12px; display: block; }
  p { font-size: 13px; }
}
</style>
