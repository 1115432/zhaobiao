<template>
  <!-- 成本分析页面：包含工程量清单、历史成本库、成本对比分析、成本报告四个子菜单 -->
  <page-container title="成本分析" accent-color="#f56c6c" body-class="cost-body">
    <!-- 子菜单导航 -->
    <section-sub-menu
      :menus="subMenus"
      :active="activeMenu"
      @change="switchMenu"
    />

    <!-- 子菜单内容区 -->
    <div class="sub-content">
      <bom-tab v-show="activeMenu === 'bom'" ref="bomRef" />
      <history-cost-tab v-show="activeMenu === 'history'" ref="historyRef" />
      <compare-tab v-show="activeMenu === 'compare'" ref="compareRef" />
      <report-tab v-show="activeMenu === 'report'" ref="reportRef" />
    </div>
  </page-container>
</template>

<script>
import PageContainer from '../components/PageContainer'
import BomTab from './components/BomTab'
import HistoryCostTab from './components/HistoryCostTab'
import CompareTab from './components/CompareTab'
import ReportTab from './components/ReportTab'
import SectionSubMenu from './components/SectionSubMenu'

export default {
  name: 'CostAnalysis',
  components: { PageContainer, SectionSubMenu, BomTab, HistoryCostTab, CompareTab, ReportTab },
  data() {
    return {
      /** 当前激活的子菜单 */
      activeMenu: 'bom',
      /** 子菜单列表 */
      subMenus: [
        { key: 'bom', label: '工程量清单' },
        { key: 'history', label: '历史成本库' },
        { key: 'compare', label: '成本对比分析' },
        { key: 'report', label: '成本报告' }
      ]
    }
  },
  methods: {
    /** 切换子菜单 */
    switchMenu(key) { this.activeMenu = key }
  }
}
</script>

<style lang="scss" scoped>
.cost-body {
  display: flex;
  flex-direction: column;
}

/* 子菜单导航 */
.sub-content {
  background: #fff;
  border: 1px solid #e0e6f0;
  border-top: none;
  border-radius: 0 0 4px 4px;
  padding: 16px 20px;
  min-height: 400px;
}
</style>
