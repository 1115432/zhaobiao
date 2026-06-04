<template>
  <!-- 模板管理Tab：展示投标模板列表，对接后端/knowledge/template -->
  <div class="template-manage-tab">
    <!-- 搜索工具栏 -->
    <div class="toolbar">
      <el-button type="primary" size="small" @click="openAdd">＋ 新增模板</el-button>
      <div class="sep" />
      <el-input v-model="query.keyword" placeholder="模板名称" size="small" style="width:160px" clearable />
      <el-select v-model="query.categoryId" placeholder="模板分类" size="small" style="width:130px" clearable>
        <el-option v-for="c in categoryList" :key="c.id" :label="c.categoryName" :value="c.id" />
      </el-select>
      <el-select v-model="query.templateType" placeholder="模板类型" size="small" style="width:110px" clearable>
        <el-option v-for="t in templateTypes" :key="t" :label="t" :value="t" />
      </el-select>
      <el-select v-model="query.status" placeholder="状态" size="small" style="width:90px" clearable>
        <el-option label="启用" value="ACTIVE" />
        <el-option label="停用" value="DISABLED" />
      </el-select>
      <el-button size="small" @click="handleQuery">查询</el-button>
      <el-button size="small" @click="resetQuery">重置</el-button>
    </div>

    <!-- 数据表格，字段名对齐后端BidTemplate -->
    <el-table v-loading="loading" :data="list" size="small" border style="width:100%">
      <el-table-column type="selection" width="36" />
      <el-table-column prop="templateName" label="模板名称" min-width="220">
        <template slot-scope="{ row }">
          <el-link type="primary" @click="openDetail(row)">{{ row.templateName }}</el-link>
        </template>
      </el-table-column>
      <el-table-column prop="categoryName" label="模板分类" width="130" />
      <el-table-column prop="templateType" label="类型" width="90" align="center">
        <template slot-scope="{ row }">
          <el-tag :type="templateTypeTag[row.templateType]" size="mini">{{ row.templateType }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="80" align="center">
        <template slot-scope="{ row }">
          <el-tag :type="statusTagMap[row.status]" size="mini">{{ statusLabelMap[row.status] || row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createBy" label="创建人" width="80" />
      <el-table-column prop="updateTime" label="更新时间" width="160" />
      <el-table-column label="操作" width="180" fixed="right">
        <template slot-scope="{ row }">
          <el-link type="primary" @click="openDetail(row)">查看</el-link>
          <span style="margin:0 4px;color:#ddd">|</span>
          <el-link type="primary" @click="openEdit(row)">编辑</el-link>
          <span style="margin:0 4px;color:#ddd">|</span>
          <el-link type="primary" @click="handleReference(row)">引用</el-link>
          <span style="margin:0 4px;color:#ddd">|</span>
          <el-link type="primary" @click="handleDownload(row)">下载</el-link>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页组件 -->
    <div class="pager">
      <el-pagination
        background
        layout="total, prev, pager, next"
        :total="total"
        :page-size="pageSize"
        :current-page.sync="pageNum"
        @current-change="handlePageChange"
      />
    </div>

    <!-- 新增/编辑模板弹窗 -->
    <template-edit-dialog :visible.sync="editVisible" :template-data="editTemplate" :category-list="categoryList" @submit="handleEditSubmit" />
    <!-- 模板详情弹窗 -->
    <template-detail-dialog :visible.sync="detailVisible" :template-data="selectedTemplate" @edit="openEdit" @reference="handleReference" />
  </div>
</template>

<script>
import TemplateEditDialog from './TemplateEditDialog'
import TemplateDetailDialog from './TemplateDetailDialog'
import { listTemplates, createTemplate, updateTemplate, referenceTemplate, listCategories } from '@/api/knowledge'

/** 模板类型列表（对齐后端templateType字段） */
const TEMPLATE_TYPES = ['STANDARD', 'CASE']

export default {
  name: 'TemplateManageTab',
  components: { TemplateEditDialog, TemplateDetailDialog },
  data() {
    return {
      /** 查询参数（keyword对应后端keyword，categoryId对应后端categoryId） */
      query: { keyword: '', categoryId: '', templateType: '', status: '' },
      /** 模板类型列表 */
      templateTypes: TEMPLATE_TYPES,
      /** 模板类型Tag颜色映射 */
      templateTypeTag: { 'STANDARD': '', 'CASE': 'warning' },
      /** 状态中文映射 */
      statusLabelMap: { ACTIVE: '启用', DISABLED: '停用' },
      /** 状态Tag颜色映射 */
      statusTagMap: { ACTIVE: 'success', DISABLED: 'info' },
      /** 模板列表数据 */
      list: [],
      /** 分类列表 */
      categoryList: [],
      /** 分页总数 */
      total: 0,
      /** 分页参数 */
      pageNum: 1,
      pageSize: 20,
      /** 加载状态 */
      loading: false,
      /** 编辑弹窗可见 */
      editVisible: false,
      /** 编辑的模板数据 */
      editTemplate: null,
      /** 详情弹窗可见 */
      detailVisible: false,
      /** 选中的模板 */
      selectedTemplate: null
    }
  },
  created() {
    /* 页面创建时加载模板和分类数据 */
    this.loadData()
    this.loadCategories()
  },
  methods: {
    /** 加载模板列表，调用后端GET /knowledge/template/list */
    loadData() {
      this.loading = true
      const params = {
        pageNum: this.pageNum,
        pageSize: this.pageSize,
        keyword: this.query.keyword || undefined,
        categoryId: this.query.categoryId || undefined,
        templateType: this.query.templateType || undefined,
        status: this.query.status || undefined
      }
      listTemplates(params).then(res => {
        this.list = res.data.list || []
        this.total = res.data.total || 0
      }).finally(() => {
        this.loading = false
      })
    },

    /** 加载分类列表，调用后端GET /knowledge/template/categories */
    loadCategories() {
      listCategories().then(res => {
        this.categoryList = res.data || []
      })
    },

    /** 查询，重置页码后重新加载 */
    handleQuery() {
      this.pageNum = 1
      this.loadData()
    },

    /** 重置查询条件 */
    resetQuery() {
      this.query = { keyword: '', categoryId: '', templateType: '', status: '' }
      this.pageNum = 1
      this.loadData()
    },

    /** 打开新增弹窗 */
    openAdd() { this.editTemplate = null; this.editVisible = true },

    /** 打开编辑弹窗 */
    openEdit(row) {
      this.editTemplate = row ? { ...row } : null
      this.detailVisible = false
      this.editVisible = true
    },

    /** 打开详情弹窗 */
    openDetail(row) { this.selectedTemplate = row; this.detailVisible = true },

    /** 引用模板，调用后端POST /knowledge/template/{id}/reference */
    handleReference(row) {
      this.$prompt('请输入副本名称', '引用模板', {
        confirmButtonText: '确认引用',
        inputPlaceholder: '副本名称',
        inputValue: row.templateName + ' - 副本'
      }).then(({ value }) => {
        const data = { projectId: this.$route.query.projectId || '', copyName: value }
        referenceTemplate(row.id, data).then(() => {
          this.$message.success('模板已引用，副本已生成')
        })
      }).catch(() => {})
    },

    /** 下载模板文件 */
    handleDownload(row) { this.$message.info(`正在下载：${row.fileName || '模板文件'}`) },

    /** 编辑提交回调，区分新增和编辑调用不同API */
    handleEditSubmit(form) {
      if (this.editTemplate && this.editTemplate.id) {
        /* 编辑：调用PUT /knowledge/template/{id} */
        updateTemplate(this.editTemplate.id, form).then(() => {
          this.$message.success('模板已保存')
          this.loadData()
        })
      } else {
        /* 新增：调用POST /knowledge/template */
        createTemplate(form).then(() => {
          this.$message.success('模板已创建')
          this.loadData()
        })
      }
    },

    /** 分页页码变更 */
    handlePageChange(val) {
      this.pageNum = val
      this.loadData()
    }
  }
}
</script>

<style lang="scss" scoped>
.toolbar { display: flex; align-items: center; gap: 8px; margin-bottom: 12px; flex-wrap: wrap; }
.sep { width: 1px; height: 20px; background: #e0e6f0; margin: 0 4px; }
.pager { display: flex; align-items: center; justify-content: space-between; padding: 10px 0; font-size: 12px; color: #888; }
</style>
