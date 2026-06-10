<template>
  <!-- 检查报告摘要面板 -->
  <div class="report-panel">
    <div class="rp-title">
      检查报告摘要
      <el-button size="mini" @click="$emit('export')">导出完整报告</el-button>
    </div>
    <div class="rp-body">
      <div class="report-section">
        <div class="rs-hd">各维度评分详情</div>
        <div class="rs-bd">
          <div v-for="dim in dimensions" :key="dim.key" class="dim-row">
            <span class="dr-label">{{ dim.name }}</span>
            <span class="dr-score" :class="dim.status">{{ dim.score }} / 100</span>
          </div>
          <div v-if="scoreCoverageDim" class="dim-row">
            <span class="dr-label">{{ scoreCoverageDim.name }}</span>
            <span class="dr-score" :class="scoreCoverageDim.status">{{ scoreCoverageDim.score }} / 100</span>
          </div>
        </div>
      </div>

      <div v-if="coverage.length" class="report-section">
        <div class="rs-hd">评分点覆盖情况</div>
        <div class="rs-bd">
          <div v-for="(item, idx) in coverage" :key="idx" class="dim-row">
            <span class="dr-label">{{ item.label }}</span>
            <span class="dr-score" :class="item.status">{{ item.text }}</span>
          </div>
        </div>
      </div>

      <div class="report-section">
        <div class="rs-hd">AI 修复建议摘要</div>
        <div class="rs-bd">
          <ul>
            <li v-for="issue in highIssues" :key="issue.id" class="fix-item high">
              <strong>【必须修复】</strong>{{ issue.desc }} → {{ issue.fix }}
            </li>
            <li v-for="issue in medIssues" :key="issue.id" class="fix-item med">
              <strong>【建议修复】</strong>{{ issue.desc }}
            </li>
            <li v-for="issue in lowIssues" :key="issue.id" class="fix-item low">
              <strong>【可选优化】</strong>{{ issue.desc }}
            </li>
          </ul>
        </div>
      </div>

      <div v-if="history.length" class="report-section">
        <div class="rs-hd">历史检查对比</div>
        <div class="rs-bd">
          <div v-for="(h, idx) in history" :key="h.version" class="dim-row">
            <span class="dr-label">{{ idx === 0 ? '本次检查' : '上次检查' }}（{{ h.version }}）</span>
            <span class="dr-score" :class="idx === 0 ? 'warn' : 'fail'">{{ h.score }}分 / {{ h.issueCount }}项问题</span>
          </div>
          <div class="compare-hint">↑ 相较上次检查，得分提升 11 分，问题减少 5 项</div>
        </div>
      </div>

      <div class="report-actions">
        <el-button type="primary" size="small" @click="$emit('submit')">确认无误，提交审批</el-button>
        <el-button type="warning" size="small" @click="$emit('back-edit')">返回继续修改</el-button>
      </div>
    </div>
  </div>
</template>

<script>
/**
 * 文件智能检查 - 报告摘要面板
 */
export default {
  name: 'CheckReportPanel',
  props: {
    dimensions: { type: Array, default: () => [] },
    coverage: { type: Array, default: () => [] },
    issues: { type: Array, default: () => [] },
    history: { type: Array, default: () => [] },
    scoreCoverageDim: {
      type: Object,
      default: () => ({ name: '评分点覆盖分析', score: 80, status: 'warn' })
    }
  },
  computed: {
    highIssues() {
      return this.issues.filter(i => i.sev === 'high')
    },
    medIssues() {
      return this.issues.filter(i => i.sev === 'med')
    },
    lowIssues() {
      return this.issues.filter(i => i.sev === 'low')
    }
  }
}
</script>

<style lang="scss" scoped>
.report-panel {
  flex: 1; display: flex; flex-direction: column; overflow: hidden;
  background: #fff; border: 1px solid #e0e6f0; border-radius: 4px; padding: 14px 16px;
}
.rp-title {
  font-size: 13px; font-weight: 700; color: #1c3a6e; margin-bottom: 12px;
  display: flex; align-items: center; justify-content: space-between;
}
.rp-body { flex: 1; overflow-y: auto; }
.report-section { border: 1px solid #e0e6f0; border-radius: 3px; margin-bottom: 12px; overflow: hidden; }
.rs-hd { background: #f5f7fc; border-bottom: 1px solid #e0e6f0; padding: 8px 14px; font-size: 12px; font-weight: 600; color: #1c3a6e; }
.rs-bd { padding: 12px 14px; font-size: 12px; color: #555; line-height: 1.8; }
.rs-bd ul { padding-left: 18px; list-style: none; }
.dim-row { display: flex; align-items: center; justify-content: space-between; padding: 5px 0; border-bottom: 1px solid #f5f5f5; }
.dim-row:last-child { border-bottom: none; }
.dr-label { color: #555; }
.dr-score { font-weight: 700; }
.dr-score.ok { color: #27a65a; }
.dr-score.warn { color: #e07b3a; }
.dr-score.fail { color: #c45757; }
.compare-hint { margin-top: 8px; font-size: 12px; color: #27a65a; }
.fix-item { margin-bottom: 6px; }
.fix-item.high { color: #c45757; }
.fix-item.med { color: #e07b3a; }
.fix-item.low { color: #27a65a; }
.report-actions { padding: 14px 0; display: flex; gap: 8px; }
</style>
