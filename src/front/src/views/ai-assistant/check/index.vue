<template>

  <!-- 文件智能检查页面：评分条 + 维度卡片 + 问题列表 + 检查报告 -->

  <div class="app-container ai-check">

    <div class="bc">AI 智能助手 <span>›</span> <span>文件智能检查</span></div>



    <page-header title="文件智能检查">

      <el-select v-model="selectedFile" size="small" placeholder="待检查文件" style="width:340px;margin-right:12px">

        <el-option v-for="f in fileOptions" :key="f.id" :label="f.label" :value="f.id" />

      </el-select>

      <el-button type="warning" size="small" :loading="isChecking" @click="handleRecheck">重新检查</el-button>

      <el-button size="small" @click="showExportDialog = true">导出检查报告</el-button>

      <el-button type="primary" size="small" @click="handleSubmitApproval">提交审批</el-button>

    </page-header>



    <div v-if="isChecking" class="checking-anim">

      <i class="el-icon-loading" />

      <span>AI 正在执行全文智能检查，预计需要 30-60 秒...</span>

    </div>



    <template v-if="checkResult && !isChecking">

      <check-score-bar

        :total-score="checkResult.totalScore"

        :score-label="checkResult.totalScoreLabel"

        :error-count="checkResult.errorCount"

        :warn-count="checkResult.warnCount"

        :ok-count="checkResult.okCount"

        :check-time="checkResult.checkTime"

        @recheck="handleRecheck"

      />



      <div class="main-wrap">

        <div class="left-col">

          <check-dim-grid

            :dimensions="checkResult.dimensions"

            :active-dim="activeDim"

            @select="filterByDim"

          />

          <check-issue-list

            :title="activeDimLabel"

            :issues="filteredIssues"

            :active-issue="activeIssue"

            :active-sev="activeSev"

            :dim-name-map="dimNameMap"

            :filters="sevFilters"

            @filter-sev="filterBySev"

            @toggle="toggleIssue"

            @ack="handleAckIssue"

            @locate="handleLocateIssue"

          />

        </div>



        <div class="right-col">

          <check-report-panel

            :dimensions="reportDimensions"

            :coverage="checkResult.coverage"

            :issues="checkResult.issues"

            :history="checkResult.history"

            @export="showExportDialog = true"

            @submit="handleSubmitApproval"

            @back-edit="$router.push('/ai-assistant/generate')"

          />

        </div>

      </div>

    </template>



    <empty-state

      v-if="!checkResult && !isChecking"

      icon="el-icon-document-checked"

      description="请选择待检查文件并执行智能检查"

      action-text="立即检查"

      action-type="warning"

      @action="handleRecheck"

    />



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

            <el-checkbox label="history">历史检查对比</el-checkbox>

          </el-checkbox-group>

        </el-form-item>

      </el-form>

      <div class="export-filename">报告文件名：检查报告_{{ selectedFile }}.{{ exportExt }}</div>

      <span slot="footer">

        <el-button size="small" @click="showExportDialog = false">取消</el-button>

        <el-button type="primary" size="small" @click="handleExport">确认导出</el-button>

      </span>

    </el-dialog>

  </div>

</template>



<script>

import PageHeader from '../components/PageHeader'

import EmptyState from '../components/EmptyState'

import CheckScoreBar from '../components/CheckScoreBar'

import CheckDimGrid from '../components/CheckDimGrid'

import CheckIssueList from '../components/CheckIssueList'

import CheckReportPanel from '../components/CheckReportPanel'

import {

  listCheckReports,

  listGenerateTasks,

  getCheckResult,

  startCheck,

  executeCheck,

  exportCheckReport,

  submitCheckApproval,

  ackCheckIssue

} from '@/api/ai-assistant'

import { transformCheckResult } from '@/utils/ai-assistant-mapper'

import { saveAs } from 'file-saver'



/**

 * 文件智能检查页面

 * 对接 check CRUD 及编排 execute/export/submit-approval 接口

 */

