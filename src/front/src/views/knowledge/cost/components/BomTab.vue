<template>
  <!-- 工程量清单Tab：可编辑表格，含超限预警和汇总卡片 -->
  <div class="bom-tab">
    <!-- 汇总卡片行 -->
    <el-row :gutter="12" class="summary-row">
      <el-col :span="6">
        <div class="summary-card">
          <div class="sc-label">总报价</div>
          <div class="sc-value" :class="{ 'over-limit': totalCost > budgetLimit }">{{ totalCost.toFixed(1) }} 万</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="summary-card">
          <div class="sc-label">预算限额</div>
          <div class="sc-value">{{ budgetLimit }} 万</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="summary-card">
          <div class="sc-label">差额</div>
          <div class="sc-value" :class="{ 'over-limit': diff < 0 }">{{ diff.toFixed(1) }} 万</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="summary-card">
          <div class="sc-label">超限条目</div>
          <div class="sc-value" :class="{ 'over-limit': overLimitCount > 0 }">{{ overLimitCount }} 项</div>
        </div>
      </el-col>
    </el-row>

    <!-- 超限预警条 -->
    <div v-if="overLimitCount > 0" class="warn-bar">
      <i class="el-icon-warning" />
      <span>当前有 <strong>{{ overLimitCount }}</strong> 项超过单项限额，总报价{{ totalCost > budgetLimit ? '已超出预算' : '未超出预算' }}，请及时调整。</span>
    </div>

    <!-- 工具栏 -->
    <div class="toolbar">
      <el-button type="primary" size="small" @click="handleAdd">＋ 新增条目</el-button>
      <el-button size="small" @click="handleExport">导出清单</el-button>
      <div class="sep" />
      <el-select v-model="projectName" placeholder="关联项目" size="small" style="width:220px">
        <el-option v-for="p in projectOptions" :key="p" :label="p" :value="p" />
      </el-select>
    </div>

    <!-- 可编辑表格 -->
    <el-table :data="list" size="small" border style="width:100%" :row-class-name="rowClassName">
      <el-table-column type="index" label="序号" width="50" />
      <el-table-column prop="name" label="项目名称" min-width="160">
        <template slot-scope="{ row }">
          <el-input v-if="row.editing" v-model="row.name" size="mini" />
          <span v-else>{{ row.name }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="unit" label="单位" width="70">
        <template slot-scope="{ row }">
          <el-input v-if="row.editing" v-model="row.unit" size="mini" style="width:60px" />
          <span v-else>{{ row.unit }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="qty" label="数量" width="80">
        <template slot-scope="{ row }">
          <el-input v-if="row.editing" v-model.number="row.qty" size="mini" type="number" />
          <span v-else>{{ row.qty }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="price" label="单价(万)" width="100">
        <template slot-scope="{ row }">
          <el-input v-if="row.editing" v-model.number="row.price" size="mini" type="number" />
          <span v-else :class="{ 'over-limit-text': row.price > row.limit }">{{ row.price }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="limit" label="限额(万)" width="100" />
      <el-table-column label="小计(万)" width="100">
        <template slot-scope="{ row }">
          <span>{{ (row.qty * row.price).toFixed(1) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="80" align="center">
        <template slot-scope="{ row }">
          <el-tag v-if="row.price > row.limit" type="danger" size="mini">超限</el-tag>
          <el-tag v-else type="success" size="mini">正常</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120" fixed="right">
        <template slot-scope="{ row }">
          <template v-if="row.editing">
            <el-link type="success" @click="handleSave(row)">保存</el-link>
            <span style="margin:0 4px;color:#ddd">|</span>
            <el-link @click="handleCancel(row)">取消</el-link>
          </template>
          <template v-else>
            <el-link type="primary" @click="handleEdit(row)">编辑</el-link>
            <span style="margin:0 4px;color:#ddd">|</span>
            <el-link type="danger" @click="handleDelete(row)">删除</el-link>
          </template>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script>
/** 成本分析模块暂无后端Controller，以下为本地mock常量，待后续对接 */
const BUDGET_LIMIT = 500
const mockProjectOptions = ['智慧城市综合管理平台', '医保基金监管系统', '政务大数据中心', 'AI辅助诊疗平台']
const mockBomItems = [
  { id: 1, name: '项目管理与实施', unit: '项', qty: 1, price: 85, limit: 80 },
  { id: 2, name: '软件开发', unit: '人月', qty: 12, price: 3.5, limit: 3.8 },
  { id: 3, name: '硬件采购', unit: '批', qty: 1, price: 120, limit: 150 },
  { id: 4, name: '系统集成', unit: '项', qty: 1, price: 45, limit: 50 },
  { id: 5, name: '运维服务', unit: '年', qty: 3, price: 28, limit: 30 },
  { id: 6, name: '培训', unit: '次', qty: 2, price: 8, limit: 10 }
]

export default {
  name: 'BomTab',
  data() {
    return {
      /** 工程量清单数据（暂用本地mock，待后端开发后对接） */
      list: [],
      /** 预算限额（万元） */
      budgetLimit: BUDGET_LIMIT,
      /** 关联项目名称 */
      projectName: '',
      /** 项目选项列表 */
      projectOptions: mockProjectOptions
    }
  },
  computed: {
    /** 总报价 */
    totalCost() { return this.list.reduce((sum, r) => sum + r.qty * r.price, 0) },
    /** 差额 */
    diff() { return this.budgetLimit - this.totalCost },
    /** 超限条目数 */
    overLimitCount() { return this.list.filter(r => r.price > r.limit).length }
  },
  created() {
    /* 页面创建时加载工程量清单数据 */
    this.loadData()
  },
  methods: {
    /** 加载工程量清单数据（暂用本地mock，待后端/knowledge/cost/bom/list对接） */
    loadData() {
      this.list = mockBomItems.map(item => ({ ...item, editing: false, _original: null }))
    },
    /** 行样式：超限行高亮显示 */
    rowClassName({ row }) { return row.price > row.limit ? 'over-limit-row' : '' },
    /** 新增条目（暂用本地操作，待后端POST /knowledge/cost/bom对接） */
    handleAdd() {
      this.list.push({ id: Date.now(), name: '', unit: '项', qty: 1, price: 0, limit: 999, editing: true, _original: null })
    },
    /** 编辑行：保存原始值用于取消恢复 */
    handleEdit(row) { row._original = { name: row.name, unit: row.unit, qty: row.qty, price: row.price }; this.$set(row, 'editing', true) },
    /** 保存行（暂用本地操作，待后端PUT /knowledge/cost/bom/{id}对接） */
    handleSave(row) { row.editing = false; row._original = null; this.$message.success('条目已保存') },
    /** 取消编辑：恢复原始值或移除新增空行 */
    handleCancel(row) {
      if (row._original) { Object.assign(row, row._original); row._original = null }
      else if (!row.name) { this.list = this.list.filter(r => r.id !== row.id) }
      row.editing = false
    },
    /** 删除行（暂用本地操作，待后端DELETE /knowledge/cost/bom/{id}对接） */
    handleDelete(row) {
      this.$confirm('确认删除该条目？', '提示', { type: 'warning' }).then(() => {
        this.list = this.list.filter(r => r.id !== row.id)
        this.$message.success('条目已删除')
      }).catch(() => {})
    },
    /** 导出清单为Excel/PDF */
    handleExport() { this.$message.info('正在导出工程量清单...') }
  }
}
</script>

<style lang="scss" scoped>
/* 汇总卡片行 */
.summary-row { margin-bottom: 14px; }

.summary-card {
  background: #fff;
  border: 1px solid #e0e6f0;
  border-radius: 4px;
  padding: 10px 14px;
  text-align: center;

  .sc-label { font-size: 12px; color: #999; margin-bottom: 4px; }
  .sc-value { font-size: 18px; font-weight: bold; color: #1c3a6e; &.over-limit { color: #f56c6c; } }
}

/* 超限预警条 */
.warn-bar {
  display: flex; align-items: center; gap: 8px;
  padding: 8px 14px; background: #fff0f0; border: 1px solid #fde2e2;
  border-radius: 3px; font-size: 12px; color: #92400e; margin-bottom: 10px;
  i { font-size: 16px; color: #f56c6c; }
}

.toolbar { display: flex; align-items: center; gap: 8px; margin-bottom: 12px; flex-wrap: wrap; }
.sep { width: 1px; height: 20px; background: #e0e6f0; margin: 0 4px; }

/* 超限文字 */
.over-limit-text { color: #f56c6c; font-weight: bold; }
</style>

<style lang="scss">
/* 超限行样式（非scoped） */
.over-limit-row { background: #fff5f5 !important; }
</style>
