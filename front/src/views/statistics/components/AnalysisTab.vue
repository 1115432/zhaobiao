<template>
  <!-- 统计分析看板Tab：按时间/部门/金额三维度深度分析 -->
  <div class="analysis-tab">
    <!-- 维度切换标签 -->
    <div class="dim-tabs">
      <div
        v-for="d in dimOptions"
        :key="d.key"
        class="dim-tab"
        :class="{ active: activeDim === d.key }"
        @click="switchDim(d.key)"
      >{{ d.label }}</div>
    </div>

    <!-- ===== 按时间维度 ===== -->
    <div v-show="activeDim === 'time'" class="dim-content">
      <div class="filter-bar">
        <span class="filter-label">统计粒度：</span>
        <div class="period-btns">
          <span
            v-for="g in granularityOptions"
            :key="g.key"
            class="period-btn"
            :class="{ active: timeGranularity === g.key }"
            @click="timeGranularity = g.key"
          >{{ g.label }}</span>
        </div>
        <span class="filter-label" style="margin-left:8px;">时间范围：</span>
        <el-date-picker
          v-model="timeRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          size="small"
          value-format="yyyy-MM-dd"
          style="width:240px;"
        />
        <el-button type="primary" size="small">查询</el-button>
      </div>

      <!-- 时间维度图表行 -->
      <el-row :gutter="12">
        <el-col :span="12">
          <chart-card title="各月项目数量趋势">
            <div ref="chartTimeCount" class="chart-body-lg"></div>
          </chart-card>
        </el-col>
        <el-col :span="12">
          <chart-card title="各月中标率趋势（%）">
            <div ref="chartTimeRate" class="chart-body-lg"></div>
          </chart-card>
        </el-col>
      </el-row>
      <chart-card title="各月投标金额与中标金额对比（万元）" style="margin-top:12px;">
        <div ref="chartTimeAmount" class="chart-body-lg"></div>
      </chart-card>
    </div>

    <!-- ===== 按部门维度 ===== -->
    <div v-show="activeDim === 'dept'" class="dim-content">
      <div class="filter-bar">
        <span class="filter-label">统计周期：</span>
        <period-buttons v-model="deptPeriod" :options="deptPeriodOptions" />
        <el-button type="primary" size="small" style="margin-left:8px;">查询</el-button>
      </div>

      <!-- 部门维度图表行 -->
      <el-row :gutter="12">
        <el-col :span="12">
          <chart-card title="各部门项目数量对比">
            <div ref="chartDeptCount" class="chart-body-lg"></div>
          </chart-card>
        </el-col>
        <el-col :span="12">
          <chart-card title="各部门中标率对比（%）">
            <div ref="chartDeptRate" class="chart-body-lg"></div>
          </chart-card>
        </el-col>
      </el-row>

      <!-- 部门汇总表格 -->
      <table-card title="部门数据汇总" style="margin-top:12px;">
        <el-table :data="deptData.tableData" size="small" border style="width:100%">
          <el-table-column prop="dept" label="部门名称" min-width="120" />
          <el-table-column prop="total" label="参与项目数" width="100" align="center" />
          <el-table-column prop="won" label="已中标" width="80" align="center" />
          <el-table-column prop="lost" label="未中标" width="80" align="center" />
          <el-table-column prop="winRate" label="中标率" width="90" align="center" />
          <el-table-column prop="bidAmount" label="投标总额（万）" width="120" align="center" />
          <el-table-column prop="winAmount" label="中标金额（万）" width="120" align="center" />
          <el-table-column label="中标率进度" min-width="160" align="center">
            <template slot-scope="{ row }">
              <div class="progress-wrap">
                <div class="progress-bar">
                  <div
                    class="progress-fill"
                    :style="{ width: row.rateNum + '%', background: getProgressColor(row.rateNum) }"
                  ></div>
                </div>
                <span class="progress-text">{{ row.rateNum }}%</span>
              </div>
            </template>
          </el-table-column>
        </el-table>
      </table-card>
    </div>

    <!-- ===== 按金额区间 ===== -->
    <div v-show="activeDim === 'amount'" class="dim-content">
      <div class="filter-bar">
        <span class="filter-label">统计周期：</span>
        <period-buttons v-model="amountPeriod" :options="amountPeriodOptions" />
        <el-date-picker
          v-model="amountRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          size="small"
          value-format="yyyy-MM-dd"
          style="width:240px;margin-left:8px;"
        />
        <el-button type="primary" size="small">查询</el-button>
      </div>

      <!-- 金额区间图表行 -->
      <el-row :gutter="12">
        <el-col :span="12">
          <chart-card title="各金额区间项目分布">
            <div ref="chartAmountDist" class="chart-body-lg"></div>
          </chart-card>
        </el-col>
        <el-col :span="12">
          <chart-card title="各金额区间中标率对比（%）">
            <div ref="chartAmountRate" class="chart-body-lg"></div>
          </chart-card>
        </el-col>
      </el-row>

      <!-- 金额区间汇总表格 -->
      <table-card title="金额区间数据汇总" style="margin-top:12px;">
        <el-table :data="amountData.tableData" size="small" border style="width:100%">
          <el-table-column prop="range" label="金额区间" min-width="120" />
          <el-table-column prop="total" label="项目数量" width="90" align="center" />
          <el-table-column prop="won" label="已中标" width="80" align="center" />
          <el-table-column prop="lost" label="未中标" width="80" align="center" />
          <el-table-column prop="winRate" label="中标率" width="90" align="center" />
          <el-table-column prop="bidAmount" label="区间投标总额（万）" width="140" align="center" />
          <el-table-column prop="winAmount" label="区间中标金额（万）" width="140" align="center" />
        </el-table>
      </table-card>
    </div>
  </div>
