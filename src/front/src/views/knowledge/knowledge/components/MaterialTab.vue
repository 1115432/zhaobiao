<template>
  <!-- 素材库Tab：展示企业常用投标素材，含到期预警，对接后端/knowledge/items?itemType=MATERIAL -->
  <div class="material-tab">
    <!-- 到期预警提示 -->
    <div v-if="warningCount > 0" class="warn-bar">
      <i class="el-icon-warning" />
      <span>当前有 <strong>{{ warningCount }}</strong> 个证书类素材即将到期，请及时更新。</span>
    </div>

    <!-- 搜索工具栏 -->
    <div class="toolbar">
      <el-button type="primary" size="small" @click="openAdd">＋ 新增素材</el-button>
      <div class="sep" />
      <el-input v-model="query.keyword" placeholder="素材名称" size="small" style="width:160px" clearable />
      <el-select v-model="query.materialType" placeholder="素材类型" size="small" style="width:120px" clearable>
        <el-option v-for="t in materialTypes" :key="t" :label="t" :value="t" />
      </el-select>
      <el-select v-model="query.status" placeholder="有效期状态" size="small" style="width:120px" clearable>
        <el-option label="正常" value="ACTIVE" />
        <el-option label="即将到期" value="EXPIRING" />
        <el-option label="已过期" value="EXPIRED" />
      </el-select>
      <el-button size="small" @click="handleQuery">查询</el-button>
      <el-button size="small" @click="resetQuery">重置</el-button>
    </div>

    <!-- 数据表格，字段名对齐后端BidKnowledgeItem -->
    <el-table v-loading="loading" :data="list" size="small" border style="width:100%">
      <el-table-column type="selection" width="36" />
      <el-table-column prop="title" label="素材名称" min-width="220">
        <template slot-scope="{ row }">
          <el-link type="primary" @click="handlePreview(row)">{{ row.title }}</el-link>
        </template>
      </el-table-column>
      <el-table-column prop="materialType" label="素材类型" width="100" align="center">
        <template slot-scope="{ row }">
          <el-tag :type="typeTagMap[row.materialType]" size="mini">{{ row.materialType }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="validUntil" label="有效期" width="110" />
      <el-table-column prop="status" label="状态" width="90" align="center">
        <template slot-scope="{ row }">
          <el-tag :type="statusTagMap[row.status]" size="mini">{{ statusLabelMap[row.status] || row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="上传时间" width="160" />
      <el-table-column label="操作" width="120" fixed="right">
        <template slot-scope="{ row }">
          <el-link type="primary" @click="handlePreview(row)">查看</el-link>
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

    <!-- 新增素材弹窗 -->
    <material-add-dialog :visible.sync="addVisible" @submit="handleAddSubmit" />
  </div>
</template>

<script>
import MaterialAddDialog from './MaterialAddDialog'
import { listKnowledgeItems, createKnowledgeItem, deleteKnowledgeItem } from '@/api/knowledge'

/** 素材类型列表（对齐后端materialType字段） */
const MATERIAL_TYPES = ['营业执照', '资质证书', '财务报表', '业绩证明', '人员证书', '其他']

export default {
  name: 'MaterialTab',
  components: { MaterialAddDialog },
  data() {
    return {
      /** 查询参数（keyword对应后端keyword，materialType对应后端materialType） */
      query: { keyword: '', materialType: '', status: '' },
      /** 素材类型列表 */
      materialTypes: MATERIAL_TYPES,
      /** 素材类型Tag颜色映射 */
      typeTagMap: { '营业执照': '', '资质证书': 'success', '财务报表': 'warning', '业绩证明': 'info', '人员证书': 'danger', '其他': 'info' },
      /** 状态中文映射 */
      statusLabelMap: { ACTIVE: '正常', EXPIRING: '即将到期', EXPIRED: '已过期' },
      /** 状态Tag颜色映射 */
      statusTagMap: { ACTIVE: 'success', EXPIRING: 'warning', EXPIRED: 'danger' },
      /** 素材列表数据 */
      list: [],
      /** 分页总数 */
      total: 0,
      /** 分页参数 */
      pageNum: 1,
      pageSize: 20,
      /** 加载状态 */
      loading: false,
      /** 新增弹窗可见 */
      addVisible: false
    }
  },
  computed: {
    /** 即将到期的素材数量（status=EXPIRING） */
    warningCount() {
      return this.list.filter(m => m.status === 'EXPIRING').length
    }
  },
  created() {
    /* 页面创建时加载素材列表 */
    this.loadData()
  },
  methods: {
    /** 加载素材列表，调用后端GET /knowledge/items?itemType=MATERIAL */
    loadData() {
      this.loading = true
      const params = {
        itemType: 'MATERIAL',
        pageNum: this.pageNum,
        pageSize: this.pageSize,
        keyword: this.query.keyword || undefined,
        materialType: this.query.materialType || undefined,
        status: this.query.status || undefined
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
      this.query = { keyword: '', materialType: '', status: '' }
      this.pageNum = 1
      this.loadData()
    },

    /** 打开新增弹窗 */
    openAdd() { this.addVisible = true },

    /** 预览素材 */
    handlePreview(row) { this.$message.info(`正在预览：${row.fileName || '未知文件'}`) },

    /** 删除素材，调用后端DELETE /knowledge/items/{id} */
    handleDelete(row) {
      this.$confirm('确认删除该素材？此操作不可恢复。', '提示', { type: 'warning' }).then(() => {
        deleteKnowledgeItem(row.id).then(() => {
          this.$message.success('素材已删除')
          this.loadData()
        }).catch(() => {
          this.$message.error('删除失败，请稍后重试')
        })
      }).catch(() => {})
    },

    /** 新增提交回调，调用后端POST /knowledge/items创建MATERIAL类型条目 */
    handleAddSubmit(form) {
      const data = {
        itemType: 'MATERIAL',
        title: form.title,
        materialType: form.materialType,
        validUntil: form.validUntil,
        fileName: form.fileName || ''
      }
      createKnowledgeItem(data).then(() => {
        this.$message.success('素材已上传成功')
        this.loadData()
      })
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
/* 到期预警条 */
.warn-bar {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 14px;
  background: #fff8e6;
  border: 1px solid #fde68a;
  border-radius: 3px;
  font-size: 12px;
  color: #92400e;
  margin-bottom: 10px;

  i { font-size: 16px; color: #d97706; }
}

.toolbar { display: flex; align-items: center; gap: 8px; margin-bottom: 12px; flex-wrap: wrap; }
.sep { width: 1px; height: 20px; background: #e0e6f0; margin: 0 4px; }
.pager { display: flex; align-items: center; justify-content: space-between; padding: 10px 0; font-size: 12px; color: #888; }
</style>
