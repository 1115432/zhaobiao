<template>
  <!-- 待办任务详情弹窗：展示待办完整信息及处理入口 -->
  <el-dialog
    :title="todo ? `${todo.typeLabel} · ${todo.title}` : '任务详情'"
    :visible="visible"
    width="560px"
    append-to-body
    @close="handleClose"
  >
    <div v-if="todo" class="todo-detail">
      <!-- 基本信息 -->
      <el-row :gutter="20" class="info-row">
        <el-col :span="12">
          <div class="info-item">
            <label>事项类型</label>
            <el-tag :type="typeColorMap[todo.type]" size="mini" effect="light">{{ todo.typeLabel }}</el-tag>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="info-item">
            <label>截止时间</label>
            <span :class="{ 'is-urgent': todo.urgent }">{{ todo.dueLabel }}</span>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="info-item">
            <label>发起人/来源</label>
            <span>{{ todo.from }}</span>
          </div>
        </el-col>
      </el-row>

      <!-- 事项说明 -->
      <div class="section-title">事项说明</div>
      <div class="desc-text">{{ todo.desc }}</div>
    </div>

    <div slot="footer">
      <el-button type="primary" size="small" @click="handleProcess">前往处理</el-button>
      <el-button size="small" @click="handleClose">关 闭</el-button>
    </div>
  </el-dialog>
</template>

<script>
export default {
  name: 'TodoDetailModal',
  props: {
    /** 弹窗显示控制 */
    visible: { type: Boolean, default: false },
    /** 待办任务数据 */
    todo: { type: Object, default: null }
  },
  data() {
    return {
      /** 任务类型对应标签颜色 */
      typeColorMap: {
        approval: 'danger',
        edit: 'warning',
        check: 'primary',
        submit: 'info'
      }
    }
  },
  methods: {
    /** 关闭弹窗 */
    handleClose() {
      this.$emit('update:visible', false)
    },

    /** 前往处理（根据待办类型跳转对应页面） */
    handleProcess() {
      const routeMap = {
        approval: '/collaboration/approval',
        edit: '/collaboration/edit',
        check: '/ai-assistant/check',
        submit: '/project/mine'
      }
      const target = routeMap[this.todo.type] || '/workspace/message'
      this.$router.push(target)
      this.handleClose()
    }
  }
}
</script>

<style lang="scss" scoped>
/* 待办详情内容 */
.todo-detail {
  padding: 4px 0;
}

/* 信息行 */
.info-row {
  margin-bottom: 12px;
}

/* 信息项 */
.info-item {
  display: flex;
  flex-direction: column;
  margin-bottom: 12px;

  label {
    font-size: 11px;
    color: #999;
    margin-bottom: 4px;
  }

  span {
    font-size: 13px;
    color: #333;
  }

  .is-urgent {
    color: #c45757;
    font-weight: bold;
  }
}

/* 分区标题 */
.section-title {
  font-size: 12px;
  font-weight: bold;
  color: #1c3a6e;
  border-left: 3px solid #1c3a6e;
  padding-left: 6px;
  margin-bottom: 8px;
}

/* 说明文字 */
.desc-text {
  font-size: 12px;
  color: #555;
  line-height: 1.8;
  background: #f8f9fc;
  padding: 12px 14px;
  border-radius: 3px;
  border: 1px solid #edf0f5;
}
</style>
