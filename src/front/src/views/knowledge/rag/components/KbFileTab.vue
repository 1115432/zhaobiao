<template>

  <!-- 知识文件管理 Tab：对接 /rag/files 与 /rag/search -->

  <div class="kb-file-tab" v-loading="loading">

    <input ref="fileInput" type="file" style="display:none" @change="onFileSelected" />



    <rag-toolbar>

      <el-select

        v-model="selectedKbId"

        placeholder="选择知识库"

        size="small"

        style="width:200px"

        @change="loadFiles"

      >

        <el-option v-for="kb in kbList" :key="kb.id" :label="kb.name" :value="kb.id" />

      </el-select>

      <el-button type="primary" size="small" @click="handleUpload">↑ 上传文件</el-button>

      <div class="rag-toolbar-sep" />

      <el-input v-model="ragKeyword" placeholder="语义检索关键词（自然语言）" size="small" style="width:220px" clearable />

      <el-button type="primary" size="small" @click="handleRagSearch">语义检索</el-button>

    </rag-toolbar>



    <el-table :data="fileList" size="small" border style="width:100%">

      <el-table-column prop="fileName" label="文件名" min-width="200" />

      <el-table-column prop="fileType" label="类型" width="70" align="center" />

      <el-table-column prop="fileSize" label="大小" width="90" align="center" />

      <el-table-column prop="parseStatus" label="解析状态" width="100" align="center">

        <template slot-scope="{ row }">

          <file-status-tag :status="row.parseStatus" kind="parse" />

        </template>

      </el-table-column>

      <el-table-column prop="vectorStatus" label="向量化状态" width="100" align="center">

        <template slot-scope="{ row }">

          <file-status-tag :status="row.vectorStatus" kind="vector" />

        </template>

      </el-table-column>

      <el-table-column prop="vectorCount" label="向量数" width="70" align="center" />

      <el-table-column prop="uploadTime" label="上传时间" width="110" />

      <el-table-column label="操作" width="150" fixed="right">

        <template slot-scope="{ row }">

          <template v-if="row.parseStatusCode === 3">

            <el-link type="warning" @click="handleReparse(row)">重新解析</el-link>

            <span class="op-sep">|</span>

            <el-link type="danger" @click="handleDelete(row)">删除</el-link>

          </template>

          <template v-else>

            <el-link type="primary" @click="handleView(row)">查看</el-link>

            <span class="op-sep">|</span>

            <el-link type="danger" @click="handleDelete(row)">删除</el-link>

          </template>

        </template>

      </el-table-column>

    </el-table>



    <rag-search-drawer :visible.sync="drawerVisible" :results="searchResults" />

  </div>

</template>



<script>

import RagToolbar from './RagToolbar'

import FileStatusTag from './FileStatusTag'

import RagSearchDrawer from './RagSearchDrawer'

import { mapKnowledgeBase, mapKnowledgeFile, mapSearchResult } from '@/constants/rag'

import {

  listKnowledgeBases,

  listFiles,

  uploadFile,

  deleteFile,

  reparseFile,

  semanticSearch

} from '@/api/knowledge/ragApi'



/** 解析/向量化进行中状态码，用于轮询刷新 */

const PENDING_PARSE = [0, 1]

const PENDING_VECTOR = [0, 1]



export default {

  name: 'KbFileTab',

  components: { RagToolbar, FileStatusTag, RagSearchDrawer },

  data() {

    return {

      loading: false,

      kbList: [],

      selectedKbId: null,

      fileList: [],

      ragKeyword: '',

      drawerVisible: false,

      searchResults: [],

      pollTimer: null

    }

  },

  created() {

    this.loadKbList()

  },

  beforeDestroy() {

    this.stopPolling()

  },

  methods: {

    /** 加载知识库下拉列表 */

    loadKbList() {

      listKnowledgeBases().then(res => {

        const rows = (res.data || []).map(mapKnowledgeBase)

        this.kbList = rows

        if (!this.selectedKbId && rows.length) {

          this.selectedKbId = rows[0].id

          this.loadFiles()

        }

      })

    },



    /** 加载当前知识库文件列表 */

    loadFiles() {

      if (!this.selectedKbId) {

        this.fileList = []

        return

      }

      this.loading = true

      listFiles(this.selectedKbId)

        .then(res => {

          this.fileList = (res.data || []).map(mapKnowledgeFile)

          this.checkPolling()

        })

        .finally(() => {

          this.loading = false

        })

    },



    /** 父组件跨 Tab 选中知识库 */

    selectKnowledgeBase(kb) {

      if (kb && kb.id) {

        this.selectedKbId = String(kb.id)

        this.loadFiles()

      }

    },



    /** 触发隐藏文件选择器 */

    handleUpload() {

      if (!this.selectedKbId) {

        this.$message.warning('请先选择知识库')

        return

      }

      this.$refs.fileInput.value = ''

      this.$refs.fileInput.click()

    },



    /** 选中文件后 multipart 上传 */

    onFileSelected(e) {

      const file = e.target.files && e.target.files[0]

      if (!file) return

      this.loading = true

      uploadFile(this.selectedKbId, file)

        .then(() => {

          this.$message.success('文件上传成功，正在解析向量化…')

          this.loadFiles()

        })

        .finally(() => {

          this.loading = false

        })

    },



    /** 查看文件元信息（预览接口待后端补充） */

    handleView(row) {

      this.$message.info('文件「' + row.fileName + '」，向量数 ' + (row.vectorCount || 0))

    },



    /** 重新解析失败文件 */

    handleReparse(row) {

      reparseFile(row.id).then(() => {

        this.$message.success('已触发重新解析')

        this.loadFiles()

      })

    },



    /** 删除文件 */

    handleDelete(row) {

      this.$confirm('删除后将同步清理向量数据，是否继续？', '提示', { type: 'warning' })

        .then(() => deleteFile(row.id))

        .then(() => {

          this.$message.success('文件已删除')

          this.loadFiles()

        })

        .catch(() => {})

    },



    /** 单库语义检索，结果展示于抽屉 */

    handleRagSearch() {

      if (!this.ragKeyword.trim()) {

        this.$message.warning('请输入检索关键词')

        return

      }

      if (!this.selectedKbId) {

        this.$message.warning('请先选择知识库')

        return

      }

      semanticSearch({ keyword: this.ragKeyword.trim(), kbId: this.selectedKbId, topK: 5 })

        .then(res => {

          const rows = res.data || []

          this.searchResults = rows.map(mapSearchResult)

          this.drawerVisible = true

        })

    },



    /** 判断是否需要轮询解析/向量化状态 */

    checkPolling() {

      const needPoll = this.fileList.some(

        f => PENDING_PARSE.includes(f.parseStatusCode) || PENDING_VECTOR.includes(f.vectorStatusCode)

      )

      if (needPoll) {

        this.startPolling()

      } else {

        this.stopPolling()

      }

    },



    /** 启动 3 秒轮询刷新文件状态 */

    startPolling() {

      if (this.pollTimer) return

      this.pollTimer = setInterval(() => {

        if (!this.selectedKbId) return

        listFiles(this.selectedKbId).then(res => {

          this.fileList = (res.data || []).map(mapKnowledgeFile)

          this.checkPolling()

        })

      }, 3000)

    },



    /** 停止轮询定时器 */

    stopPolling() {

      if (this.pollTimer) {

        clearInterval(this.pollTimer)

        this.pollTimer = null

      }

    }

  }

}

</script>



<style lang="scss" scoped>

.op-sep {

  margin: 0 4px;

  color: #ddd;

}

</style>

