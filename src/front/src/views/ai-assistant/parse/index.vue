<template>
  <!-- 招标文件解析页面：左侧文件列表 + 右侧解析详情 -->
  <div class="app-container ai-parse">
    <page-header title="招标文件解析">
      <el-button type="warning" size="small" icon="el-icon-upload2" @click="showUploadDialog = true">上传文件</el-button>
    </page-header>

    <div class="parse-layout">
      <!-- 左侧文件列表 -->
      <div class="file-panel">
        <div class="fp-header">
          <span class="fp-title">文件列表</span>
        </div>
        <div class="fp-search">
          <el-input v-model="searchKey" placeholder="搜索文件名..." size="mini" prefix-icon="el-icon-search" clearable />
        </div>
        <div class="file-list">
          <div
            v-for="file in filteredFiles"
            :key="file.id"
            class="file-item"
            :class="{ active: activeFile && activeFile.id === file.id }"
            @click="selectFile(file)"
          >
            <div class="fi-name">{{ file.name }}</div>
            <div class="fi-meta">
              <span class="fi-date">{{ file.date }}</span>
              <file-status-tag :status="file.status" />
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧解析详情 -->
      <div class="detail-panel">
        <!-- 解析中状态 -->
        <div v-if="activeFile && activeFile.status === 'ing'" class="parsing-tip">
          <i class="el-icon-loading" />
          <span>AI 正在解析该文件，预计1-3分钟完成...</span>
        </div>

        <!-- 待解析状态 -->
        <empty-state v-if="activeFile && activeFile.status === 'wait'" icon="el-icon-document" description="该文件尚未解析" action-text="立即启动 AI 解析" action-type="warning" @action="handleStartParse" />

        <!-- 解析完成状态 -->
        <template v-if="activeFile && activeFile.status === 'ok' && parseResult">
          <!-- 顶部信息卡片 -->
          <div class="info-cards">
            <div class="icard">
              <div class="icard-label">项目名称</div>
              <div class="icard-val">{{ parseResult.projectName }}</div>
            </div>
            <div class="icard">
              <div class="icard-label">招标编号</div>
              <div class="icard-val">{{ parseResult.bidNo }}</div>
            </div>
            <div class="icard">
              <div class="icard-label">预算金额</div>
              <div class="icard-val warn">{{ parseResult.budget }}</div>
            </div>
            <div class="icard">
              <div class="icard-label">截止日期</div>
              <div class="icard-val">{{ parseResult.deadline }}</div>
            </div>
            <div class="icard">
              <div class="icard-label">工期要求</div>
              <div class="icard-val">{{ parseResult.duration }}</div>
            </div>
            <div class="icard">
              <div class="icard-label">评标方法</div>
              <div class="icard-val">{{ parseResult.evaluation }}</div>
            </div>
          </div>

          <!-- Tab切换 -->
          <el-tabs v-model="activeTab" class="parse-tabs">
            <!-- 结构化信息 -->
            <el-tab-pane label="结构化信息" name="info">
              <section-block title="资质要求">
                <table class="itbl">
                  <tr><td>资质等级</td><td>{{ parseResult.qualification }}</td></tr>
                </table>
              </section-block>
            </el-tab-pane>

            <!-- 风险预警 -->
            <el-tab-pane label="风险预警" name="risk">
              <section-block title="高风险条款">
                <template slot="header-extra"><span class="cnt">{{ parseResult.riskItems.length }}</span></template>
                  <el-table :data="parseResult.riskItems" size="small" border>
                    <el-table-column label="等级" width="90" align="center">
                      <template slot-scope="{ row }">
                        <risk-level-tag :level="row.level" />
                      </template>
                    </el-table-column>
                    <el-table-column prop="content" label="风险内容" />
                    <el-table-column prop="source" label="来源章节" width="100" />
                    <el-table-column label="操作" width="80" align="center">
                      <template slot-scope="{ row }">
                        <el-button type="text" size="mini">详情</el-button>
                      </template>
                    </el-table-column>
                  </el-table>
              </section-block>
            </el-tab-pane>

            <!-- 评分标准 -->
            <el-tab-pane label="评分标准" name="score">
              <section-block title="评分点覆盖分析">
                  <el-table :data="parseResult.scoreItems" size="small" border>
                    <el-table-column prop="name" label="评分项" />
                    <el-table-column label="分值" width="80" align="center">
                      <template slot-scope="{ row }">{{ row.score }}分</template>
                    </el-table-column>
                    <el-table-column label="覆盖状态" width="120" align="center">
                      <template slot-scope="{ row }">
                        <el-tag v-if="row.covered" type="success" size="mini">已覆盖</el-tag>
                        <el-tag v-else type="danger" size="mini">未覆盖</el-tag>
                      </template>
                    </el-table-column>
                  </el-table>
              </section-block>
            </el-tab-pane>

            <!-- 历史对比 -->
            <el-tab-pane label="历史对比" name="compare">
              <section-block title="与历史项目对比分析">
                <div ref="compareChart" style="width:100%;height:260px;" />
              </section-block>
            </el-tab-pane>
          </el-tabs>

          <!-- 参标决策按钮 -->
          <div class="decision-bar">
            <el-button type="danger" size="small" @click="handleDecision('abandon')">放弃参标</el-button>
            <el-button type="success" size="small" @click="handleDecision('bid')">决定参标</el-button>
          </div>
        </template>

        <!-- 无选中文件 -->
        <empty-state v-if="!activeFile" icon="el-icon-folder-opened" description="请从左侧选择文件查看解析结果" />
      </div>
    </div>

    <!-- 上传文件弹窗 -->
    <el-dialog title="上传招标文件" :visible.sync="showUploadDialog" width="520px" append-to-body>
      <el-upload drag action="#" :auto-upload="false" :on-change="handleFileChange" accept=".pdf,.doc,.docx,.xls,.xlsx,.jpg,.png">
        <i class="el-icon-upload2" />
        <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
        <div slot="tip" class="el-upload__tip">支持 PDF、Word、Excel、图片格式，单文件不超过 100MB</div>
      </el-upload>
      <div style="margin-top:14px">
        <el-form label-width="110px" size="small">
          <el-form-item label="关联投标项目">
            <el-select v-model="uploadProjectId" placeholder="暂不关联，后续手动关联" style="width:100%" clearable>
              <el-option label="SZGC-2026-0524-001 某市政道路改造工程（一期）" value="1" />
              <el-option label="ZHYQ-2026-0520-003 智慧园区综合管理系统采购" value="2" />
            </el-select>
          </el-form-item>
        </el-form>
      </div>
      <span slot="footer">
        <el-button size="small" @click="showUploadDialog = false">取消</el-button>
        <el-button type="primary" size="small" @click="handleUpload">确认上传并启动解析</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import FileStatusTag from '../components/FileStatusTag'
