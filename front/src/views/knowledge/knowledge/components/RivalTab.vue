<template>
  <!-- 竞争对手库Tab：展示竞争对手企业档案列表，对接后端/knowledge/competitors -->
  <div class="rival-tab">
    <!-- 搜索工具栏 -->
    <div class="toolbar">
      <el-button type="primary" size="small" @click="openAdd">＋ 新增档案</el-button>
      <div class="sep" />
      <el-input v-model="query.keyword" placeholder="企业名称" size="small" style="width:160px" clearable />
      <el-select v-model="query.industry" placeholder="所属行业" size="small" style="width:120px" clearable>
        <el-option label="IT/科技" value="IT/科技" />
        <el-option label="大数据/AI" value="大数据/AI" />
        <el-option label="建筑工程" value="建筑工程" />
      </el-select>
      <el-button size="small" @click="handleQuery">查询</el-button>
      <el-button size="small" @click="resetQuery">重置</el-button>
    </div>

    <!-- 数据表格，字段名对齐后端BidCompetitor -->
    <el-table v-loading="loading" :data="list" size="small" border style="width:100%">
      <el-table-column type="selection" width="36" />
      <el-table-column prop="companyName" label="企业名称" min-width="160">
        <template slot-scope="{ row }">
          <el-link type="primary" @click="openDetail(row)">{{ row.companyName }}</el-link>
        </template>
      </el-table-column>
      <el-table-column prop="industry" label="所属行业" width="100" />
      <el-table-column prop="totalBidTimes" label="参标次数" width="90" align="center" />
      <el-table-column prop="totalWinTimes" label="中标次数" width="90" align="center" />
      <el-table-column prop="updateTime" label="最近更新" width="160" />
      <el-table-column label="操作" width="140" fixed="right">
        <template slot-scope="{ row }">
          <el-link type="primary" @click="openDetail(row)">查看</el-link>
          <span style="margin:0 4px;color:#ddd">|</span>
          <el-link type="primary" @click="openEdit(row)">编辑</el-link>
          <span style="margin:0 4px;color:#ddd">|</span>
          <el-link type="danger" @click="handleDelete(row)">删除</el-link>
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

    <!-- 竞争对手详情弹窗 -->
    <rival-detail-dialog :visible.sync="detailVisible" :rival="selectedRival" @edit="openEdit" />
    <!-- 新增/编辑竞争对手弹窗 -->
    <rival-edit-dialog :visible.sync="editVisible" :rival="editRival" @submit="handleEditSubmit" />
  </div>
</template>

<script>
import RivalDetailDialog from './RivalDetailDialog'
import RivalEditDialog from './RivalEditDialog'
import { listCompetitors, createCompetitor, updateCompetitor, deleteCompetitor } from '@/api/knowledge'

export default {
  name: 'RivalTab',
  components: { RivalDetailDialog, RivalEditDialog },
  data() {
    return {
      /** 查询参数（keyword对应后端keyword，industry对应后端industry） */
      query: { keyword: '', industry: '' },
      /** 竞争对手列表 */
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
      /** 选中的对手 */
      selectedRival: null,
      /** 编辑弹窗可见 */
      editVisible: false,
      /** 编辑的对手数据 */
      editRival: null
    }
  },
  created() {
    /* 页面创建时加载竞争对手列表 */
    this.loadData()
  },
  methods: {
    /** 加载竞争对手列表，调用后端GET /knowledge/competitors */
    loadData() {
      this.loading = true
      const params = {
        pageNum: this.pageNum,
        pageSize: this.pageSize,
        keyword: this.query.keyword || undefined,
        industry: this.query.industry || undefined
      }
      listCompetitors(params).then(res => {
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

    /** 打开详情弹窗 */
    openDetail(row) {
      this.selectedRival = row
      this.detailVisible = true
    },

    /** 打开新增弹窗 */
    openAdd() {
      this.editRival = null
      this.editVisible = true
    },

    /** 打开编辑弹窗 */
    openEdit(row) {
      this.editRival = { ...row }
      this.detailVisible = false
      this.editVisible = true
    },

    /** 删除确认，调用后端DELETE /knowledge/competitors/{id} */
    handleDelete(row) {
      this.$confirm(`确认删除竞争对手【${row.companyName}】？此操作不可恢复。`, '提示', { type: 'warning' }).then(() => {
        deleteCompetitor(row.id).then(() => {
          this.$message.success('档案已删除')
          this.loadData()
        }).catch(() => {
          this.$message.error('删除失败，请稍后重试')
        })
      }).catch(() => {})
    },

    /** 编辑提交回调，区分新增和编辑调用不同API */
    handleEditSubmit(form) {
      if (this.editRival && this.editRival.id) {
        /* 编辑：调用PUT /knowledge/competitors/{id} */
        updateCompetitor(this.editRival.id, form).then(() => {
          this.$message.success('档案已保存')
          this.loadData()
        })
      } else {
        /* 新增：调用POST /knowledge/competitors */
        createCompetitor(form).then(() => {
          this.$message.success('档案已创建')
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
