<template>
  <!-- 状态变更弹窗：选择目标状态并填写变更原因 -->
  <el-dialog
    title="变更项目状态"
    :visible="visible"
    width="520px"
    append-to-body
    @close="handleClose"
  >
    <div v-if="project" class="status-change-content">
      <div class="current-status">
        当前项目：<strong>{{ project.name }}</strong>
        <el-tag :type="getStatusTagType(project.status)" size="mini" effect="light" style="margin-left: 8px;">{{ project.status }}</el-tag>
      </div>

      <div class="status-options">
        <div class="option-label">选择目标状态：</div>
        <div class="option-list">
          <div
            v-for="s in availableStatuses"
            :key="s"
            class="status-option"
            :class="{ selected: selectedStatus === s }"
            @click="selectedStatus = s"
          >
            <div class="option-inner">
              <div class="option-dot" :class="`dot-${s}`"></div>
              <div class="option-text">{{ s }}</div>
            </div>
          </div>
        </div>
      </div>

      <el-form label-width="80px" size="small" style="margin-top: 16px;">
        <el-form-item label="变更原因">
          <el-input
            v-model="reason"
            type="textarea"
            :rows="3"
            placeholder="请输入状态变更原因"
          />
        </el-form-item>
      </el-form>
    </div>

    <div slot="footer">
      <el-button type="primary" size="small" :disabled="!selectedStatus" @click="handleConfirm">确认变更</el-button>
      <el-button size="small" @click="handleClose">取 消</el-button>
    </div>
  </el-dialog>
</template>

<script>
import { changeProjectStatus } from '@/api/project'
import { STATUS_LIST, STATUS_TAG_MAP, STATUS_TRANSITIONS } from '@/constants/project'

export default {
  name: 'StatusChangeDialog',
  props: {
    /** 弹窗显示控制 */
    visible: { type: Boolean, default: false },
    /** 目标项目 */
    project: { type: Object, default: null }
  },
  data() {
    return {
      /** 选中的目标状态 */
      selectedStatus: '',
      /** 变更原因 */
      reason: '',
      /** 提交中 */
      submitting: false
    }
  },
  computed: {
    /** 可选的目标状态列表（根据状态流转规则过滤） */
    availableStatuses() {
      if (!this.project) return STATUS_LIST
      const allowed = STATUS_TRANSITIONS[this.project.status]
      return allowed || []
    }
  },
  watch: {
    /** 项目变化时重置选择 */
    project() {
      this.selectedStatus = ''
      this.reason = ''
    }
  },
  methods: {
    /** 获取状态 Tag 类型 */
    getStatusTagType(status) {
      return STATUS_TAG_MAP[status] || 'info'
    },

    /** 确认变更 */
    handleConfirm() {
      if (!this.selectedStatus) {
        this.$message.warning('请选择目标状态')
        return
      }
      this.submitting = true
      changeProjectStatus(this.project.id, {
        toStatus: this.selectedStatus,
        reason: this.reason
      }).then(() => {
        this.$message.success(`状态已变更为：${this.selectedStatus}`)
        this.$emit('confirmed', {
          toStatus: this.selectedStatus,
          reason: this.reason
        })
        this.handleClose()
      }).catch(() => {
        this.$message.error('状态变更失败，请重试')
      }).finally(() => {
        this.submitting = false
      })
    },

    /** 关闭弹窗 */
    handleClose() {
      this.selectedStatus = ''
      this.reason = ''
      this.$emit('update:visible', false)
    }
  }
}
</script>

<style lang="scss" scoped>
/* 当前状态提示 */
.current-status {
  font-size: 13px;
  color: #333;
  margin-bottom: 16px;

  strong { color: #1c3a6e; }
}

/* 选项标签 */
.option-label {
  font-size: 12px;
  color: #666;
  margin-bottom: 8px;
}

/* 选项列表 */
.option-list {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

/* 单个选项 */
.status-option {
  border: 1px solid #e0e6f0;
  border-radius: 4px;
  padding: 8px 16px;
  cursor: pointer;
  transition: all 0.15s;

  &:hover {
    border-color: #4a7fc1;
  }

  &.selected {
    border-color: #4a7fc1;
    background: #f0f4fc;
    box-shadow: 0 0 0 2px rgba(74, 127, 193, 0.18);
  }
}

/* 选项内部 */
.option-inner {
  display: flex;
  align-items: center;
  gap: 6px;
}

/* 选项圆点 */
.option-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;

  &.dot-进行中 { background: #1890ff; }
  &.dot-已中标 { background: #52c41a; }
  &.dot-未中标 { background: #fa8c16; }
  &.dot-已放弃 { background: #8c8c8c; }
  &.dot-归档 { background: #722ed1; }
}

/* 选项文字 */
.option-text {
  font-size: 12px;
  color: #333;
}
</style>
