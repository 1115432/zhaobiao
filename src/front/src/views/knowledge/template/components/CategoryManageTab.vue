<template>
  <!-- 分类管理Tab：管理模板分类，对接后端/knowledge/template/categories -->
  <div class="category-manage-tab">
    <!-- 工具栏 -->
    <div class="toolbar">
      <el-button type="primary" size="small" @click="openAdd">＋ 新增分类</el-button>
    </div>

    <!-- 数据表格，字段名对齐后端BidTemplateCategory -->
    <el-table v-loading="loading" :data="list" size="small" border style="width:100%">
      <el-table-column prop="categoryName" label="分类名称" min-width="160" />
      <el-table-column prop="industry" label="关联行业" width="130" />
      <el-table-column prop="templateCount" label="模板数量" width="90" align="center" />
      <el-table-column prop="createTime" label="创建时间" width="160" />
      <el-table-column prop="description" label="分类说明" min-width="240" />
      <el-table-column label="操作" width="120" fixed="right">
        <template slot-scope="{ row }">
          <el-link type="primary" @click="openEdit(row)">编辑</el-link>
          <span style="margin:0 4px;color:#ddd">|</span>
          <el-link type="danger" @click="handleDelete(row)">删除</el-link>
        </template>
      </el-table-column>
    </el-table>

    <!-- 新增/编辑分类弹窗 -->
    <category-edit-dialog :visible.sync="editVisible" :category="editCategory" @submit="handleEditSubmit" />
  </div>
</template>

<script>
import CategoryEditDialog from './CategoryEditDialog'
import { listCategories, createCategory, updateCategory, deleteCategory } from '@/api/knowledge'

export default {
  name: 'CategoryManageTab',
  components: { CategoryEditDialog },
  data() {
    return {
      /** 分类列表数据 */
      list: [],
      /** 加载状态 */
      loading: false,
      /** 编辑弹窗可见 */
      editVisible: false,
      /** 编辑的分类数据 */
      editCategory: null
    }
  },
  created() {
    /* 页面创建时加载分类列表 */
    this.loadData()
  },
  methods: {
    /** 加载分类列表，调用后端GET /knowledge/template/categories */
    loadData() {
      this.loading = true
      listCategories().then(res => {
        this.list = res.data || []
      }).finally(() => {
        this.loading = false
      })
    },

    /** 打开新增弹窗 */
    openAdd() { this.editCategory = null; this.editVisible = true },

    /** 打开编辑弹窗 */
    openEdit(row) { this.editCategory = { ...row }; this.editVisible = true },

    /** 删除分类，调用后端DELETE /knowledge/template/categories/{id} */
    handleDelete(row) {
      if (row.templateCount > 0) { this.$message.warning('该分类下存在模板，无法删除'); return }
      this.$confirm(`确认删除分类【${row.categoryName}】？`, '提示', { type: 'warning' }).then(() => {
        deleteCategory(row.id).then(() => {
          this.$message.success('分类已删除')
          this.loadData()
        })
      }).catch(() => {})
    },

    /** 编辑提交回调，区分新增和编辑调用不同API */
    handleEditSubmit(form) {
      if (this.editCategory && this.editCategory.id) {
        /* 编辑：调用PUT /knowledge/template/categories/{id} */
        updateCategory(this.editCategory.id, form).then(() => {
          this.$message.success('分类已保存')
          this.loadData()
        })
      } else {
        /* 新增：调用POST /knowledge/template/categories */
        createCategory(form).then(() => {
          this.$message.success('分类已创建')
          this.loadData()
        })
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.toolbar { display: flex; align-items: center; gap: 8px; margin-bottom: 12px; }
</style>
