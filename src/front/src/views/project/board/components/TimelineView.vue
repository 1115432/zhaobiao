<template>
  <!-- 时间轴视图：ECharts甘特图展示项目时间跨度 -->
  <div class="timeline-wrap">
    <div ref="chartDom" class="timeline-chart"></div>
  </div>
</template>

<script>
import * as echarts from 'echarts'

/** 状态颜色映射 */
const STATUS_COLOR_MAP = {
  '进行中': '#1890ff',
  '已中标': '#52c41a',
  '未中标': '#fa8c16',
  '已放弃': '#8c8c8c',
  '归档': '#722ed1'
}

export default {
  name: 'TimelineView',
  props: {
    /** 项目列表数据 */
    projects: { type: Array, default: () => [] }
  },
  data() {
    return {
      /** ECharts 实例 */
      chart: null,
      /** 是否已初始化 */
      inited: false
    }
  },
  watch: {
    /** 项目数据变化时重新渲染 */
    projects: {
      handler() {
        if (this.inited) {
          this.renderChart()
        }
      },
      deep: true
    }
  },
  mounted() {
    // 延迟初始化图表
    this.$nextTick(() => {
      this.initChart()
    })
  },
  beforeDestroy() {
    // 销毁图表实例，防止内存泄漏
    if (this.chart) {
      this.chart.dispose()
      this.chart = null
    }
    window.removeEventListener('resize', this.handleResize)
  },
  methods: {
    /** 初始化 ECharts 图表 */
    initChart() {
      if (this.inited) return
      this.inited = true
      this.chart = echarts.init(this.$refs.chartDom)
      this.renderChart()
      // 监听窗口缩放自适应
      window.addEventListener('resize', this.handleResize)
    },

    /** 渲染图表数据 */
    renderChart() {
      if (!this.chart) return

      // 按创建时间倒序排列（新的在上）
      const sorted = [...this.projects].sort((a, b) => {
        return new Date(b.createdTime) - new Date(a.createdTime)
      })

      const pNames = sorted.map(p => p.name)
      const seriesData = sorted.map((p, i) => {
        return {
          value: [i, new Date(p.createdTime).getTime(), new Date(p.deadline).getTime(), p.status, p.budget],
          itemStyle: { color: STATUS_COLOR_MAP[p.status] || '#4a7fc1' }
        }
      })

      this.chart.setOption({
        tooltip: {
          /** 鼠标悬停提示 */
          formatter: function(p) {
            const d = p.value
            return pNames[d[0]] + '<br/>'
              + '开始：' + new Date(d[1]).toLocaleDateString('zh-CN') + '<br/>'
              + '截止：' + new Date(d[2]).toLocaleDateString('zh-CN') + '<br/>'
              + '状态：' + d[3] + '<br/>'
              + '预算：' + d[4] + '万元'
          }
        },
        grid: { top: 20, bottom: 30, left: 220, right: 40 },
        xAxis: {
          type: 'time',
          axisLabel: { fontSize: 11 }
        },
        yAxis: {
          data: pNames,
          axisLabel: { fontSize: 11, width: 210, overflow: 'truncate' }
        },
        series: [{
          type: 'custom',
          /** 自定义渲染甘特条 */
          renderItem: function(params, api) {
            const yv = api.value(0)
            const start = api.coord([api.value(1), yv])
            const end = api.coord([api.value(2), yv])
            const h = api.size([0, 1])[1] * 0.5
            return {
              type: 'rect',
              shape: {
                x: start[0],
                y: start[1] - h / 2,
                width: Math.max(end[0] - start[0], 6),
                height: h
              },
              style: api.style({ stroke: 'rgba(0,0,0,0.1)', lineWidth: 1 }),
              emphasis: { style: { opacity: 0.75 } }
            }
          },
          encode: { x: [1, 2], y: 0 },
          data: seriesData
        }]
      }, true)
    },

    /** 窗口缩放处理 */
    handleResize() {
      if (this.chart) {
        this.chart.resize()
      }
    }
  }
}
</script>

<style lang="scss" scoped>
/* 时间轴容器 */
.timeline-wrap {
  padding: 16px;
}

/* 图表区域 */
.timeline-chart {
  width: 100%;
  height: 420px;
}
</style>
