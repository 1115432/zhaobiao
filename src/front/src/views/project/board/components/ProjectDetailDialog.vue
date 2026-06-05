<template>
  <!-- 项目详情弹窗：展示项目完整信息（看板视图点击卡片打开） -->
  <el-dialog
    :title="project ? project.name : '项目详情'"
    :visible="visible"
    width="680px"
    append-to-body
    @close="handleClose"
  >
    <div v-if="project" class="project-detail">
      <!-- 基本信息区 -->
      <div class="section-title">基本信息</div>
      <el-row :gutter="20" class="detail-grid">
        <el-col :span="12">
          <div class="detail-item">
            <label>项目编号</label>
            <span class="val">{{ project.code }}</span>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="detail-item">
            <label>当前状态</label>
            <el-tag :type="getStatusTagType(project.status)" size="mini" effect="light">{{ project.status }}</el-tag>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="detail-item">
            <label>招标单位</label>
            <span class="val">{{ project.client }}</span>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="detail-item">
            <label>预算金额</label>
            <span class="val budget">{{ project.budget ? project.budget.toLocaleString() : '—' }} 万元</span>
            <span v-if="project.bidAmount" class="val bid-amount">中标：{{ project.bidAmount.toLocaleString() }} 万元</span>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="detail-item">
            <label>负责人</label>
            <span class="val">{{ project.manager }}</span>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="detail-item">
            <label>优先级</label>
            <span class="val">{{ project.priority }}</span>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="detail-item">
            <label>创建时间</label>
            <span class="val">{{ project.createdTime }}</span>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="detail-item">
            <label>投标截止</label>
            <span class="val deadline">{{ project.deadline }}</span>
          </div>
        </el-col>
        <el-col :span="24">
          <div class="detail-item">
            <label>当前阶段</label>
            <span class="val">{{ project.stage }}</span>
          </div>
        </el-col>
        <el-col :span="24">
          <div class="detail-item">
            <label>项目摘要</label>
            <span class="val desc">{{ project.description }}</span>
          </div>
        </el-col>
      </el-row>

      <!-- 项目成员区 -->
      <div class="section-title" style="margin-top: 14px;">项目成员</div>
      <div class="member-tags">
        <span
          v-for="m in project.members"
          :key="m.userId"
          class="member-tag"
        >{{ m.name }}（{{ m.role }}）</span>
      </div>

      <!-- 关键里程碑区 -->
      <div class="section-title" style="margin-top: 14px;">关键里程碑</div>
      <el-table :data="project.milestones" size="mini" style="width: 100%">
        <el-table-column label="日期" width="110" prop="planDate" />
        <el-table-column label="节点" min-width="140" prop="name" />
        <el-table-column label="状态" width="90" align="center">
          <template slot-scope="scope">
            <el-tag :type="getMilestoneTagType(scope.row.status)" size="mini" effect="light">{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div slot="footer">
      <el-button size="small" @click="handleClose">关 闭</el-button>
    </div>
  </el-dialog>
</template>

<script>
import { STATUS_TAG_MAP } from '@/constants/project'

export default {
  name: 'BoardProjectDetailDialog',
  props: {
    /** 弹窗显示控制 */
    visible: { type: Boolean, default: false },
    /** 项目详情数据 */
    project: { type: Object, default: null }
  },
  methods: {
    /** 关闭弹窗 */
    handleClose() {
      this.$emit('update:visible', false)
    },

    /** 获取状态 Tag 类型 */
    getStatusTagType(status) {
      return STATUS_TAG_MAP[status] || 'info'
    },

    /** 里程碑状态 Tag 类型 */
    getMilestoneTagType(status) {
      const map = { '已完成': 'success', '待完成': 'primary', '已逾期': 'danger' }
      return map[status] || 'info'
    }
  }
}
</script>

<style lang="scss" scoped>
/* 详情内容区 */
.project-detail {
  padding: 4px 0;
}

/* 分区标题 */
.section-title {
  font-size: 12px;
  font-weight: bold;
  color: #1c3a6e;
  border-left: 3px solid #1c3a6e;
  padding-left: 6px;
  margin-bottom: 10px;
}

/* 信息网格 */
.detail-grid {
  margin-bottom: 4px;
}

/* 详情项 */
.detail-item {
  display: flex;
  flex-direction: column;
  margin-bottom: 12px;

  label {
    font-size: 11px;
    color: #999;
    margin-bottom: 3px;
  }

  .val {
    font-size: 13px;
    color: #333;
  }

  .budget {
    font-weight: bold;
    color: #1c3a6e;
  }

  .bid-amount {
    font-weight: bold;
    color: #52c41a;
    margin-left: 8px;
  }

  .deadline {
    color: #fa8c16;
    font-weight: 600;
  }

  .desc {
    line-height: 1.6;
    color: #555;
  }
}

/* 成员标签区 */
.member-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

/* 单个成员标签 */
.member-tag {
  background: #f0f4fc;
  padding: 2px 8px;
  border-radius: 10px;
  font-size: 11px;
  display: inline-block;
}
</style>
