<template>

  <!-- 投标草稿列表独立页面：从生成页面迁移出来的草稿列表，支持按项目筛选和跳转编辑 -->

  <div class="app-container ai-draft-list">

    <div class="bc">AI 智能助手 <span>›</span> <span>投标草稿列表</span></div>

    <page-header title="投标草稿列表">

      <el-button size="small" icon="el-icon-plus" @click="$router.push('/ai-assistant/generate')">新建投标文件</el-button>

    </page-header>

    <!-- 筛选栏：项目下拉 + 搜索 -->
    <div class="filter-bar">

      <el-select v-model="projectFilter" size="small" placeholder="按项目筛选" clearable style="width:220px;margin-right:12px">

        <el-option v-for="p in projectOptions" :key="p.id" :label="p.name" :value="p.id" />

      </el-select>

      <el-input v-model="searchKey" size="small" placeholder="搜索草稿名称" clearable style="width:200px" prefix-icon="el-icon-search" />

    </div>

    <!-- 草稿卡片列表 -->
    <div v-if="filteredDrafts.length" class="draft-grid">

      <div

        v-for="d in filteredDrafts"

        :key="d.id"

        class="draft-card"

        @click="handleOpenDraft(d)"

      >

        <div class="dc-header">

          <span class="dc-name">{{ d.draftLabel }}</span>

          <el-tag :type="d.generateStatus === 'completed' ? 'success' : 'warning'" size="mini">

            {{ d.generateStatus === 'completed' ? '已完成' : '草稿' }}

          </el-tag>

        </div>

        <div class="dc-meta">

          <span><i class="el-icon-folder" /> {{ d.projectName || '未知项目' }}</span>

          <span v-if="d.updateTime"><i class="el-icon-time" /> {{ d.updateTime }}</span>

        </div>

        <div class="dc-actions">

          <el-button type="text" size="mini" @click.stop="handleOpenDraft(d)">编辑</el-button>

          <el-button type="text" size="mini" style="color:#f56c6c" @click.stop="handleDeleteDraft(d)">删除</el-button>

        </div>

      </div>

    </div>

    <!-- 空状态 -->
    <div v-else class="draft-empty">

      <i class="el-icon-document" />

      <p>暂无已保存草稿</p>

      <el-button type="text" @click="$router.push('/ai-assistant/generate')">去生成投标文件</el-button>

    </div>

  </div>

</template>



<script>

import PageHeader from '../components/PageHeader'

import { listGenerateTasks, deleteGenerateTask } from '@/api/ai-assistant'

/**

 * 投标草稿列表独立页面

 * BUG修复：草稿列表从生成页面编辑完善步骤迁移到独立页面，避免挤压编辑空间

 */

export default {

  name: 'AiDraftList',

  components: {

    PageHeader

  },

  data() {

    return {

      /** 草稿列表数据 */

      draftList: [],

      /** 项目筛选值 */

      projectFilter: '',

      /** 搜索关键词 */

      searchKey: ''

    }

  },

  computed: {

    /**

     * 草稿列表中可选的项目选项（去重）

     * @returns {Array}

     */

    projectOptions() {

      const map = new Map()

      this.draftList.forEach(d => {

        if (d.projectId && !map.has(d.projectId)) {

          map.set(d.projectId, { id: d.projectId, name: d.projectName || '未知项目' })

        }

      })

      return Array.from(map.values())

    },

    /**

     * 按项目和关键词筛选后的草稿列表

     * @returns {Array}

     */

    filteredDrafts() {

      let list = this.draftList

      // 按项目筛选

      if (this.projectFilter) {

        list = list.filter(d => d.projectId === this.projectFilter)

      }

      // 按关键词搜索

      if (this.searchKey) {

        const key = this.searchKey.toLowerCase()

        list = list.filter(d => (d.draftLabel || '').toLowerCase().includes(key))

      }

      return list

    }

  },

  created() {

    this.loadDraftList()

  },

  methods: {

    /**

     * 加载草稿列表，获取draft和completed状态的生成任务

     */

    async loadDraftList() {

      try {

        const res = await listGenerateTasks({ pageNum: 1, pageSize: 100 })

        const rows = res.rows || []

        // 过滤draft和completed状态的任务

        this.draftList = rows

          .filter(t => t.generateStatus === 'draft' || t.generateStatus === 'completed')

          .map(t => ({

            id: String(t.id),

            projectId: String(t.projectId || ''),

            projectName: t.projectName || '',

            generateStatus: t.generateStatus,

            // 草稿标签：文件名+版本号

            draftLabel: (t.fileUrl || '投标文件') + ' v' + (t.versionNo || 1),

            updateTime: t.updateTime || ''

          }))

      } catch (e) {

        this.draftList = []

      }

    },

    /**

     * 点击草稿项跳转到生成页面并自动加载该草稿

     * @param {Object} draft 草稿数据

     */

    handleOpenDraft(draft) {

      // 跳转到生成页面，通过query参数传递draftId

      this.$router.push('/ai-assistant/generate?draftId=' + draft.id)

    },

    /**

     * 删除草稿

     * @param {Object} draft 草稿数据

     */

    async handleDeleteDraft(draft) {

      try {

        await this.$confirm('确认删除该草稿？删除后不可恢复。', '提示', {

          confirmButtonText: '确定',

          cancelButtonText: '取消',

          type: 'warning'

        })

        await deleteGenerateTask(draft.id)

        this.$message.success('草稿已删除')

        // 刷新列表

        await this.loadDraftList()

      } catch (e) {

        if (e !== 'cancel') {

          this.$message.error('删除失败')

        }

      }

    }

  }

}

</script>



<style lang="scss" scoped>

.ai-draft-list {

  background: #f5f6f8;

  min-height: 100%;

  display: flex;

  flex-direction: column;

}

.bc {

  font-size: 12px;

  color: #888;

  padding: 0 0 10px;

  span { color: #1c3a6e; }

}

/* 筛选栏样式 */

.filter-bar {

  display: flex;

  align-items: center;

  margin-bottom: 16px;

}

/* 草稿卡片网格 */

.draft-grid {

  display: grid;

  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));

  gap: 12px;

}

/* 草稿卡片样式 */

.draft-card {

  background: #fff;

  border: 2px solid #e0e6f0;

  border-radius: 4px;

  padding: 14px 16px;

  cursor: pointer;

  transition: border-color 0.12s;

  &:hover {

    border-color: #4a7fc1;

    background: #f7f9fc;

  }

}

.dc-header {

  display: flex;

  align-items: center;

  justify-content: space-between;

  margin-bottom: 8px;

}

.dc-name {

  font-size: 13px;

  font-weight: 600;

  color: #1c3a6e;

  overflow: hidden;

  text-overflow: ellipsis;

  white-space: nowrap;

  max-width: 180px;

}

.dc-meta {

  font-size: 11px;

  color: #888;

  display: flex;

  gap: 12px;

  margin-bottom: 8px;

  i { margin-right: 3px; }

}

.dc-actions {

  display: flex;

  justify-content: flex-end;

  gap: 8px;

}

/* 空状态样式 */

.draft-empty {

  padding: 60px 20px;

  text-align: center;

  color: #aaa;

  i { font-size: 36px; display: block; margin-bottom: 12px; }

  p { font-size: 13px; margin-bottom: 8px; }

}

</style>
