<template>
  <!-- 合规性审查页面：审查结果 + 分类列表 -->
  <div class="app-container ai-compliance">
    <page-header title="合规性审查">
      <el-select v-model="selectedProject" size="small" placeholder="选择项目" style="width:300px;margin-right:8px">
        <el-option label="某市政道路改造工程（一期）" value="1" />
        <el-option label="智慧园区综合管理系统采购" value="2" />
      </el-select>
      <el-button type="warning" size="small" @click="handleCheck">启动审查</el-button>
    </page-header>

    <template v-if="complianceData">
      <!-- 评分概览 -->
      <div class="score-overview">
        <div class="so-score">
          <div class="so-circle" :class="scoreClass">
            <span class="so-num">{{ complianceData.totalScore }}</span>
            <span class="so-unit">/100</span>
          </div>
          <div class="so-label">合规性综合评分</div>
        </div>
        <div class="so-stats">
          <stat-card :value="passCount" label="通过" status="ok" />
          <stat-card :value="warnCount" label="警告" status="warn" />
          <stat-card :value="failCount" label="不通过" status="fail" />
        </div>
      </div>

      <!-- 分类审查列表 -->
      <div class="compliance-list">
        <div v-for="cat in categories" :key="cat" class="cat-section">
          <div class="cat-header">{{ cat }}</div>
          <div class="cat-items">
            <div
              v-for="item in getItemsByCategory(cat)"
              :key="item.id"
              class="ci-row"
              :class="item.status"
            >
              <div class="ci-status">
                <i :class="statusIcon(item.status)" />
              </div>
              <div class="ci-info">
                <div class="ci-name">{{ item.name }}</div>
                <div class="ci-detail">{{ item.detail }}</div>
              </div>
              <div class="ci-tag">
                <el-tag :type="statusTagType(item.status)" size="mini">{{ statusLabel(item.status) }}</el-tag>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 操作按钮 -->
      <div class="comp-footer">
        <el-button type="warning" size="small" @click="$router.push('/ai-assistant/check')">前往智能检查</el-button>
        <el-button type="primary" size="small" @click="handleSubmit">确认合规，提交审批</el-button>
      </div>
    </template>

    <el-empty v-else description="请选择项目启动合规性审查" :image-size="80">
      <el-button type="primary" size="small" @click="handleCheck">选择项目并审查</el-button>
    </el-empty>
  </div>
</template>

<script>
import PageHeader from '../components/PageHeader'
import StatCard from '../components/StatCard'
import { getComplianceResult, startCompliance, updateComplianceStatus } from '@/api/ai-assistant'

/**
 * 合规性审查页面
 * 对接后端 /ai-assistant/compliance 接口
 * 字段映射：BidComplianceResult → 前端展示
 * - complianceStatus: checking→审查中, checked→已完成, failed→失败
 * - complianceContent为JSON字符串需解析为items数组
 * - totalScore/passCount/warnCount/failCount 直接映射
 */
