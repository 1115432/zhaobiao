<template>
  <!-- 看板视图：按状态分列展示项目卡片 -->
  <div class="kanban-board">
    <div
      v-for="status in statusList"
      :key="status"
      class="kanban-col"
    >
      <!-- 列头 -->
      <div class="kanban-col-header" :class="headerClass(status)">
        <span>{{ status }}</span>
        <span class="count">{{ getProjectsByStatus(status).length }}</span>
      </div>
      <!-- 列内容 -->
      <div class="kanban-col-body">
        <div
          v-for="project in getProjectsByStatus(status)"
          :key="project.id"
          class="kanban-card"
          :class="cardClass(project.status)"
          @click="$emit('open-detail', project)"
        >
          <!-- 项目名称 -->
          <div class="card-name">{{ project.name }}</div>
          <!-- 招标单位 -->
          <div class="card-meta">招标单位：{{ project.client }}</div>
          <!-- 预算金额 -->
          <div class="card-meta">预算：{{ project.budget }}万元</div>
          <!-- 当前阶段 -->
          <div class="card-stage">{{ project.stage }}</div>
          <!-- 底部：优先级 + 截止日期 -->
          <div class="card-footer">
            <span class="card-priority" :class="priorityClass(project.priority)">{{ project.priority }}</span>
            <span class="card-deadline">截止：{{ project.deadline }}</span>
          </div>
        </div>
        <!-- 空状态 -->
        <div v-if="getProjectsByStatus(status).length === 0" class="kanban-empty">
          暂无项目
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { STATUS_LIST, STATUS_KANBAN_CLASS, PRIORITY_TAG_MAP } from '@/constants/project'

export default {
  name: 'KanbanView',
  props: {
    /** 看板分组数据（按状态分组） */
    kanbanData: { type: Object, default: () => ({}) }
  },
  data() {
    return {
      /** 状态列表 */
      statusList: STATUS_LIST
    }
  },
  methods: {
    /** 根据状态获取项目列表 */
    getProjectsByStatus(status) {
      return this.kanbanData[status] || []
    },

    /** 看板列头样式 class */
    headerClass(status) {
      return STATUS_KANBAN_CLASS[status] || ''
    },

    /** 卡片左侧边框样式 class */
    cardClass(status) {
      const map = {
        '已中标': 'card-won',
        '未中标': 'card-lost',
        '归档': 'card-archive'
      }
      return map[status] || ''
    },

    /** 优先级标签 class */
    priorityClass(priority) {
      return PRIORITY_TAG_MAP[priority] || ''
    }
  }
}
</script>

<style lang="scss" scoped>
/* 看板整体布局 */
.kanban-board {
  display: flex;
  gap: 14px;
  padding: 16px;
  min-height: 480px;
  overflow-x: auto;
}

/* 单列 */
.kanban-col {
  min-width: 230px;
  flex: 1;
  background: #f5f6f8;
  border-radius: 4px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

/* 列头 */
.kanban-col-header {
  padding: 9px 12px;
  font-weight: bold;
  font-size: 13px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-shrink: 0;

  .count {
    background: rgba(255, 255, 255, 0.3);
    border-radius: 10px;
    padding: 1px 8px;
    font-size: 12px;
  }
}

/* 列头颜色 */
.kcol-running   { background: #1890ff; color: #fff; }
.kcol-won       { background: #52c41a; color: #fff; }
.kcol-lost      { background: #fa8c16; color: #fff; }
.kcol-abandoned { background: #8c8c8c; color: #fff; }
.kcol-archive   { background: #722ed1; color: #fff; }

/* 列内容 */
.kanban-col-body {
  padding: 8px;
  flex: 1;
  overflow-y: auto;
}

/* 项目卡片 */
.kanban-card {
  background: #fff;
  border: 1px solid #e0e6f0;
  border-radius: 4px;
  padding: 10px 12px;
  margin-bottom: 8px;
  cursor: pointer;
  transition: box-shadow 0.15s;
  border-left: 3px solid #4a7fc1;

  &:hover {
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.13);
  }

  /* 中标卡片 */
  &.card-won { border-left-color: #52c41a; }
  /* 未中标卡片 */
  &.card-lost { border-left-color: #fa8c16; }
  /* 归档卡片 */
  &.card-archive { border-left-color: #722ed1; }
}

/* 项目名称 */
.card-name {
  font-size: 13px;
  font-weight: 600;
  color: #1c3a6e;
  margin-bottom: 7px;
  line-height: 1.45;
}

/* 元信息 */
.card-meta {
  font-size: 11px;
  color: #888;
  margin-bottom: 3px;
}

/* 当前阶段 */
.card-stage {
  font-size: 11px;
  color: #4a7fc1;
  margin-top: 5px;
}

/* 卡片底部 */
.card-footer {
  display: flex;
  justify-content: space-between;
  margin-top: 8px;
  align-items: center;
}

/* 优先级标签 */
.card-priority {
  font-size: 11px;
  padding: 1px 6px;
  border-radius: 2px;
}

/* 优先级颜色 */
.prio-high { background: #fff2f0; color: #ff4d4f; border: 1px solid #ffa39e; }
.prio-mid  { background: #fff7e6; color: #fa8c16; border: 1px solid #ffd591; }
.prio-low  { background: #f6ffed; color: #52c41a; border: 1px solid #b7eb8f; }

/* 截止日期 */
.card-deadline {
  font-size: 11px;
  color: #aaa;
}

/* 空状态 */
.kanban-empty {
  text-align: center;
  color: #ccc;
  font-size: 12px;
  padding: 20px 0;
}
</style>
