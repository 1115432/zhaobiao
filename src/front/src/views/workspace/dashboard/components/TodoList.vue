<template>
  <!-- 待办任务列表：按类型展示当前用户的待处理事项 -->
  <panel-block title="我的待办">

    <div class="todo-list">
      <div
        v-for="item in todos"
        :key="item.id"
        class="todo-item"
        :class="{ 'todo-item--urgent': item.urgent }"
        @click="$emit('open-detail', item)"
      >
        <!-- 任务类型图标 -->
        <div class="todo-badge" :class="`todo-badge--${item.type}`">
          <i :class="typeIconMap[item.type]"></i>
        </div>

        <div class="todo-content">
          <div class="todo-title">{{ item.title }}</div>
          <div class="todo-meta">
            <el-tag :type="typeColorMap[item.type]" size="mini" effect="light">
              {{ item.typeLabel }}
            </el-tag>
            <span class="todo-from">发起：{{ item.from }}</span>
          </div>
        </div>

        <!-- 截止时间 -->
        <div class="todo-due" :class="{ 'is-urgent': item.urgent }">
          {{ item.dueLabel }}
        </div>
      </div>

      <!-- 空状态 -->
      <div v-if="todos.length === 0" class="empty-state">
        <i class="el-icon-circle-check" style="font-size: 32px; color: #ccc;"></i>
        <span>暂无待处理事项</span>
      </div>
    </div>
  </panel-block>
</template>

<script>
import PanelBlock from '../../components/PanelBlock'

export default {
  name: 'TodoList',
  components: { PanelBlock },
  props: {
    /** 待办列表数据 */
    todos: {
      type: Array,
      default: () => []
    }
  },
  data() {
    return {
      /** 任务类型对应图标 */
      typeIconMap: {
        approval: 'el-icon-document-checked',
        edit: 'el-icon-edit',
        check: 'el-icon-search',
        submit: 'el-icon-upload2'
      },
      /** 任务类型对应标签颜色 */
      typeColorMap: {
        approval: 'danger',
        edit: 'warning',
        check: 'primary',
        submit: 'info'
      }
    }
  }
}
</script>

<style lang="scss" scoped>
/* 待办列表容器 */
.todo-list {
  max-height: 260px;
  overflow-y: auto;
}

/* 单条待办 */
.todo-item {
  padding: 10px 14px;
  border-bottom: 1px solid #f0f3f8;
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  transition: background 0.1s;

  &:last-child { border-bottom: none; }

  &:hover { background: #f8fafd; }

  &--urgent { border-left: 3px solid #c45757; }
}

/* 任务类型图标 */
.todo-badge {
  width: 28px;
  height: 28px;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  flex-shrink: 0;

  &--approval { background: #fdecea; color: #c45757; }
  &--edit     { background: #fef3e8; color: #e07b3a; }
  &--check    { background: #e8f0fc; color: #4a7fc1; }
  &--submit   { background: #f3eefb; color: #8a5fc8; }
}

/* 待办内容 */
.todo-content {
  flex: 1;
  min-width: 0;
}

/* 待办标题 */
.todo-title {
  font-size: 12px;
  color: #333;
  margin-bottom: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 元信息 */
.todo-meta {
  display: flex;
  align-items: center;
  gap: 8px;
}

/* 发起人 */
.todo-from {
  font-size: 11px;
  color: #aaa;
}

/* 截止时间 */
.todo-due {
  font-size: 11px;
  color: #888;
  white-space: nowrap;
  flex-shrink: 0;

  &.is-urgent {
    color: #c45757;
    font-weight: bold;
  }
}

/* 空状态 */
.empty-state {
  padding: 30px;
  text-align: center;
  color: #ccc;
  font-size: 12px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}
</style>
