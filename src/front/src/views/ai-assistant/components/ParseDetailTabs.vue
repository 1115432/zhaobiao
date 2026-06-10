<template>
  <!-- 解析详情 Tab 区域：结构化信息 / 风险 / 评分 / 历史对比 -->
  <el-tabs :value="activeTab" class="parse-tabs" @input="$emit('update:activeTab', $event)">
    <el-tab-pane label="结构化信息" name="info">
      <section-block title="基本信息">
        <table class="itbl">
          <tr><td>项目概况</td><td>{{ parseResult.projectName || '—' }}</td></tr>
          <tr><td>资质等级</td><td>{{ parseResult.qualification }}</td></tr>
          <tr><td>商务条款</td><td>{{ commercialSummary }}</td></tr>
          <tr><td>工期要求</td><td>{{ parseResult.duration }}</td></tr>
        </table>
      </section-block>
      <section-block v-if="technicalParamsList.length" title="技术参数">
        <table class="itbl">
          <tr v-for="(tp, idx) in technicalParamsList" :key="idx">
            <td>{{ tp.key }}</td><td>{{ tp.value }}</td>
          </tr>
        </table>
      </section-block>
      <section-block title="应标文件清单">
        <ul class="doc-list">
          <li v-for="(doc, idx) in requiredDocs" :key="idx">{{ doc }}</li>
        </ul>
      </section-block>
    </el-tab-pane>

    <el-tab-pane label="风险预警" name="risk">
      <section-block title="风险条款识别">
        <template slot="header-extra">
          <span class="cnt">{{ displayRiskItems.length }}</span>
        </template>
        <el-table :data="displayRiskItems" size="small" border>
          <el-table-column label="等级" width="80" align="center">
            <template slot-scope="{ row }">
              <risk-level-tag :level="row.level" />
            </template>
          </el-table-column>
          <el-table-column prop="content" label="风险内容" min-width="180" />
          <el-table-column prop="source" label="来源章节" width="110" />
          <el-table-column prop="suggestion" label="应对建议" min-width="150" />
        </el-table>
      </section-block>
    </el-tab-pane>

    <el-tab-pane label="评分标准" name="score">
      <section-block title="评分点覆盖分析">
        <el-table :data="parseResult.scoreItems" size="small" border>
          <el-table-column prop="name" label="评分项" min-width="120" />
          <el-table-column label="分值" width="70" align="center">
            <template slot-scope="{ row }">{{ row.score }}分</template>
          </el-table-column>
          <el-table-column label="权重" width="70" align="center">
            <template slot-scope="{ row }">{{ row.weight || '—' }}</template>
          </el-table-column>
          <el-table-column label="评分方式" width="100" align="center">
            <template slot-scope="{ row }">{{ row.scoringMethod || '—' }}</template>
          </el-table-column>
          <el-table-column label="关键得分点" min-width="140">
            <template slot-scope="{ row }">
              <span v-if="row.keyPoints && row.keyPoints.length">{{ row.keyPoints.join('；') }}</span>
              <span v-else>—</span>
            </template>
          </el-table-column>
          <el-table-column label="覆盖" width="70" align="center">
            <template slot-scope="{ row }">
              <el-tag v-if="row.covered" type="success" size="mini">已覆盖</el-tag>
              <el-tag v-else type="danger" size="mini">未覆盖</el-tag>
            </template>
          </el-table-column>
        </el-table>
      </section-block>
    </el-tab-pane>

    <el-tab-pane label="历史对比" name="compare">
      <section-block title="与历史相似项目对比分析">
        <div ref="compareChart" style="width:100%;height:260px;" />
      </section-block>
      <section-block v-if="historyItems.length" title="历史项目详情">
        <el-table :data="historyItems" size="small" border>
          <el-table-column prop="projectName" label="历史项目" min-width="140" />
          <el-table-column label="相似度" width="80" align="center">
            <template slot-scope="{ row }">{{ row.similarity }}</template>
          </el-table-column>
          <el-table-column prop="budget" label="预算" width="100" />
          <el-table-column prop="duration" label="工期" width="80" />
          <el-table-column label="关键差异" min-width="150">
            <template slot-scope="{ row }">
              <span v-if="row.keyDiff && row.keyDiff.length">{{ row.keyDiff.join('；') }}</span>
              <span v-else>—</span>
            </template>
          </el-table-column>
          <el-table-column prop="remark" label="参考建议" min-width="140" />
        </el-table>
      </section-block>
    </el-tab-pane>
  </el-tabs>
</template>

<script>
import SectionBlock from './SectionBlock'
import RiskLevelTag from './RiskLevelTag'
import * as echarts from 'echarts'
import { listRisks } from '@/api/ai-assistant'
import { mapRiskRows } from '@/utils/ai-assistant-mapper'

/**
 * 解析详情 Tab 组件
 * 承载结构化信息、风险预警、评分标准与历史对比图表
 */
