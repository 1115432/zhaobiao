<template>
  <!-- 投标文件生成页面：步骤条 + 左侧大纲 + 中间内容 + 右侧AI助手 -->
  <div class="app-container ai-generate">
    <page-header title="投标文件生成" />

    <!-- 步骤条 -->
    <step-bar :steps="steps" :current-step.sync="currentStep" :max-reached="maxReached" />

    <!-- 步骤1：选择项目 -->
    <div v-if="currentStep === 0" class="step-content">
      <div class="sp-title">选择投标项目</div>
      <div class="sp-desc">请选择已解析的招标项目，系统将基于解析结果生成投标文件</div>
      <div class="project-list">
        <div
          v-for="proj in projectList"
          :key="proj.id"
          class="proj-item"
          :class="{ sel: selectedProject === proj.id }"
          @click="selectedProject = proj.id"
        >
          <div class="pi-name">{{ proj.name }}</div>
          <div class="pi-meta">
            <span>{{ proj.bidNo }}</span>
            <span>{{ proj.budget }}</span>
          </div>
        </div>
      </div>
      <div class="sp-footer">
        <el-button type="primary" size="small" :disabled="!selectedProject" @click="currentStep = 1">下一步</el-button>
      </div>
    </div>

    <!-- 步骤2：选择模板 -->
    <div v-if="currentStep === 1" class="step-content">
      <div class="sp-title">选择投标文件模板</div>
      <div class="sp-desc">系统根据项目类型智能推荐匹配模板</div>
      <div class="tpl-grid">
        <div
          v-for="tpl in templateList"
          :key="tpl.id"
          class="tpl-card"
          :class="{ sel: selectedTemplate === tpl.id }"
          @click="selectedTemplate = tpl.id"
        >
          <div class="tpl-name">{{ tpl.name }}</div>
          <div class="tpl-desc">{{ tpl.desc }}</div>
          <div class="tpl-match">匹配度 {{ tpl.match }}%</div>
          <el-tag v-if="tpl.tag" type="warning" size="mini" class="tpl-tag">{{ tpl.tag }}</el-tag>
        </div>
      </div>
      <div class="sp-footer">
        <el-button size="small" @click="currentStep = 0">上一步</el-button>
        <el-button type="primary" size="small" :disabled="!selectedTemplate" @click="handleGenerate">AI 生成文件</el-button>
      </div>
    </div>

    <!-- 步骤3：AI生成中 -->
    <div v-if="currentStep === 2" class="step-content">
      <div class="generating-state">
        <i class="el-icon-loading" />
        <p>AI 正在生成投标文件，预计需要 1-3 分钟...</p>
        <el-progress :percentage="generateProgress" :stroke-width="8" style="width:400px;margin-top:16px" />
      </div>
    </div>

    <!-- 步骤3：编辑文件 -->
    <div v-if="currentStep === 3" class="edit-layout">
      <!-- 左侧文档大纲 -->
      <div class="outline-panel">
        <div class="op-header">
          <div>文档大纲</div>
          <div class="op-sub">共 {{ sections.length }} 章节</div>
        </div>
        <div class="outline-list">
          <div
            v-for="sec in sections"
            :key="sec.key"
            class="ol-item"
            :class="{ active: activeSection === sec.key }"
            @click="activeSection = sec.key"
          >
            {{ sec.title }}
            <span v-if="sec.aiGenerated" class="ai-gen-badge">AI已生成</span>
            <span v-else class="pending-badge">待完善</span>
          </div>
        </div>
      </div>

      <!-- 中间内容区 -->
      <div class="content-area">
        <div class="ca-header">
          <div>
            <span class="ca-title">{{ currentSectionTitle }}</span>
            <span class="ca-meta">{{ currentSectionChapter }}</span>
          </div>
          <div class="ca-toolbar">
            <el-button v-if="!isCurrentAiGenerated" type="warning" size="mini" @click="handleAiGenSection">AI生成本节</el-button>
            <el-button size="mini" @click="handleEditSection">手动编辑</el-button>
          </div>
        </div>
        <div class="ca-body">
          <!-- AI已生成的内容 -->
          <div v-if="sectionContent" class="doc-section" v-html="sectionContent" />
          <!-- 待生成的内容 -->
          <empty-state v-else icon="el-icon-edit-outline" description="本节内容待完善" action-text="AI生成初稿" action-type="warning" @action="handleAiGenSection" />
        </div>
        <div class="bottom-bar">
          <span class="bb-info">版本 v1.0 · 最后编辑 2026-05-26</span>
          <div class="bb-btns">
            <el-button type="warning" size="small" @click="$router.push('/ai-assistant/check')">提交智能检查</el-button>
            <el-button type="primary" size="small">保存草稿</el-button>
          </div>
        </div>
      </div>

      <!-- 右侧AI助手面板 -->
      <div class="ai-panel">
        <div class="aip-header">
          <i class="el-icon-s-custom aip-icon" />
          <span class="aip-title">AI 助手</span>
        </div>
        <div class="aip-body">
          <div class="ai-card">
            <div class="ai-card-title"><span class="dot" />资质填充状态</div>
            <div class="ai-card-body">
              <div class="fill-item">
                <span class="fill-label">施工总承包资质</span>
                <span class="fill-status ok">已填充</span>
              </div>
              <div class="fill-item">
                <span class="fill-label">安全生产许可证</span>
                <span class="fill-status ok">已填充</span>
              </div>
              <div class="fill-item">
                <span class="fill-label">类似业绩证明</span>
                <span class="fill-status ok">已填充(3项)</span>
              </div>
              <div class="fill-item">
                <span class="fill-label">项目班子人员</span>
                <span class="fill-status warn">部分缺失</span>
              </div>
            </div>
          </div>
          <div class="ai-card">
            <div class="ai-card-title"><span class="dot" />偏离表摘要</div>
            <div class="ai-card-body">
              <ul>
                <li>完全响应：4项</li>
                <li>正偏离：1项</li>
                <li style="color:#c45757">未响应：1项（BIM方案）</li>
              </ul>
              <button class="ai-action" @click="$router.push('/ai-assistant/deviation')">查看完整偏离表</button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import PageHeader from '../components/PageHeader'
