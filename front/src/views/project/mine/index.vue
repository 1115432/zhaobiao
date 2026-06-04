<template>
  <!-- 我的项目：项目增查改及成员管理的核心操作入口 -->
  <div class="app-container project-mine">
    <!-- 主体布局：左侧列表 + 右侧抽屉 -->
    <div class="main-wrap">
      <!-- 左侧面板 -->
      <div class="left-panel">
        <!-- 页面标题栏 -->
        <div class="page-header">
          <div class="page-title">我的项目</div>
          <div class="page-header-right">
            <el-button type="primary" size="small" @click="openCreateModal">+ 新建项目</el-button>
          </div>
        </div>

        <!-- 筛选区 -->
        <div class="filter-bar">
          <div class="filter-item">
            <span class="filter-label">项目名称</span>
            <el-input
              v-model="filterForm.name"
              size="mini"
              clearable
              placeholder="搜索项目名称"
              style="width: 160px;"
              @clear="handleSearch"
              @keyup.enter.native="handleSearch"
            />
          </div>
          <div class="filter-item">
            <span class="filter-label">状态</span>
            <el-select
              v-model="filterForm.status"
              size="mini"
              clearable
              placeholder="全部状态"
              style="width: 110px;"
              @change="handleSearch"
            >
              <el-option v-for="s in statusList" :key="s" :label="s" :value="s" />
            </el-select>
          </div>
          <div class="filter-item">
            <span class="filter-label">负责人</span>
            <el-input
              v-model="filterForm.manager"
              size="mini"
              clearable
              placeholder="搜索负责人"
              style="width: 120px;"
              @clear="handleSearch"
              @keyup.enter.native="handleSearch"
            />
          </div>
          <el-button size="mini" type="primary" @click="handleSearch">查询</el-button>
          <el-button size="mini" @click="resetFilter">重置</el-button>
        </div>

        <!-- 统计条 -->
        <div class="stats-strip">
          <span>共 <strong>{{ total }}</strong> 个项目</span>
          <span>进行中 <strong>{{ runningCount }}</strong></span>
          <span>已中标 <strong>{{ wonCount }}</strong></span>
          <span>未中标 <strong>{{ lostCount }}</strong></span>
          <span>归档 <strong>{{ archivedCount }}</strong></span>
        </div>

        <!-- 项目列表表格 -->
        <div class="table-wrap">
          <div class="table-container">
            <el-table
              :data="projects"
              size="small"
              v-loading="loading"
              style="width: 100%"
              highlight-current-row
              @row-click="handleRowClick"
            >
              <el-table-column label="项目名称" min-width="200" show-overflow-tooltip>
                <template slot-scope="scope">
                  <span class="project-name-link">{{ scope.row.name }}</span>
                </template>
              </el-table-column>
              <el-table-column label="项目编号" width="130" prop="code" />
              <el-table-column label="状态" width="90" align="center">
                <template slot-scope="scope">
                  <el-tag :type="getStatusTagType(scope.row.status)" size="mini" effect="light">{{ scope.row.status }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column label="招标单位" min-width="160" show-overflow-tooltip prop="client" />
              <el-table-column label="预算（万元）" width="110" align="right">
                <template slot-scope="scope">
                  <span class="budget-val">{{ scope.row.budget ? scope.row.budget.toLocaleString() : '—' }}</span>
                </template>
              </el-table-column>
              <el-table-column label="负责人" width="80" align="center" prop="manager" />
              <el-table-column label="优先级" width="70" align="center">
                <template slot-scope="scope">
                  <span class="prio-tag" :class="priorityClass(scope.row.priority)">{{ scope.row.priority }}</span>
                </template>
              </el-table-column>
              <el-table-column label="投标截止" width="110" align="center" prop="deadline" />
              <el-table-column label="操作" width="80" align="center">
                <template slot-scope="scope">
                  <el-button type="text" size="mini" @click.stop="openDrawer(scope.row)">详情</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </div>

        <!-- 分页 -->
        <div class="pagination">
          <span>共 {{ total }} 条</span>
          <div class="pg-btns">
            <span
              v-for="p in totalPages"
              :key="p"
              class="pg-btn"
              :class="{ active: currentPage === p }"
              @click="changePage(p)"
            >{{ p }}</span>
          </div>
        </div>
      </div>

      <!-- 右侧详情抽屉 -->
      <detail-drawer
        :visible="drawerVisible"
        :project="selectedProject"
        @close="closeDrawer"
        @edit="openEditModal"
        @change-status="openStatusModal"
      />
    </div>

    <!-- 新建/编辑项目弹窗 -->
    <project-form-dialog
      :visible.sync="formDialogVisible"
      :project="editTarget"
      @saved="handleFormSaved"
    />

    <!-- 状态变更弹窗 -->
    <status-change-dialog
      :visible.sync="statusDialogVisible"
      :project="statusTarget"
      @confirmed="handleStatusChanged"
    />
  </div>
</template>

<script>
import DetailDrawer from './components/DetailDrawer'
import ProjectFormDialog from './components/ProjectFormDialog'
import StatusChangeDialog from './components/StatusChangeDialog'
import { getMineList } from '@/api/project'
import { STATUS_LIST, STATUS_TAG_MAP, PRIORITY_TAG_MAP, mapProject } from '@/constants/project'

/** 每页条数 */
const PAGE_SIZE = 10

export default {
  name: 'ProjectMine',
  components: {
    DetailDrawer,
    ProjectFormDialog,
    StatusChangeDialog
  },
  data() {
    return {
      /** 当前页项目数据（服务端分页） */
      projects: [],
      /** 总记录数 */
      total: 0,
      /** 筛选表单 */
      filterForm: {
        name: '',
        status: '',
        manager: ''
      },
      /** 状态列表 */
      statusList: STATUS_LIST,
      /** 当前页码 */
      currentPage: 1,
      /** 抽屉是否可见 */
      drawerVisible: false,
      /** 当前选中的项目 */
      selectedProject: null,
      /** 新建/编辑弹窗是否可见 */
      formDialogVisible: false,
      /** 编辑目标项目（null 表示新建） */
      editTarget: null,
      /** 状态变更弹窗是否可见 */
      statusDialogVisible: false,
      /** 状态变更目标项目 */
      statusTarget: null,
      /** 数据加载中 */
      loading: false
    }
  },
  computed: {
    /** 总页数 */
    totalPages() {
      return Math.max(1, Math.ceil(this.total / PAGE_SIZE))
    },
    /** 进行中数量 */
    runningCount() {
      return this.projects.filter(p => p.status === '进行中').length
    },
    /** 已中标数量 */
    wonCount() {
      return this.projects.filter(p => p.status === '已中标').length
    },
    /** 未中标数量 */
    lostCount() {
      return this.projects.filter(p => p.status === '未中标').length
    },
    /** 归档数量 */
    archivedCount() {
      return this.projects.filter(p => p.status === '归档').length
    }
  },
  created() {
    this.loadData()
  },
  methods: {
    /** 加载项目数据（服务端分页） */
    loadData() {
      this.loading = true
      const params = {
        pageNum: this.currentPage,
        pageSize: PAGE_SIZE
      }
      if (this.filterForm.name) params.projectName = this.filterForm.name
      if (this.filterForm.status) params.status = this.filterForm.status
      if (this.filterForm.manager) params.managerName = this.filterForm.manager

      getMineList(params).then(res => {
        this.projects = (res.rows || []).map(mapProject)
        this.total = res.total || 0
      }).catch(() => {
        this.$message.error('项目列表加载失败')
      }).finally(() => {
        this.loading = false
      })
    },

    /** 执行筛选查询 */
    handleSearch() {
      this.currentPage = 1
      this.loadData()
    },

    /** 重置筛选条件 */
    resetFilter() {
      this.filterForm = { name: '', status: '', manager: '' }
      this.currentPage = 1
      this.loadData()
    },

    /** 获取状态 Tag 类型 */
    getStatusTagType(status) {
      return STATUS_TAG_MAP[status] || 'info'
    },

    /** 优先级标签 class */
    priorityClass(priority) {
      return PRIORITY_TAG_MAP[priority] || ''
    },

    /** 翻页 */
    changePage(page) {
      this.currentPage = page
      this.loadData()
    },

    /** 点击表格行打开抽屉 */
    handleRowClick(row, column, event) {
      if (event && event.target && event.target.closest && event.target.closest('.el-button')) return
      this.openDrawer(row)
    },

    /** 打开详情抽屉 */
    openDrawer(project) {
      this.selectedProject = project
      this.drawerVisible = true
    },

    /** 关闭详情抽屉 */
    closeDrawer() {
      this.drawerVisible = false
      this.selectedProject = null
    },

    /** 打开新建项目弹窗 */
    openCreateModal() {
      this.editTarget = null
      this.formDialogVisible = true
    },

    /** 打开编辑项目弹窗 */
    openEditModal(project) {
      this.editTarget = project
      this.formDialogVisible = true
    },

    /** 打开状态变更弹窗 */
    openStatusModal(project) {
      this.statusTarget = project
      this.statusDialogVisible = true
    },

    /** 新建/编辑保存成功回调 */
    handleFormSaved() {
      this.loadData()
    },

    /** 状态变更成功回调 */
    handleStatusChanged() {
      this.loadData()
      this.closeDrawer()
    }
  }
}
</script>

<style lang="scss" scoped>
/* 我的项目整体容器 */
.project-mine {
  background: #f5f6f8;
  height: 100vh;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

/* 主体布局 */
.main-wrap {
  display: flex;
  flex: 1;
  overflow: hidden;
}

/* 左侧面板 */
.left-panel {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

/* 页面标题栏 */
.page-header {
  background: #fff;
  border-bottom: 1px solid #e0e6f0;
  padding: 14px 20px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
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

/* 筛选区 */
.filter-bar {
  background: #fff;
  border-bottom: 1px solid #e0e6f0;
  padding: 12px 20px;
  flex-shrink: 0;
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  align-items: center;
}

/* 筛选项 */
.filter-item {
  display: flex;
  align-items: center;
  gap: 6px;
}

/* 筛选标签 */
.filter-label {
  font-size: 12px;
  color: #666;
  white-space: nowrap;
}

/* 统计条 */
.stats-strip {
  background: #fff;
  border-bottom: 1px solid #e0e6f0;
  padding: 8px 20px;
  flex-shrink: 0;
  display: flex;
  gap: 24px;
  align-items: center;
  font-size: 12px;
  color: #666;

  strong { color: #1c3a6e; }
}

/* 表格区 */
.table-wrap {
  flex: 1;
  overflow: auto;
  padding: 16px 20px;
}

/* 表格容器 */
.table-container {
  background: #fff;
  border: 1px solid #e0e6f0;
  border-radius: 4px;
  overflow: hidden;
}

/* 项目名称链接 */
.project-name-link {
  color: #333;
  cursor: pointer;
  &:hover { color: #4a7fc1; }
}

/* 预算金额 */
.budget-val {
  font-weight: 600;
  color: #1c3a6e;
}

/* 优先级标签 */
.prio-tag {
  font-size: 11px;
  padding: 1px 6px;
  border-radius: 2px;
}
.prio-high { background: #fff2f0; color: #ff4d4f; border: 1px solid #ffa39e; }
.prio-mid  { background: #fff7e6; color: #fa8c16; border: 1px solid #ffd591; }
.prio-low  { background: #f6ffed; color: #52c41a; border: 1px solid #b7eb8f; }

/* 分页 */
.pagination {
  background: #fff;
  border-top: 1px solid #e0e6f0;
  padding: 10px 20px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-shrink: 0;
  font-size: 12px;
  color: #666;
}

/* 分页按钮组 */
.pg-btns {
  display: flex;
  gap: 4px;
}

/* 分页按钮 */
.pg-btn {
  padding: 3px 8px;
  border: 1px solid #d9d9d9;
  border-radius: 2px;
  cursor: pointer;
  font-size: 12px;
  background: #fff;

  &.active {
    background: #1c3a6e;
    color: #fff;
    border-color: #1c3a6e;
  }

  &:hover:not(.active) {
    background: #f5f5f5;
  }
}
</style>