export default {

  name: 'AiCheck',

  components: {

    PageHeader,

    EmptyState,

    CheckScoreBar,

    CheckDimGrid,

    CheckIssueList,

    CheckReportPanel

  },

  data() {

    return {

      fileOptions: [],

      selectedFile: '',

      isChecking: false,

      checkResult: null,

      activeDim: 'all',

      activeSev: 'all',

      activeIssue: null,

      showExportDialog: false,

      exportFormat: 'pdf',

      exportOptions: ['score', 'issues', 'coverage'],

      dimNameMap: {

        complete: '完整性', consist: '一致性', error: '错误检测',

        comply: '合规性', sensitive: '敏感信息', score: '评分覆盖', coverage: '评分覆盖'

      }

    }

  },

  computed: {

    /**

     * 当前维度标签

     * @returns {string}

     */

    activeDimLabel() {

      if (this.activeDim === 'all') return '全部问题'

      return (this.dimNameMap[this.activeDim] || '') + '问题'

    },

    /**

     * 按维度与严重程度过滤问题

     * @returns {Array}

     */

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

    /**

     * 严重程度筛选按钮（动态计数）

     * @returns {Array}

     */

    sevFilters() {

      const issues = (this.checkResult && this.checkResult.issues) || []

      const high = issues.filter(i => i.sev === 'high').length

      const med = issues.filter(i => i.sev === 'med').length

      const low = issues.filter(i => i.sev === 'low').length

      return [

        { key: 'all', label: '全部' },

        { key: 'high', label: '高危 ' + high, style: { color: '#c45757', borderColor: '#c45757' } },

        { key: 'med', label: '警告 ' + med, style: { color: '#e07b3a', borderColor: '#e07b3a' } },

        { key: 'low', label: '提示 ' + low, style: { color: '#27a65a', borderColor: '#27a65a' } }

      ]

    },

    /**

     * 导出文件扩展名

     * @returns {string}

     */

    exportExt() {

      const map = { pdf: 'pdf', docx: 'docx', xlsx: 'xlsx' }

      return map[this.exportFormat] || 'txt'

    },

    /**

     * 报告区维度列表（排除综合评分卡片）

     * @returns {Array}

     */

    reportDimensions() {

      if (!this.checkResult) return []

      return this.checkResult.dimensions.filter(d => d.key !== 'all')

    }

  },

  created() {

    this.loadFileOptions().then(() => {

      const qTaskId = this.$route.query.generateTaskId

      if (qTaskId) {

        const match = this.fileOptions.find(f => String(f.generateTaskId) === String(qTaskId))

        if (match) this.selectedFile = match.id

      }

      if (this.selectedFile) {

        this.loadCheckResult()

      }

    })

  },

  methods: {

    /**

     * 加载待检查文件下拉列表

     */

    async loadFileOptions() {

      try {

        // 1. 加载已有的检查报告
        const checkRes = await listCheckReports({ pageNum: 1, pageSize: 100 })
        const reports = checkRes.rows || []
        const reportItems = reports.map(r => ({
          id: String(r.id),
          label: '检查报告（' + (r.checkStatus === 'completed' ? '已完成' : r.checkStatus === 'checking' ? '检查中' : r.checkStatus || '待检查') + '）',
          generateTaskId: String(r.generateTaskId),
          parseResultId: String(r.parseResultId),
          projectId: r.projectId,
          isPending: false
        }))

        // 2. 加载已完成和草稿状态的投标文件生成任务（去重：已有检查报告的不再显示为待检查）
        // BUG修复：过滤条件增加draft状态，使草稿也可被检查
        const genRes = await listGenerateTasks({ pageNum: 1, pageSize: 100 })
        const tasks = (genRes.rows || []).filter(t => t.generateStatus === 'completed' || t.generateStatus === 'draft')
        const reportedTaskIds = new Set(reportItems.map(r => r.generateTaskId))
        const pendingItems = tasks
          .filter(t => !reportedTaskIds.has(String(t.id)))
          .map(t => ({
            id: 'pending_' + String(t.id),
            label: (t.fileUrl || '投标文件') + ' v' + (t.versionNo || 1) + '（待检查）',
            generateTaskId: String(t.id),
            parseResultId: String(t.parseResultId),
            projectId: t.projectId,
            isPending: true
          }))

        // 3. 合并：待检查在前，已有报告在后
        this.fileOptions = [...pendingItems, ...reportItems]

        if (!this.selectedFile && this.fileOptions.length) {
          this.selectedFile = this.fileOptions[0].id
        }

      } catch (e) {

        this.fileOptions = []

      }

    },

    /**

     * 加载检查报告详情

     */

    async loadCheckResult() {

      if (!this.selectedFile || String(this.selectedFile).startsWith('pending_')) {

        this.checkResult = null

        return

      }

      const res = await getCheckResult(this.selectedFile)

      const mapped = transformCheckResult(res.data)

      if (mapped) {

        this.checkResult = mapped

      }

    },

    /**

     * 按维度筛选

     * @param {string} dim 维度 key

     */

    filterByDim(dim) {

      this.activeDim = dim

    },

    /**

     * 按严重程度筛选

     * @param {string} sev 严重程度

     */

    filterBySev(sev) {

      this.activeSev = sev

    },

    /**

     * 展开/收起问题详情

     * @param {string} id 问题ID

     */

    toggleIssue(id) {

      this.activeIssue = this.activeIssue === id ? null : id

    },

    /**

     * 标记问题已确认

     * @param {Object} issue 问题项

     */

    async handleAckIssue(issue) {

      issue.acked = true

      try {

        const reportId = this.selectedFile

        await ackCheckIssue(reportId, {

          itemName: issue.desc,

          severity: issue.sev

        })

        // 刷新检查结果以更新问题计数

        await this.loadCheckResult()

      } catch (e) {

        this.$message.error('标记修复失败：' + (e.message || '未知错误'))

      }

    },

    /**

     * 定位至文档章节

     */

    handleLocateIssue() {

      this.$message.info('已定位至投标文件对应章节')

    },

    /**

     * 执行智能检查（创建报告 + 编排 execute）

     */

    async handleRecheck() {

      if (!this.selectedFile) {

        this.$message.warning('请先选择待检查文件')

        return

      }

      this.isChecking = true

      try {

        const opt = this.fileOptions.find(f => f.id === this.selectedFile)

        let reportId = this.selectedFile

        // 如果选中的是待检查的生成任务，先创建检查报告
        if (opt && opt.isPending) {

          const createRes = await startCheck({

            projectId: opt.projectId,

            parseResultId: opt.parseResultId,

            generateTaskId: opt.generateTaskId,

            bidFileUrl: opt.label,

            checkStatus: 'pending'

          })

          await this.loadFileOptions()

          // 找到新建的检查报告
          const newReport = this.fileOptions.find(f => f.generateTaskId === opt.generateTaskId && !f.isPending)
          reportId = newReport ? newReport.id : reportId

          this.selectedFile = reportId

        }

        // 执行检查，传入parseResultId和generateTaskId
        const execData = {}

        if (opt) {

          if (opt.parseResultId) execData.parseResultId = opt.parseResultId

          if (opt.generateTaskId) execData.generateTaskId = opt.generateTaskId

        }

        await executeCheck(reportId, execData)

        await this.loadFileOptions()

        this.selectedFile = String(reportId)

        await this.loadCheckResult()

        const score = this.checkResult ? this.checkResult.totalScore : 0

        const count = this.checkResult ? this.checkResult.issues.length : 0

        this.$message.success('检查完成，共发现' + count + '项问题，综合评分' + score + '分。')

      } catch (e) {

        this.$message.error('检查失败：' + (e.message || '请确认已完成招标文件解析'))

      } finally {

        this.isChecking = false

      }

    },

    /**

     * 提交检查报告至协同审批

     */

    async handleSubmitApproval() {

      if (!this.selectedFile || String(this.selectedFile).startsWith('pending_')) {

        this.$message.warning('请先完成智能检查')

        return

      }

      try {

        const res = await submitCheckApproval(this.selectedFile)

        const flowNo = res.data && res.data.flowNo

        this.$message.success('已提交审批' + (flowNo ? '，流程编号：' + flowNo : ''))

      } catch (e) {

        this.$message.error('提交审批失败，请确认无未修复高危问题')

      }

    },

    /**

     * 导出检查报告文件

     */

    async handleExport() {

      if (!this.selectedFile || String(this.selectedFile).startsWith('pending_')) return

      try {

        const blob = await exportCheckReport(this.selectedFile, { format: this.exportFormat })

        saveAs(blob, 'check_report_' + this.selectedFile + '.txt')

        this.showExportDialog = false

        this.$message.success('检查报告导出成功')

      } catch (e) {

        this.$message.error('导出失败')

      }

    }

  },

  watch: {

    selectedFile() {

      this.activeDim = 'all'

      this.activeSev = 'all'

      this.activeIssue = null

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

.bc {

  font-size: 12px;

  color: #888;

  padding: 0 0 10px;

  span { color: #1c3a6e; }

}

.checking-anim {

  display: flex; align-items: center; gap: 10px; padding: 20px;

  background: #fff4e6; border-bottom: 1px solid #f9d9b0;

  font-size: 13px; color: #e07b3a; margin-bottom: 16px; border-radius: 4px;

}

.main-wrap { display: flex; flex: 1; overflow: hidden; gap: 16px; }

.left-col { width: 540px; flex-shrink: 0; display: flex; flex-direction: column; overflow: hidden; }

.right-col { flex: 1; display: flex; flex-direction: column; overflow: hidden; }

.export-filename {

  background: #f7f9fc; border: 1px solid #e0e6f0; border-radius: 3px;

  padding: 10px; font-size: 12px; color: #555; margin-top: 10px;

}

</style>

