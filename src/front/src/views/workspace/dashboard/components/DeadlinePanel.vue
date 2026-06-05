<template>
  <!-- 截止日期预警面板：展示即将到期的关键节点 -->
  <panel-block title="截止预警">

    <div class="deadline-list">
      <div
        v-for="item in deadlines"
        :key="item.id"
        class="dl-item"
      >
        <!-- 紧急程度颜色竖条 -->
        <div class="dl-bar" :class="`dl-bar--${item.level}`"></div>

        <div class="dl-info">
          <div class="dl-name">{{ item.name }}</div>
          <div class="dl-type">{{ item.type }}</div>
        </div>

        <div class="dl-right">
          <div class="dl-date">{{ item.deadline }}</div>
          <!-- 剩余天数标签 -->
          <el-tag
            :type="item.level === 'danger' ? 'danger' : 'warning'"
            size="mini"
            effect="plain"
          >
            剩余{{ item.daysLeft }}天
          </el-tag>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-if="deadlines.length === 0" class="empty-state">
        <i class="el-icon-circle-check" style="font-size: 28px; color: #ccc;"></i>
        <span>暂无到期预警</span>
      </div>
    </div>
  </panel-block>
</template>

<script>
import PanelBlock from '../../components/PanelBlock'

export default {
  name: 'DeadlinePanel',
  components: { PanelBlock },
  props: {
    /** 截止预警列表数据 */
    deadlines: {
      type: Array,
      default: () => []
    }
  }
}
</script>

<style lang="scss" scoped>
/* 预警列表容器 */
.deadline-list {
  max-height: 200px;
  overflow-y: auto;
}

/* 单条预警 */
.dl-item {
  padding: 10px 16px;
  border-bottom: 1px solid #f0f3f8;
  display: flex;
  align-items: center;
  gap: 12px;

  &:last-child { border-bottom: none; }
}

/* 紧急程度竖条 */
.dl-bar {
  width: 4px;
  height: 36px;
  border-radius: 2px;
  flex-shrink: 0;

  &--danger  { background: #c45757; }
  &--warning { background: #e07b3a; }
}

/* 项目信息 */
.dl-info {
  flex: 1;
  min-width: 0;
}

/* 项目名称 */
.dl-name {
  font-size: 12px;
  color: #333;
  font-weight: 500;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 截止类型 */
.dl-type {
  font-size: 11px;
  color: #999;
  margin-top: 2px;
}

/* 右侧信息 */
.dl-right {
  text-align: right;
  flex-shrink: 0;
}

/* 截止日期 */
.dl-date {
  font-size: 11px;
  color: #555;
  margin-bottom: 4px;
}

/* 空状态 */
.empty-state {
  padding: 24px;
  text-align: center;
  color: #ccc;
  font-size: 12px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}
</style>
