<template>
  <!-- 历史成本库Tab：展示已归档项目的历史成本数据 -->
  <div class="history-cost-tab">
    <!-- 搜索工具栏 -->
    <div class="toolbar">
      <el-input v-model="query.name" placeholder="项目名称" size="small" style="width:180px" clearable />
      <el-select v-model="query.industry" placeholder="所属行业" size="small" style="width:120px" clearable>
        <el-option label="政府/公共服务" value="政府/公共服务" />
        <el-option label="医疗卫生" value="医疗卫生" />
        <el-option label="制造业" value="制造业" />
        <el-option label="金融" value="金融" />
      </el-select>
      <el-button size="small" @click="handleQuery">查询</el-button>
      <el-button size="small" @click="resetQuery">重置</el-button>
    </div>

    <!-- 数据表格 -->
    <el-table :data="filteredList" size="small" border style="width:100%">
      <el-table-column type="selection" width="36" />
      <el-table-column prop="name" label="项目名称" min-width="220">
        <template slot-scope="{ row }">
          <el-link type="primary" @click="openDetail(row)">{{ row.name }}</el-link>
        </template>
      </el-table-column>
      <el-table-column prop="industry" label="所属行业" width="120" />
      <el-table-column prop="totalCost" label="总成本(万)" width="110" align="right" />
      <el-table-column prop="archiveDate" label="归档时间" width="110" />
      <el-table-column label="操作" width="80" fixed="right">
        <template slot-scope="{ row }">
          <el-link type="primary" @click="openDetail(row)">详情</el-link>
        </template>
      </el-table-column>
    </el-table>

    <div class="pager"><span>共 {{ filteredList.length }} 条记录</span></div>

    <!-- 历史成本详情弹窗 -->
    <history-cost-detail-dialog :visible.sync="detailVisible" :cost-data="selectedCost" />
  </div>
</template>

<script>
import HistoryCostDetailDialog from './HistoryCostDetailDialog'

/** 成本分析模块暂无后端Controller，以下为本地mock常量，待后续对接 */
const mockHistoryCosts = [
  { id: 1, name: '智慧政务一体化平台', industry: '政府/公共服务', totalCost: 468, archiveDate: '2024-06-15', items: [
    { name: '项目管理', unit: '项', qty: 1, price: 72 },
    { name: '软件开发', unit: '人月', qty: 10, price: 3.2 },
    { name: '硬件采购', unit: '批', qty: 1, price: 110 },
    { name: '系统集成', unit: '项', qty: 1, price: 38 },
    { name: '运维服务', unit: '年', qty: 3, price: 25 }
  ]},
  { id: 2, name: '医保智能审核系统', industry: '医疗卫生', totalCost: 320, archiveDate: '2024-03-20', items: [
    { name: '项目管理', unit: '项', qty: 1, price: 55 },
    { name: '软件开发', unit: '人月', qty: 8, price: 3.0 },
    { name: '硬件采购', unit: '批', qty: 1, price: 85 },
    { name: '运维服务', unit: '年', qty: 2, price: 22 }
  ]},
  { id: 3, name: '工业物联网监控平台', industry: '制造业', totalCost: 510, archiveDate: '2024-01-10', items: [
    { name: '项目管理', unit: '项', qty: 1, price: 90 },
    { name: '软件开发', unit: '人月', qty: 14, price: 3.6 },
    { name: '硬件采购', unit: '批', qty: 1, price: 135 },
    { name: '系统集成', unit: '项', qty: 1, price: 52 },
    { name: '运维服务', unit: '年', qty: 3, price: 30 }
  ]},
  { id: 4, name: '金融风控大数据平台', industry: '金融', totalCost: 385, archiveDate: '2023-11-25', items: [
    { name: '项目管理', unit: '项', qty: 1, price: 65 },
    { name: '软件开发', unit: '人月', qty: 11, price: 3.4 },
    { name: '硬件采购', unit: '批', qty: 1, price: 98 },
    { name: '运维服务', unit: '年', qty: 2, price: 28 }
  ]}
]

export default {
  name: 'HistoryCostTab',
  components: { HistoryCostDetailDialog },
  data() {
    return {
      /** 查询参数 */
      query: { keyword: '', industry: '' },
      /** 历史成本列表数据（暂用本地mock） */
      list: [],
      /** 详情弹窗可见 */
      detailVisible: false,
      /** 选中的成本数据 */
      selectedCost: null
    }
  },
  computed: {
    /** 根据查询条件过滤列表 */
    filteredList() {
      return this.list.filter(item => {
        if (this.query.keyword && !item.name.includes(this.query.keyword)) return false
        if (this.query.industry && item.industry !== this.query.industry) return false
        return true
      })
    }
  },
  created() {
    /* 页面创建时加载历史成本数据 */
    this.loadData()
  },
  methods: {
    /** 加载历史成本数据（暂用本地mock，待后端开发后对接） */
    loadData() { this.list = [...mockHistoryCosts] },
    /** 查询 */
    handleQuery() {},
    /** 重置查询条件 */
    resetQuery() { this.query = { keyword: '', industry: '' } },
    /** 打开详情弹窗 */
    openDetail(row) { this.selectedCost = row; this.detailVisible = true }
  }
}
</script>

<style lang="scss" scoped>
.toolbar { display: flex; align-items: center; gap: 8px; margin-bottom: 12px; flex-wrap: wrap; }
.pager { display: flex; align-items: center; justify-content: space-between; padding: 10px 0; font-size: 12px; color: #888; }
</style>
