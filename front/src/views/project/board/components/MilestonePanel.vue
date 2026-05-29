<template>
  <!-- 里程碑面板：展示所有项目的关键节点里程碑 -->
  <div class="milestone-panel">
    <div class="panel-title">
      <span>关键节点里程碑</span>
    </div>

    <el-table
      :data="allMilestones"
      size="small"
      style="width: 100%"
    >
      <el-table-column label="所属项目" min-width="180" show-overflow-tooltip prop="projectName" />
      <el-table-column label="节点名称" min-width="120" prop="name" />
      <el-table-column label="计划日期" width="110" align="center" prop="planDate" />
      <el-table-column label="状态" width="90" align="center">
        <template slot-scope="scope">
          <el-tag
            :type="getMilestoneTagType(scope.row.status)"
            size="mini"
            effect="light"
          >{{ scope.row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="完成时间" width="160" show-overflow-tooltip>
        <template slot-scope="scope">
          <span v-if="scope.row.completeTime">{{ scope.row.completeTime }}</span>
          <span v-else class="text-muted">—</span>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script>
export default {
  name: 'MilestonePanel',
  props: {
    /** 项目列表数据 */
    projects: { type: Array, default: () => [] }
  },
  computed: {
    /** 将所有项目的里程碑展平为一维列表 */
    allMilestones() {
      const list = []
      this.projects.forEach(p => {
        p.milestones.forEach(m => {
          list.push({
            ...m,
            projectId: p.id,
            projectName: p.name
          })
        })
      })
      return list
    }
  },
  methods: {
    /** 里程碑状态对应的 Tag 类型 */
    getMilestoneTagType(status) {
      const map = {
        '已完成': 'success',
        '待完成': 'primary',
        '已逾期': 'danger'
      }
      return map[status] || 'info'
    }
  }
}
</script>

<style lang="scss" scoped>
/* 里程碑面板容器 */
.milestone-panel {
  background: #fff;
  border: 1px solid #e0e6f0;
  border-radius: 4px;
  padding: 16px;
  margin-top: 16px;
}

/* 面板标题 */
.panel-title {
  font-size: 14px;
  font-weight: bold;
  color: #1c3a6e;
  border-left: 3px solid #1c3a6e;
  padding-left: 8px;
  margin-bottom: 14px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

/* 灰色文字 */
.text-muted {
  color: #ccc;
}
</style>