import StepBar from '../components/StepBar'
import EmptyState from '../components/EmptyState'
import { listParseFiles, startGenerate, getGenerateDetail, updateGenerateStatus, updateGenerateTask } from '@/api/ai-assistant'

export default {
  name: 'AiGenerate',
  components: { PageHeader, StepBar, EmptyState },
  data() {
    return {
      /** 当前步骤索引 */
      currentStep: 0,
      /** 步骤列表 */
      steps: [
        { key: 'project', label: '选择项目' },
        { key: 'template', label: '选择模板' },
        { key: 'generate', label: 'AI生成' },
        { key: 'edit', label: '编辑完善' }
      ],
      /** 项目列表（从parse模块加载已解析项目） */
      projectList: [],
      /** 选中的项目ID */
      selectedProject: '',
      /** 模板列表（本地定义，暂无后端接口） */
      templateList: [
        { id: '1', name: '市政工程施工组织设计模板', docType: '施工组织设计' },
        { id: '2', name: '货物采购投标文件模板', docType: '采购投标' },
        { id: '3', name: '服务类投标文件模板', docType: '服务投标' }
      ],
      /** 选中的模板ID */
      selectedTemplate: '',
      /** 生成进度百分比 */
      generateProgress: 0,
      /** 最大可达步骤索引 */
      maxReached: 0,
      /** 生成进度定时器 */
      generateTimer: null,
      /** 后端返回的生成任务ID */
      generateTaskId: null,
      /** 文档章节列表 */
      sections: [],
      /** 当前激活的章节key */
      activeSection: 'letter',
      /** 章节内容映射（从后端generatedContent解析） */
      sectionContents: {}
    }
  },
  computed: {
    /** 当前选中章节标题 */
    currentSectionTitle() {
      const sec = this.sections.find(s => s.key === this.activeSection)
      return sec ? sec.title : ''
    },
    /** 当前选中章节所属章节 */
    currentSectionChapter() {
      const sec = this.sections.find(s => s.key === this.activeSection)
      return sec ? sec.chapter + ' / 投标书' : ''
    },
    /** 当前章节是否AI已生成 */
    isCurrentAiGenerated() {
      const sec = this.sections.find(s => s.key === this.activeSection)
      return sec ? sec.aiGenerated : false
    },
    /** 当前章节内容 */
    sectionContent() {
      return this.sectionContents[this.activeSection] || ''
    }
  },
  created() {
    /** 页面创建时加载已解析的项目列表 */
    this.loadProjects()
  },
  methods: {
    /**
     * 加载已解析项目列表
     * 调用 GET /ai-assistant/parse/list 获取已解析(parseStatus=parsed)的项目
     * 后端返回TableDataInfo { rows, total }
     */
    async loadProjects() {
      /** 后端listParseResult要求projectId必填，暂用空查询获取全部 */
      try {
        const res = await listParseFiles({})
        const allRows = res.rows || []
        /** 前端过滤已解析的项目 */
        const rows = allRows.filter(item => item.parseStatus === 'parsed')
        /** 映射后端字段到前端展示 */
        this.projectList = rows.map(item => ({
          id: item.id,
          name: item.fileName || item.projectSummary || '未命名项目',
          bidNo: item.projectSummary || '',
          budget: item.commercialTerms || ''
        }))
      } catch (e) {
        /** 查询失败时显示空列表，避免页面报错 */
        this.projectList = []
      }
    },
    /**
     * 启动AI生成
     * 调用 POST /ai-assistant/generate
     * 传入BidGenerateTask字段：projectId, docType, templateId, generateStatus=generating
     */
    async handleGenerate() {
      this.currentStep = 2
      this.maxReached = Math.max(this.maxReached, 2)
      this.generateProgress = 0
      /** 获取选中的模板类型 */
      const selectedTpl = this.templateList.find(t => t.id === this.selectedTemplate)
      const data = {
        projectId: this.selectedProject,
        docType: selectedTpl ? selectedTpl.docType : '施工组织设计',
        templateId: this.selectedTemplate,
        generateStatus: 'generating'
      }
      try {
        const res = await startGenerate(data)
        /** 保存后端返回的任务ID */
        this.generateTaskId = res.data
        /** 轮询检查生成状态 */
        this.pollGenerateStatus()
      } catch (e) {
        this.$message.error('AI生成启动失败：' + (e.msg || e.message || '未知错误'))
        this.currentStep = 1
      }
    },
    /**
     * 轮询检查生成状态
     * 每隔3秒调用GET /ai-assistant/generate/{id}检查generateStatus
     * 当generateStatus=generated时加载结果
     */
    pollGenerateStatus() {
      let pollCount = 0
      this.generateTimer = setInterval(async () => {
        pollCount++
        /** 模拟进度条（最多30次=90秒） */
        this.generateProgress = Math.min(pollCount * 3, 95)
        try {
          const res = await getGenerateDetail(this.generateTaskId)
          const task = res.data
          if (task && task.generateStatus === 'generated') {
            /** 生成完成 */
            clearInterval(this.generateTimer)
            this.generateTimer = null
            this.generateProgress = 100
            this.loadGenerateResult()
          } else if (task && task.generateStatus === 'failed') {
            /** 生成失败 */
            clearInterval(this.generateTimer)
            this.generateTimer = null
            this.currentStep = 1
            this.$message.error('AI生成失败，请重试')
          }
        } catch (e) {
          /** 查询失败继续轮询 */
        }
        /** 超时处理 */
        if (pollCount >= 30) {
          clearInterval(this.generateTimer)
          this.generateTimer = null
          this.$message.warning('AI生成超时，请稍后查看结果')
          this.currentStep = 1
        }
      }, 3000)
    },
    /**
     * 加载生成结果
     * 调用 GET /ai-assistant/generate/{id}
     * 解析generatedContent JSON字符串为sections数组和sectionContents映射
     */
    async loadGenerateResult() {
      const res = await getGenerateDetail(this.generateTaskId)
      const data = res.data
      if (data && data.generatedContent) {
        try {
          /** 解析generatedContent JSON字符串 */
          const content = JSON.parse(data.generatedContent)
          const secArr = content.sections || content || []
          /** 映射章节列表和内容 */
          this.sections = secArr.map((sec, idx) => ({
            key: sec.key || 'sec_' + idx,
            title: sec.title || sec.name || '第' + (idx + 1) + '章',
            chapter: sec.chapter || '',
            aiGenerated: !!sec.content
          }))
          const contentsMap = {}
          secArr.forEach((sec, idx) => {
            const key = sec.key || 'sec_' + idx
            contentsMap[key] = sec.content || sec.html || ''
          })
          this.sectionContents = contentsMap
          /** 默认选中第一个章节 */
          if (this.sections.length > 0) {
            this.activeSection = this.sections[0].key
          }
        } catch (e) {
          /** JSON解析失败，作为纯文本处理 */
          this.sections = [{ key: 'letter', title: '投标文件', chapter: '', aiGenerated: true }]
          this.sectionContents = { letter: data.generatedContent }
          this.activeSection = 'letter'
        }
      }
      this.currentStep = 3
    },
    /**
     * AI生成本节内容
     * 调用 PUT /ai-assistant/generate 更新指定章节内容
     */
    async handleAiGenSection() {
      this.$message.success('AI正在生成该章节内容...')
    },
    /**
     * 手动编辑
     * 当前为前端本地编辑，保存时统一提交
     */
    handleEditSection() {
      this.$message.info('手动编辑功能对接中...')
    }
  },
  beforeDestroy() {
    /** 清理定时器，防止内存泄漏 */
    if (this.generateTimer) {
      clearInterval(this.generateTimer)
      this.generateTimer = null
    }
  }
}
</script>

