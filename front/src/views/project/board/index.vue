<template>
  <!-- 项目看板：全景总览，可视化呈现项目状态分布与关键时间节点 -->
  <div class="app-container project-board">

    <!-- 页面标题栏 -->
    <div class="page-header">
      <div class="page-title">项目看板</div>
      <div class="page-header-right">
        <el-button size="small" @click="handleExport">导出报表</el-button>
        <el-button type="primary" size="small" @click="goToNewProject">+ 新建项目</el-button>
      </div>
    </div>

    <!-- 预警提示条 -->
    <div v-if="warnings.upcoming > 0 || warnings.overdue > 0" class="alert-bar">
      <i class="el-icon-warning"></i>
      <span>当前有 <strong>{{ warnings.upcoming }}</strong> 个项目关键节点即将到期（7天内），<strong>{{ warnings.overdue }}</strong> 个节点已逾期，请及时处理。</span>
      <span class="alert-link" @click="scrollToMilestone">查看详情 →</span>
    </div>

    <!-- 统计卡片行 -->
    <el-row :gutter="12" class="stat-row">
      <el-col :span="4">
        <stat-card
          label="全部项目"
          :value="stats.total"
          icon="el-icon-s-data"
          color="blue"
          :active="activeFilter === 'all'"
          @click="filterByStatus('all')"
        />
      </el-col>
      <el-col :span="5">
        <stat-card
          label="进行中"
          :value="stats.running"
          icon="el-icon-loading"
          color="primary"
          :active="activeFilter === '进行中'"
          @click="filterByStatus('进行中')"
        />
      </el-col>
      <el-col :span="5">
        <stat-card
          label="已中标"
          :value="stats.won"
          icon="el-icon-circle-check"
          color="success"
          :active="activeFilter === '已中标'"
          @click="filterByStatus('已中标')"
        />
      </el-col>
      <el-col :span="5">
        <stat-card
          label="未中标"
          :value="stats.lost"
          icon="el-icon-close"
          color="warning"
          :active="activeFilter === '未中标'"
          @click="filterByStatus('未中标')"
        />
      </el-col>
      <el-col :span="5">
        <stat-card
          label="归档"
          :value="stats.archived"
          icon="el-icon-folder"
          color="info"
          :active="activeFilter === '归档'"
          @click="filterByStatus('归档')"
        />
      </el-col>
    </el-row>

    <!-- 视图切换 Tab -->
    <div class="view-tabs">
      <div
        v-for="tab in viewTabs"
        :key="tab.key"
        class="view-tab"
        :class="{ active: activeView === tab.key }"
        @click="switchView(tab.key)"
      >{{ tab.label }}</div>
    </div>

    <!-- 看板视图 -->
    <div v-show="activeView === 'kanban'" class="view-container">
      <kanban-view :projects="filteredProjects" @open-detail="openDetail" />
    </div>

    <!-- 列表视图 -->
    <div v-show="activeView === 'list'" class="view-container">
      <list-view :projects="filteredProjects" @open-detail="openDetail" />
    </div>

    <!-- 时间轴视图 -->
    <div v-show="activeView === 'timeline'" class="view-container">
      <timeline-view :projects="filteredProjects" />
    </div>

    <!-- 里程碑面板 -->
    <milestone-panel ref="milestoneRef" :projects="filteredProjects" />

    <!-- 项目详情弹窗 -->
    <project-detail-dialog
      :visible.sync="detailVisible"
      :project="selectedProject"
    />
  </div>
</template>

<script>
import StatCard from './components/StatCard'
import KanbanView from './components/KanbanView'
import ListView from './components/ListView'
import TimelineView from './components/TimelineView'
import MilestonePanel from './components/MilestonePanel'
import ProjectDetailDialog from './components/ProjectDetailDialog'
import {
  mockProjects,
  computeStats,
  computeWarnings
} from '@/mock/project'

