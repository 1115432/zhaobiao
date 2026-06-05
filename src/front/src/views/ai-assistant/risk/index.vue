<template>
  <!-- 风险预警页面：风险列表 + 详情面板 -->
  <div class="app-container ai-risk">
    <page-header title="风险点预警">
      <el-select v-model="filterLevel" size="small" placeholder="风险等级" style="width:120px;margin-right:8px" clearable>
        <el-option label="高风险" value="high" />
        <el-option label="中风险" value="med" />
        <el-option label="低风险" value="low" />
      </el-select>
      <el-button type="warning" size="small" icon="el-icon-refresh" @click="loadRisks">刷新</el-button>
    </page-header>

    <div class="risk-layout">
      <!-- 风险列表 -->
      <div class="risk-list">
        <div
          v-for="risk in filteredRisks"
          :key="risk.id"
          class="risk-item"
          :class="{ active: activeRisk && activeRisk.id === risk.id }"
          @click="activeRisk = risk"
        >
          <div class="ri-header">
            <risk-level-tag :level="risk.level" />
            <span class="ri-project">{{ risk.projectName }}</span>
          </div>
          <div class="ri-content">{{ risk.content }}</div>
          <div class="ri-meta">
            <span class="ri-source">来源：{{ risk.source }}</span>
            <span class="ri-time">{{ risk.time }}</span>
          </div>
        </div>
        <el-empty v-if="!filteredRisks.length" description="暂无风险预警数据" :image-size="60" />
      </div>

      <!-- 详情面板 -->
      <div class="risk-detail">
        <template v-if="activeRisk">
          <div class="rd-header">
            <risk-level-tag :level="activeRisk.level" />
            <span class="rd-title">风险详情</span>
          </div>
          <div class="rd-body">
            <div class="rd-sec">
              <div class="rd-label">所属项目</div>
              <div class="rd-val">{{ activeRisk.projectName }}</div>
            </div>
            <div class="rd-sec">
              <div class="rd-label">风险内容</div>
              <div class="rd-val">{{ activeRisk.content }}</div>
            </div>
            <div class="rd-sec">
              <div class="rd-label">来源章节</div>
              <div class="rd-val">{{ activeRisk.source }}</div>
            </div>
            <div class="rd-sec">
              <div class="rd-label">预警时间</div>
              <div class="rd-val">{{ activeRisk.time }}</div>
            </div>
            <div class="rd-sec">
              <div class="rd-label">AI建议</div>
              <div class="rd-val warn">请重点关注该条款，确保投标文件中完整响应，避免废标风险</div>
            </div>
          </div>
          <div class="rd-actions">
            <el-button type="warning" size="small" @click="handleMarkHandled">标记已处理</el-button>
            <el-button size="small" @click="$router.push('/ai-assistant/parse')">查看解析详情</el-button>
          </div>
        </template>
        <el-empty v-else description="请从左侧选择风险项查看详情" :image-size="60" />
      </div>
    </div>
  </div>
</template>

<script>
import RiskLevelTag from '../components/RiskLevelTag'
import PageHeader from '../components/PageHeader'
import { listRisks, queryRisks, updateRiskStatus } from '@/api/ai-assistant'

/**
 * 风险预警页面
 * 对接后端 /ai-assistant/risk 接口
 * 字段映射：BidRiskWarning → 前端展示
 * - riskLevel: high/med/low → 前端等级标签
 * - riskContent → content, riskSource → source
 * - handleStatus: unhandled/handled
 */
export default {
  name: 'AiRisk',
  components: { RiskLevelTag, PageHeader },
  data() {
    return {
      /** 风险等级筛选 */
      filterLevel: '',
      /** 风险列表（从后端BidRiskWarning解析） */
      riskList: [],
      /** 当前选中的风险 */
      activeRisk: null,
      /** 当前项目ID（后端查询必填） */
      currentProjectId: ''
    }
  },
  computed: {
    /** 根据等级筛选风险列表 */
    filteredRisks() {
      if (!this.filterLevel) return this.riskList
      return this.riskList.filter(r => r.level === this.filterLevel)
    }
  },
  created() {
    /** 页面创建时加载风险列表 */
    this.loadRisks()
  },
  methods: {
    /**
     * 加载风险列表
     * 调用 GET /ai-assistant/risk/list
     * 后端返回TableDataInfo { rows, total }
     * 映射后端字段到前端展示
     */
    async loadRisks() {
      /** 后端listRiskAlert要求projectId必填，无projectId时用queryRisks */
      let res
      if (this.currentProjectId) {
        res = await listRisks({ projectId: this.currentProjectId })
      } else {
        res = await queryRisks({})
      }
      const rows = res.rows || []
      /** 映射后端BidRiskWarning字段 */
      this.riskList = rows.map(item => ({
        id: item.id,
        /** 风险等级 */
        level: item.riskLevel || 'low',
        /** 所属项目名称 */
        projectName: item.projectName || '未知项目',
        /** 风险内容 */
        content: item.riskContent || item.content || '',
        /** 来源章节 */
        source: item.riskSource || item.source || '',
        /** 预警时间 */
        time: item.warningTime || item.createTime || '',
        /** 处理状态 */
        handleStatus: item.handleStatus || 'unhandled'
      }))
    },
    /**
     * 标记已处理
     * 调用 PUT /ai-assistant/risk/{id}/status 更新处理状态
     */
    async handleMarkHandled() {
      if (!this.activeRisk || !this.activeRisk.id) {
        this.$message.warning('请先选择风险项')
        return
      }
      try {
        await updateRiskStatus(this.activeRisk.id, 'handled')
        this.activeRisk.handleStatus = 'handled'
        this.$message.success('已标记为已处理')
        /** 刷新列表 */
        this.loadRisks()
      } catch (e) {
        this.$message.error('标记失败：' + (e.msg || e.message || '未知错误'))
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.ai-risk { background: #f5f6f8; min-height: 100%; display: flex; flex-direction: column; }

.risk-layout { display: flex; flex: 1; overflow: hidden; border: 1px solid #e0e6f0; border-radius: 4px; background: #fff; }
.risk-list { width: 400px; flex-shrink: 0; border-right: 1px solid #dce3ef; overflow-y: auto; }
.risk-item {
  padding: 12px 14px; border-bottom: 1px solid #f5f5f5; cursor: pointer; transition: background 0.12s;
  &:hover { background: #f7f9fc; }
  &.active { background: #eaf0fc; border-left: 3px solid #e07b3a; padding-left: 11px; }
}
.ri-header { display: flex; align-items: center; gap: 8px; margin-bottom: 6px; }
.ri-project { font-size: 12px; color: #888; }
.ri-content { font-size: 13px; color: #333; font-weight: 500; line-height: 1.5; margin-bottom: 6px; }
.ri-meta { display: flex; align-items: center; justify-content: space-between; font-size: 11px; color: #aaa; }

.risk-detail { flex: 1; padding: 20px; overflow-y: auto; }
.rd-header { display: flex; align-items: center; gap: 8px; margin-bottom: 16px; }
.rd-title { font-size: 15px; font-weight: 700; color: #1c3a6e; }
.rd-body { margin-bottom: 20px; }
.rd-sec { margin-bottom: 12px; }
.rd-label { font-size: 11px; color: #888; margin-bottom: 3px; }
.rd-val { font-size: 13px; color: #333; font-weight: 500; line-height: 1.5; }
.rd-val.warn { color: #e07b3a; }
.rd-actions { display: flex; gap: 8px; }
</style>
