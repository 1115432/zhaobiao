<template>

  <!-- 项目知识挂载：对接 /project/mount 与招投标项目列表 -->

  <page-container title="项目知识挂载" accent-color="#8a5fc8">

    <div class="proj-select">

      <span class="proj-label">当前项目：</span>

      <el-select

        v-model="currentProjectId"

        size="small"

        style="width: 320px"

        placeholder="请选择投标项目"

        :loading="projectLoading"

        @change="handleProjectChange"

      >

        <el-option

          v-for="item in projectOptions"

          :key="item.value"

          :label="item.label"

          :value="item.value"

        />

      </el-select>

      <el-button size="mini" @click="goAiParse">查看 AI 助手挂载状态 →</el-button>

    </div>



    <div class="info-bar">

      挂载后，项目 AI 对话将自动通过语义检索引用已挂载知识库内容（MCP：get_file_by_rag）。当前已挂载

      <b>{{ mountedList.length }}</b> 个知识库。

    </div>



    <div class="section-title">已挂载知识库</div>

    <el-table v-loading="loading" :data="mountedList" border size="small" class="section-table">

      <el-table-column prop="name" label="知识库名称" min-width="160" />

      <el-table-column prop="attr" label="属性" width="90">

        <template slot-scope="{ row }"><kb-attr-tag :attr="row.attr" /></template>

      </el-table-column>

      <el-table-column prop="fileCount" label="文件数" width="80" align="center" />

      <el-table-column prop="vectorCount" label="向量数" width="90" align="center" />

      <el-table-column prop="mountTime" label="挂载时间" width="150" />

      <el-table-column label="操作" width="100" align="center">

        <template slot-scope="{ row }">

          <el-link type="danger" @click="handleUnmount(row)">解除挂载</el-link>

        </template>

      </el-table-column>

    </el-table>



    <div class="section-title">可挂载知识库（全局 + 项目）</div>

    <el-table v-loading="loading" :data="availableList" border size="small" class="section-table">

      <el-table-column prop="name" label="知识库名称" min-width="160" />

      <el-table-column prop="attr" label="属性" width="90">

        <template slot-scope="{ row }"><kb-attr-tag :attr="row.attr" /></template>

      </el-table-column>

      <el-table-column prop="fileCount" label="文件数" width="80" align="center" />

      <el-table-column prop="vectorCount" label="向量数" width="90" align="center" />

      <el-table-column label="操作" width="100" align="center">

        <template slot-scope="{ row }">

          <el-button type="primary" size="mini" @click="handleMount(row)">挂载</el-button>

        </template>

      </el-table-column>

    </el-table>

  </page-container>

</template>



<script>

import PageContainer from '../components/PageContainer'

import KbAttrTag from '../rag/components/KbAttrTag'

import { getMineList } from '@/api/project'

import { listMounted, listAvailable, mountKnowledgeBase, unmountKnowledgeBase } from '@/api/knowledge/ragApi'

import { mapKnowledgeBase, mapMountRow } from '@/constants/rag'



const KB_PROJECT_STORAGE_KEY = 'kb_current_project'



export default {

  name: 'ProjectKbMount',

  components: { PageContainer, KbAttrTag },

  data() {

    return {

      currentProjectId: null,

      projectOptions: [],

      projectLoading: false,

      loading: false,

      mountedList: [],

      availableList: []

    }

  },

  created() {

    this.loadProjects()

  },

  methods: {

    /** 加载当前用户参与的投标项目列表 */

    loadProjects() {

      this.projectLoading = true

      getMineList({ pageNum: 1, pageSize: 100 })

        .then(res => {

          const rows = res.rows || (res.data && res.data.list) || []

          this.projectOptions = rows.map(p => ({

            value: String(p.projectId != null ? p.projectId : p.id),

            label: (p.projectName || p.name || '未命名') + (p.projectCode ? '（' + p.projectCode + '）' : '')

          }))

          const saved = localStorage.getItem(KB_PROJECT_STORAGE_KEY)

          if (saved && this.projectOptions.some(o => o.value === saved)) {

            this.currentProjectId = saved

          } else if (this.projectOptions.length) {

            this.currentProjectId = this.projectOptions[0].value

          }

          if (this.currentProjectId) {

            this.loadMountData()

          }

        })

        .finally(() => {

          this.projectLoading = false

        })

    },



    /** 加载已挂载与可挂载列表 */

    loadMountData() {

      if (!this.currentProjectId) return

      this.loading = true

      Promise.all([

        listMounted(this.currentProjectId),

        listAvailable(this.currentProjectId)

      ])

        .then(([mountedRes, availableRes]) => {

          this.mountedList = (mountedRes.data || []).map(mapMountRow)

          this.availableList = (availableRes.data || []).map(mapKnowledgeBase)

        })

        .finally(() => {

          this.loading = false

        })

    },



    /** 切换项目并持久化选择 */

    handleProjectChange(val) {

      localStorage.setItem(KB_PROJECT_STORAGE_KEY, val)

      this.loadMountData()

    },



    /** 挂载知识库到当前项目 */

    handleMount(row) {

      mountKnowledgeBase({

        projectId: this.currentProjectId,

        kbId: row.id

      }).then(() => {

        this.$message.success('「' + row.name + '」挂载成功，AI 助手将自动检索该知识库')

        this.loadMountData()

      })

    },



    /** 解除挂载 */

    handleUnmount(row) {

      this.$confirm('解除后 AI 助手将不再检索该知识库，是否继续？', '提示', { type: 'warning' })

        .then(() => unmountKnowledgeBase({ projectId: this.currentProjectId, kbId: row.kbId }))

        .then(() => {

          this.$message.success('已解除「' + row.name + '」挂载，AI 助手状态已同步')

          this.loadMountData()

        })

        .catch(() => {})

    },



    /** 跳转 AI 招标文件解析页 */

    goAiParse() {

      this.$router.push('/ai-assistant/parse')

    }

  }

}

</script>



<style lang="scss" scoped>

.proj-select {

  display: flex;

  align-items: center;

  gap: 8px;

  margin-bottom: 14px;

}



.proj-label {

  font-size: 12px;

  color: #666;

}



.info-bar {

  padding: 10px 14px;

  background: #e8f0fd;

  border: 1px solid #c5d9f5;

  border-radius: 3px;

  font-size: 12px;

  color: #1c3a6e;

  margin-bottom: 14px;



  b { color: #8a5fc8; }

}



.section-title {

  font-size: 13px;

  font-weight: bold;

  color: #1c3a6e;

  margin: 16px 0 10px;

  border-left: 3px solid #8a5fc8;

  padding-left: 8px;

}



.section-table {

  margin-bottom: 14px;

}

</style>

