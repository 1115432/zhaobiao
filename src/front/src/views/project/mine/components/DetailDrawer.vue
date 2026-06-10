<template>
  <!-- 项目详情抽屉：右侧展开，5个Tab展示项目完整信息 -->
  <div class="detail-drawer" :class="{ open: visible }">
    <div class="drawer-header">
      <span class="drawer-title">{{ project ? project.name : '项目详情' }}</span>
      <span class="drawer-close" @click="$emit('close')">✕</span>
    </div>

    <!-- Tab 切换 -->
    <div class="drawer-tabs">
      <div
        v-for="tab in tabs"
        :key="tab.key"
        class="drawer-tab"
        :class="{ active: activeTab === tab.key }"
        @click="activeTab = tab.key"
      >{{ tab.label }}</div>
    </div>

    <!-- Tab 内容区 -->
    <div v-if="project" class="drawer-body">

      <!-- 基本信息 Tab -->
      <div v-show="activeTab === 'basic'" class="drawer-tab-content active">
        <div class="info-grid">
          <div class="info-item">
            <div class="info-label">项目编号</div>
            <div class="info-value">{{ project.code }}</div>
          </div>
          <div class="info-item">
            <div class="info-label">当前状态</div>
            <div class="info-value">
              <el-tag :type="getStatusTagType(project.status)" size="mini" effect="light">{{ project.status }}</el-tag>
            </div>
          </div>
          <div class="info-item">
            <div class="info-label">招标单位</div>
            <div class="info-value">{{ project.client }}</div>
          </div>
          <div class="info-item">
            <div class="info-label">预算金额</div>
            <div class="info-value budget">{{ project.budget ? project.budget.toLocaleString() : '—' }} 万元
              <span v-if="project.bidAmount" class="bid-amount">中标：{{ project.bidAmount.toLocaleString() }} 万元</span>
            </div>
          </div>
          <div class="info-item">
            <div class="info-label">优先级</div>
            <div class="info-value">{{ project.priority }}</div>
          </div>
          <div class="info-item">
            <div class="info-label">所属部门</div>
            <div class="info-value">{{ project.dept }}</div>
          </div>
          <div class="info-item">
            <div class="info-label">负责人</div>
            <div class="info-value">{{ project.manager }}</div>
          </div>
          <div class="info-item">
            <div class="info-label">创建时间</div>
            <div class="info-value">{{ project.createdTime }}</div>
          </div>
          <div class="info-item">
            <div class="info-label">投标截止时间</div>
            <div class="info-value deadline">{{ project.deadline }}</div>
          </div>
          <div class="info-item">
            <div class="info-label">当前阶段</div>
            <div class="info-value">{{ project.stage }}</div>
          </div>
          <div class="info-item full">
            <div class="info-label">项目摘要</div>
            <div class="info-value desc">{{ project.description }}</div>
          </div>
        </div>
        <!-- 操作按钮 -->
        <div class="info-actions">
          <el-button type="primary" size="mini" @click="$emit('edit', project)">编辑信息</el-button>
          <el-button size="mini" @click="$emit('change-status', project)">变更状态</el-button>
          <el-button size="mini" @click="goToAiParse">去解析文件</el-button>
        </div>
      </div>

      <!-- 成员 Tab -->
      <div v-show="activeTab === 'members'" class="drawer-tab-content active">
        <div class="tab-header">
          <span class="tab-title">项目成员（{{ members.length }}人）</span>
          <el-button type="primary" size="mini" @click="handleAddMember">+ 添加成员</el-button>
        </div>
        <div
          v-for="m in members"
          :key="m.userId"
          class="member-row"
        >
          <div class="member-avatar">{{ m.avatar }}</div>
          <div class="member-info">
            <div class="member-name">{{ m.name }}</div>
            <div class="member-role">{{ m.role }} · {{ m.dept }}</div>
          </div>
          <div class="member-actions">
            <span class="action-link" @click="handleAdjustRole(m)">调整角色</span>
            <span class="action-link danger" @click="handleRemoveMember(m)">移除</span>
          </div>
        </div>
      </div>

      <!-- 关键节点 Tab -->
      <div v-show="activeTab === 'nodes'" class="drawer-tab-content active">
        <div class="tab-header">
          <span class="tab-title">关键节点</span>
          <el-button size="mini" @click="handleAddMilestone">+ 新增节点</el-button>
        </div>
        <div class="node-timeline">
          <div
            v-for="m in milestones"
            :key="m.id"
            class="node-item"
          >
            <div class="node-dot" :class="getNodeDotClass(m.status)"></div>
            <div class="node-date">{{ m.planDate }}</div>
            <div class="node-row">
              <span class="node-name">{{ m.name }}</span>
              <span class="node-status" :class="getNodeStatusClass(m.status)">{{ m.status }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 待办 Tab -->
      <div v-show="activeTab === 'todos'" class="drawer-tab-content active">
        <div class="tab-header">
          <span class="tab-title">待办事项（{{ todos.length }}条）</span>
          <el-button size="mini" @click="handleAddTodo">+ 新增待办</el-button>
        </div>
        <div
          v-for="t in todos"
          :key="t.id"
          class="todo-item"
        >
          <div
            class="todo-check"
            :class="{ done: t.done }"
            @click="toggleTodo(t)"
          >{{ t.done ? '✓' : '' }}</div>
          <div class="todo-content">
            <div class="todo-text" :class="{ 'done-text': t.done }">{{ t.text }}</div>
            <div class="todo-meta">
              <span class="todo-assignee">👤 {{ t.assignee }}</span>
              <span class="todo-due">📅 截止 {{ t.due }}</span>
            </div>
          </div>
        </div>
        <div v-if="todos.length === 0" class="empty-hint">暂无待办事项</div>
      </div>

      <!-- 生命周期 Tab -->
      <div v-show="activeTab === 'lifecycle'" class="drawer-tab-content active">
        <div class="tab-header">
          <span class="tab-title">项目生命周期记录</span>
        </div>
        <div
          v-for="(e, idx) in lifecycle"
          :key="idx"
          class="lifecycle-item"
        >
          <div class="lc-icon" :style="{ background: e.bg }">{{ e.icon }}</div>
          <div class="lc-info">
            <div class="lc-event">{{ e.event }}</div>
            <div class="lc-detail">{{ e.detail }}</div>
          </div>
          <div class="lc-time">{{ e.time }}</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import {
  getProjectMembers,
  addProjectMember,
  removeProjectMember,
  updateMemberRole,
  getProjectMilestones,
  addMilestone,
  updateMilestone,
  getProjectTodos,
  updateTodoStatus,
  createProjectTodo,
  getProjectLifecycle
} from '@/api/project'
import {
  STATUS_TAG_MAP,
  ROLE_LIST,
  mapMember,
  mapMilestone,
  mapTodo,
  mapLifecycle
} from '@/constants/project'

export default {
  name: 'DetailDrawer',
  props: {
    /** 抽屉是否可见 */
    visible: { type: Boolean, default: false },
    /** 当前选中的项目 */
    project: { type: Object, default: null }
  },
  data() {
    return {
      /** 当前激活的 Tab */
      activeTab: 'basic',
      /** Tab 列表 */
      tabs: [
        { key: 'basic', label: '基本信息' },
        { key: 'members', label: '成员' },
        { key: 'nodes', label: '关键节点' },
        { key: 'todos', label: '待办' },
        { key: 'lifecycle', label: '生命周期' }
      ],
      /** 成员列表（从后端加载） */
      members: [],
      /** 里程碑列表（从后端加载） */
      milestones: [],
      /** 待办列表（从后端加载） */
      todos: [],
      /** 生命周期记录（从后端加载） */
      lifecycle: [],
      /** 子资源加载中 */
      subLoading: false
    }
  },
  watch: {
    /** 项目变化时重置 Tab 并加载子资源 */
    project(val) {
      this.activeTab = 'basic'
      if (val && val.id) {
        this.loadSubResources(val.id)
      } else {
        this.members = []
        this.milestones = []
        this.todos = []
        this.lifecycle = []
      }
    }
  },
  methods: {
    /** 获取状态 Tag 类型 */
    getStatusTagType(status) {
      return STATUS_TAG_MAP[status] || 'info'
    },

    /** 加载项目子资源（成员、里程碑、待办、生命周期） */
    loadSubResources(projectId) {
      this.subLoading = true
      const membersPromise = getProjectMembers(projectId).then(res => {
        this.members = (res.data || []).map(mapMember)
      }).catch(() => { this.members = [] })

      const milestonesPromise = getProjectMilestones(projectId).then(res => {
        this.milestones = (res.data || []).map(mapMilestone)
      }).catch(() => { this.milestones = [] })

      const todosPromise = getProjectTodos(projectId).then(res => {
        this.todos = (res.data || []).map(mapTodo)
      }).catch(() => { this.todos = [] })

      const lifecyclePromise = getProjectLifecycle(projectId).then(res => {
        this.lifecycle = (res.data || []).map(mapLifecycle)
      }).catch(() => { this.lifecycle = [] })

      Promise.all([membersPromise, milestonesPromise, todosPromise, lifecyclePromise])
        .finally(() => { this.subLoading = false })
    },

    /** 里程碑节点圆点 class */
    getNodeDotClass(status) {
      const map = { '已完成': 'done', '待完成': 'upcoming', '已逾期': 'overdue' }
      return map[status] || 'upcoming'
    },

    /** 里程碑节点状态 class */
    getNodeStatusClass(status) {
      const map = { '已完成': 'status-done', '待完成': 'status-upcoming', '已逾期': 'status-overdue' }
      return map[status] || 'status-upcoming'
    },

    /** 切换待办完成状态 */
    toggleTodo(todo) {
      const newStatus = todo.done ? 0 : 1
      updateTodoStatus(todo.id, { status: newStatus }).then(() => {
        todo.done = !todo.done
        this.$message.success('待办状态已更新')
      }).catch(() => {
        this.$message.error('待办状态更新失败')
      })
    },

    /** 添加成员 */
    handleAddMember() {
      this.$prompt('请输入用户ID', '添加成员', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        inputPattern: /^\d+$/,
        inputErrorMessage: '请输入有效的用户ID'
      }).then(({ value }) => {
        // 选择角色
        this.$prompt('请输入角色（项目经理/投标专员/技术顾问/财务）', '选择角色', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          inputValue: '投标专员',
          inputPattern: /^(项目经理|投标专员|技术顾问|财务)$/,
          inputErrorMessage: '请输入有效角色'
        }).then(({ value: role }) => {
          addProjectMember(this.project.id, { userId: Number(value), role: role }).then(() => {
            this.$message.success('成员添加成功')
            this.loadSubResources(this.project.id)
          }).catch(() => {
            this.$message.error('添加成员失败')
          })
        })
      }).catch(() => {})
    },

    /** 调整角色 */
    handleAdjustRole(member) {
      this.$prompt('请输入新角色（项目经理/投标专员/技术顾问/财务）', '调整角色', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        inputValue: member.role,
        inputPattern: /^(项目经理|投标专员|技术顾问|财务)$/,
        inputErrorMessage: '请输入有效角色'
      }).then(({ value }) => {
        updateMemberRole(this.project.id, member.userId, { role: value }).then(() => {
          this.$message.success('角色调整成功')
          this.loadSubResources(this.project.id)
        }).catch(() => {
          this.$message.error('角色调整失败')
        })
      }).catch(() => {})
    },

    /** 移除成员 */
    handleRemoveMember(member) {
      this.$confirm(`确认移除成员"${member.name}"？`, '提示', {
        type: 'warning'
      }).then(() => {
        removeProjectMember(this.project.id, member.userId).then(() => {
          this.$message.success('成员已移除')
          this.loadSubResources(this.project.id)
        }).catch(() => {
          this.$message.error('移除成员失败')
        })
      }).catch(() => {})
    },

    /** 新增里程碑 */
    handleAddMilestone() {
      this.$prompt('请输入里程碑名称', '新增里程碑', {
        confirmButtonText: '确定',
        cancelButtonText: '取消'
      }).then(({ value: name }) => {
        this.$prompt('请输入计划日期（yyyy-MM-dd）', '计划日期', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          inputPattern: /^\d{4}-\d{2}-\d{2}$/,
          inputErrorMessage: '请输入有效日期格式'
        }).then(({ value: planDate }) => {
          addMilestone(this.project.id, { name, planDate }).then(() => {
            this.$message.success('里程碑添加成功')
            this.loadSubResources(this.project.id)
          }).catch(() => {
            this.$message.error('添加里程碑失败')
          })
        })
      }).catch(() => {})
    },

    /** 新增待办 */
    handleAddTodo() {
      this.$prompt('请输入待办内容', '新增待办', {
        confirmButtonText: '确定',
        cancelButtonText: '取消'
      }).then(({ value: title }) => {
        this.$prompt('请输入截止日期（yyyy-MM-dd）', '截止日期', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          inputPattern: /^\d{4}-\d{2}-\d{2}$/,
          inputErrorMessage: '请输入有效日期格式'
        }).then(({ value: dueDate }) => {
          createProjectTodo(this.project.id, {
            title,
            taskType: 'submit',
            dueTime: dueDate + ' 18:00:00'
          }).then(() => {
            this.$message.success('待办添加成功')
            this.loadSubResources(this.project.id)
          }).catch(() => {
            this.$message.error('添加待办失败')
          })
        })
      }).catch(() => {})
    },

    /** 跳转AI解析 */
    goToAiParse() {
      this.$emit('close')
      this.$router.push({ path: '/ai-assistant/parse', query: { projectId: this.project.id } })
    }
  }
}
</script>

