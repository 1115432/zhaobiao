<template>
  <!-- 存储容量进度条：展示租户已用/总量 -->
  <div class="capacity-bar">
    <span class="cap-label">存储容量</span>
    <div class="cap-track">
      <div class="cap-fill" :style="{ width: capacity.percent + '%' }" />
    </div>
    <span class="cap-text">已用 {{ capacity.usedGb }} GB / 总量 {{ capacity.totalGb }} GB</span>
    <el-tag :type="percentTagType" size="mini">{{ capacity.percent }}%</el-tag>
  </div>
</template>

<script>
export default {
  name: 'CapacityBar',
  props: {
    /** 容量数据：usedGb / totalGb / percent */
    capacity: {
      type: Object,
      required: true
    }
  },
  computed: {
    /** 根据使用率返回预警 Tag 颜色（≥60% 预警，对齐售前原型） */
    percentTagType() {
      if (this.capacity.percent >= 90) return 'danger'
      if (this.capacity.percent >= 60) return 'warning'
      return 'success'
    }
  }
}
</script>

<style lang="scss" scoped>
.capacity-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 14px;
  background: #fff;
  border: 1px solid #e0e6f0;
  border-radius: 4px;
  margin-bottom: 12px;
  font-size: 12px;
  color: #555;
}

.cap-label {
  white-space: nowrap;
  color: #666;
}

.cap-track {
  flex: 1;
  height: 8px;
  background: #eee;
  border-radius: 4px;
  overflow: hidden;
}

.cap-fill {
  height: 100%;
  background: #8a5fc8;
  border-radius: 4px;
  transition: width 0.3s;
}

.cap-text {
  white-space: nowrap;
  color: #888;
}
</style>