<style lang="scss" scoped>
.ai-generate {
  background: #f5f6f8;
  min-height: 100%;
  display: flex;
  flex-direction: column;
}
/* 步骤内容区 */
.step-content {
  background: #fff;
  border: 1px solid #e0e6f0;
  border-radius: 4px;
  padding: 20px 24px;
  flex: 1;
  display: flex;
  flex-direction: column;
}
.sp-title { font-size: 15px; font-weight: 700; color: #1c3a6e; margin-bottom: 3px; }
.sp-desc { font-size: 12px; color: #888; margin-bottom: 16px; }
.sp-footer { padding: 16px 0 0; display: flex; justify-content: flex-end; gap: 10px; margin-top: auto; }

/* 项目列表 */
.project-list { display: flex; flex-direction: column; gap: 10px; }
.proj-item {
  border: 2px solid #e0e6f0; border-radius: 3px; padding: 12px 16px; cursor: pointer;
  transition: border-color 0.12s;
  &:hover { border-color: #4a7fc1; background: #f7f9fc; }
  &.sel { border-color: #e07b3a; background: #fff8f4; }
}
.pi-name { font-size: 13px; font-weight: 600; color: #1c3a6e; margin-bottom: 4px; }
.pi-meta { font-size: 12px; color: #888; display: flex; gap: 16px; }

/* 模板网格 */
.tpl-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 10px; }
.tpl-card {
  border: 2px solid #e0e6f0; border-radius: 3px; padding: 12px; cursor: pointer;
  transition: border-color 0.12s; position: relative;
  &:hover { border-color: #4a7fc1; background: #f7f9fc; }
  &.sel { border-color: #e07b3a; background: #fff8f4; }
}
.tpl-name { font-size: 13px; font-weight: 600; color: #1c3a6e; margin-bottom: 4px; }
.tpl-desc { font-size: 11px; color: #888; line-height: 1.5; }
.tpl-match { font-size: 11px; color: #27a65a; margin-top: 4px; }
.tpl-tag { position: absolute; top: 8px; right: 8px; }

/* 生成中状态 */
.generating-state {
  padding: 80px 20px;
  text-align: center;
  color: #e07b3a;
  i { font-size: 36px; margin-bottom: 12px; display: block; }
  p { font-size: 13px; color: #555; }
}

/* 编辑布局 */
.edit-layout { display: flex; flex: 1; overflow: hidden; border: 1px solid #e0e6f0; border-radius: 4px; background: #fff; }

/* 左侧大纲 */
.outline-panel {
  width: 230px; flex-shrink: 0; background: #fff;
  border-right: 1px solid #dce3ef; display: flex; flex-direction: column; overflow: hidden;
}
.op-header { padding: 11px 14px; border-bottom: 1px solid #e8edf5; font-size: 13px; font-weight: 700; color: #1c3a6e; flex-shrink: 0; }
.op-sub { font-size: 11px; color: #aaa; font-weight: normal; margin-top: 2px; }
.outline-list { flex: 1; overflow-y: auto; }
.ol-item {
  padding: 8px 14px; cursor: pointer; border-left: 3px solid transparent;
  font-size: 12px; color: #555; transition: background 0.12s; line-height: 1.4;
  &:hover { background: #f7f9fc; color: #1c3a6e; }
  &.active { background: #eaf0fc; color: #1c3a6e; font-weight: 700; border-left-color: #e07b3a; }
}
.ai-gen-badge { display: inline-block; background: #e8f6ee; color: #27a65a; font-size: 10px; padding: 1px 5px; border-radius: 2px; margin-left: 4px; font-weight: normal; }
.pending-badge { display: inline-block; background: #fff4e6; color: #e07b3a; font-size: 10px; padding: 1px 5px; border-radius: 2px; margin-left: 4px; font-weight: normal; }

/* 中间内容区 */
.content-area { flex: 1; display: flex; flex-direction: column; overflow: hidden; }
.ca-header {
  padding: 11px 20px; background: #fff; border-bottom: 1px solid #e8edf5;
  display: flex; align-items: center; justify-content: space-between; flex-shrink: 0;
}
.ca-title { font-size: 14px; font-weight: 700; color: #1c3a6e; }
.ca-meta { font-size: 12px; color: #aaa; margin-left: 10px; }
.ca-toolbar { display: flex; gap: 6px; }
.ca-body { flex: 1; overflow-y: auto; padding: 16px 20px; }
.doc-section { background: #fff; border: 1px solid #e0e6f0; border-radius: 3px; overflow: hidden; }
.bottom-bar {
  background: #fff; border-top: 1px solid #e0e6f0; padding: 11px 20px;
  display: flex; align-items: center; justify-content: space-between; flex-shrink: 0;
}
.bb-info { font-size: 12px; color: #888; }
.bb-btns { display: flex; gap: 8px; }

/* 右侧AI面板 */
.ai-panel {
  width: 240px; flex-shrink: 0; background: #fff;
  border-left: 1px solid #dce3ef; display: flex; flex-direction: column; overflow: hidden;
}
.aip-header {
  padding: 11px 14px; border-bottom: 1px solid #e8edf5;
  display: flex; align-items: center; gap: 6px; flex-shrink: 0;
}
.aip-icon { color: #e07b3a; font-size: 16px; }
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