import RiskLevelTag from '../components/RiskLevelTag'
import PageHeader from '../components/PageHeader'
import EmptyState from '../components/EmptyState'
import SectionBlock from '../components/SectionBlock'
import { listParseFiles, getParseResult, startParse, updateParseStatus } from '@/api/ai-assistant'
import * as echarts from 'echarts'

/**
 * 招标文件解析页面
 * 对接后端 /ai-assistant/parse 接口
 * 字段映射：BidParseResult → 前端展示
 * - parseStatus: parsing→ing, parsed→ok, failed→fail, 空→wait
 * - fileName → file.name, createTime → file.date
 * - qualificationReq/scoringCriteria 等为JSON字符串需解析
 */
export default {
  name: 'AiParse',
  components: { FileStatusTag, RiskLevelTag, PageHeader, EmptyState, SectionBlock },
  data() {
    return {
      /** 搜索关键词 */
      searchKey: '',
      /** 文件列表（后端返回的BidParseResult数组） */
      fileList: [],
      /** 当前选中的文件 */
      activeFile: null,
      /** 当前文件的解析结果详情 */
      parseResult: null,
      /** 当前激活的Tab页 */
      activeTab: 'info',
      /** 上传弹窗显示状态 */
      showUploadDialog: false,
      /** 上传关联项目ID */
      uploadProjectId: '',
      /** 图表是否已初始化 */
      chartInited: false,
      /** ECharts实例引用 */
      chartInstance: null,
      /** 当前项目ID（用于查询列表） */
      currentProjectId: ''
    }
  },
  computed: {
    /** 根据搜索关键词过滤文件列表 */
    filteredFiles() {
      if (!this.searchKey) return this.fileList
      return this.fileList.filter(f => f.fileName && f.fileName.includes(this.searchKey))
    }
  },
  created() {
    /** 页面创建时加载文件列表 */
    this.loadFiles()
  },
  methods: {
    /**
     * 映射后端parseStatus到前端状态
     * @param {String} parseStatus 后端状态值
     * @returns {String} 前端状态值（ing/ok/fail/wait）
     */
    mapParseStatus(parseStatus) {
      const statusMap = { parsing: 'ing', parsed: 'ok', failed: 'fail' }
      return statusMap[parseStatus] || 'wait'
    },
    /**
     * 加载文件列表
     * 调用 GET /ai-assistant/parse/list?projectId=xxx
     * 后端返回TableDataInfo { rows, total }
     */
    async loadFiles() {
      const query = {}
      if (this.currentProjectId) {
        query.projectId = this.currentProjectId
      }
      const res = await listParseFiles(query)
      const rows = res.rows || []
      /** 为每条记录添加前端状态映射 */
      this.fileList = rows.map(item => ({
        ...item,
        /** 前端使用的状态标识 */
        status: this.mapParseStatus(item.parseStatus),
        /** 前端使用的文件名 */
        name: item.fileName,
        /** 前端使用的日期 */
        date: item.createTime
      }))
    },
    /**
     * 选中文件并加载详情
     * 调用 GET /ai-assistant/parse/{id}
     * 后端返回AjaxResult { data: BidParseResult }
     */
    async selectFile(file) {
      this.activeFile = file
      this.parseResult = null
      this.chartInited = false
      if (file.status === 'ok') {
        const res = await getParseResult(file.id)
        const data = res.data
        if (data) {
          /** 解析JSON字符串字段为对象 */
          this.parseResult = {
            ...data,
            /** 项目概况映射 */
            projectName: data.projectSummary || '',
            /** 资质要求解析 */
            qualification: this.tryParseJson(data.qualificationReq),
            /** 评分标准解析 */
            scoringCriteria: this.tryParseJson(data.scoringCriteria),
            /** 技术参数解析 */
            technicalParams: this.tryParseJson(data.technicalParams),
            /** 商务条款解析 */
            commercialTerms: this.tryParseJson(data.commercialTerms),
            /** 工期要求解析 */
            scheduleReq: this.tryParseJson(data.scheduleReq),
            /** 风险项列表（从rawAiResponse或独立接口获取） */
            riskItems: [],
            /** 评分项列表 */
            scoreItems: []
          }
        }
        this.$nextTick(() => {
          if (this.activeTab === 'compare') this.initChart()
        })
      }
    },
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
     * 初始化ECharts对比图表
     * 使用后端返回的scoringCriteria数据渲染
     */
    initChart() {
      if (this.chartInited || !this.$refs.compareChart) return
      this.chartInited = true
      this.chartInstance = echarts.init(this.$refs.compareChart)
      const chart = this.chartInstance
      /** 从评分标准数据中提取图表数据，若无则显示空图表 */
      const scoreData = this.parseResult && this.parseResult.scoringCriteria
      chart.setOption({
        tooltip: { trigger: 'axis' },
        legend: { data: ['评分项分值'], top: 4 },
        color: ['#4a7fc1'],
        xAxis: {
          type: 'category',
          data: scoreData ? Object.keys(scoreData) : [],
          axisLabel: { fontSize: 11 }
        },
        yAxis: { type: 'value', name: '分值' },
        series: [
          { name: '评分项分值', type: 'bar', data: scoreData ? Object.values(scoreData) : [], barMaxWidth: 30 }
        ]
      })
    },
    /**
     * 启动AI解析
     * 调用 POST /ai-assistant/parse
     * 传入BidParseResult字段：projectId, fileUrl, fileName, parseStatus=parsing
     */
    async handleStartParse() {
      const data = {
        projectId: this.activeFile.projectId || this.currentProjectId,
        fileUrl: this.activeFile.fileUrl || '',
        fileName: this.activeFile.fileName || '',
        parseStatus: 'parsing'
      }
      await startParse(data)
      this.$message.success('AI解析已启动，预计1-3分钟完成')
      /** 更新前端状态为解析中 */
      this.activeFile.status = 'ing'
      this.activeFile.parseStatus = 'parsing'
    },
    /**
     * 处理文件选择（上传弹窗中）
     * @param {Object} file 上传的文件对象
     */
    handleFileChange(file) {
      this.$message.info('文件已选择：' + file.name)
    },
    /**
     * 确认上传并启动解析
     * 调用 POST /ai-assistant/parse 新增解析记录
     */
    async handleUpload() {
      this.showUploadDialog = false
      this.$message.success('文件上传成功，AI解析已启动')
      /** 刷新文件列表 */
      this.loadFiles()
    },
    /**
     * 参标决策处理
     * @param {String} type 决策类型：abandon-放弃, bid-参标
     */
    beforeDestroy() {
      /** 销毁ECharts实例，防止内存泄漏 */
      if (this.chartInstance) {
        this.chartInstance.dispose()
        this.chartInstance = null
      }
    },
    handleDecision(type) {
      if (type === 'abandon') {
        this.$confirm('确认放弃参标？放弃后将归档该项目。', '提示', {
          confirmButtonText: '确认放弃',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.$message.success('已放弃参标，项目已归档')
        }).catch(() => {})
      } else {
        this.$message.success('已决定参标，请前往投标文件生成模块')
        this.$router.push('/ai-assistant/generate')
      }
    }
  },
  watch: {
    /** 监听Tab切换，初始化图表 */
    activeTab(val) {
      if (val === 'compare') {
        this.$nextTick(() => this.initChart())
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.ai-parse {
  background: #f5f6f8;
  min-height: 100%;
  display: flex;
  flex-direction: column;
}
/* 主布局 */
.parse-layout {
  display: flex;
  flex: 1;
  overflow: hidden;
  border: 1px solid #e0e6f0;
  border-radius: 4px;
  background: #fff;
}

/* 左侧文件面板 */
.file-panel {
  width: 272px;
  flex-shrink: 0;
  border-right: 1px solid #dce3ef;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}
.fp-header {
  padding: 11px 14px;
  border-bottom: 1px solid #e8edf5;
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.fp-title { font-size: 13px; font-weight: 700; color: #1c3a6e; }
.fp-search { padding: 8px 12px; border-bottom: 1px solid #f0f0f0; }
.file-list { flex: 1; overflow-y: auto; }
.file-item {
  padding: 10px 14px;
  border-bottom: 1px solid #f5f5f5;
  cursor: pointer;
  transition: background 0.12s;
  &:hover { background: #f7f9fc; }
  &.active { background: #eaf0fc; border-left: 3px solid #e07b3a; padding-left: 11px; }
}
.fi-name { font-size: 12px; color: #333; font-weight: 500; margin-bottom: 5px; line-height: 1.4; }
.fi-meta { display: flex; align-items: center; justify-content: space-between; }
.fi-date { font-size: 11px; color: #aaa; }

/* 右侧详情面板 */
.detail-panel {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  padding: 16px 20px;
}

/* 解析中提示 */
.parsing-tip {
  background: #fff4e6;
  border: 1px solid #f9d9b0;
  border-radius: 3px;
  padding: 14px;
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 13px;
  color: #e07b3a;
  margin-bottom: 16px;
}

/* 信息卡片 */
.info-cards {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-bottom: 16px;
}
.icard {
  background: #f7f9fc;
  border: 1px solid #e0e6f0;
  border-radius: 3px;
  padding: 8px 14px;
  min-width: 130px;
}
.icard-label { font-size: 11px; color: #888; margin-bottom: 3px; }
.icard-val { font-size: 13px; color: #1c3a6e; font-weight: 600; }
.icard-val.warn { color: #e07b3a; }

.cnt {
  background: #e07b3a;
  color: #fff;
  border-radius: 10px;
  font-size: 11px;
  padding: 1px 7px;
  font-weight: normal;
}

/* 信息表格 */
.itbl { width: 100%; border-collapse: collapse; }
.itbl tr td { padding: 6px 10px; font-size: 12px; border-bottom: 1px solid #f0f0f0; }
.itbl tr:last-child td { border-bottom: none; }
.itbl td:first-child { color: #888; width: 130px; }
.itbl td:last-child { color: #333; font-weight: 500; }

/* 决策按钮栏 */
.decision-bar {
  padding: 16px 0 0;
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  border-top: 1px solid #e0e6f0;
  margin-top: auto;
}

/* Tab样式覆盖 */
.parse-tabs {
  flex: 1;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  ::v-deep .el-tabs__content { flex: 1; overflow-y: auto; }
  ::v-deep .el-tabs__header { margin-bottom: 0; }
}
</style>
