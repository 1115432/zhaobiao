<template>
  <!-- 项目全景看板Tab：KPI指标 + 状态分布饼图 + 中标率趋势 + 月度金额对比 -->
  <div class="panorama-tab">
    <!-- 筛选栏 -->
    <div class="filter-bar">
      <span class="filter-label">统计周期：</span>
      <period-buttons v-model="activePeriod" :options="periodOptions" />
      <span class="filter-label" style="margin-left:8px;">起止时间：</span>
      <el-date-picker
        v-model="dateRange"
        type="daterange"
        range-separator="至"
        start-placeholder="开始日期"
        end-placeholder="结束日期"
        size="small"
        value-format="yyyy-MM-dd"
        style="width: 240px;"
      />
      <el-button type="primary" size="small" @click="handleQuery">查询</el-button>
      <el-button size="small" @click="handleExportReport">导出报告</el-button>
    </div>

    <!-- KPI指标卡片行 -->
    <el-row :gutter="12" class="kpi-row">
      <el-col :span="4">
        <kpi-card label="项目总数" :value="kpi.total" unit="个" color="blue" :change="kpiChange.total" />
      </el-col>
      <el-col :span="4">
        <kpi-card label="进行中" :value="kpi.running" unit="个" color="teal" :change="kpiChange.running" />
      </el-col>
      <el-col :span="4">
        <kpi-card label="已中标" :value="kpi.won" unit="个" color="green" :change="kpiChange.won" />
      </el-col>
      <el-col :span="4">
        <kpi-card label="整体中标率" :value="kpi.winRate" unit="%" color="gold" :change="kpiChange.winRate" />
      </el-col>
      <el-col :span="4">
        <kpi-card label="投标总额" :value="kpi.bidTotal" unit="万" color="purple" :change="kpiChange.bidTotal" />
      </el-col>
      <el-col :span="4">
        <kpi-card label="中标金额" :value="kpi.winTotal" unit="万" color="navy" :change="kpiChange.winTotal" />
      </el-col>
    </el-row>

    <!-- 第一行图表：状态分布饼图 + 中标率趋势 -->
    <el-row :gutter="12" class="charts-row">
      <el-col :span="10">
        <chart-card title="项目状态分布">
          <div ref="chartStatus" class="chart-body"></div>
        </chart-card>
      </el-col>
      <el-col :span="14">
        <chart-card title="中标率月度趋势">
          <template slot="action">
            <div class="chart-sub-tabs">
              <span
                class="chart-sub-tab"
                :class="{ active: trendUnit === '月' }"
                @click="trendUnit = '月'; fetchTrendData()"
              >月</span>
              <span
                class="chart-sub-tab"
                :class="{ active: trendUnit === '季' }"
                @click="trendUnit = '季'; fetchTrendData()"
              >季度</span>
            </div>
          </template>
          <div ref="chartTrend" class="chart-body"></div>
        </chart-card>
      </el-col>
    </el-row>

    <!-- 第二行图表：月度金额对比 -->
    <chart-card title="月度投标金额对比（万元）" style="margin-top:12px;">
      <div ref="chartAmount" class="chart-body"></div>
    </chart-card>
  </div>
</template>

<script>
import * as echarts from 'echarts' // 引入ECharts图表库
import KpiCard from './KpiCard'       // 引入KPI指标卡片组件
import ChartCard from './ChartCard'   // 引入图表卡片组件
import PeriodButtons from './PeriodButtons' // 引入周期按钮组组件
import { getPanorama, getTimeAnalysis } from '@/api/statistics' // 引入全景看板API和时间分析API