</template>

<script>
import * as echarts from 'echarts' // 引入ECharts图表库
import ChartCard from './ChartCard'   // 引入图表卡片组件
import TableCard from './TableCard'   // 引入表格卡片组件
import PeriodButtons from './PeriodButtons' // 引入周期按钮组组件
import { getTimeAnalysis, getDeptAnalysis, getAmountAnalysis } from '@/api/statistics' // 引入统计分析API

export default {
  name: 'AnalysisTab',
  components: { ChartCard, TableCard, PeriodButtons },
  data() {
    return {
      /** 当前激活的分析维度 */
      activeDim: 'time',
      /** 维度选项 */
      dimOptions: [
        { key: 'time', label: '按时间维度' },
        { key: 'dept', label: '按部门维度' },
        { key: 'amount', label: '按金额区间' }
      ],
      /** 时间维度统计粒度（中文值，与后端period参数一致） */
      timeGranularity: '月',
      /** 粒度选项（key为中文，对应后端period参数） */
      granularityOptions: [
        { key: '月', label: '按月' },
        { key: '季', label: '按季度' },
        { key: '年', label: '按年' }
      ],
      /** 时间维度日期范围 */
      timeRange: null,
      /** 金额维度日期范围 */
      amountRange: null,
      /** 部门维度统计周期（中文值） */
      deptPeriod: '年',
      /** 部门维度周期选项 */
      deptPeriodOptions: [
        { key: '年', label: '本年' },
        { key: '季', label: '本季度' },
        { key: '月', label: '本月' }
      ],
      /** 金额维度统计周期（中文值） */
      amountPeriod: '年',
      /** 金额维度周期选项 */
      amountPeriodOptions: [
        { key: '年', label: '本年' },
        { key: '季', label: '本季度' },
        { key: 'custom', label: '自定义' }
      ],
      /** 加载状态 */
      loading: false,
      /** 时间维度数据（从后端TimeAnalysisVO转换） */
      timeData: {
        months: [],         // 时间段标签
        bidCounts: [],      // 各时间段投标数
        wonCounts: [],      // 各时间段已中标数
        lostCounts: [],     // 各时间段未中标数
        winRates: [],       // 各时间段中标率(%)
        bidAmounts: [],     // 各时间段投标总额(万)
        winAmounts: []      // 各时间段中标金额(万)
      },
      /** 部门维度数据（从后端DeptAnalysisVO转换） */
      deptData: {
        depts: [],          // 部门名称列表
        wonCounts: [],      // 各部门已中标数
        lostCounts: [],     // 各部门未中标数
        winRates: [],       // 各部门中标率(%)
        tableData: []       // 汇总表格数据
      },
      /** 金额维度数据（从后端AmountAnalysisVO转换） */
      amountData: {
        ranges: [],         // 金额区间名称列表
        dist: [],           // 饼图数据 [{ name, value }]
        winRates: [],       // 各区间中标率(%)
        tableData: []       // 汇总表格数据
      },
      /** ECharts实例集合 */
      charts: {
        timeCount: null,
        timeRate: null,
        timeAmount: null,
        deptCount: null,
        deptRate: null,
        amountDist: null,
        amountRate: null
      },
      /** 各维度图表是否已初始化 */
      inited: { time: false, dept: false, amount: false }
    }
  },
  mounted() {
    window.addEventListener('resize', this.handleResize)
  },
  beforeDestroy() {
    // 销毁所有图表实例
    Object.values(this.charts).forEach(c => { if (c) c.dispose() })
    window.removeEventListener('resize', this.handleResize)
  },
  methods: {
    /** 父组件通知当前Tab显示时触发，首次进入时加载时间维度数据 */
    activate() {
      if (!this.inited.time) {
        this.fetchTimeAnalysis()
      } else {
        this.handleResize()
      }
    },

    /** 切换分析维度，懒加载对应数据并初始化图表 */
    switchDim(key) {
      this.activeDim = key
      this.$nextTick(() => {
        if (key === 'time' && !this.inited.time) { this.fetchTimeAnalysis() }
        if (key === 'dept' && !this.inited.dept) { this.fetchDeptAnalysis() }
        if (key === 'amount' && !this.inited.amount) { this.fetchAmountAnalysis() }
        // 已初始化过的维度需要resize
        if (this.inited[key]) { this.handleResize() }
      })
    },

    /** 根据中标率返回进度条颜色 */
    getProgressColor(rate) {
      if (rate >= 70) return '#3aad6e'
      if (rate >= 60) return '#4a7fc1'
      if (rate >= 50) return '#c4a825'
      return '#e07b3a'
    },

    // ============================================================
    // 时间维度：API调用与数据转换
    // ============================================================

    /** 调用后端接口获取时间维度分析数据 */
    fetchTimeAnalysis() {
      this.loading = true
      const params = { period: this.timeGranularity }
      getTimeAnalysis(params).then(res => {
        // 后端返回 AjaxResult，数据在 res.data
        const vo = res.data
        if (vo) {
          this.transformTimeAnalysisVO(vo)
          this.$nextTick(() => {
            this.initTimeCharts()
            this.inited.time = true
            this.handleResize()
          })
        }
      }).catch(() => {
        this.$message.error('获取时间维度分析数据失败')
      }).finally(() => {
        this.loading = false
      })
    },

    /** 将后端TimeAnalysisVO转换为前端数据结构 */
    transformTimeAnalysisVO(vo) {
      // countTrend: [{ period, bidCount, wonCount, lostCount }, ...]
      const countTrend = vo.countTrend || []
      // winRateTrend: [{ period, winRate }, ...]
      const winRateTrend = vo.winRateTrend || []
      // amountTrend: [{ period, budgetTotal, bidAmountTotal }, ...]
      const amountTrend = vo.amountTrend || []

      this.timeData.months = countTrend.map(item => item.period || '')
      this.timeData.bidCounts = countTrend.map(item => Number(item.bidCount) || 0)
      this.timeData.wonCounts = countTrend.map(item => Number(item.wonCount) || 0)
      this.timeData.lostCounts = countTrend.map(item => Number(item.lostCount) || 0)
      this.timeData.winRates = winRateTrend.map(item => Number(item.winRate) || 0)
      this.timeData.bidAmounts = amountTrend.map(item => Number(item.budgetTotal) || 0)
      this.timeData.winAmounts = amountTrend.map(item => Number(item.bidAmountTotal) || 0)
    },

    // ============================================================
    // 部门维度：API调用与数据转换
    // ============================================================

    /** 调用后端接口获取部门维度分析数据 */
    fetchDeptAnalysis() {
      this.loading = true
      getDeptAnalysis().then(res => {
        const vo = res.data
        if (vo) {
          this.transformDeptAnalysisVO(vo)
          this.$nextTick(() => {
            this.initDeptCharts()
            this.inited.dept = true
            this.handleResize()
          })
        }
      }).catch(() => {
        this.$message.error('获取部门维度分析数据失败')
      }).finally(() => {
        this.loading = false
      })
    },

    /** 将后端DeptAnalysisVO转换为前端数据结构 */
    transformDeptAnalysisVO(vo) {
      // deptCountData: [{ deptName, wonCount, lostCount }, ...]
      const deptCountData = vo.deptCountData || []
      // deptWinRateData: [{ deptName, winRate }, ...]
      const deptWinRateData = vo.deptWinRateData || []

      // 构建部门名称列表和中标率映射
      const deptNames = deptCountData.map(item => item.deptName || '')
      const winRateMap = {}
      deptWinRateData.forEach(item => {
        winRateMap[item.deptName] = Number(item.winRate) || 0
      })

      this.deptData.depts = deptNames
      this.deptData.wonCounts = deptCountData.map(item => Number(item.wonCount) || 0)
      this.deptData.lostCounts = deptCountData.map(item => Number(item.lostCount) || 0)
      this.deptData.winRates = deptNames.map(name => winRateMap[name] || 0)

      // 构建汇总表格数据
      this.deptData.tableData = deptCountData.map(item => {
        const wonCnt = Number(item.wonCount) || 0
        const lostCnt = Number(item.lostCount) || 0
        const total = wonCnt + lostCnt
        const rate = winRateMap[item.deptName] || 0
        return {
          dept: item.deptName,       // 部门名称
          total: total,              // 参与项目数
          won: wonCnt,               // 已中标
          lost: lostCnt,             // 未中标
          winRate: rate.toFixed(1) + '%', // 中标率显示文本
          bidAmount: 0,              // 投标总额（后端暂不返回部门维度金额）
          winAmount: 0,              // 中标金额（后端暂不返回部门维度金额）
          rateNum: Math.round(rate)  // 中标率数值（用于进度条）
        }
      })
    },

    // ============================================================
    // 金额维度：API调用与数据转换
    // ============================================================

    /** 调用后端接口获取金额维度分析数据 */
    fetchAmountAnalysis() {
      this.loading = true
      getAmountAnalysis().then(res => {
        const vo = res.data
        if (vo) {
          this.transformAmountAnalysisVO(vo)
          this.$nextTick(() => {
            this.initAmountCharts()
            this.inited.amount = true
            this.handleResize()
          })
        }
      }).catch(() => {
        this.$message.error('获取金额维度分析数据失败')
      }).finally(() => {
        this.loading = false
      })
    },

    /** 将后端AmountAnalysisVO转换为前端数据结构 */
    transformAmountAnalysisVO(vo) {
      // amountDistData: [{ amountRange, count }, ...]
      const amountDistData = vo.amountDistData || []
      // amountWinRateData: [{ amountRange, winRate }, ...]
      const amountWinRateData = vo.amountWinRateData || []

      // 构建区间名称和中标率映射
      const ranges = amountDistData.map(item => item.amountRange || '')
      const winRateMap = {}
      amountWinRateData.forEach(item => {
        winRateMap[item.amountRange] = Number(item.winRate) || 0
      })

      this.amountData.ranges = ranges
      // 饼图数据：ECharts需要 { name, value } 格式
      this.amountData.dist = amountDistData.map(item => ({
        name: item.amountRange,
        value: Number(item.count) || 0
      }))
      this.amountData.winRates = ranges.map(range => winRateMap[range] || 0)

      // 构建汇总表格数据
      this.amountData.tableData = amountDistData.map(item => {
        const cnt = Number(item.count) || 0
        const rate = winRateMap[item.amountRange] || 0
        // 从count和winRate推算已中标/未中标数量
        const wonCnt = Math.round(cnt * rate / 100)
        const lostCnt = cnt - wonCnt
        return {
          range: item.amountRange,      // 金额区间
          total: cnt,                   // 项目数量
          won: wonCnt,                  // 已中标
          lost: lostCnt,                // 未中标
          winRate: rate.toFixed(1) + '%', // 中标率显示文本
          bidAmount: 0,                 // 区间投标总额（后端暂不返回）
          winAmount: 0                  // 区间中标金额（后端暂不返回）
        }
      })
    },

    // ============================================================
    // 图表渲染方法
    // ============================================================

    /** 初始化时间维度图表 */
    initTimeCharts() {
      const d = this.timeData
      // 各月项目数量趋势 - 堆叠柱状图
      if (!this.charts.timeCount) { this.charts.timeCount = echarts.init(this.$refs.chartTimeCount) }
      this.charts.timeCount.setOption({
        tooltip: { trigger: 'axis' },
        legend: { top: 0, right: 0, itemWidth: 10, itemHeight: 10, textStyle: { fontSize: 11 } },
        grid: { top: 32, bottom: 24, left: 36, right: 16 },
        color: ['#4a7fc1', '#3aad6e', '#e05757'],
        xAxis: { type: 'category', data: d.months, axisLabel: { fontSize: 11 } },
        yAxis: { type: 'value', axisLabel: { fontSize: 10 } },
        series: [
          { name: '投标项目', type: 'bar', stack: 'cnt', data: d.bidCounts, itemStyle: { color: '#4a7fc1' } },
          { name: '已中标', type: 'bar', stack: 'cnt', data: d.wonCounts, itemStyle: { color: '#3aad6e' } },
          { name: '未中标', type: 'bar', stack: 'cnt2', data: d.lostCounts, itemStyle: { color: '#e05757' } }
        ]
      })

      // 各月中标率趋势 - 面积折线图
      if (!this.charts.timeRate) { this.charts.timeRate = echarts.init(this.$refs.chartTimeRate) }
      this.charts.timeRate.setOption({
        tooltip: { trigger: 'axis', valueFormatter: function(v) { return v + '%' } },
        grid: { top: 20, bottom: 24, left: 44, right: 16 },
        color: ['#c4a825'],
        xAxis: { type: 'category', data: d.months, axisLabel: { fontSize: 11 } },
        yAxis: { type: 'value', min: 0, max: 100, axisLabel: { fontSize: 10, formatter: '{value}%' } },
        series: [{
          name: '中标率',
          type: 'line',
          smooth: true,
          symbol: 'circle',
          symbolSize: 7,
          data: d.winRates,
          itemStyle: { color: '#c4a825' },
          lineStyle: { width: 2, color: '#c4a825' },
          areaStyle: { color: 'rgba(196,168,37,0.12)' },
          label: { show: true, formatter: '{c}%', fontSize: 10, position: 'top' }
        }]
      })

      // 各月金额对比 - 柱状图
      if (!this.charts.timeAmount) { this.charts.timeAmount = echarts.init(this.$refs.chartTimeAmount) }
      this.charts.timeAmount.setOption({
        tooltip: { trigger: 'axis', valueFormatter: function(v) { return v + '万' } },
        legend: { top: 0, right: 0, itemWidth: 10, itemHeight: 10, textStyle: { fontSize: 11 } },
        grid: { top: 32, bottom: 24, left: 48, right: 16 },
        color: ['#4a7fc1', '#3aad6e'],
        xAxis: { type: 'category', data: d.months, axisLabel: { fontSize: 11 } },
        yAxis: { type: 'value', axisLabel: { fontSize: 10 } },
        series: [
          { name: '投标总额', type: 'bar', barGap: '10%', barWidth: 22, data: d.bidAmounts, itemStyle: { color: '#4a7fc1', borderRadius: [2, 2, 0, 0] } },
          { name: '中标金额', type: 'bar', barWidth: 22, data: d.winAmounts, itemStyle: { color: '#3aad6e', borderRadius: [2, 2, 0, 0] } }
        ]
      })
    },

    /** 初始化部门维度图表 */
    initDeptCharts() {
      const d = this.deptData
      // 各部门项目数量 - 堆叠横向柱状图
      if (!this.charts.deptCount) { this.charts.deptCount = echarts.init(this.$refs.chartDeptCount) }
      this.charts.deptCount.setOption({
        tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
        legend: { top: 0, right: 0, itemWidth: 10, itemHeight: 10, textStyle: { fontSize: 11 } },
        grid: { top: 32, bottom: 16, left: 80, right: 16 },
        color: ['#3aad6e', '#e05757'],
        xAxis: { type: 'value', axisLabel: { fontSize: 10 } },
        yAxis: { type: 'category', data: d.depts, axisLabel: { fontSize: 11 } },
        series: [
          { name: '已中标', type: 'bar', stack: 'dept', barWidth: 16, data: d.wonCounts, itemStyle: { color: '#3aad6e' } },
          { name: '未中标', type: 'bar', stack: 'dept', data: d.lostCounts, itemStyle: { color: '#e05757' } }
        ]
      })

      // 各部门中标率 - 横向条形图
      if (!this.charts.deptRate) { this.charts.deptRate = echarts.init(this.$refs.chartDeptRate) }
      this.charts.deptRate.setOption({
        tooltip: { trigger: 'axis', valueFormatter: function(v) { return v + '%' } },
        grid: { top: 16, bottom: 16, left: 80, right: 36 },
        color: ['#c4a825'],
        xAxis: { type: 'value', min: 0, max: 100, axisLabel: { fontSize: 10, formatter: '{value}%' } },
        yAxis: { type: 'category', data: d.depts, axisLabel: { fontSize: 11 } },
        series: [{
          name: '中标率',
          type: 'bar',
          barWidth: 14,
          data: d.winRates,
          itemStyle: {
            color: function(params) {
              var colors = ['#3aad6e', '#e07b3a', '#c4a825', '#4a7fc1', '#3aad6e']
              return colors[params.dataIndex]
            },
            borderRadius: [0, 2, 2, 0]
          },
          label: { show: true, position: 'right', formatter: '{c}%', fontSize: 11 }
        }]
      })
    },

    /** 初始化金额区间图表 */
    initAmountCharts() {
      const d = this.amountData
      // 金额区间项目分布 - 环形饼图
      if (!this.charts.amountDist) { this.charts.amountDist = echarts.init(this.$refs.chartAmountDist) }
      this.charts.amountDist.setOption({
        tooltip: { trigger: 'item', formatter: '{b}: {c}个 ({d}%)' },
        legend: { bottom: 0, left: 'center', itemWidth: 10, itemHeight: 10, textStyle: { fontSize: 11 } },
        color: ['#4a7fc1', '#3aad6e', '#c4a825', '#8a5fc8'],
        series: [{
          type: 'pie',
          radius: ['38%', '65%'],
          center: ['50%', '44%'],
          data: d.dist,
          label: { show: true, formatter: '{b}\n{c}个', fontSize: 11 },
          emphasis: { itemStyle: { shadowBlur: 6 } }
        }]
      })

      // 各区间中标率 - 横向条形图
      if (!this.charts.amountRate) { this.charts.amountRate = echarts.init(this.$refs.chartAmountRate) }
      this.charts.amountRate.setOption({
        tooltip: { trigger: 'axis', valueFormatter: function(v) { return v + '%' } },
        grid: { top: 16, bottom: 24, left: 72, right: 36 },
        color: ['#c4a825'],
        xAxis: { type: 'value', min: 0, max: 100, axisLabel: { fontSize: 10, formatter: '{value}%' } },
        yAxis: { type: 'category', data: d.ranges, axisLabel: { fontSize: 11 } },
        series: [{
          type: 'bar',
          barWidth: 16,
          data: d.winRates,
          itemStyle: {
            color: function(params) {
              var colors = ['#3aad6e', '#4a7fc1', '#e07b3a', '#e05757']
              return colors[params.dataIndex]
            },
            borderRadius: [0, 2, 2, 0]
          },
          label: { show: true, position: 'right', formatter: '{c}%', fontSize: 11 }
        }]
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
/* 维度切换标签 */
.dim-tabs {
  display: flex;
  gap: 0;
  margin-bottom: 16px;
}

.dim-tab {
  padding: 6px 20px;
  font-size: 12px;
  border: 1px solid #ddd;
  cursor: pointer;
  background: #fff;
  color: #555;
  transition: all 0.12s;

  &:first-child { border-radius: 2px 0 0 2px; }
  &:last-child  { border-radius: 0 2px 2px 0; }
  & + .dim-tab  { border-left: none; }
  &.active { background: #1c3a6e; color: #fff; border-color: #1c3a6e; }
}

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

.filter-label {
  color: #666;
  font-size: 12px;
  white-space: nowrap;
}

/* 图表容器 - 大尺寸 */
.chart-body-lg {
  height: 260px;
}

/* 进度条 */
.progress-wrap {
  display: flex;
  align-items: center;
  gap: 8px;
}

.progress-bar {
  flex: 1;
  height: 6px;
  background: #e8edf5;
  border-radius: 3px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  border-radius: 3px;
}

.progress-text {
  font-size: 11px;
  color: #555;
  white-space: nowrap;
  min-width: 36px;
  text-align: right;
}
</style>
