<template>

  <!-- 知识库管理 Tab：对接 /rag/knowledge-base 与 /rag/capacity -->

  <div class="kb-manage-tab" v-loading="loading">

    <capacity-bar :capacity="capacity" />



    <rag-toolbar>

      <el-button type="primary" size="small" @click="createVisible = true">＋ 创建知识库</el-button>

      <div class="rag-toolbar-sep" />

      <el-input v-model="query.name" placeholder="知识库名称" size="small" style="width:160px" clearable />

      <el-select v-model="query.attr" placeholder="属性（全部）" size="small" style="width:120px" clearable>

        <el-option v-for="a in attrOptions" :key="a.value" :label="a.label" :value="a.value" />

      </el-select>

      <el-button size="small" @click="handleQuery">查询</el-button>

      <el-button size="small" @click="resetQuery">重置</el-button>

    </rag-toolbar>



    <el-table :data="filteredList" size="small" border style="width:100%">

      <el-table-column label="图标" width="56" align="center">

        <template slot-scope="{ row }">

          <kb-icon :icon="row.icon" :color="row.iconColor" />

        </template>

      </el-table-column>

      <el-table-column prop="name" label="知识库名称" min-width="180">

        <template slot-scope="{ row }">

          <el-link type="primary" @click="gotoFileTab(row)">{{ row.name }}</el-link>

        </template>

      </el-table-column>

      <el-table-column prop="attr" label="属性" width="80" align="center">

        <template slot-scope="{ row }">

          <kb-attr-tag :attr="row.attr" />

        </template>

      </el-table-column>

      <el-table-column prop="fileCount" label="文件数" width="70" align="center" />

      <el-table-column prop="vectorCount" label="向量数" width="80" align="center">

        <template slot-scope="{ row }">{{ row.vectorCount | numberFormat }}</template>

      </el-table-column>

      <el-table-column prop="totalSize" label="总大小" width="90" align="center" />

      <el-table-column prop="mountCount" label="挂载次数" width="80" align="center">

        <template slot-scope="{ row }">

          <el-link v-if="row.mountCount > 0" type="primary" @click="gotoMount(row)">{{ row.mountCount }}</el-link>

          <span v-else>0</span>

        </template>

      </el-table-column>

      <el-table-column prop="createTime" label="创建时间" width="110" />

      <el-table-column label="操作" width="120" fixed="right">

        <template slot-scope="{ row }">

          <el-link type="primary" @click="handleEdit(row)">编辑</el-link>

          <span class="op-sep">|</span>

          <el-link type="danger" @click="handleDelete(row)">删除</el-link>

        </template>

      </el-table-column>

    </el-table>



    <create-kb-dialog :visible.sync="createVisible" @submit="handleCreate" />

    <edit-kb-dialog :visible.sync="editVisible" :kb-data="editingKb" @submit="handleEditSubmit" />

  </div>

</template>



<script>

import CapacityBar from './CapacityBar'

import KbAttrTag from './KbAttrTag'

import KbIcon from './KbIcon'

import RagToolbar from './RagToolbar'

import CreateKbDialog from './CreateKbDialog'

import EditKbDialog from './EditKbDialog'

import { KB_ATTR_OPTIONS, mapCapacityVo, mapKnowledgeBase } from '@/constants/rag'

import {

  listKnowledgeBases,

  createKnowledgeBase,

  updateKnowledgeBase,

  deleteKnowledgeBase,

  getCapacity

} from '@/api/knowledge/ragApi'



export default {

  name: 'KbManageTab',

  components: { CapacityBar, KbAttrTag, KbIcon, RagToolbar, CreateKbDialog, EditKbDialog },

  filters: {

    /** 数字千分位格式化 */

    numberFormat(val) {

      if (val == null) return '—'

      return String(val).replace(/\B(?=(\d{3})+(?!\d))/g, ',')

    }

  },

  data() {

    return {

      loading: false,

      capacity: { usedGb: 0, totalGb: 5, percent: 0 },

      list: [],

      query: { name: '', attr: '' },

      createVisible: false,

      editVisible: false,

      editingKb: null,

      attrOptions: KB_ATTR_OPTIONS

    }

  },

  computed: {

    /** 前端名称筛选（属性已由接口过滤） */

    filteredList() {

      if (!this.query.name) return this.list

      return this.list.filter(item => item.name.includes(this.query.name))

    }

  },

  created() {

    this.loadPageData()

  },

  methods: {

    /** 加载容量与知识库列表 */

    loadPageData() {

      this.loading = true

      const params = this.query.attr ? { attr: this.query.attr } : {}

      Promise.all([getCapacity(), listKnowledgeBases(params)])

        .then(([capRes, listRes]) => {

          this.capacity = mapCapacityVo(capRes.data)

          const rows = listRes.data || []

          this.list = rows.map(mapKnowledgeBase)

        })

        .finally(() => {

          this.loading = false

        })

    },



    /** 按属性重新请求列表 */

    handleQuery() {

      this.loadPageData()

    },



    /** 重置筛选条件并刷新 */

    resetQuery() {

      this.query = { name: '', attr: '' }

      this.loadPageData()

    },



    /** 切换至文件 Tab 并选中知识库 */

    gotoFileTab(row) {

      this.$emit('goto-file', row)

    },



    /** 跳转项目知识挂载页 */

    gotoMount() {

      this.$router.push('/knowledge/mount')

    },



    /** 打开编辑弹窗 */

    handleEdit(row) {

      this.editingKb = { ...row }

      this.editVisible = true

    },



    /** 提交编辑，调用 PUT /rag/knowledge-base */

    handleEditSubmit(form) {

      const payload = {

        id: form.id,

        name: form.name,

        description: form.description,

        attr: form.attrValue || form.attr,

        icon: form.icon,

        iconColor: form.iconColor

      }

      updateKnowledgeBase(payload).then(() => {

        this.$message.success('知识库「' + form.name + '」已更新')

        this.loadPageData()

      })

    },



    /** 删除知识库，二次确认后调 DELETE */

    handleDelete(row) {

      this.$confirm('删除后将同步清理 Milvus 向量集合，是否继续？', '提示', { type: 'warning' })

        .then(() => deleteKnowledgeBase(row.id))

        .then(() => {

          this.$message.success('已删除知识库「' + row.name + '」')

          this.loadPageData()

        })

        .catch(() => {})

    },



    /** 创建知识库，调用 POST /rag/knowledge-base */

    handleCreate(form) {

      const payload = {

        name: form.name,

        description: form.description,

        attr: form.attrValue || form.attr,

        icon: form.icon,

        iconColor: form.iconColor

      }

      createKnowledgeBase(payload).then(() => {

        this.$message.success('知识库创建成功，已同步创建 Milvus 向量集合')

        this.loadPageData()

      })

    },



    /** 供父组件刷新列表 */

    refreshList() {

      this.loadPageData()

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