export default {
  name: 'PanoramaTab',
  components: { KpiCard, ChartCard, PeriodButtons },
  data() {
    return {
      /** 当前选中的统计周期（中文值，与后端period参数一致） */
      activePeriod: '月',
      /** 统计周期选项（key为中文，对应后端period参数） */
      periodOptions: [
        { key: '月', label: '本月' },
        { key: '季', label: '本季度' },
        { key: '年', label: '本年' },
        { key: 'custom', label: '自定义' }
      ],
      /** 日期范围 */
      dateRange: null,
      /** 中标率趋势图单位（中文值，对应后端period参数） */
      trendUnit: '月',
      /** 加载状态 */
      loading: false,
      /** KPI指标数据（从后端PanoramaVO转换） */
      kpi: {
        total: 0,       // 项目总数
        running: 0,     // 进行中
        won: 0,         // 已中标
        winRate: 0,     // 整体中标率(%)
        bidTotal: 0,    // 投标总额(万)
        winTotal: 0     // 中标金额(万)
      },
      /** KPI较上期变化（后端暂不返回，预留） */
      kpiChange: {
        total: null,
        running: null,
        won: null,
        winRate: null,
        bidTotal: null,
        winTotal: null
      },
      /** 项目状态分布（饼图数据，从后端statusDist转换） */
      statusDistData: [],
      /** 中标率趋势数据（从后端winRateTrend转换） */
      trendData: { months: [], bidCounts: [], winRates: [] },
      /** 月度金额对比数据（从后端amountTrend转换） */
      amountData: { months: [], bidAmounts: [], winAmounts: [] },
      /** ECharts实例集合 */
      charts: {
        status: null,
        trend: null,
        amount: null
      }
    }
  },
  mounted() {
    // 监听窗口缩放自适应
    window.addEventListener('resize', this.handleResize)
  },
  beforeDestroy() {
    // 销毁所有图表实例，防止内存泄漏
    Object.values(this.charts).forEach(c => { if (c) c.dispose() })
    window.removeEventListener('resize', this.handleResize)
  },
  methods: {
    /** 父组件通知当前Tab显示时触发，首次进入时加载数据并初始化图表 */
    activate() {
      if (!this.charts.status) {
        // 首次进入：加载数据后初始化图表
        this.fetchPanorama()
      } else {
        // 非首次：仅重绘图表
        this.handleResize()
      }
    },

    /** 将后端周期key映射为中文（后端period参数要求中文） */
    getPeriodChinese() {
      // activePeriod已直接使用中文值（月/季/年）
      if (this.activePeriod === 'custom') {
        // 自定义周期暂不传period参数，后端返回全部数据
        return null
      }
      return this.activePeriod
    },

    /** 调用后端接口获取全景看板数据 */
    fetchPanorama() {
      this.loading = true
      const params = { period: this.getPeriodChinese() }
      // 获取全景KPI和状态分布
      getPanorama(params).then(res => {
        const vo = res.data
        if (vo) {
          this.transformPanoramaVO(vo)
          this.$nextTick(() => {
            this.initAllCharts()
          })
        }
      }).catch(() => {
        this.$message.error('获取全景看板数据失败')
      }).finally(() => {
        this.loading = false
      })
      // 同时获取趋势和金额数据（使用trendUnit作为周期）
      this.fetchTrendData()
    },

    /** 将后端PanoramaVO转换为前端数据结构 */
    transformPanoramaVO(vo) {
      // 第一步：从statusDist提取KPI指标
      // statusDist格式: [{ status: '进行中', count: 12 }, { status: '已中标', count: 18 }, ...]
      let total = 0
      let running = 0
      let won = 0
      if (vo.statusDist && vo.statusDist.length > 0) {
        vo.statusDist.forEach(item => {
          const cnt = Number(item.count) || 0
          total += cnt
          if (item.status === '进行中') running = cnt
          if (item.status === '已中标') won = cnt
        })
      }
      this.kpi.total = total
      this.kpi.running = running
      this.kpi.won = won
      // 中标率：后端返回BigDecimal，前端直接使用
      this.kpi.winRate = vo.winRate || 0
      // 金额：budgetTotal=预算总额(投标总额)，bidAmountTotal=中标总额
      this.kpi.bidTotal = vo.budgetTotal || 0
      this.kpi.winTotal = vo.bidAmountTotal || 0

      // 第二步：转换状态分布饼图数据
      // ECharts饼图需要 { name, value } 格式
      this.statusDistData = (vo.statusDist || []).map(item => ({
        name: item.status,
        value: Number(item.count) || 0
      }))

      // 第三步：中标率趋势和金额对比
      // 后端PanoramaVO不直接包含趋势数据，趋势数据来自getTimeAnalysis
      // 此处暂用空数据，趋势图在activate时通过getTimeAnalysis获取
      // 但为保持页面可用，如果趋势数据为空则显示占位
      this.trendData = { months: [], bidCounts: [], winRates: [] }
      this.amountData = { months: [], bidAmounts: [], winAmounts: [] }
    },

    /** 查询按钮：根据当前筛选条件重新加载数据 */
    handleQuery() {
      this.fetchPanorama()
    },

    /** 趋势子标签切换时，重新获取趋势和金额数据 */
    fetchTrendData() {
      const params = { period: this.trendUnit }
      getTimeAnalysis(params).then(res => {
        const vo = res.data
        if (vo) {
          this.transformTimeAnalysisVO(vo)
          this.$nextTick(() => {
            this.renderTrend()
            this.renderAmount()
          })
        }
      }).catch(() => {
        this.$message.error('获取趋势数据失败')
      })
    },

    /** 将后端TimeAnalysisVO转换为趋势/金额图表数据 */
    transformTimeAnalysisVO(vo) {
      // countTrend: [{ period, bidCount, wonCount, lostCount }, ...]
      const countTrend = vo.countTrend || []
      // winRateTrend: [{ period, winRate }, ...]
      const winRateTrend = vo.winRateTrend || []
      // amountTrend: [{ period, budgetTotal, bidAmountTotal }, ...]
      const amountTrend = vo.amountTrend || []

      this.trendData.months = countTrend.map(item => item.period || '')
      this.trendData.bidCounts = countTrend.map(item => Number(item.bidCount) || 0)
      this.trendData.winRates = winRateTrend.map(item => Number(item.winRate) || 0)
      this.amountData.months = amountTrend.map(item => item.period || '')
      this.amountData.bidAmounts = amountTrend.map(item => Number(item.budgetTotal) || 0)
      this.amountData.winAmounts = amountTrend.map(item => Number(item.bidAmountTotal) || 0)
    },

    /** 导出报告（调用导出接口） */
    handleExportReport() {
      // 触发导出Tab的导出功能，或跳转至导出Tab
      this.$parent.switchTab('export')
    },

    /** 初始化所有图表 */
    initAllCharts() {
      this.renderStatus()
      this.renderTrend()
      this.renderAmount()
    },

    /** 渲染项目状态分布饼图 */
    renderStatus() {
      if (!this.charts.status) {
        this.charts.status = echarts.init(this.$refs.chartStatus)
      }
      this.charts.status.setOption({
        tooltip: { trigger: 'item', formatter: '{b}: {c}个 ({d}%)' },
        legend: { bottom: 0, left: 'center', itemWidth: 10, itemHeight: 10, textStyle: { fontSize: 11 } },
        color: ['#25aac4', '#3aad6e', '#e05757', '#e07b3a', '#aaa'],
        series: [{
          type: 'pie',
          radius: ['38%', '65%'],
          center: ['50%', '44%'],
          data: this.statusDistData,
          label: { show: true, formatter: '{b}\n{c}个', fontSize: 11 },
          emphasis: { itemStyle: { shadowBlur: 6, shadowOffsetX: 0, shadowColor: 'rgba(0,0,0,0.3)' } }
        }]
      })
    },

    /** 渲染中标率月度趋势（折线+柱状图） */
    renderTrend() {
      if (!this.charts.trend) {
        this.charts.trend = echarts.init(this.$refs.chartTrend)
      }
      // 无趋势数据时显示空图表
      const months = this.trendData.months || []
      const bidCounts = this.trendData.bidCounts || []
      const winRates = this.trendData.winRates || []
      this.charts.trend.setOption({
        tooltip: { trigger: 'axis' },
        legend: { top: 0, right: 0, itemWidth: 10, itemHeight: 10, textStyle: { fontSize: 11 } },
        grid: { top: 32, bottom: 28, left: 36, right: 16 },
        color: ['#4a7fc1', '#3aad6e'],
        xAxis: { type: 'category', data: months, axisLabel: { fontSize: 11 } },
        yAxis: [
          { type: 'value', name: '项目数', nameTextStyle: { fontSize: 10 }, axisLabel: { fontSize: 10 } },
          { type: 'value', name: '中标率%', nameTextStyle: { fontSize: 10 }, axisLabel: { fontSize: 10, formatter: '{value}%' }, min: 0, max: 100 }
        ],
        series: [
          { name: '投标数', type: 'bar', barWidth: 16, data: bidCounts, itemStyle: { color: '#4a7fc1', borderRadius: [2, 2, 0, 0] } },
          { name: '中标率', type: 'line', yAxisIndex: 1, smooth: true, symbol: 'circle', symbolSize: 6, data: winRates, itemStyle: { color: '#3aad6e' }, lineStyle: { width: 2 } }
        ]
      })
    },

    /** 渲染月度金额对比柱状图 */
    renderAmount() {
      if (!this.charts.amount) {
        this.charts.amount = echarts.init(this.$refs.chartAmount)
      }
      // 无金额数据时显示空图表
      const months = this.amountData.months || []
      const bidAmounts = this.amountData.bidAmounts || []
      const winAmounts = this.amountData.winAmounts || []
      this.charts.amount.setOption({
        tooltip: { trigger: 'axis', valueFormatter: function(v) { return v + '万' } },
        legend: { top: 0, right: 0, itemWidth: 10, itemHeight: 10, textStyle: { fontSize: 11 } },
        grid: { top: 32, bottom: 28, left: 48, right: 16 },
        color: ['#4a7fc1', '#3aad6e'],
        xAxis: { type: 'category', data: months, axisLabel: { fontSize: 11 } },
        yAxis: { type: 'value', name: '万元', nameTextStyle: { fontSize: 10 }, axisLabel: { fontSize: 10 } },
        series: [
          { name: '投标总额', type: 'bar', barWidth: 20, data: bidAmounts, itemStyle: { color: '#4a7fc1', borderRadius: [2, 2, 0, 0] } },
          { name: '中标金额', type: 'bar', barWidth: 20, data: winAmounts, itemStyle: { color: '#3aad6e', borderRadius: [2, 2, 0, 0] } }
        ]
      })
    },

    /** 窗口缩放时重绘所有图表 */
    handleResize() {
      Object.values(this.charts).forEach(c => { if (c) c.resize() })
    }
  }
}
</script>

<style lang="scss" scoped>
/* 筛选栏 */
.filter-bar {
  background: #fff;
  border: 1px solid #e0e6f0;
  border-radius: 3px;
  padding: 10px 16px;
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 14px;
  flex-wrap: wrap;
}

/* 筛选标签 */
.filter-label {
  color: #666;
  font-size: 12px;
  white-space: nowrap;
}

/* KPI卡片行 */
.kpi-row {
  margin-bottom: 14px;
}

/* 图表行 */
.charts-row {
  margin-bottom: 0;
}

/* 图表子Tab */
.chart-sub-tabs {
  display: flex;
  gap: 0;
}

.chart-sub-tab {
  padding: 3px 10px;
  font-size: 11px;
  border: 1px solid #ddd;
  cursor: pointer;
  background: #fff;
  color: #666;
  transition: all 0.12s;

  &:first-child { border-radius: 2px 0 0 2px; }
  &:last-child  { border-radius: 0 2px 2px 0; }
  & + .chart-sub-tab { border-left: none; }
  &.active { background: #4a7fc1; color: #fff; border-color: #4a7fc1; }
}

/* 图表容器 */
.chart-body {
  height: 220px;
}
</style>
