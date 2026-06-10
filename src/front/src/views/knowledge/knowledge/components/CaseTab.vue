<template>
  <!-- 案例库Tab：展示优秀标书案例列表，对接后端/knowledge/items?itemType=CASE -->
  <div class="case-tab">
    <!-- 搜索工具栏 -->
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="关键词搜索" size="small" style="width:200px" clearable />
      <el-select v-model="query.industry" placeholder="所属行业" size="small" style="width:130px" clearable>
        <el-option v-for="ind in industryList" :key="ind" :label="ind" :value="ind" />
      </el-select>
      <el-button size="small" @click="handleQuery">查询</el-button>
      <el-button size="small" @click="resetQuery">重置</el-button>
      <div class="sep" />
      <el-select v-model="semanticProjectId" placeholder="语义检索项目" size="small" style="width:200px" clearable>
        <el-option v-for="p in projectOptions" :key="p.value" :label="p.label" :value="p.value" />
      </el-select>
      <el-input v-model="semanticKeyword" placeholder="语义检索关键词" size="small" style="width:180px" clearable />
      <el-button type="primary" size="small" @click="handleSemanticSearch">语义检索</el-button>
    </div>

    <!-- 数据表格，字段名对齐后端BidKnowledgeItem -->
    <el-table v-loading="loading" :data="list" size="small" border style="width:100%">
      <el-table-column type="selection" width="36" />
      <el-table-column prop="title" label="案例名称" min-width="220">
        <template slot-scope="{ row }">
          <el-link type="primary" @click="openDetail(row)">{{ row.title }}</el-link>
        </template>
      </el-table-column>
      <el-table-column prop="industry" label="所属行业" width="120" />
      <el-table-column prop="refCount" label="引用次数" width="90" align="center" />
      <el-table-column prop="createTime" label="入库时间" width="160" />
      <el-table-column label="操作" width="80" fixed="right">
        <template slot-scope="{ row }">
          <el-link type="primary" @click="openDetail(row)">查看</el-link>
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

    <!-- 案例详情弹窗 -->
    <case-detail-dialog :visible.sync="detailVisible" :case-data="selectedCase" />
    <!-- 语义检索结果抽屉（复用 RAG 模块） -->
    <rag-search-drawer :visible.sync="drawerVisible" :results="searchResults" />
  </div>
</template>

<script>
import CaseDetailDialog from './CaseDetailDialog'
import RagSearchDrawer from '../../rag/components/RagSearchDrawer'
import { listKnowledgeItems } from '@/api/knowledge'
import { semanticSearchKnowledge } from '@/api/knowledge/ragApi'
import { getMineList } from '@/api/project'
import { mapSearchResult } from '@/constants/rag'

/** 行业列表常量（对齐后端industry字段） */
const INDUSTRY_LIST = ['政府/公共服务', '医疗卫生', '金融', '制造业', '交通运输', 'IT/科技', '大数据/AI', '建筑工程']

export default {
  name: 'CaseTab',
  components: { CaseDetailDialog, RagSearchDrawer },
  data() {
    return {
      /** 查询参数 */
      query: { keyword: '', industry: '' },
      /** 语义检索关联项目 */
      semanticProjectId: null,
      /** 语义检索关键词 */
      semanticKeyword: '',
      /** 投标项目下拉 */
      projectOptions: [],
      /** 检索抽屉 */
      drawerVisible: false,
      searchResults: [],
      /** 行业列表 */
      industryList: INDUSTRY_LIST,
      /** 案例列表数据 */
      list: [],
      /** 分页总数 */
      total: 0,
      /** 分页参数 */
      pageNum: 1,
      pageSize: 20,
      /** 加载状态 */
      loading: false,
      /** 详情弹窗可见 */
      detailVisible: false,
      /** 选中的案例 */
      selectedCase: null
    }
  },
  created() {
    this.loadData()
    this.loadProjects()
  },
  methods: {
    /** 加载投标项目列表（语义检索需 projectId） */
    loadProjects() {
      getMineList({ pageNum: 1, pageSize: 100 }).then(res => {
        const rows = (res.data && res.data.list) || res.rows || []
        this.projectOptions = rows.map(p => ({
          value: String(p.projectId != null ? p.projectId : p.id),
          label: p.projectName || p.name || '未命名'
        }))
        if (!this.semanticProjectId && this.projectOptions.length) {
          this.semanticProjectId = this.projectOptions[0].value
        }
      })
    },

    /** 案例库语义检索：GET /knowledge/semantic-search */
    handleSemanticSearch() {
      if (!this.semanticKeyword.trim()) {
        this.$message.warning('请输入语义检索关键词')
        return
      }
      if (!this.semanticProjectId) {
        this.$message.warning('请选择关联投标项目')
        return
      }
      semanticSearchKnowledge({
        keyword: this.semanticKeyword.trim(),
        projectId: this.semanticProjectId,
        limit: 5
      }).then(res => {
        this.searchResults = (res.data || []).map(mapSearchResult)
        this.drawerVisible = true
      })
    },
    /** 加载案例数据，调用后端/knowledge/items?itemType=CASE */
    loadData() {
      this.loading = true
      const params = {
        itemType: 'CASE',
        pageNum: this.pageNum,
        pageSize: this.pageSize,
        keyword: this.query.keyword || undefined,
        industry: this.query.industry || undefined
      }
      listKnowledgeItems(params).then(res => {
        this.list = res.data.list || []
        this.total = res.data.total || 0
      }).finally(() => {
        this.loading = false
      })
    },

    /** 查询，重置页码后重新加载 */
    handleQuery() {
      this.pageNum = 1
      this.loadData()
    },

    /** 重置查询条件 */
    resetQuery() {
      this.query = { keyword: '', industry: '' }
      this.pageNum = 1
      this.loadData()
    },

    /** 打开案例详情 */
    openDetail(row) {
      this.selectedCase = row
      this.detailVisible = true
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
