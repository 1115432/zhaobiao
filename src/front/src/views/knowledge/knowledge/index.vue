<template>
  <!-- 知识库页面：包含历史项目档案、案例库、竞争对手库、行业标准库、素材库五个Tab -->
  <page-container title="知识子库" accent-color="#8a5fc8" body-class="knowledge-body">
    <!-- Tab 导航 -->
    <el-tabs v-model="activeTab" class="knowledge-tabs" @tab-click="handleTabClick">
      <el-tab-pane label="历史项目档案" name="archive" />
      <el-tab-pane label="案例库" name="case" />
      <el-tab-pane label="竞争对手库" name="rival" />
      <el-tab-pane label="行业标准库" name="standard" />
      <el-tab-pane label="素材库" name="material" />
    </el-tabs>

    <!-- Tab 内容区 -->
    <div class="tab-content">
      <!-- 历史项目档案 -->
      <archive-tab v-show="activeTab === 'archive'" ref="archiveRef" />
      <!-- 案例库 -->
      <case-tab v-show="activeTab === 'case'" ref="caseRef" />
      <!-- 竞争对手库 -->
      <rival-tab v-show="activeTab === 'rival'" ref="rivalRef" />
      <!-- 行业标准库 -->
      <standard-tab v-show="activeTab === 'standard'" ref="standardRef" />
      <!-- 素材库 -->
      <material-tab v-show="activeTab === 'material'" ref="materialRef" />
    </div>
  </page-container>
</template>

<script>
import PageContainer from '../components/PageContainer'
import ArchiveTab from './components/ArchiveTab'
import CaseTab from './components/CaseTab'
import RivalTab from './components/RivalTab'
import StandardTab from './components/StandardTab'
import MaterialTab from './components/MaterialTab'

export default {
  name: 'KnowledgeBase',
  components: { PageContainer, ArchiveTab, CaseTab, RivalTab, StandardTab, MaterialTab },
  data() {
    return {
      /** 当前激活的Tab名称 */
      activeTab: 'archive'
    }
  },
  methods: {
    /** Tab切换事件处理 */
    handleTabClick() {
      // Tab切换时无需额外操作，各子组件自行管理数据
    }
  }
}
</script>

<style lang="scss" scoped>
.knowledge-body {
  display: flex;
  flex-direction: column;
}

/* Tab 样式覆盖 */
.knowledge-tabs {
  background: #fff;
  border: 1px solid #e0e6f0;
  border-radius: 4px 4px 0 0;
  padding: 0 16px;
  margin-bottom: 0;

  ::v-deep .el-tabs__header {
    margin-bottom: 0;
  }

  ::v-deep .el-tabs__item {
    font-size: 13px;
    color: #666;
    height: 42px;
    line-height: 42px;

    &.is-active {
      color: #8a5fc8;
      font-weight: bold;
    }

    &:hover {
      color: #8a5fc8;
    }
  }

  ::v-deep .el-tabs__active-bar {
    background-color: #8a5fc8;
  }
}

/* Tab内容区 */
.tab-content {
  background: #fff;
  border: 1px solid #e0e6f0;
  border-top: none;
  border-radius: 0 0 4px 4px;
  padding: 16px 20px;
  min-height: 400px;
}
</style>