export default {
  name: 'AiCompliance',
  components: { PageHeader, StatCard },
  data() {
    return {
      /** 选中的项目ID */
      selectedProject: '',
      /** 合规性审查数据（从后端解析） */
      complianceData: null,
      /** 合规审查轮询定时器 */
      complianceTimer: null
    }
  },
  computed: {
    /** 评分样式类 */
    scoreClass() {
      const s = this.complianceData.totalScore
      if (s >= 90) return 'ok'
      if (s >= 70) return 'warn'
      return 'fail'
    },
    /** 通过数量 */
    passCount() {
      return this.complianceData.items.filter(i => i.status === 'pass').length
    },
    /** 警告数量 */
    warnCount() {
      return this.complianceData.items.filter(i => i.status === 'warn').length
    },
    /** 不通过数量 */
    failCount() {
      return this.complianceData.items.filter(i => i.status === 'fail').length
    },
    /** 分类列表 */
    categories() {
      if (!this.complianceData) return []
      return [...new Set(this.complianceData.items.map(i => i.category))]
    }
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
     * 启动审查
     * 调用 POST /ai-assistant/compliance 启动审查
     * 然后调用 GET /ai-assistant/compliance/{projectId} 获取结果
     * complianceContent为JSON字符串需解析
     */
    async handleCheck() {
      if (!this.selectedProject) {
        this.selectedProject = '1'
      }
      /** 启动审查 */
      await startCompliance({ projectId: this.selectedProject, complianceStatus: 'checking' })
      /** 轮询检查状态，每3秒查询一次 */
      let pollCount = 0
      this.complianceTimer = setInterval(async () => {
        pollCount++
        try {
          const res = await getComplianceResult(this.selectedProject)
          const data = res.data
          if (data && (data.complianceStatus === 'checked' || data.complianceStatus === 'completed')) {
            clearInterval(this.complianceTimer)
            this.complianceTimer = null
            /** 解析complianceContent JSON字符串 */
            let items = []
            if (data.complianceContent) {
              const parsed = this.tryParseJson(data.complianceContent)
              items = Array.isArray(parsed) ? parsed : (parsed.items || [])
            }
            this.complianceData = {
              ...data,
              totalScore: data.totalScore || 0,
              items: items.map(item => ({
                id: item.id,
                name: item.checkItem || item.name || '',
                detail: item.checkDetail || item.detail || '',
                status: item.complianceStatus || item.status || 'pass',
                category: item.checkCategory || item.category || '其他'
              }))
            }
            this.$message.success('合规审查完成')
          } else if (data && data.complianceStatus === 'failed') {
            clearInterval(this.complianceTimer)
            this.complianceTimer = null
            this.$message.error('合规审查失败，请重试')
          }
        } catch (e) {
          /** 查询失败继续轮询 */
        }
        if (pollCount >= 30) {
          clearInterval(this.complianceTimer)
          this.complianceTimer = null
          this.$message.warning('审查超时，请稍后查看结果')
        }
      }, 3000)
    },
    /** 按分类获取项目 */
    getItemsByCategory(cat) {
      return this.complianceData.items.filter(i => i.category === cat)
    },
    /** 状态图标 */
    statusIcon(status) {
      const map = { pass: 'el-icon-circle-check', warn: 'el-icon-warning-outline', fail: 'el-icon-circle-close' }
      return map[status] || 'el-icon-info'
    },
    /** 状态标签类型 */
    statusTagType(status) {
      const map = { pass: 'success', warn: 'warning', fail: 'danger' }
      return map[status] || 'info'
    },
    /** 状态文本 */
    statusLabel(status) {
      const map = { pass: '通过', warn: '警告', fail: '不通过' }
      return map[status] || '未知'
    },
    /**
     * 提交审批
     * 调用 PUT /ai-assistant/compliance/{id}/status 更新状态
     */
    async handleSubmit() {
      if (!this.complianceData || !this.complianceData.id) {
        this.$message.warning('无审查数据可提交')
        return
      }
      try {
        await updateComplianceStatus(this.complianceData.id, 'pending_approval')
        this.$message.success('合规性审查已确认，已提交审批流程')
      } catch (e) {
        this.$message.error('提交失败：' + (e.msg || e.message || '未知错误'))
      }
    }
  },
  beforeDestroy() {
    /** 清理定时器，防止内存泄漏 */
    if (this.complianceTimer) {
      clearInterval(this.complianceTimer)
      this.complianceTimer = null
    }
  }
}
</script>

<style lang="scss" scoped>
.ai-compliance { background: #f5f6f8; min-height: 100%; display: flex; flex-direction: column; }

/* 评分概览 */
.score-overview {
  background: #fff; border: 1px solid #e0e6f0; border-radius: 4px;
  padding: 20px; display: flex; align-items: center; gap: 40px; margin-bottom: 16px;
}
.so-score { text-align: center; }
.so-circle {
  width: 80px; height: 80px; border-radius: 50%; display: flex; align-items: center; justify-content: center;
  border: 4px solid #e0e6f0; margin: 0 auto 8px;
  &.ok { border-color: #27a65a; }
  &.warn { border-color: #e07b3a; }
  &.fail { border-color: #c45757; }
}
.so-num { font-size: 28px; font-weight: 700; color: #1c3a6e; }
.so-unit { font-size: 12px; color: #aaa; }
.so-label { font-size: 12px; color: #888; }
.so-stats { display: flex; gap: 30px; }

/* 分类审查列表 */
.compliance-list { flex: 1; overflow-y: auto; }
.cat-section { background: #fff; border: 1px solid #e0e6f0; border-radius: 4px; margin-bottom: 12px; overflow: hidden; }
.cat-header { background: #f5f7fc; border-bottom: 1px solid #e0e6f0; padding: 10px 16px; font-size: 13px; font-weight: 700; color: #1c3a6e; }
.cat-items { padding: 0; }
.ci-row {
  display: flex; align-items: center; gap: 12px; padding: 12px 16px;
  border-bottom: 1px solid #f5f5f5; transition: background 0.12s;
  &:last-child { border-bottom: none; }
  &:hover { background: #f7f9fc; }
  &.fail { background: #fef5f5; }
  &.warn { background: #fffbf0; }
}
.ci-status { font-size: 18px; flex-shrink: 0; }
.ci-status .el-icon-circle-check { color: #27a65a; }
.ci-status .el-icon-warning-outline { color: #e07b3a; }
.ci-status .el-icon-circle-close { color: #c45757; }
.ci-info { flex: 1; }
.ci-name { font-size: 13px; font-weight: 600; color: #333; margin-bottom: 3px; }
.ci-detail { font-size: 12px; color: #888; line-height: 1.4; }
.ci-tag { flex-shrink: 0; }

.comp-footer { padding: 16px 0 0; display: flex; justify-content: flex-end; gap: 8px; border-top: 1px solid #e0e6f0; margin-top: auto; }
</style>