export default {
  name: 'ParseDetailTabs',
  components: { SectionBlock, RiskLevelTag },
  props: {
    /** 解析结果 */
    parseResult: { type: Object, required: true },
    /** 当前激活 Tab */
    activeTab: { type: String, default: 'info' },
    /** 关联项目ID，用于加载风险列表 */
    projectId: { type: String, default: '' }
  },
  data() {
    return {
      /** 图表是否已初始化 */
      chartInited: false,
      /** ECharts 实例 */
      chartInstance: null,
      /** 后端风险预警列表 */
      backendRiskItems: []
    }
  },
  computed: {
    /** 合并后端风险与 rawAi 内嵌风险 */
    displayRiskItems() {
      if (this.backendRiskItems.length) return this.backendRiskItems
      return this.parseResult.riskItems || []
    },
    /** 商务条款摘要 */
    commercialSummary() {
      const ct = this.parseResult.commercialTerms
      const budget = (ct && ct.budget) || this.parseResult.budget || '—'
      const deadline = (ct && ct.deadline) || this.parseResult.deadline || '—'
      return `预算 ${budget || '—'}，截止 ${deadline || '—'}`
    },
    /** 技术参数列表（将JSON对象转为key-value行） */
    technicalParamsList() {
      const tp = this.parseResult.technicalParams
      if (!tp || typeof tp !== 'object') return []
      return Object.keys(tp).map(key => ({ key, value: typeof tp[key] === 'object' ? JSON.stringify(tp[key]) : String(tp[key]) }))
    },
    /** 应标需提交文件清单（优先从AI解析结果读取） */
    requiredDocs() {
      const rawAi = this.parseResult.rawAiParsed || {}
      if (rawAi.requiredDocs && Array.isArray(rawAi.requiredDocs) && rawAi.requiredDocs.length) {
        return rawAi.requiredDocs
      }
      return [
        '投标函及投标函附录',
        '法定代表人身份证明或授权委托书',
        '投标保证金缴纳凭证',
        '工程量清单及报价文件',
        '施工组织设计（技术标）',
        '项目管理机构人员表及资格证书',
        '企业业绩证明材料'
      ]
    },
    /** 历史对比项目详情列表 */
    historyItems() {
      const rawAi = this.parseResult.rawAiParsed || {}
      const items = rawAi.historyCompare || []
      return items.map(item => ({
        projectName: item.projectName || '—',
        similarity: item.similarity || '—',
        budget: item.budget || '—',
        duration: item.duration || '—',
        keyDiff: item.keyDiff || [],
        remark: item.remark || '—'
      }))
    }
  },
  watch: {
    /** Tab 切换至历史对比时初始化图表 */
    activeTab(val) {
      if (val === 'compare') {
        this.$nextTick(() => this.initChart())
      }
      if (val === 'risk') {
        this.loadRiskList()
      }
    },
    projectId() {
      this.loadRiskList()
    }
  },
  mounted() {
    if (this.activeTab === 'risk') {
      this.loadRiskList()
    }
  },
  beforeDestroy() {
    if (this.chartInstance) {
      this.chartInstance.dispose()
      this.chartInstance = null
    }
  },
  methods: {
    /**
     * 从后端加载风险预警列表
     */
    async loadRiskList() {
      const prid = this.parseResult.id
      if (!prid) return
      try {
        const res = await listRisks({ parseResultId: prid, pageNum: 1, pageSize: 50 })
        const rows = res.rows || []
        this.backendRiskItems = mapRiskRows(rows)
      } catch (e) {
        this.backendRiskItems = []
      }
    },
    /**
     * 初始化历史项目相似度对比柱状图
     */
    initChart() {
      if (this.chartInited || !this.$refs.compareChart) return
      this.chartInited = true
      this.chartInstance = echarts.init(this.$refs.compareChart)
      const rawAi = this.parseResult.rawAiParsed || {}
      const projects = rawAi.historyCompare || rawAi.compareProjects || []
      const names = projects.map(p => p.projectName || p.name)
      const scores = projects.map(p => {
        const sim = p.similarity
        if (typeof sim === 'string') return parseInt(sim) || 0
        return sim || 0
      })
      if (!names.length) {
        names.push('暂无历史项目')
        scores.push(0)
      }
      this.chartInstance.setOption({
        tooltip: { trigger: 'axis' },
        color: ['#4a7fc1'],
        xAxis: { type: 'category', data: names, axisLabel: { fontSize: 11, interval: 0, rotate: names.length > 2 ? 15 : 0 } },
        yAxis: { type: 'value', name: '相似度%', max: 100 },
        series: [{ name: '相似度', type: 'bar', data: scores, barMaxWidth: 40 }]
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.cnt {
  background: #e07b3a;
  color: #fff;
  border-radius: 10px;
  font-size: 11px;
  padding: 1px 7px;
  font-weight: normal;
}
.itbl { width: 100%; border-collapse: collapse; }
.itbl tr td { padding: 6px 10px; font-size: 12px; border-bottom: 1px solid #f0f0f0; }
.itbl tr:last-child td { border-bottom: none; }
.itbl td:first-child { color: #888; width: 130px; }
.itbl td:last-child { color: #333; font-weight: 500; }
.doc-list { padding-left: 18px; font-size: 12px; color: #555; line-height: 1.8; }
.parse-tabs {
  flex: 1;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  ::v-deep .el-tabs__content { flex: 1; overflow-y: auto; }
  ::v-deep .el-tabs__header { margin-bottom: 0; }
}
</style>
