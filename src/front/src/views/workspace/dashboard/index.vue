<template>
  <!-- 个人工作台主页：信息聚合与快速操作核心入口 -->
  <div class="app-container workspace-dashboard">

    <!-- 统计卡片行 -->
    <el-row :gutter="14" class="stat-row">
      <el-col :span="6">
        <stat-card
          label="参与项目（进行中）"
          :value="overview.projectCount"
          icon="el-icon-folder-opened"
          color="blue"
          @click="scrollToProjects"
        />
      </el-col>
      <el-col :span="6">
        <stat-card
          label="待处理事项"
          :value="overview.todoCount"
          icon="el-icon-time"
          color="orange"
          @click="scrollToTodo"
        />
      </el-col>
      <el-col :span="6">
        <stat-card
          label="本周截止项目"
          :value="overview.deadlineCount"
          icon="el-icon-warning-outline"
          color="red"
          @click="scrollToDeadline"
        />
      </el-col>
      <el-col :span="6">
        <stat-card
          label="未读消息"
          :value="overview.unreadCount"
          icon="el-icon-chat-line-round"
          color="purple"
          @click="goToMessage"
        />
      </el-col>
    </el-row>

    <!-- 主体内容区：左侧项目列表 + 右侧面板 -->
    <el-row :gutter="14" class="main-row" ref="projectsRef">
      <!-- 左：我的项目列表 -->
      <el-col :span="17">
        <project-table
          :projects="projects"
          @open-detail="openProjectDetail"
        />
      </el-col>

      <!-- 右：待办 + 快捷入口 -->
      <el-col :span="7">
        <div ref="todoRef" style="margin-bottom: 14px;">
          <todo-list :todos="todos" @open-detail="openTodoDetail" />
        </div>
        <quick-entry @action="handleQuickAction" />
      </el-col>
    </el-row>

    <!-- 截止预警面板 -->
    <el-row style="margin-top: 14px;" ref="deadlineRef">
      <el-col :span="24">
        <deadline-panel :deadlines="deadlines" />
      </el-col>
    </el-row>

    <!-- 项目详情弹窗 -->
    <project-detail-modal
      :visible.sync="projectDetailVisible"
      :project="selectedProject"
    />

    <!-- 待办详情弹窗 -->
    <todo-detail-modal
      :visible.sync="todoDetailVisible"
      :todo="selectedTodo"
    />

    <!-- 新建项目弹窗 -->
    <new-project-dialog
      :visible.sync="newProjectVisible"
      @created="handleProjectCreated"
    />

  </div>
</template>

<script>
import StatCard from './components/StatCard'
import ProjectTable from './components/ProjectTable'
import TodoList from './components/TodoList'
import DeadlinePanel from './components/DeadlinePanel'
import QuickEntry from './components/QuickEntry'
import ProjectDetailModal from './components/ProjectDetailModal'
import TodoDetailModal from './components/TodoDetailModal'
import NewProjectDialog from './components/NewProjectDialog'

import {
  getWorkspaceOverview,
  getWorkspaceProjects,
  getWorkspaceTodos,
  getWorkspaceDeadlines
} from '@/api/workspace/index'

export default {
  name: 'WorkspaceDashboard',
  components: {
    StatCard,
    ProjectTable,
    TodoList,
    DeadlinePanel,
    QuickEntry,
    ProjectDetailModal,
    TodoDetailModal,
    NewProjectDialog
  },
  data() {
    return {
      /** 统计概览数据 */
      overview: {
        projectCount: 0,
        todoCount: 0,
        deadlineCount: 0,
        unreadCount: 0
      },
      /** 我的项目列表 */
      projects: [],
      /** 我的待办列表 */
      todos: [],
      /** 截止预警列表 */
      deadlines: [],
      /** 是否显示项目详情弹窗 */
      projectDetailVisible: false,
      /** 当前选中的项目 */
      selectedProject: null,
      /** 是否显示待办详情弹窗 */
      todoDetailVisible: false,
      /** 当前选中的待办 */
      selectedTodo: null,
      /** 是否显示新建项目弹窗 */
      newProjectVisible: false
    }
  },
  created() {
    // 页面创建时加载所有数据
    this.loadData()
  },
  methods: {
    /** 加载工作台所有数据 */
    loadData() {
      this.loadOverview()
      this.loadProjects()
      this.loadTodos()
      this.loadDeadlines()
    },

    /** 加载统计概览 */
    loadOverview() {
      getWorkspaceOverview().then(res => {
        this.overview = res.data
      }).catch(() => {
        this.$message.error('概览数据加载失败，请刷新重试')
      })
    },

    /** 加载项目列表 */
    loadProjects() {
      getWorkspaceProjects().then(res => {
        this.projects = res.data
      }).catch(() => {
        this.$message.error('项目列表加载失败，请刷新重试')
      })
    },

    /** 加载待办列表 */
    loadTodos() {
      getWorkspaceTodos().then(res => {
        this.todos = res.data
      }).catch(() => {
        this.$message.error('待办列表加载失败，请刷新重试')
      })
    },

    /** 加载截止预警 */
    loadDeadlines() {
      getWorkspaceDeadlines().then(res => {
        this.deadlines = res.data
      }).catch(() => {
        this.$message.error('截止预警加载失败，请刷新重试')
      })
    },

    /** 滚动至项目列表区域 */
    scrollToProjects() {
      this.$refs.projectsRef.$el.scrollIntoView({ behavior: 'smooth' })
    },

    /** 滚动至待办列表区域 */
    scrollToTodo() {
      this.$refs.todoRef.scrollIntoView({ behavior: 'smooth' })
    },

    /** 滚动至截止预警区域 */
    scrollToDeadline() {
      this.$refs.deadlineRef.$el.scrollIntoView({ behavior: 'smooth' })
    },

    /** 跳转消息与待办页 */
    goToMessage() {
      this.$router.push('/workspace/message')
    },

    /** 打开项目详情弹窗 */
    openProjectDetail(project) {
      this.selectedProject = project
      this.projectDetailVisible = true
    },

    /** 打开待办详情弹窗 */
    openTodoDetail(todo) {
      this.selectedTodo = todo
      this.todoDetailVisible = true
    },

    /** 快捷入口点击处理 */
    handleQuickAction(key) {
      const actionMap = {
        'new-project': () => { this.$router.push('/project/mine') },
        'upload-file': () => { this.$router.push('/knowledge/rag') },
        'start-approval': () => { this.$router.push('/collaboration/approval') },
        'file-check': () => { this.$router.push('/ai-assistant/check') }
      }
      if (actionMap[key]) actionMap[key]()
    },

    /** 项目创建成功后刷新列表 */
    handleProjectCreated(name) {
      this.$message.success(`项目"${name}"已成功创建`)
      this.loadProjects()
      this.loadOverview()
    }
  }
}
</script>

<style lang="scss" scoped>
/* 工作台整体容器 */
.workspace-dashboard {
  background: #f5f6f8;
  min-height: 100%;
}

/* 统计卡片行 */
.stat-row {
  margin-bottom: 14px;
}

/* 主体行 */
.main-row {
  margin-bottom: 0;
}
</style>