<style lang="scss" scoped>
/* 抽屉容器 */
.detail-drawer {
  width: 0;
  flex-shrink: 0;
  background: #fff;
  border-left: 1px solid #e0e6f0;
  transition: width 0.25s;
  overflow: hidden;
  display: flex;
  flex-direction: column;

  &.open {
    width: 480px;
  }
}

/* 抽屉头部 */
.drawer-header {
  background: #1c3a6e;
  color: #fff;
  padding: 13px 16px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-shrink: 0;
}

/* 抽屉标题 */
.drawer-title {
  font-size: 13px;
  font-weight: bold;
  flex: 1;
  margin-right: 10px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 关闭按钮 */
.drawer-close {
  cursor: pointer;
  font-size: 18px;
  line-height: 1;
  flex-shrink: 0;
}

/* Tab 切换栏 */
.drawer-tabs {
  display: flex;
  background: #f5f6f8;
  border-bottom: 1px solid #e0e6f0;
  flex-shrink: 0;
}

/* 单个 Tab */
.drawer-tab {
  padding: 9px 14px;
  font-size: 12px;
  color: #666;
  cursor: pointer;
  border-bottom: 2px solid transparent;
  transition: all 0.12s;
  white-space: nowrap;

  &:hover { color: #1c3a6e; }

  &.active {
    color: #1c3a6e;
    font-weight: bold;
    border-bottom: 2px solid #1c3a6e;
    background: #fff;
  }
}

/* Tab 内容 */
.drawer-tab-content {
  padding: 16px;
  flex: 1;
  overflow-y: auto;
}

/* Tab 头部 */
.tab-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

/* Tab 标题 */
.tab-title {
  font-size: 13px;
  font-weight: 600;
  color: #1c3a6e;
}

/* 信息网格 */
.info-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px 16px;
}

/* 信息项 */
.info-item {
  &.full { grid-column: 1 / -1; }
}

/* 信息标签 */
.info-label {
  font-size: 11px;
  color: #999;
  margin-bottom: 3px;
}

/* 信息值 */
.info-value {
  font-size: 13px;
  color: #333;
  font-weight: 500;

  &.budget { color: #1c3a6e; font-weight: bold; }
  &.deadline { color: #fa8c16; font-weight: 600; }
  &.desc { line-height: 1.6; color: #555; font-weight: normal; }
}

/* 中标金额 */
.bid-amount {
  color: #52c41a;
  font-weight: bold;
  margin-left: 8px;
}

/* 操作按钮区 */
.info-actions {
  margin-top: 16px;
  display: flex;
  gap: 8px;
}

/* 成员行 */
.member-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 9px 0;
  border-bottom: 1px dashed #f0f0f0;

  &:last-child { border-bottom: none; }
}

/* 成员头像 */
.member-avatar {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  background: #4a7fc1;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  font-weight: bold;
  flex-shrink: 0;
  margin-right: 10px;
}

/* 成员信息 */
.member-info { flex: 1; }

/* 成员名称 */
.member-name {
  font-size: 13px;
  color: #333;
  font-weight: 600;
}

/* 成员角色 */
.member-role {
  font-size: 11px;
  color: #888;
  margin-top: 1px;
}

/* 成员操作 */
.member-actions {
  display: flex;
  gap: 8px;
}

/* 操作链接 */
.action-link {
  color: #4a7fc1;
  cursor: pointer;
  font-size: 12px;

  &:hover { text-decoration: underline; }

  &.danger { color: #ff4d4f; }
  &.danger:hover { color: #cf1322; }
}

/* 节点时间线 */
.node-timeline {
  position: relative;
  padding-left: 20px;
}

/* 节点项 */
.node-item {
  position: relative;
  padding: 0 0 16px 14px;

  &::before {
    content: '';
    position: absolute;
    left: -1px;
    top: 8px;
    bottom: -4px;
    width: 2px;
    background: #e0e6f0;
  }

  &:last-child::before { display: none; }
}

/* 节点圆点 */
.node-dot {
  position: absolute;
  left: -7px;
  top: 5px;
  width: 14px;
  height: 14px;
  border-radius: 50%;
  border: 2px solid #fff;
  box-shadow: 0 0 0 2px currentColor;
  flex-shrink: 0;

  &.done { background: #52c41a; color: #52c41a; }
  &.upcoming { background: #fff; color: #1890ff; }
  &.overdue { background: #ff4d4f; color: #ff4d4f; }
}

/* 节点日期 */
.node-date {
  font-size: 11px;
  color: #999;
  margin-bottom: 2px;
}

/* 节点行 */
.node-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

/* 节点名称 */
.node-name {
  font-size: 13px;
  color: #333;
  font-weight: 600;
}

/* 节点状态 */
.node-status {
  font-size: 11px;

  &.status-done { color: #52c41a; }
  &.status-upcoming { color: #1890ff; }
  &.status-overdue { color: #ff4d4f; }
}

/* 待办项 */
.todo-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 9px 0;
  border-bottom: 1px dashed #f0f0f0;

  &:last-child { border-bottom: none; }
}

/* 待办复选框 */
.todo-check {
  width: 16px;
  height: 16px;
  border: 1.5px solid #d9d9d9;
  border-radius: 2px;
  flex-shrink: 0;
  margin-top: 1px;
  cursor: pointer;
  font-size: 10px;
  display: flex;
  align-items: center;
  justify-content: center;

  &.done {
    background: #52c41a;
    border-color: #52c41a;
    color: #fff;
  }
}

/* 待办内容 */
.todo-content { flex: 1; }

/* 待办文字 */
.todo-text {
  font-size: 12px;

  &.done-text {
    text-decoration: line-through;
    color: #bbb;
  }
}

/* 待办元信息 */
.todo-meta {
  display: flex;
  gap: 12px;
  margin-top: 3px;
}

/* 待办指派人 */
.todo-assignee {
  font-size: 11px;
  color: #999;
}

/* 待办截止 */
.todo-due {
  font-size: 11px;
  color: #fa8c16;
}

/* 空提示 */
.empty-hint {
  text-align: center;
  color: #ccc;
  font-size: 12px;
  padding: 24px 0;
}

/* 生命周期项 */
.lifecycle-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 10px 0;
  border-bottom: 1px dashed #f0f0f0;

  &:last-child { border-bottom: none; }
}

/* 生命周期图标 */
.lc-icon {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  flex-shrink: 0;
}

/* 生命周期信息 */
.lc-info { flex: 1; }

/* 生命周期事件 */
.lc-event {
  font-size: 13px;
  color: #333;
  font-weight: 600;
}

/* 生命周期详情 */
.lc-detail {
  font-size: 11px;
  color: #888;
  margin-top: 2px;
}

/* 生命周期时间 */
.lc-time {
  font-size: 11px;
  color: #aaa;
  flex-shrink: 0;
}
</style>
