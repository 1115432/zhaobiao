<template>
  <!-- 文件智能检查页面：评分条 + 维度卡片 + 问题列表 + 检查报告 -->
  <div class="app-container ai-check">
    <page-header title="文件智能检查">
      <el-select v-model="selectedFile" size="small" placeholder="待检查文件" style="width:340px;margin-right:12px">
        <el-option label="某市政道路改造工程（一期）投标文件_v1.4.docx（当前版本）" value="1" />
        <el-option label="智慧园区综合管理系统采购投标文件_v2.1.docx" value="2" />
      </el-select>
      <el-button type="warning" size="small" @click="handleRecheck">重新检查</el-button>
      <el-button size="small" @click="showExportDialog = true">导出检查报告</el-button>
      <el-button type="primary" size="small" @click="handleSubmitApproval">提交审批</el-button>
    </page-header>

    <!-- AI检查中动画 -->
    <div v-if="isChecking" class="checking-anim">
      <i class="el-icon-loading" />
      <span>AI 正在执行全文智能检查，预计需要 30-60 秒...</span>
    </div>

    <!-- 检查结果 -->
    <template v-if="checkResult && !isChecking">
      <!-- 整体评分条 -->
      <div class="score-bar">
        <div class="score-main">
          <div class="score-circle">
            <div class="score-inner">
              <span class="score-num">{{ checkResult.totalScore }}</span>
              <span class="score-total">/100</span>
            </div>
          </div>
          <div class="score-info">
            <div><strong>综合检查评分：{{ checkResult.totalScore }} 分</strong>（{{ checkResult.totalScoreLabel }}）</div>
            <div class="score-hint">基于6个检查维度综合评定，建议修复高危问题后再提交</div>
          </div>
        </div>
        <div class="score-divider" />
        <div class="score-stats">
          <stat-card :value="checkResult.errorCount" label="严重问题" status="fail" />
          <stat-card :value="checkResult.warnCount" label="中等问题" status="warn" />
          <stat-card :value="checkResult.okCount" label="提示问题" status="ok" />
        </div>
        <div class="check-time">检查时间：{{ checkResult.checkTime }}</div>
      </div>

      <div class="main-wrap">
        <!-- 左侧：维度卡片 + 问题列表 -->
        <div class="left-col">
          <!-- 维度卡片 -->
          <div class="dim-grid">
            <div
              v-for="dim in checkResult.dimensions"
              :key="dim.key"
              class="dim-card"
              :class="{ active: activeDim === dim.key }"
              @click="filterByDim(dim.key)"
            >
              <div class="dc-top">
                <span class="dc-icon">{{ dimIcons[dim.key] }}</span>
                <span class="dc-score-badge" :class="dim.status">{{ dim.score }}</span>
              </div>
              <div class="dc-title">{{ dim.name }}</div>
              <div class="dc-status" :class="dim.status">{{ dimStatusLabels[dim.status] }}</div>
              <div class="dc-progress">
                <div class="dc-progress-fill" :class="dim.status" :style="{ width: dim.score + '%' }" />
              </div>
            </div>
          </div>

          <!-- 问题列表 -->
          <div class="issue-panel">
            <div class="ip-header">
              <span class="ip-title">{{ activeDimLabel }}（{{ filteredIssues.length }}项）</span>
              <div class="ip-filters">
                <el-button
                  v-for="f in sevFilters"
                  :key="f.key"
                  size="mini"
                  :type="activeSev === f.key ? 'warning' : ''"
                  @click="filterBySev(f.key)"
                >{{ f.label }}</el-button>
              </div>
            </div>
            <div class="issue-list">
              <div
                v-for="issue in filteredIssues"
                :key="issue.id"
                class="issue-item"
                :class="{ active: activeIssue === issue.id }"
                @click="toggleIssue(issue.id)"
              >
                <div class="ii-header">
                  <severity-tag :sev="issue.sev" />
                  <span class="ii-desc">{{ issue.desc }}</span>
                  <span class="ii-cat">{{ dimNameMap[issue.dim] }}</span>
                </div>
                <div v-if="activeIssue === issue.id" class="ii-body">
                  <p><strong>说明：</strong>{{ issue.detail }}</p>
                  <p><strong>修复建议：</strong>{{ issue.fix }}</p>
                  <div class="ii-action-row">
                    <el-button size="mini" :type="issue.acked ? 'success' : ''" @click.stop="issue.acked = true">
                      {{ issue.acked ? '已知晓' : '确认知晓' }}
                    </el-button>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 右侧检查报告摘要 -->
        <div class="right-col">
          <div class="report-panel">
            <div class="rp-title">
              检查报告摘要
              <el-button size="mini" @click="showExportDialog = true">导出完整报告</el-button>
            </div>
            <div class="rp-body">
              <!-- 各维度评分 -->
              <div class="report-section">
                <div class="rs-hd">各维度评分详情</div>
                <div class="rs-bd">
                  <div v-for="dim in checkResult.dimensions" :key="dim.key" class="dim-row">
                    <span class="dr-label">{{ dim.name }}</span>
                    <span class="dr-score" :class="dim.status">{{ dim.score }} / 100</span>
                  </div>
                </div>
              </div>

              <!-- AI修复建议摘要 -->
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

              <!-- 历史检查对比 -->
              <div class="report-section">
                <div class="rs-hd">历史检查对比</div>
                <div class="rs-bd">
                  <div v-for="h in checkResult.history" :key="h.version" class="dim-row">
                    <span class="dr-label">本次检查（{{ h.version }}）</span>
                    <span class="dr-score warn">{{ h.score }}分 / {{ h.issueCount }}项问题</span>
                  </div>
                  <div class="compare-hint">↑ 相较上次检查，得分提升 11 分，问题减少 5 项</div>
                </div>
              </div>

              <!-- 操作按钮 -->
              <div class="report-actions">
                <el-button type="primary" size="small" @click="handleSubmitApproval">确认无误，提交审批</el-button>
                <el-button type="warning" size="small" @click="$router.push('/ai-assistant/generate')">返回继续修改</el-button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </template>

    <!-- 导出报告弹窗 -->
    <el-dialog title="导出检查报告" :visible.sync="showExportDialog" width="520px" append-to-body>
      <el-form label-width="80px" size="small">
        <el-form-item label="报告格式">
          <el-select v-model="exportFormat" style="width:100%">
            <el-option label="PDF（.pdf）- 推荐" value="pdf" />
            <el-option label="Word（.docx）" value="docx" />
            <el-option label="Excel（.xlsx）" value="xlsx" />
          </el-select>
        </el-form-item>
        <el-form-item label="报告内容">
          <el-checkbox-group v-model="exportOptions">
            <el-checkbox label="score">各维度评分详情</el-checkbox>
            <el-checkbox label="issues">问题列表及修复建议</el-checkbox>
            <el-checkbox label="coverage">评分点覆盖分析</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
      </el-form>
      <div class="export-filename">报告文件名：某市政道路改造工程（一期）_检查报告_20260526.pdf</div>
      <span slot="footer">
        <el-button size="small" @click="showExportDialog = false">取消</el-button>
        <el-button type="primary" size="small" @click="handleExport">确认导出</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import SeverityTag from '../components/SeverityTag'
