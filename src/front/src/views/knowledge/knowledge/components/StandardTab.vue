<template>
  <!-- 行业标准库Tab：展示已收录的行业标准规范文件，对接后端/knowledge/items?itemType=STANDARD -->
  <div class="standard-tab">
    <!-- 搜索工具栏 -->
    <div class="toolbar">
      <el-button type="primary" size="small" @click="openUpload">＋ 上传标准</el-button>
      <div class="sep" />
      <el-input v-model="query.standardCode" placeholder="标准编号" size="small" style="width:140px" clearable />
      <el-input v-model="query.keyword" placeholder="标准名称" size="small" style="width:160px" clearable />
      <el-select v-model="query.industry" placeholder="适用行业" size="small" style="width:120px" clearable>
        <el-option label="IT/信息安全" value="IT/信息安全" />
        <el-option label="建筑工程" value="建筑工程" />
        <el-option label="政府/IT" value="政府/IT" />
        <el-option label="医疗卫生" value="医疗卫生" />
        <el-option label="电子政务" value="电子政务" />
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
      <el-table-column prop="title" label="标准名称" min-width="260">
        <template slot-scope="{ row }">
          <el-link type="primary" @click="handlePreview(row)">{{ row.title }}</el-link>
        </template>
      </el-table-column>
      <el-table-column prop="standardCode" label="标准编号" width="180" />
      <el-table-column prop="industry" label="适用行业" width="110" />
      <el-table-column prop="refCount" label="引用次数" width="90" align="center" />
      <el-table-column prop="createTime" label="收录时间" width="160" />
      <el-table-column label="操作" width="100" fixed="right">
        <template slot-scope="{ row }">
          <el-link type="primary" @click="handlePreview(row)">预览</el-link>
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

    <!-- 上传标准弹窗 -->
    <standard-upload-dialog :visible.sync="uploadVisible" @submit="handleUploadSubmit" />
    <rag-search-drawer :visible.sync="drawerVisible" :results="searchResults" />
  </div>
</template>

<script>
import StandardUploadDialog from './StandardUploadDialog'
import RagSearchDrawer from '../../rag/components/RagSearchDrawer'
import { listKnowledgeItems, createKnowledgeItem } from '@/api/knowledge'
import { semanticSearchKnowledge } from '@/api/knowledge/ragApi'
import { getMineList } from '@/api/project'
import { mapSearchResult } from '@/constants/rag'

export default {
  name: 'StandardTab',
  components: { StandardUploadDialog, RagSearchDrawer },
  data() {
    return {
      /** 查询参数（standardCode对应后端standardCode，keyword对应后端keyword） */
      query: { standardCode: '', keyword: '', industry: '' },
      semanticProjectId: null,
      semanticKeyword: '',
      projectOptions: [],
      drawerVisible: false,
      searchResults: [],
      /** 标准列表数据 */
      list: [],
      /** 分页总数 */
      total: 0,
      /** 分页参数 */
      pageNum: 1,
      pageSize: 20,
      /** 加载状态 */
      loading: false,
      /** 上传弹窗可见 */
      uploadVisible: false
    }
  },
  created() {
    this.loadData()
    this.loadProjects()
  },
  methods: {
    /** 加载投标项目列表 */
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

    /** 行业标准库语义检索 */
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
    /** 加载标准列表，调用后端GET /knowledge/items?itemType=STANDARD */
    loadData() {
      this.loading = true
      const params = {
        itemType: 'STANDARD',
        pageNum: this.pageNum,
        pageSize: this.pageSize,
        standardCode: this.query.standardCode || undefined,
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
      this.query = { standardCode: '', keyword: '', industry: '' }
      this.pageNum = 1
      this.loadData()
    },

    /** 打开上传弹窗 */
    openUpload() { this.uploadVisible = true },

    /** 预览标准文件 */
    handlePreview(row) { this.$message.info(`正在预览：${row.fileName}`) },

    /** 下载标准文件 */
    handleDownload(row) { this.$message.info(`正在下载：${row.fileName}`) },

    /** 上传提交回调，调用后端POST /knowledge/items创建STANDARD类型条目 */
    handleUploadSubmit(form) {
      const data = {
        itemType: 'STANDARD',
        title: form.title || form.name,
        standardCode: form.standardCode || form.code,
        industry: form.industry,
        fileName: form.fileName || ''
      }
      createKnowledgeItem(data).then(() => {
        this.$message.success('标准文件已上传')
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
.toolbar { display: flex; align-items: center; gap: 8px; margin-bottom: 12px; flex-wrap: wrap; }
.sep { width: 1px; height: 20px; background: #e0e6f0; margin: 0 4px; }
.pager { display: flex; align-items: center; justify-content: space-between; padding: 10px 0; font-size: 12px; color: #888; }
</style>
