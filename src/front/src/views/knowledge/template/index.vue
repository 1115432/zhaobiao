<template>
  <!-- 模板库页面：包含模板管理和分类管理两个Tab -->
  <page-container title="模板库" accent-color="#e6a23c" body-class="template-body">
    <!-- Tab 导航 -->
    <el-tabs v-model="activeTab" class="template-tabs">
      <el-tab-pane label="模板管理" name="template" />
      <el-tab-pane label="分类管理" name="category" />
    </el-tabs>

    <!-- Tab 内容区 -->
    <div class="tab-content">
      <template-manage-tab v-show="activeTab === 'template'" ref="templateRef" />
      <category-manage-tab v-show="activeTab === 'category'" ref="categoryRef" />
    </div>
  </page-container>
</template>

<script>
import PageContainer from '../components/PageContainer'
import TemplateManageTab from './components/TemplateManageTab'
import CategoryManageTab from './components/CategoryManageTab'

export default {
  name: 'TemplateLibrary',
  components: { PageContainer, TemplateManageTab, CategoryManageTab },
  data() {
    return {
      /** 当前激活的Tab */
      activeTab: 'template'
    }
  }
}
</script>

<style lang="scss" scoped>
.template-body {
  display: flex;
  flex-direction: column;
}

.template-tabs {
  background: #fff;
  border: 1px solid #e0e6f0;
  border-radius: 4px 4px 0 0;
  padding: 0 16px;

  ::v-deep .el-tabs__header { margin-bottom: 0; }
  ::v-deep .el-tabs__item {
    font-size: 13px; color: #666; height: 42px; line-height: 42px;
    &.is-active { color: #e6a23c; font-weight: bold; }
    &:hover { color: #e6a23c; }
  }
  ::v-deep .el-tabs__active-bar { background-color: #e6a23c; }
}

.tab-content {
  background: #fff;
  border: 1px solid #e0e6f0;
  border-top: none;
  border-radius: 0 0 4px 4px;
  padding: 16px 20px;
  min-height: 400px;
}
</style>
