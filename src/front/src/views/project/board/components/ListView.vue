<template>
  <!-- 列表视图：以表格形式展示项目列表 -->
  <div class="list-view">
    <el-table
      :data="projects"
      size="small"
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
          <el-tag :type="getStatusTagType(scope.row.status)" size="mini" effect="light">
            {{ scope.row.status }}
          </el-tag>
        </template>
      </el-table-column>

      <el-table-column label="招标单位" min-width="160" show-overflow-tooltip prop="client" />

      <el-table-column label="预算金额（万元）" width="120" align="right">
        <template slot-scope="scope">
          <span class="budget-val">{{ scope.row.budget ? scope.row.budget.toLocaleString() : '—' }}</span>
        </template>
      </el-table-column>

      <el-table-column label="负责人" width="80" align="center" prop="manager" />

      <el-table-column label="优先级" width="70" align="center">
        <template slot-scope="scope">
          <span class="card-priority" :class="priorityClass(scope.row.priority)">{{ scope.row.priority }}</span>
        </template>
      </el-table-column>

      <el-table-column label="投标截止" width="110" align="center" prop="deadline" />

      <el-table-column label="操作" width="80" align="center">
        <template slot-scope="scope">
          <el-button type="text" size="mini" @click.stop="$emit('open-detail', scope.row)">详情</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script>
import { STATUS_TAG_MAP, PRIORITY_TAG_MAP } from '@/constants/project'

export default {
  name: 'BoardListView',
  props: {
    /** 项目列表数据 */
    projects: { type: Array, default: () => [] }
  },
  methods: {
    /** 获取状态对应的 Tag 类型 */
    getStatusTagType(status) {
      return STATUS_TAG_MAP[status] || 'info'
    },

    /** 优先级标签 class */
    priorityClass(priority) {
      return PRIORITY_TAG_MAP[priority] || ''
    },

    /** 点击行触发详情 */
    handleRowClick(row, column, event) {
      if (event && event.target && event.target.closest && event.target.closest('.el-button')) return
      this.$emit('open-detail', row)
    }
  }
}
</script>

<style lang="scss" scoped>
/* 列表容器 */
.list-view {
  overflow: hidden;
}

/* 项目名称链接 */
.project-name-link {
  color: #333;
  cursor: pointer;

  &:hover {
    color: #4a7fc1;
  }
}

/* 预算金额 */
.budget-val {
  font-weight: 600;
  color: #1c3a6e;
}

/* 优先级标签 */
.card-priority {
  font-size: 11px;
  padding: 1px 6px;
  border-radius: 2px;
}

.prio-high { background: #fff2f0; color: #ff4d4f; border: 1px solid #ffa39e; }
.prio-mid  { background: #fff7e6; color: #fa8c16; border: 1px solid #ffd591; }
.prio-low  { background: #f6ffed; color: #52c41a; border: 1px solid #b7eb8f; }
</style>
