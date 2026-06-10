<template>
  <!-- 投标文件生成 - 右侧 AI 助手面板 -->
  <div class="ai-panel">
    <div class="aip-header">
      <div class="aip-icon"><i class="el-icon-s-custom" /></div>
      <span class="aip-title">AI 助手</span>
    </div>
    <div class="aip-body">
      <div class="ai-card">
        <div class="ai-card-title"><span class="dot" />资质填充状态</div>
        <div class="ai-card-body">
          <div v-for="item in fillItems" :key="item.label" class="fill-item">
            <span class="fill-label">{{ item.label }}</span>
            <span class="fill-status" :class="item.status">{{ item.text }}</span>
          </div>
        </div>
      </div>
      <div class="ai-card">
        <div class="ai-card-title"><span class="dot" />偏离表摘要</div>
        <div class="ai-card-body">
          <ul>
            <li v-for="(line, idx) in deviationSummary" :key="idx" :style="line.style">{{ line.text }}</li>
          </ul>
          <button type="button" class="ai-action" @click="$emit('view-deviation')">查看完整偏离表</button>
          <button type="button" class="ai-action" @click="$emit('export-deviation')">导出偏离表</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
/**
 * 投标文件生成 - 右侧 AI 助手信息面板
 */
export default {
  name: 'GenerateAiPanel',
  props: {
    /** 当前生成任务ID，用于偏离表导出 */
    generateTaskId: { type: String, default: '' }
  },
  data() {
    return {
      fillItems: [
        { label: '施工总承包资质', status: 'ok', text: '已填充' },
        { label: '安全生产许可证', status: 'ok', text: '已填充' },
        { label: '类似业绩证明', status: 'ok', text: '已填充(3项)' },
        { label: '项目班子人员', status: 'warn', text: '部分缺失' }
      ],
      deviationSummary: [
        { text: '完全响应：4项' },
        { text: '正偏离：1项' },
        { text: '未响应：1项（BIM方案）', style: { color: '#c45757' } }
      ]
    }
  }
}
</script>

<style lang="scss" scoped>
.ai-panel {
  width: 240px; flex-shrink: 0; background: #fff;
  border-left: 1px solid #dce3ef; display: flex; flex-direction: column; overflow: hidden;
}
.aip-header {
  padding: 11px 14px; border-bottom: 1px solid #e8edf5;
  display: flex; align-items: center; gap: 6px; flex-shrink: 0;
}
.aip-icon {
  width: 22px; height: 22px; min-width: 22px; min-height: 22px;
  background: #e07b3a; border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  color: #fff; font-size: 12px; flex-shrink: 0; overflow: hidden;
}
.aip-title { font-size: 13px; font-weight: 700; color: #1c3a6e; }
.aip-body { flex: 1; overflow-y: auto; padding: 12px; }
.ai-card { background: #f7f9fc; border: 1px solid #e0e6f0; border-radius: 3px; padding: 10px; margin-bottom: 10px; }
.ai-card-title { font-size: 12px; font-weight: 600; color: #333; margin-bottom: 6px; display: flex; align-items: center; gap: 4px; }
.dot { width: 6px; height: 6px; border-radius: 50%; background: #e07b3a; flex-shrink: 0; }
.ai-card-body { font-size: 12px; color: #555; line-height: 1.6; }
.ai-card-body ul { padding-left: 16px; }
.ai-card-body li { margin-bottom: 3px; }
.ai-action {
  background: none; border: 1px solid #4a7fc1; color: #4a7fc1; padding: 3px 10px;
  border-radius: 2px; cursor: pointer; font-size: 11px; margin-top: 8px;
  display: block; width: 100%; text-align: center;
  &:hover { background: #eaf0fc; }
}
.fill-item { display: flex; align-items: center; justify-content: space-between; padding: 5px 0; border-bottom: 1px solid #f5f5f5; font-size: 12px; }
.fill-item:last-child { border-bottom: none; }
.fill-label { color: #555; flex: 1; }
.fill-status { font-size: 11px; font-weight: 600; }
.fill-status.ok { color: #27a65a; }
.fill-status.warn { color: #e07b3a; }
.fill-status.fail { color: #c45757; }
</style>
