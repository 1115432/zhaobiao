<template>
  <!-- 我的项目列表：展示当前用户参与的招投标项目 -->
  <panel-block title="我的项目">
    <template slot="actions">
      <!-- 状态筛选 -->
      <el-select
        v-model="statusFilter"
        size="mini"
        clearable
        placeholder="状态筛选"
        style="width: 100px;"
        @change="handleFilter"
      >
        <el-option label="进行中" value="进行中" />
        <el-option label="投标准备" value="投标准备" />
        <el-option label="审批中" value="审批中" />
        <el-option label="已中标" value="已中标" />
        <el-option label="方案制定" value="方案制定" />
      </el-select>
    </template>

    <el-table
      :data="filteredProjects"
      size="small"
      style="width: 100%"
      highlight-current-row
      @row-click="handleRowClick"
    >
      <el-table-column label="项目名称" min-width="220" show-overflow-tooltip>
        <template slot-scope="scope">
          <span class="project-name-link">{{ scope.row.name }}</span>
        </template>
      </el-table-column>

      <el-table-column label="状态" width="90" align="center">
        <template slot-scope="scope">
          <el-tag :type="scope.row.statusType" size="mini" effect="light">
            {{ scope.row.status }}
          </el-tag>
        </template>
      </el-table-column>

      <el-table-column label="完成进度" width="140">
        <template slot-scope="scope">
          <!-- 进度条 -->
          <div class="progress-wrap">
            <el-progress
              :percentage="scope.row.progress"
              :stroke-width="6"
              :show-text="false"
              :color="getProgressColor(scope.row.progress)"
              style="flex: 1;"
            />
            <span class="progress-text">{{ scope.row.progress }}%</span>
          </div>
        </template>
      </el-table-column>

      <el-table-column label="负责人" width="80" align="center" prop="manager" />

      <el-table-column label="截止日期" width="110" align="center" prop="deadline" />

      <el-table-column label="操作" width="80" align="center">
        <template slot-scope="scope">
          <el-button
            type="text"
            size="mini"
            @click.stop="$emit('open-detail', scope.row)"
          >详情</el-button>
        </template>
      </el-table-column>
    </el-table>
  </panel-block>
</template>

<script>
import PanelBlock from '../../components/PanelBlock'

export default {
  name: 'ProjectTable',
  components: { PanelBlock },
  props: {
    /** 项目列表数据 */
    projects: {
      type: Array,
      default: () => []
    }
  },
  data() {
    return {
      /** 状态筛选值 */
      statusFilter: ''
    }
  },
  computed: {
    /** 过滤后的项目列表 */
    filteredProjects() {
      if (!this.statusFilter) return this.projects
      return this.projects.filter(p => p.status === this.statusFilter)
    }
  },
  methods: {
    /** 筛选变化处理 */
    handleFilter() {
      this.$emit('filter', this.statusFilter)
    },

    /** 点击行触发详情（排除操作列按钮的点击以避免重复触发） */
    handleRowClick(row, column, event) {
      if (event && event.target && event.target.closest && event.target.closest('.el-button')) return
      this.$emit('open-detail', row)
    },

    /** 根据进度值返回进度条颜色 */
    getProgressColor(progress) {
      if (progress >= 80) return '#3aad6e'
      if (progress >= 40) return '#4a7fc1'
      return '#e07b3a'
    }
  }
}
</script>

<style lang="scss" scoped>
/* 项目名称链接样式 */
.project-name-link {
  color: #333;
  cursor: pointer;

  &:hover {
    color: #4a7fc1;
  }
}

/* 进度条包装 */
.progress-wrap {
  display: flex;
  align-items: center;
  gap: 6px;
}

/* 进度百分比文字 */
.progress-text {
  font-size: 11px;
  color: #888;
  width: 32px;
  text-align: right;
  flex-shrink: 0;
}
</style>
