<template>
  <!-- 统计报表主页面：包含项目全景看板、统计分析看板、数据导出三个Tab -->
  <div class="app-container statistics-report">
    <!-- 页面标题栏 -->
    <div class="page-header">
      <div class="page-title">统计报表</div>
    </div>

    <!-- Tab导航 -->
    <div class="page-tabs">
      <div
        v-for="tab in tabs"
        :key="tab.key"
        class="page-tab"
        :class="{ active: activeTab === tab.key }"
        @click="switchTab(tab.key)"
      >{{ tab.label }}</div>
    </div>

    <!-- Tab内容区 -->
    <div class="tab-body">
      <panorama-tab v-show="activeTab === 'panorama'" ref="panoramaRef" />
      <analysis-tab v-show="activeTab === 'analysis'" ref="analysisRef" />
      <export-tab v-show="activeTab === 'export'" ref="exportRef" />
    </div>
  </div>
</template>

<script>
import PanoramaTab from './components/PanoramaTab' // 项目全景看板Tab
import AnalysisTab from './components/AnalysisTab'  // 统计分析看板Tab
import ExportTab from './components/ExportTab'       // 数据导出Tab

export default {
  name: 'StatisticsReport',
  components: { PanoramaTab, AnalysisTab, ExportTab },
  data() {
    return {
      /** 当前激活的Tab */
      activeTab: 'panorama',
      /** Tab列表 */
      tabs: [
        { key: 'panorama', label: '项目全景看板' },
        { key: 'analysis', label: '统计分析看板' },
        { key: 'export', label: '数据导出' }
      ]
    }
  },
  mounted() {
    // 首次加载默认Tab的图表初始化
    this.$nextTick(() => {
      const ref = this.$refs.panoramaRef
      if (ref && ref.activate) {
        ref.activate()
      }
    })
  },
  methods: {
    /** 切换Tab，并通知子组件激活图表 */
    switchTab(key) {
      this.activeTab = key
      this.$nextTick(() => {
        const refMap = { panorama: 'panoramaRef', analysis: 'analysisRef', export: 'exportRef' }
        const ref = this.$refs[refMap[key]]
        if (ref && ref.activate) {
          ref.activate()
        }
      })
    }
  }
}
</script>

<style lang="scss" scoped>
/* 页面整体容器 */
.statistics-report {
  background: #f5f6f8;
  min-height: 100%;
}

/* 页面标题栏 */
.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

/* 页面标题 */
.page-title {
  font-size: 16px;
  font-weight: bold;
  color: #1c3a6e;
  border-left: 4px solid #1c3a6e;
  padding-left: 10px;
}

/* Tab导航栏 */
.page-tabs {
  background: #fff;
  border-bottom: 2px solid #dce3ef;
  display: flex;
  padding: 0 20px;
  position: sticky;
  top: 0;
  z-index: 20;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);
}

/* 单个Tab */
.page-tab {
  padding: 13px 24px;
  font-size: 13px;
  color: #555;
  cursor: pointer;
  border-bottom: 3px solid transparent;
  margin-bottom: -2px;
  transition: all 0.15s;
  white-space: nowrap;

  &:hover {
    color: #1c3a6e;
  }

  &.active {
    color: #1c3a6e;
    font-weight: bold;
    border-bottom: 3px solid #1c3a6e;
  }
}

/* Tab内容区 */
.tab-body {
  padding: 16px 20px 20px 20px;
}
</style>
