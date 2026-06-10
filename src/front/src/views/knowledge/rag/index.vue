<template>
  <!-- RAG知识库页面：知识库管理 + 知识文件管理 -->
  <page-container title="RAG知识库" accent-color="#8a5fc8" body-class="rag-body">
    <el-tabs v-model="activeTab" class="rag-tabs">
      <el-tab-pane label="知识库管理" name="kb" />
      <el-tab-pane label="知识文件管理" name="file" />
    </el-tabs>

    <div class="tab-content">
      <kb-manage-tab v-show="activeTab === 'kb'" ref="kbManageRef" @goto-file="handleGotoFile" />
      <kb-file-tab v-show="activeTab === 'file'" ref="kbFileRef" />
    </div>
  </page-container>
</template>

<script>
import PageContainer from '../components/PageContainer'
import KbManageTab from './components/KbManageTab'
import KbFileTab from './components/KbFileTab'

export default {
  name: 'RagKnowledgeBase',
  components: { PageContainer, KbManageTab, KbFileTab },
  data() {
    return {
      /** 当前激活 Tab：kb=知识库管理 / file=知识文件管理 */
      activeTab: 'kb'
    }
  },
  methods: {
    /** 从知识库列表跳转至文件管理并选中对应知识库 */
    handleGotoFile(kb) {
      this.activeTab = 'file'
      this.$nextTick(() => {
        if (this.$refs.kbFileRef) {
          this.$refs.kbFileRef.selectKnowledgeBase(kb)
        }
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.rag-body {
  display: flex;
  flex-direction: column;
}

.rag-tabs {
  background: #fff;
  border: 1px solid #e0e6f0;
  border-radius: 4px 4px 0 0;
  padding: 0 16px;

  ::v-deep .el-tabs__header { margin-bottom: 0; }
  ::v-deep .el-tabs__item {
    font-size: 13px;
    color: #666;
    height: 42px;
    line-height: 42px;
    &.is-active { color: #8a5fc8; font-weight: bold; }
    &:hover { color: #8a5fc8; }
  }
  ::v-deep .el-tabs__active-bar { background-color: #8a5fc8; }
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