export default {
  name: 'ProjectBoard',
  components: {
    StatCard,
    KanbanView,
    ListView,
    TimelineView,
    MilestonePanel,
    ProjectDetailDialog
  },
  data() {
    return {
      /** 全部项目数据 */
      projects: [],
      /** 当前激活的筛选状态 */
      activeFilter: 'all',
      /** 当前激活的视图 */
      activeView: 'kanban',
      /** 视图Tab列表 */
      viewTabs: [
        { key: 'kanban', label: '看板视图' },
        { key: 'list', label: '列表视图' },
        { key: 'timeline', label: '时间轴视图' }
      ],
      /** 项目详情弹窗是否可见 */
      detailVisible: false,
      /** 当前选中的项目 */
      selectedProject: null
    }
  },
  computed: {
    /** 统计卡片数据 */
    stats() {
      return computeStats(this.projects)
    },
    /** 预警信息 */
    warnings() {
      return computeWarnings(this.projects)
    },
    /** 按状态筛选后的项目列表 */
    filteredProjects() {
      if (this.activeFilter === 'all') return this.projects
      return this.projects.filter(p => p.status === this.activeFilter)
    }
  },
  created() {
    // 页面创建时加载数据
    this.loadData()
  },
  methods: {
    /** 加载看板数据（当前使用mock） */
    loadData() {
      this.projects = mockProjects
    },

    /** 按状态筛选项目 */
    filterByStatus(status) {
      this.activeFilter = status
    },

    /** 切换视图 */
    switchView(key) {
      this.activeView = key
    },

    /** 打开项目详情弹窗 */
    openDetail(project) {
      this.selectedProject = project
      this.detailVisible = true
    },

    /** 滚动至里程碑面板 */
    scrollToMilestone() {
      this.$refs.milestoneRef && this.$refs.milestoneRef.$el.scrollIntoView({ behavior: 'smooth' })
    },

    /** 导出报表 */
    handleExport() {
      this.$message.info('正在生成报表...')
    },

    /** 跳转新建项目 */
    goToNewProject() {
      this.$router.push('/project/mine')
    }
  }
}
</script>

<style lang="scss" scoped>
/* 看板整体容器 */
.project-board {
  background: #f5f6f8;
  min-height: 100%;
}

/* 页面标题栏 */
.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

/* 页面标题 */
.page-title {
  font-size: 16px;
  font-weight: bold;
  color: #1c3a6e;
  border-left: 4px solid #1c3a6e;
  padding-left: 10px;
}

/* 标题右侧按钮区 */
.page-header-right {
  display: flex;
  gap: 8px;
}

/* 预警提示条 */
.alert-bar {
  background: #fff9e6;
  border: 1px solid #ffe58f;
  border-radius: 4px;
  padding: 10px 16px;
  margin-bottom: 16px;
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: #8c5500;

  i {
    font-size: 16px;
    color: #fa8c16;
  }
}

/* 预警链接 */
.alert-link {
  margin-left: auto;
  color: #4a7fc1;
  cursor: pointer;

  &:hover {
    text-decoration: underline;
  }
}

/* 统计卡片行 */
.stat-row {
  margin-bottom: 16px;
}

/* 视图切换 Tab */
.view-tabs {
  display: flex;
  align-items: center;
  background: #fff;
  border: 1px solid #e0e6f0;
  border-radius: 4px 4px 0 0;
  border-bottom: none;
  padding: 0 16px;
}

/* 单个 Tab */
.view-tab {
  padding: 10px 20px;
  cursor: pointer;
  font-size: 13px;
  color: #666;
  border-bottom: 2px solid transparent;
  transition: all 0.15s;
  white-space: nowrap;

  &:hover {
    color: #1c3a6e;
  }

  &.active {
    color: #1c3a6e;
    font-weight: bold;
    border-bottom: 2px solid #1c3a6e;
  }
}

/* 视图容器 */
.view-container {
  background: #fff;
  border: 1px solid #e0e6f0;
  border-radius: 0 0 4px 4px;
}
</style>
