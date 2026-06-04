<template>
  <!-- 历史项目档案Tab：展示已归档的招投标项目列表 -->
  <div class="archive-tab">
    <!-- 搜索工具栏 -->
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="项目名称/关键词" size="small" style="width:160px" clearable />
      <el-select v-model="query.status" placeholder="归档状态" size="small" style="width:120px" clearable>
        <el-option v-for="s in statusOptions" :key="s" :label="getStatusLabel(s)" :value="s" />
      </el-select>
      <el-date-picker v-model="query.startDate" type="date" value-format="yyyy-MM-dd" placeholder="开始日期" size="small" style="width:140px" />
      <el-date-picker v-model="query.endDate" type="date" value-format="yyyy-MM-dd" placeholder="结束日期" size="small" style="width:140px" />
      <el-button size="small" @click="handleQuery">查询</el-button>
      <el-button size="small" @click="resetQuery">重置</el-button>
    </div>

    <!-- 数据表格，字段名对齐后端BidKnowledgeItem -->
    <el-table v-loading="loading" :data="list" size="small" border style="width:100%">
      <el-table-column type="selection" width="36" />
      <el-table-column prop="title" label="项目名称" min-width="200">
        <template slot-scope="{ row }">
          <el-link type="primary" @click="openDetail(row)">{{ row.title }}</el-link>
        </template>
      </el-table-column>
      <el-table-column prop="industry" label="所属行业" width="120" />
      <el-table-column prop="status" label="归档状态" width="90" align="center">
        <template slot-scope="{ row }">
          <el-tag :type="statusTagMap[row.status]" size="mini">{{ getStatusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="refCount" label="引用次数" width="90" align="center" />
      <el-table-column prop="createTime" label="归档时间" width="160" />
      <el-table-column label="操作" width="120" fixed="right">
        <template slot-scope="{ row }">
          <el-link type="primary" @click="openDetail(row)">查看</el-link>
          <template v-if="row.status === 'APPROVED'">
            <span style="margin:0 4px;color:#ddd">|</span>
            <el-link type="primary" @click="openCaseEntry(row)">入案例库</el-link>
          </template>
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

    <!-- 档案详情弹窗 -->
    <archive-detail-dialog :visible.sync="detailVisible" :archive="selectedArchive" @to-case="openCaseEntry" />

    <!-- 入案例库弹窗 -->
    <case-entry-dialog :visible.sync="caseEntryVisible" :archive="caseEntryArchive" @submit="handleCaseSubmit" />
  </div>
</template>

<script>
import ArchiveDetailDialog from './ArchiveDetailDialog'
import CaseEntryDialog from './CaseEntryDialog'
import { listKnowledgeItems, createKnowledgeItem } from '@/api/knowledge'

export default {
  name: 'ArchiveTab',
  components: { ArchiveDetailDialog, CaseEntryDialog },
  data() {
    return {
      /** 查询参数（keyword对应后端keyword，status对应后端status） */
      query: { keyword: '', status: '', startDate: '', endDate: '' },
      /** 归档状态选项（对齐后端ARCHIVE条目的status枚举） */
      statusOptions: ['APPROVED', 'REJECTED', 'IN_REVIEW', 'DISABLED'],
      /** 状态中文映射 */
      statusLabelMap: { APPROVED: '中标', REJECTED: '未中标', IN_REVIEW: '审核中', DISABLED: '已停用' },
      /** 状态Tag映射 */
      statusTagMap: { APPROVED: 'success', REJECTED: 'danger', IN_REVIEW: 'warning', DISABLED: 'info' },
      /** 档案列表数据 */
      list: [],
      /** 分页总数 */
      total: 0,
      /** 分页参数 */
      pageNum: 1,
      pageSize: 20,
      /** 加载状态 */
      loading: false,
      /** 档案详情弹窗可见 */
      detailVisible: false,
      /** 选中的档案 */
      selectedArchive: null,
      /** 入案例库弹窗可见 */
      caseEntryVisible: false,
      /** 入案例库的档案 */
      caseEntryArchive: null
    }
  },
  created() {
    /* 页面创建时加载档案列表 */
    this.loadData()
  },
  methods: {
    /** 加载档案列表数据，调用后端/knowledge/items?itemType=ARCHIVE */
    loadData() {
      this.loading = true
      const params = {
        itemType: 'ARCHIVE',
        pageNum: this.pageNum,
        pageSize: this.pageSize,
        keyword: this.query.keyword || undefined,
        status: this.query.status || undefined,
        startDate: this.query.startDate || undefined,
        endDate: this.query.endDate || undefined
      }
      listKnowledgeItems(params).then(res => {
        /* 后端返回 {list, total} 结构 */
        this.list = res.data.list || []
        this.total = res.data.total || 0
      }).finally(() => {
        this.loading = false
      })
    },

    /** 查询按钮，重置页码后重新加载 */
    handleQuery() {
      this.pageNum = 1
      this.loadData()
    },

    /** 重置查询条件 */
    resetQuery() {
      this.query = { keyword: '', status: '', startDate: '', endDate: '' }
      this.pageNum = 1
      this.loadData()
    },

    /** 打开档案详情弹窗 */
    openDetail(row) {
      this.selectedArchive = row
      this.detailVisible = true
    },

    /** 打开入案例库弹窗 */
    openCaseEntry(row) {
      this.caseEntryArchive = row
      this.caseEntryVisible = true
    },

    /** 入案例库提交回调，调用后端POST /knowledge/items创建CASE类型条目 */
    handleCaseSubmit(form) {
      const data = {
        itemType: 'CASE',
        title: form.title || form.name,
        industry: form.industry,
        projectId: this.caseEntryArchive.projectId || this.caseEntryArchive.sourceId,
        highlight: form.highlight
      }
      createKnowledgeItem(data).then(() => {
        this.$message.success('案例已成功入库')
        this.loadData()
      })
    },

    /** 分页页码变更 */
    handlePageChange(val) {
      this.pageNum = val
      this.loadData()
    },

    /** 获取状态中文标签 */
    getStatusLabel(statusCode) {
      return this.statusLabelMap[statusCode] || statusCode
    }
  }
}
</script>

<style lang="scss" scoped>
/* 工具栏 */
.toolbar {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
  flex-wrap: wrap;
}

/* 分页 */
.pager {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 0;
  font-size: 12px;
  color: #888;
}
</style>
