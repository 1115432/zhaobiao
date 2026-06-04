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
  </div>
</template>

<script>
import CaseDetailDialog from './CaseDetailDialog'
import { listKnowledgeItems } from '@/api/knowledge'

/** 行业列表常量（对齐后端industry字段） */
const INDUSTRY_LIST = ['政府/公共服务', '医疗卫生', '金融', '制造业', '交通运输', 'IT/科技', '大数据/AI', '建筑工程']

export default {
  name: 'CaseTab',
  components: { CaseDetailDialog },
  data() {
    return {
      /** 查询参数 */
      query: { keyword: '', industry: '' },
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
    /* 页面创建时加载案例数据 */
    this.loadData()
  },
  methods: {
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
.pager { display: flex; align-items: center; justify-content: space-between; padding: 10px 0; font-size: 12px; color: #888; }
</style>