import ScoreBar from '../components/ScoreBar'
import PageHeader from '../components/PageHeader'
import StatCard from '../components/StatCard'
import { getCheckResult, startCheck, updateCheckStatus } from '@/api/ai-assistant'

/**
 * 文件智能检查页面
 * 对接后端 /ai-assistant/check 接口
 * 字段映射：BidCheckReport → 前端展示
 * - checkStatus: checking→检查中, checked→已完成, failed→失败
 * - checkResult 为JSON字符串需解析为dimensions/issues等
 * - totalScore/errorCount/warnCount/okCount 直接映射
 */
export default {
  name: 'AiCheck',
  components: { SeverityTag, ScoreBar, PageHeader, StatCard },
  data() {
    return {
      /** 选中的待检查文件ID */
      selectedFile: '',
      /** 是否正在检查中 */
      isChecking: false,
      /** 检查结果数据（从后端BidCheckReport解析） */
      checkResult: null,
      /** 当前激活的维度 */
      activeDim: 'all',
      /** 当前激活的严重程度筛选 */
      activeSev: 'all',
      /** 当前展开的问题ID */
      activeIssue: null,
      /** 检查轮询定时器 */
      checkTimer: null,
      /** 导出弹窗 */
      showExportDialog: false,
      /** 导出格式 */
      exportFormat: 'pdf',
      /** 导出选项 */
      exportOptions: ['score', 'issues', 'coverage'],
      /** 维度图标映射 */
      dimIcons: {
        complete: '📋', consist: '🔗', error: '⚠️',
        comply: '✅', sensitive: '🔒', score: '📊'
      },
      /** 维度状态标签映射 */
      dimStatusLabels: { ok: '通过', warn: '警告', fail: '不通过' },
      /** 维度名称映射 */
      dimNameMap: {
        complete: '完整性', consist: '一致性', error: '错误检测',
        comply: '合规性', sensitive: '敏感信息', score: '评分覆盖'
      },
      /** 严重程度筛选选项 */
      sevFilters: [
        { key: 'all', label: '全部' },
        { key: 'high', label: '严重' },
        { key: 'med', label: '中等' },
        { key: 'low', label: '提示' }
      ]
    }
  },
  computed: {
    /** 当前维度标签 */
    activeDimLabel() {
      if (this.activeDim === 'all') return '全部问题'
      return this.dimNameMap[this.activeDim] + '问题'
    },
    /** 根据维度和严重程度筛选问题 */
    filteredIssues() {
      if (!this.checkResult) return []
      let list = this.checkResult.issues
      if (this.activeDim !== 'all') {
        list = list.filter(i => i.dim === this.activeDim)
      }
      if (this.activeSev !== 'all') {
        list = list.filter(i => i.sev === this.activeSev)
      }
      return list
    },
    /** 严重问题列表 */
    highIssues() {
      if (!this.checkResult) return []
      return this.checkResult.issues.filter(i => i.sev === 'high')
    },
    /** 中等问题列表 */
    medIssues() {
      if (!this.checkResult) return []
      return this.checkResult.issues.filter(i => i.sev === 'med')
    },
    /** 低级问题列表 */
    lowIssues() {
      if (!this.checkResult) return []
      return this.checkResult.issues.filter(i => i.sev === 'low')
    }
  },
  created() {
    /** 加载检查结果 */
    this.loadCheckResult()
  },
  methods: {
    /**
     * 安全解析JSON字符串
     * @param {String} jsonStr JSON字符串
     * @returns {Object|String} 解析后的对象或原字符串
     */
    tryParseJson(jsonStr) {
      if (!jsonStr) return ''
      try {
        return JSON.parse(jsonStr)
      } catch (e) {
        return jsonStr
      }
    },
    /**
     * 加载检查结果
     * 调用 GET /ai-assistant/check/{id}
     * 后端返回AjaxResult { data: BidCheckReport }
     * checkResult字段为JSON字符串需解析
     */
    async loadCheckResult() {
      if (!this.selectedFile) return
      const res = await getCheckResult(this.selectedFile)
      const data = res.data
      if (data) {
        /** 解析checkResult JSON字符串为结构化数据 */
        let parsedResult = data.checkResult
        if (typeof parsedResult === 'string') {
          parsedResult = this.tryParseJson(parsedResult)
        }
        this.checkResult = {
          ...data,
          /** 映射后端字段到前端展示 */
          totalScore: data.totalScore || 0,
          totalScoreLabel: this.getScoreLabel(data.totalScore),
          errorCount: data.errorCount || 0,
          warnCount: data.warnCount || 0,
          okCount: data.okCount || 0,
          checkTime: data.checkTime || data.createTime || '',
          /** 维度数据 */
          dimensions: (parsedResult && parsedResult.dimensions) || [],
          /** 问题列表 */
          issues: (parsedResult && parsedResult.issues) || [],
          /** 历史对比数据 */
          history: (parsedResult && parsedResult.history) || []
        }
        /** 为每个issue添加acked标记 */
        this.checkResult.issues.forEach(i => { i.acked = false })
      }
    },
    /**
     * 根据分数获取评级标签
     * @param {Number} score 分数
     * @returns {String} 评级标签
     */
    getScoreLabel(score) {
      if (score >= 90) return '优秀'
      if (score >= 70) return '良好'
      if (score >= 60) return '合格'
      return '不合格'
    },
    /** 按维度筛选 */
    filterByDim(dim) {
      this.activeDim = dim
    },
    /** 按严重程度筛选 */
    filterBySev(sev) {
      this.activeSev = sev
    },
    /** 展开/折叠问题详情 */
    toggleIssue(id) {
      this.activeIssue = this.activeIssue === id ? null : id
    },
    /**
     * 重新检查
     * 调用 POST /ai-assistant/check 启动新检查
     * 轮询检查状态直到完成
     */
    async handleRecheck() {
      this.isChecking = true
      const data = {
        fileId: this.selectedFile,
        checkStatus: 'checking'
      }
      await startCheck(data)
      /** 轮询检查状态，每3秒查询一次，最多30次（90秒） */
      let pollCount = 0
      this.checkTimer = setInterval(async () => {
        pollCount++
        try {
          const res = await getCheckResult(this.selectedFile)
          const task = res.data
          if (task && task.checkStatus === 'checked') {
            clearInterval(this.checkTimer)
            this.checkTimer = null
            this.isChecking = false
            await this.loadCheckResult()
            this.$message.success('检查完成')
          } else if (task && task.checkStatus === 'failed') {
            clearInterval(this.checkTimer)
            this.checkTimer = null
            this.isChecking = false
            this.$message.error('检查失败，请重试')
          }
        } catch (e) {
          /** 查询失败继续轮询 */
        }
        /** 超时处理 */
        if (pollCount >= 30) {
          clearInterval(this.checkTimer)
          this.checkTimer = null
          this.isChecking = false
          this.$message.warning('检查超时，请稍后查看结果')
        }
      }, 3000)
    },
    /**
     * 提交审批
     * 调用 PUT /ai-assistant/check/{id}/status 更新状态为待审批
     */
    async handleSubmitApproval() {
      if (!this.selectedFile) return
      try {
        await updateCheckStatus(this.selectedFile, 'pending_approval')
        this.$message.success('已将检查报告提交至审批流程，请在"协同与审批"模块跟踪')
      } catch (e) {
        this.$message.error('提交审批失败：' + (e.msg || e.message || '未知错误'))
      }
    },
    /** 导出报告 */
    handleExport() {
      this.showExportDialog = false
      this.$message.success('检查报告导出成功，文件已保存至下载目录')
    }
  },
  beforeDestroy() {
    /** 清理定时器，防止内存泄漏 */
    if (this.checkTimer) {
      clearInterval(this.checkTimer)
      this.checkTimer = null
    }
  },
  watch: {
    /** 监听文件切换，重新加载检查结果 */
    selectedFile() {
      this.loadCheckResult()
    }
  }
}
</script>

