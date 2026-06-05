<template>
  <!-- 项目详情弹窗：展示项目完整信息 -->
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
            <label>招标单位</label>
            <span class="val">{{ project.owner }}</span>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="detail-item">
            <label>项目类型</label>
            <span class="val">{{ project.type }}</span>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="detail-item">
            <label>预算金额</label>
            <span class="val">¥{{ project.budget }} 万元</span>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="detail-item">
            <label>投标截止日期</label>
            <span class="val">{{ project.deadline }}</span>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="detail-item">
            <label>当前状态</label>
            <el-tag :type="project.statusType" size="mini" effect="light">{{ project.status }}</el-tag>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="detail-item">
            <label>项目负责人</label>
            <span class="val">{{ project.manager }}</span>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="detail-item">
            <label>参与成员</label>
            <span class="val">{{ project.members }}</span>
          </div>
        </el-col>
      </el-row>

      <!-- 完成进度区 -->
      <div class="section-title" style="margin-top: 14px;">完成进度</div>
      <div class="progress-section">
        <el-progress
          :percentage="project.progress"
          :stroke-width="10"
          :color="getProgressColor(project.progress)"
        />
      </div>

      <!-- 备注区 -->
      <div class="section-title" style="margin-top: 14px;">备注说明</div>
      <div class="remark-text">{{ project.remark }}</div>
    </div>

    <div slot="footer">
      <el-button size="small" @click="handleClose">关 闭</el-button>
    </div>
  </el-dialog>
</template>

<script>
export default {
  name: 'ProjectDetailModal',
  props: {
    /** 弹窗显示控制 */
    visible: { type: Boolean, default: false },
    /** 项目详情数据 */
    project: { type: Object, default: null }
  },
  methods: {
    /** 关闭弹窗，通知父组件 */
    handleClose() {
      this.$emit('update:visible', false)
    },

    /** 根据进度值返回颜色 */
    getProgressColor(progress) {
      if (progress >= 80) return '#3aad6e'
      if (progress >= 40) return '#4a7fc1'
      return '#e07b3a'
    }
  }
}
</script>

<style lang="scss" scoped>
/* 项目详情内容区 */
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
}

/* 进度区 */
.progress-section {
  padding: 4px 0 8px;
}

/* 备注文字 */
.remark-text {
  font-size: 12px;
  color: #555;
  line-height: 1.6;
  background: #f8f9fc;
  padding: 10px 12px;
  border-radius: 3px;
  border: 1px solid #edf0f5;
}
</style>
