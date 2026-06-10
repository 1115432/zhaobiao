<template>
  <!-- 检查页整体评分条：环形评分 + 统计 + 检查时间 -->
  <div class="score-bar">
    <div class="score-main">
      <score-circle :score="totalScore" />
      <div class="score-info">
        <div><strong>综合检查评分：{{ totalScore }} 分</strong>（{{ scoreLabel }}）</div>
        <div class="score-hint">基于6个检查维度综合评定，建议修复高危问题后再提交</div>
      </div>
    </div>
    <div class="score-divider" />
    <div class="score-stats">
      <stat-card :value="errorCount" label="高危问题" status="fail" />
      <stat-card :value="warnCount" label="中级警告" status="warn" />
      <stat-card :value="okCount" label="低级提示" status="ok" />
    </div>
    <div class="check-time">
      最近检查：{{ checkTime }}<br>
      <span class="recheck-link" @click="$emit('recheck')">重新检查</span>
    </div>
  </div>
</template>

<script>
import ScoreCircle from './ScoreCircle'
import StatCard from './StatCard'

/**
 * 文件智能检查 - 整体评分条组件
 */
export default {
  name: 'CheckScoreBar',
  components: { ScoreCircle, StatCard },
  props: {
    totalScore: { type: Number, default: 0 },
    scoreLabel: { type: String, default: '' },
    errorCount: { type: Number, default: 0 },
    warnCount: { type: Number, default: 0 },
    okCount: { type: Number, default: 0 },
    checkTime: { type: String, default: '' }
  }
}
</script>

<style lang="scss" scoped>
.score-bar {
  background: #fff;
  border-bottom: 1px solid #e0e6f0;
  border-radius: 4px;
  padding: 14px 20px;
  display: flex;
  align-items: center;
  gap: 24px;
  margin-bottom: 16px;
}
.score-main { display: flex; align-items: center; gap: 12px; }
.score-info { font-size: 12px; color: #555; }
.score-info strong { color: #1c3a6e; font-size: 14px; }
.score-hint { margin-top: 4px; color: #aaa; font-size: 12px; }
.score-divider { width: 1px; height: 50px; background: #e0e6f0; }
.score-stats { display: flex; gap: 20px; }
.check-time { font-size: 12px; color: #aaa; margin-left: auto; text-align: right; }
.recheck-link { color: #4a7fc1; cursor: pointer; }
</style>