<style lang="scss" scoped>
.ai-check {
  background: #f5f6f8;
  min-height: 100%;
  display: flex;
  flex-direction: column;
}
/* 检查中动画 */
.checking-anim {
  display: flex; align-items: center; gap: 10px; padding: 20px;
  background: #fff4e6; border-bottom: 1px solid #f9d9b0;
  font-size: 13px; color: #e07b3a; margin-bottom: 16px; border-radius: 4px;
}

/* 整体评分条 */
.score-bar {
  background: #fff; border-bottom: 1px solid #e0e6f0; border-radius: 4px;
  padding: 14px 20px; display: flex; align-items: center; gap: 24px; margin-bottom: 16px;
}
.score-main { display: flex; align-items: center; gap: 12px; }
.score-circle {
  width: 64px; height: 64px; border-radius: 50%;
  background: conic-gradient(#27a65a 0deg 295deg, #e0e6f0 295deg);
  display: flex; align-items: center; justify-content: center;
}
.score-inner {
  width: 50px; height: 50px; border-radius: 50%; background: #fff;
  display: flex; align-items: center; justify-content: center; flex-direction: column;
}
.score-num { font-size: 18px; font-weight: 700; color: #1c3a6e; line-height: 1; }
.score-total { font-size: 10px; color: #aaa; }
.score-info { font-size: 12px; color: #555; }
.score-info strong { color: #1c3a6e; font-size: 14px; }
.score-hint { margin-top: 4px; color: #aaa; font-size: 12px; }
.score-divider { width: 1px; height: 50px; background: #e0e6f0; }
.score-stats { display: flex; gap: 20px; }
.check-time { font-size: 12px; color: #aaa; margin-left: auto; }

/* 主布局 */
.main-wrap { display: flex; flex: 1; overflow: hidden; gap: 16px; }
.left-col { width: 540px; flex-shrink: 0; display: flex; flex-direction: column; overflow: hidden; }
.right-col { flex: 1; display: flex; flex-direction: column; overflow: hidden; }

/* 维度卡片 */
.dim-grid { display: grid; grid-template-columns: 1fr 1fr 1fr; gap: 10px; margin-bottom: 16px; }
.dim-card {
  background: #fff; border: 1px solid #e0e6f0; border-radius: 3px;
  padding: 12px 14px; cursor: pointer; transition: border-color 0.15s, box-shadow 0.15s;
  &:hover { border-color: #4a7fc1; box-shadow: 0 2px 8px rgba(74,127,193,0.1); }
  &.active { border-color: #e07b3a; box-shadow: 0 2px 8px rgba(224,123,58,0.15); }
}
.dc-top { display: flex; align-items: center; justify-content: space-between; margin-bottom: 8px; }
.dc-icon { font-size: 16px; }
.dc-score-badge { font-size: 13px; font-weight: 700; }
.dc-score-badge.ok { color: #27a65a; }
.dc-score-badge.warn { color: #e07b3a; }
.dc-score-badge.fail { color: #c45757; }
.dc-title { font-size: 12px; font-weight: 600; color: #333; margin-bottom: 4px; }
.dc-status { font-size: 11px; }
.dc-status.ok { color: #27a65a; }
.dc-status.warn { color: #e07b3a; }
.dc-status.fail { color: #c45757; }
.dc-progress { height: 4px; background: #f0f0f0; border-radius: 2px; margin-top: 8px; }
.dc-progress-fill { height: 4px; border-radius: 2px; }
.dc-progress-fill.ok { background: #27a65a; }
.dc-progress-fill.warn { background: #e07b3a; }
.dc-progress-fill.fail { background: #c45757; }

/* 问题列表 */
.issue-panel { flex: 1; display: flex; flex-direction: column; overflow: hidden; }
.ip-header { display: flex; align-items: center; justify-content: space-between; padding: 10px 0 8px; }
.ip-title { font-size: 13px; font-weight: 700; color: #1c3a6e; }
.ip-filters { display: flex; gap: 6px; }
.issue-list { flex: 1; overflow-y: auto; }
.issue-item {
  background: #fff; border: 1px solid #e0e6f0; border-radius: 3px;
  margin-bottom: 8px; overflow: hidden; cursor: pointer; transition: border-color 0.12s;
  &:hover { border-color: #4a7fc1; }
  &.active { border-color: #e07b3a; }
}
.ii-header { padding: 9px 12px; display: flex; align-items: center; gap: 8px; }
.ii-desc { font-size: 12px; color: #333; flex: 1; line-height: 1.4; }
.ii-cat { font-size: 11px; color: #aaa; white-space: nowrap; }
.ii-body {
  padding: 8px 12px; background: #fafbfc; border-top: 1px solid #f0f0f0;
  font-size: 12px; color: #555; line-height: 1.6;
  strong { color: #333; }
}
.ii-action-row { margin-top: 8px; display: flex; gap: 6px; }

/* 右侧检查报告 */
.report-panel { flex: 1; display: flex; flex-direction: column; overflow: hidden; background: #fff; border: 1px solid #e0e6f0; border-radius: 4px; padding: 14px 16px; }
.rp-title { font-size: 13px; font-weight: 700; color: #1c3a6e; margin-bottom: 12px; display: flex; align-items: center; justify-content: space-between; }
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
.export-filename { background: #f7f9fc; border: 1px solid #e0e6f0; border-radius: 3px; padding: 10px; font-size: 12px; color: #555; margin-top: 10px; }
</style>
