<template>
  <!-- 成本对比分析Tab：当前项目与历史均值对比图表 -->
  <div class="compare-tab">
    <!-- 工具栏 -->
    <div class="toolbar">
      <div class="field">
        <span class="label">对比项目</span>
        <el-select v-model="projectName" placeholder="选择对比项目" size="small" style="width:240px">
          <el-option v-for="p in projectOptions" :key="p" :label="p" :value="p" />
        </el-select>
      </div>
      <div class="field">
        <span class="label">参照历史项目</span>
        <el-select v-model="historyProjectName" placeholder="选择历史项目" size="small" style="width:240px">
          <el-option v-for="h in historyOptions" :key="h.value" :label="h.label" :value="h.value" />
        </el-select>
      </div>
      <el-tag type="info" effect="plain" size="small">系统推荐 · 相似度最高</el-tag>
      <el-button type="primary" size="small" icon="el-icon-refresh" @click="handleCompare">生成对比分析</el-button>
    </div>

    <!-- 图表区域 -->
    <div class="charts-row">
      <div class="chart-card">
        <div class="chart-title">各成本条目对比（万元）</div>
        <div ref="chartBarRef" class="chart-area" />
      </div>
      <div class="chart-card">
        <div class="chart-title">成本构成占比</div>
        <div ref="chartPieRef" class="chart-area" />
      </div>
    </div>

    <!-- 成本对比明细 -->
    <el-table
      :data="tableData"
      size="small"
      border
      style="width: 100%"
      :row-class-name="tableRowClassName"
    >
      <el-table-column prop="name" label="成本条目" min-width="150" />
      <el-table-column prop="current" label="当前估算(万)" width="140" align="right">
        <template slot-scope="{ row }">{{ row.current.toFixed(1) }}</template>
      </el-table-column>
      <el-table-column prop="history" label="历史均值(万)" width="140" align="right">
        <template slot-scope="{ row }">{{ row.history.toFixed(1) }}</template>
      </el-table-column>
      <el-table-column label="偏差" width="120" align="right">
        <template slot-scope="{ row }">
          <span :class="['diff-text', row.diff >= 0 ? 'positive' : 'negative']">{{ row.diffText }}</span>
        </template>
      </el-table-column>
      <el-table-column label="偏差率" width="120" align="right">
        <template slot-scope="{ row }">
          <span :class="['diff-text', row.diffRate >= 0 ? 'positive' : 'negative']">{{ row.rateText }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="remark" label="备注" min-width="200" show-overflow-tooltip />
      <el-table-column label="状态" width="110" align="center">
        <template slot-scope="{ row }">
          <el-tag :type="row.statusType" effect="dark" size="mini">{{ row.status }}</el-tag>
        </template>
      </el-table-column>
    </el-table>

    <!-- 对比说明 -->
    <div class="compare-note">
      <i class="el-icon-info" />
      <span>柱状图展示当前项目各分项报价与历史项目均值的对比，红色表示高于历史均值，绿色表示低于历史均值；饼图用于观察成本构成占比。</span>
    </div>
  </div>
</template>

<script>
import * as echarts from 'echarts'

/** 成本分析模块暂无后端Controller，以下为本地mock常量，待后续对接 */
const mockProjectOptions = ['智慧城市综合管理平台', '医保基金监管系统', '政务大数据中心', 'AI辅助诊疗平台']
const mockBomItems = [
  { id: 1, name: '项目管理与实施', unit: '项', qty: 1, price: 85, limit: 80 },
  { id: 2, name: '软件开发', unit: '人月', qty: 12, price: 3.5, limit: 3.8 },
  { id: 3, name: '硬件采购', unit: '批', qty: 1, price: 120, limit: 150 },
  { id: 4, name: '系统集成', unit: '项', qty: 1, price: 45, limit: 50 },
  { id: 5, name: '运维服务', unit: '年', qty: 3, price: 28, limit: 30 },
  { id: 6, name: '培训', unit: '次', qty: 2, price: 8, limit: 10 }
]
const mockHistoryCosts = [
  { id: 1, name: '智慧政务一体化平台', industry: '政府/公共服务', totalCost: 468, archiveDate: '2024-06-15', items: [
    { name: '项目管理', unit: '项', qty: 1, price: 72 },
    { name: '软件开发', unit: '人月', qty: 10, price: 3.2 },
    { name: '硬件采购', unit: '批', qty: 1, price: 110 },
    { name: '系统集成', unit: '项', qty: 1, price: 38 },
    { name: '运维服务', unit: '年', qty: 3, price: 25 }
  ]},
  { id: 2, name: '医保智能审核系统', industry: '医疗卫生', totalCost: 320, archiveDate: '2024-03-20', items: [
    { name: '项目管理', unit: '项', qty: 1, price: 55 },
    { name: '软件开发', unit: '人月', qty: 8, price: 3.0 },
    { name: '硬件采购', unit: '批', qty: 1, price: 85 },
    { name: '运维服务', unit: '年', qty: 2, price: 22 }
  ]},
  { id: 3, name: '工业物联网监控平台', industry: '制造业', totalCost: 510, archiveDate: '2024-01-10', items: [
    { name: '项目管理', unit: '项', qty: 1, price: 90 },
    { name: '软件开发', unit: '人月', qty: 14, price: 3.6 },
    { name: '硬件采购', unit: '批', qty: 1, price: 135 },
    { name: '系统集成', unit: '项', qty: 1, price: 52 },
    { name: '运维服务', unit: '年', qty: 3, price: 30 }
  ]},
  { id: 4, name: '金融风控大数据平台', industry: '金融', totalCost: 385, archiveDate: '2023-11-25', items: [
    { name: '项目管理', unit: '项', qty: 1, price: 65 },
    { name: '软件开发', unit: '人月', qty: 11, price: 3.4 },
    { name: '硬件采购', unit: '批', qty: 1, price: 98 },
    { name: '运维服务', unit: '年', qty: 2, price: 28 }
  ]}
]

/** 偏差状态配置映射 */
const STATUS_CONFIG = {
  normal: { label: '正常', type: 'success' },
  warning: { label: '偏高', type: 'warning' },
  danger: { label: '超出预警', type: 'danger' }
}

export default {
  name: 'CompareTab',
  data() {
    return {
      /** 当前对比项目名称 */
      projectName: mockProjectOptions[0] || '',
      /** 项目选项列表 */
      projectOptions: mockProjectOptions,
      /** 参照历史项目名称 */
      historyProjectName: (mockHistoryCosts[0] && mockHistoryCosts[0].name) || '',
      /** 历史项目选项列表 */
      historyOptions: mockHistoryCosts.map(item => ({ label: item.name, value: item.name })),
      /** 对比分析表格数据 */
      tableData: [],
      /** ECharts柱状图实例 */
      chartBar: null,
      /** ECharts饼图实例 */
      chartPie: null
    }
  },
  mounted() {
    /* 页面挂载后初始化图表并生成分析数据 */
    this.$nextTick(() => {
      this.initCharts()
      this.generateAnalysis()
    })
  },
  beforeDestroy() {
    /* 组件销毁前清理图表实例和事件监听 */
    window.removeEventListener('resize', this.handleResize)
    if (this.chartBar) { this.chartBar.dispose(); this.chartBar = null }
    if (this.chartPie) { this.chartPie.dispose(); this.chartPie = null }
  },
  methods: {
    /** 初始化ECharts图表实例 */
    initCharts() {
      this.chartBar = echarts.init(this.$refs.chartBarRef)
      this.chartPie = echarts.init(this.$refs.chartPieRef)
      window.addEventListener('resize', this.handleResize)
    },
    /** 窗口大小变化时重绘图表 */
    handleResize() {
      this.chartBar && this.chartBar.resize()
      this.chartPie && this.chartPie.resize()
    },
    /** 获取选中历史项目的成本数据，返回{条目名:单价}映射 */
    getHistoryMap() {
      const history = mockHistoryCosts.find(item => item.name === this.historyProjectName)
      if (!history) return {}
      const map = {}
      history.items.forEach(item => { map[item.name] = item.price })
      return map
    },
    /** 根据当前选择计算表格和图表数据（暂用本地mock，待后端对接） */
    generateAnalysis() {
      const historyMap = this.getHistoryMap()
      const categories = []
      const currentSeries = []
      const historySeries = []
      const table = []

      mockBomItems.forEach(item => {
        const historyValue = historyMap[item.name] !== undefined ? historyMap[item.name] : item.limit
        const diff = item.price - historyValue
        const diffRate = historyValue ? diff / historyValue : 0

        let statusKey = 'normal'
        let remark = '与历史均值基本一致'
        if (diffRate >= 0.5) {
          statusKey = 'danger'
          remark = '费用显著高于历史项目，需重点关注'
        } else if (diffRate >= 0.1) {
          statusKey = 'warning'
          remark = '略高于历史均值，可评估优化方案'
        } else if (diffRate < -0.1) {
          remark = '低于历史均值，成本控制效果好'
        }

        const status = STATUS_CONFIG[statusKey]

        categories.push(item.name)
        currentSeries.push(item.price)
        historySeries.push(historyValue)
        table.push({
          name: item.name,
          current: item.price,
          history: historyValue,
          diff,
          diffRate,
          diffText: `${diff >= 0 ? '+' : '-'}${Math.abs(diff).toFixed(1)}`,
          rateText: `${diffRate >= 0 ? '+' : '-'}${(Math.abs(diffRate) * 100).toFixed(1)}%`,
          remark,
          status: status.label,
          statusType: status.type
        })
      })

      this.tableData = table
      this.renderBarChart(categories, currentSeries, historySeries)
      this.renderPieChart(categories, currentSeries)
    },
    /** 渲染柱状图：当前估算vs历史均值 */
    renderBarChart(categories, current, history) {
      if (!this.chartBar) return
      this.chartBar.setOption({
        tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
        legend: { data: ['当前估算', '历史均值'], top: 0 },
        grid: { left: 60, right: 30, bottom: 40, top: 50 },
        xAxis: { type: 'category', data: categories, axisLabel: { fontSize: 12 } },
        yAxis: { type: 'value', name: '万元', axisLabel: { fontSize: 12 } },
        series: [
          {
            name: '当前估算',
            type: 'bar',
            data: current,
            barWidth: '28%',
            itemStyle: {
              color: params => (params.value > history[params.dataIndex] ? '#f56c6c' : '#5C6BC0')
            }
          },
          {
            name: '历史均值',
            type: 'bar',
            data: history,
            barWidth: '28%',
            itemStyle: { color: '#c0c4cc' }
          }
        ]
      })
    },
    /** 渲染饼图：成本构成占比 */
    renderPieChart(categories, current) {
      if (!this.chartPie) return
      const total = current.reduce((sum, val) => sum + val, 0)
      const colors = ['#5C6BC0', '#26A69A', '#FFA726', '#EF5350', '#42A5F5', '#AB47BC']
      this.chartPie.setOption({
        tooltip: { trigger: 'item' },
        legend: { orient: 'vertical', right: 10, top: 20 },
        color: colors,
        series: [
          {
            name: '成本占比',
            type: 'pie',
            radius: ['45%', '70%'],
            center: ['40%', '50%'],
            avoidLabelOverlap: false,
            label: {
              formatter: '{b}\n{d}%'
            },
            data: categories.map((name, index) => ({
              name,
              value: current[index]
            }))
          }
        ]
      })
    },
    /** 表格行样式：超出预警行高亮 */
    tableRowClassName({ row }) {
      return row.statusType === 'danger' ? 'row-danger' : ''
    },
    /** 生成对比分析按钮点击处理 */
    handleCompare() {
      if (!this.projectName) {
        this.$message.warning('请选择对比项目')
        return
      }
      if (!this.historyProjectName) {
        this.$message.warning('请选择参照历史项目')
        return
      }
      this.generateAnalysis()
      this.$message.success('对比分析已生成')
    }
  }
}
</script>

<style lang="scss" scoped>
.compare-tab {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.toolbar {
  display: flex;
  align-items: center;
  gap: 16px;
  background: #fff;
  border: 1px solid #e0e6f0;
  border-radius: 6px;
  padding: 12px 16px;

  .field {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .label {
    font-size: 12px;
    color: #666;
  }
}

.charts-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.chart-card {
  background: #fff;
  border: 1px solid #e0e6f0;
  border-radius: 6px;
  padding: 16px;

  .chart-title {
    font-size: 13px;
    color: #1c3a6e;
    margin-bottom: 10px;
  }

  .chart-area {
    width: 100%;
    height: 260px;
  }
}

::v-deep .el-table .row-danger {
  background-color: #fff5f5;
}

.diff-text {
  font-weight: 600;

  &.positive {
    color: #f56c6c;
  }

  &.negative {
    color: #67c23a;
  }
}

.compare-note {
  display: flex;
  align-items: flex-start;
  gap: 6px;
  font-size: 12px;
  color: #888;
  line-height: 1.6;

  i {
    margin-top: 2px;
    color: #409eff;
  }
}
</style>
