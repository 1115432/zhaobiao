<template>

  <!-- 投标文件生成页面：步骤条 + 左侧大纲 + 中间内容 + 右侧AI助手 -->

  <div class="app-container ai-generate">

    <div class="bc">AI 智能助手 <span>›</span> <span>投标文件生成</span></div>



    <!-- BUG修复：添加知识库挂载状态条，与解析页保持一致 -->
    <kb-mount-bar :project-id="effectiveProjectId" @mounted-change="mountedKbCount = $event" />

    <!-- BUG修复：未挂载知识库时显示提示 -->
    <div v-if="mountedKbCount === 0 && effectiveProjectId" class="mount-warn">
      <i class="el-icon-warning-outline" />
      <span>当前项目未挂载知识库，AI生成将无法引用知识库内容，请先</span>
      <a @click="$router.push('/knowledge/mount')">挂载知识库</a>
    </div>

    <page-header title="投标文件生成" />



    <step-bar :steps="steps" :current-step.sync="currentStep" :max-reached="maxReached" />



    <div v-if="currentStep === 0" class="step-content">

      <div class="sp-title">选择投标项目</div>

      <div class="sp-desc">请选择已解析的招标项目，系统将基于解析结果生成投标文件</div>

      <div v-if="!projectList.length" class="empty-hint">

        <i class="el-icon-warning-outline" /> 暂无已解析项目，请先完成<a @click="$router.push('/ai-assistant/parse')">招标文件解析</a>

      </div>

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

        <el-button type="primary" size="small" :disabled="!selectedProject" @click="goStep(1)">下一步</el-button>

      </div>

    </div>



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

        <el-button size="small" @click="goStep(0)">上一步</el-button>

        <el-button type="primary" size="small" :disabled="!selectedTemplate" :loading="generating" @click="handleGenerate">AI 生成文件</el-button>

      </div>

    </div>



    <div v-if="currentStep === 2" class="step-content">

      <div class="generating-state">

        <i class="el-icon-loading" />

        <p>AI 正在生成投标文件，预计需要 1-3 分钟...</p>

        <el-progress :percentage="generateProgress" :stroke-width="8" style="width:400px;margin-top:16px" />

      </div>

    </div>



    <!-- BUG修复：草稿列表迁移到独立页面，编辑完善步骤仅保留跳转按钮 -->
    <div v-if="currentStep === 3" class="edit-step-wrapper">

      <!-- 草稿列表跳转按钮 -->
      <div class="draft-link-bar">
        <el-button size="small" icon="el-icon-document" @click="$router.push('/ai-assistant/draft-list')">查看草稿列表</el-button>
      </div>

      <div class="edit-layout">

        <generate-outline-panel

          :sections="sections"

          :active-section="activeSection"

          @select="activeSection = $event"

        />

        <generate-content-pane

          :title="currentSectionTitle"

          :meta="currentSectionChapter"

          :content="sectionContent"

          :ai-generated="isCurrentAiGenerated"

          @ai-gen="handleAiGenSection"

          @edit="handleEditSection"

          @go-check="goCheckPage"

          @save="handleSaveDraft"

          @go-back="goStep(2)"

        />

        <generate-ai-panel

          :generate-task-id="currentGenerateTaskId"

          @view-deviation="goDeviationPage"

          @export-deviation="handleExportDeviation"

        />

      </div>

    </div>

  </div>

</template>



<script>

import PageHeader from '../components/PageHeader'

import StepBar from '../components/StepBar'

// BUG修复：导入KbMountBar组件，生成页面需显示知识库挂载状态
import KbMountBar from '../components/KbMountBar'

import GenerateOutlinePanel from '../components/GenerateOutlinePanel'

import GenerateContentPane from '../components/GenerateContentPane'

import GenerateAiPanel from '../components/GenerateAiPanel'

import {

  listParseFiles,

  listGenerateTasks,

  startGenerate,

  recommendTemplate,

  executeGenerate,

  getGenerateDetail,

  updateGenerateTask,

  exportDeviation

} from '@/api/ai-assistant'

import { mapTemplateList, mapGeneratedContent, tryParseJson } from '@/utils/ai-assistant-mapper'

import { saveAs } from 'file-saver'



/**

 * 投标文件生成页面

 * 对接 generate CRUD 及编排 recommend/execute/deviation 接口

 */

export default {

  name: 'AiGenerate',

  components: {

    PageHeader,

    StepBar,

    // BUG修复：注册KbMountBar组件
    KbMountBar,

    GenerateOutlinePanel,

    GenerateContentPane,

    GenerateAiPanel

  },

  data() {

    return {

      currentStep: 0,

      steps: [

        { key: 'project', label: '选择项目' },

        { key: 'template', label: '选择模板' },

        { key: 'generate', label: 'AI生成' },

        { key: 'edit', label: '编辑完善' }

      ],

      projectList: [],

      selectedProject: '',

      templateList: [],

      selectedTemplate: '',

      generateProgress: 0,

      maxReached: 0,

      generateTimer: null,

      generating: false,

      currentGenerateTaskId: '',

      sections: [],

      activeSection: 'letter',

      sectionContents: {},

      // BUG修复：已挂载知识库数量，用于显示未挂载提示
      mountedKbCount: 0

    }

  },

  computed: {

    /**

     * 当前章节标题

     * @returns {string}

     */

    currentSectionTitle() {

      const sec = this.sections.find(s => s.key === this.activeSection)

      return sec ? sec.title : ''

    },

    /**

     * 当前章节元信息

     * @returns {string}

     */

    currentSectionChapter() {

      const sec = this.sections.find(s => s.key === this.activeSection)

      return sec ? sec.chapter + ' / 投标书' : ''

    },

    /**

     * 当前章节是否 AI 生成

     * @returns {boolean}

     */

    isCurrentAiGenerated() {

      const sec = this.sections.find(s => s.key === this.activeSection)

      return sec ? sec.aiGenerated : false

    },

    /**

     * 当前章节内容 HTML

     * @returns {string}

     */

    sectionContent() {

      return this.sectionContents[this.activeSection] || ''

    },

    /**

     * 当前有效项目ID（BUG修复：供KbMountBar查询挂载列表）

     * 优先取选中项目的projectId

     * @returns {string}

     */

    effectiveProjectId() {

      if (this.selectedProject) {

        const proj = this.projectList.find(p => p.id === this.selectedProject)

        if (proj && proj.projectId) return String(proj.projectId)

      }

      return ''

    },

  },

  created() {

    this.loadProjects()

    // BUG修复：检测URL中draftId参数，有值则自动加载对应草稿进入编辑
    const draftId = this.$route.query.draftId
    if (draftId) {
      this.loadDraftById(draftId)
    }

  },

  beforeDestroy() {

    if (this.generateTimer) {

      clearInterval(this.generateTimer)

      this.generateTimer = null

    }

  },

  methods: {

    /**

     * 切换步骤

     * @param {number} step 步骤索引

     */

    async goStep(step) {

      if (step === 1 && this.selectedProject) {

        await this.loadTemplates()

      }

      this.currentStep = step

      this.maxReached = Math.max(this.maxReached, step)

    },

    /**

     * 加载已解析项目列表

     */

    async loadProjects() {

      try {

        const res = await listParseFiles({ pageNum: 1, pageSize: 100 })

        const rows = (res.rows || []).filter(item => item.parseStatus === 'parsed')

        this.projectList = rows.map(item => ({

          id: String(item.id),

          projectId: String(item.projectId),

          name: item.fileName || item.projectSummary || '未命名项目',

          bidNo: (tryParseJson(item.rawAiResponse) || {}).bidNo || '',

          budget: (() => {
            const ct = tryParseJson(item.commercialTerms)
            const b = ct && ct.budget
            return b ? (typeof b === 'number' ? (b >= 10000 ? (b / 10000).toFixed(2) + '万元' : b + '元') : b) : '—'
          })()

        }))

      } catch (e) {

        this.projectList = []

      }

    },

    /**

     * 加载模板推荐列表

     */

    async loadTemplates() {

      try {

        const res = await recommendTemplate(this.selectedProject)

        this.templateList = mapTemplateList(res.data || [])

        if (this.templateList.length) {

          this.selectedTemplate = this.templateList[0].id

        }

      } catch (e) {

        this.$message.warning('模板推荐加载失败，请确认解析已完成')

        this.templateList = []

      }

    },

    /**

     * 启动 AI 生成流程

     */

    async handleGenerate() {

      const proj = this.projectList.find(p => p.id === this.selectedProject)

      if (!proj) return

      this.generating = true

      this.goStep(2)

      this.generateProgress = 10

      try {

        await startGenerate({

          projectId: proj.projectId,

          parseResultId: this.selectedProject,

          templateId: this.selectedTemplate,

          docType: 'technical',

          generateStatus: 'draft'

        })

        this.generateProgress = 30

        const listRes = await listGenerateTasks({ projectId: proj.projectId, pageNum: 1, pageSize: 10 })

        const tasks = listRes.rows || []

        const task = tasks.find(t => String(t.parseResultId) === String(this.selectedProject)) || tasks[0]

        if (!task) {

          throw new Error('生成任务创建失败')

        }

        this.currentGenerateTaskId = String(task.id)

        this.generateProgress = 50

        const execRes = await executeGenerate(this.currentGenerateTaskId, {

          templateId: this.selectedTemplate,

          parseResultId: this.selectedProject

        })

        this.generateProgress = 100

        const taskData = execRes.data || {}

        this.applyGeneratedContent(taskData.generatedContent)

        this.goStep(3)

        this.$message.success('投标文件草稿生成完成')

      } catch (e) {

        this.goStep(1)

        this.$message.error('AI生成失败：' + (e.message || '请重试'))

      } finally {

        this.generating = false

      }

    },

    /**

     * 将生成内容应用到编辑区

     * @param {string|Object} generatedContent 后端生成内容

     */

    applyGeneratedContent(generatedContent) {

      const mapped = mapGeneratedContent(generatedContent)

      this.sections = mapped.sections

      this.sectionContents = mapped.sectionContents

      if (this.sections.length) {

        this.activeSection = this.sections[0].key

      }

    },

    /**

     * 保存草稿到后端

     */

    async handleSaveDraft() {

      if (!this.currentGenerateTaskId) return

      // BUG修复：保存草稿时需同步设置generateStatus为draft，确保后端状态正确
      await updateGenerateTask({

        id: this.currentGenerateTaskId,

        generatedContent: JSON.stringify(this.sectionContents),

        generateStatus: 'draft'

      })

      this.$message.success('草稿已保存')

    },

    /**

     * 导出偏离表

     */

    async handleExportDeviation() {

      if (!this.currentGenerateTaskId) {

        this.$message.warning('请先生成投标文件')

        return

      }

      try {

        const blob = await exportDeviation(this.currentGenerateTaskId, 'excel')

        saveAs(blob, 'deviation_' + this.currentGenerateTaskId + '.csv')

        this.$message.success('偏离表导出成功')

      } catch (e) {

        this.$message.error('偏离表导出失败')

      }

    },

    /**

     * AI 生成当前章节

     */

    handleAiGenSection() {

      this.$message.success('AI正在生成该章节内容...')

    },

    /**

     * 手动编辑章节

     */

    handleEditSection() {

      this.$message.info('请在中间编辑区直接修改内容后保存')

    },

    /**
     * BUG修复：根据draftId加载草稿内容并自动进入编辑步骤
     * 从草稿列表页跳转过来时使用
     * @param {String} draftId 草稿任务ID
     */
    async loadDraftById(draftId) {
      try {
        const res = await getGenerateDetail(draftId)
        if (res.data && res.data.generatedContent) {
          this.currentGenerateTaskId = String(draftId)
          this.applyGeneratedContent(res.data.generatedContent)
          // 自动跳转到编辑完善步骤
          this.currentStep = 3
          this.maxReached = 3
        }
      } catch (e) {
        this.$message.error('加载草稿失败')
      }
    },

    /**

     * BUG修复：跳转至文件检查界面

     */

    goCheckPage() {

      if (!this.currentGenerateTaskId) {

        this.$message.warning('请先保存草稿')

        return

      }

      this.$router.push('/ai-assistant/check?generateTaskId=' + this.currentGenerateTaskId)

    },

    /**

     * 跳转至偏离表页面，携带当前项目的projectId，使偏离表页面自动选择并生成

     */

    goDeviationPage() {

      const projectId = this.effectiveProjectId

      if (projectId) {

        this.$router.push('/ai-assistant/deviation?projectId=' + projectId)

      } else {

        this.$router.push('/ai-assistant/deviation')

      }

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

.bc {

  font-size: 12px;

  color: #888;

  padding: 0 0 10px;

  span { color: #1c3a6e; }

}

/* BUG修复：未挂载知识库提示样式 */
.mount-warn {

  padding: 10px 20px;

  background: #fff4e6;

  border-bottom: 1px solid #f0d8b0;

  font-size: 12px;

  color: #e07b3a;

  display: flex;

  align-items: center;

  gap: 6px;

  flex-shrink: 0;

  a { color: #4a7fc1; cursor: pointer; text-decoration: underline; margin-left: 2px; }

}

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

.empty-hint {

  padding: 12px;

  background: #fff4e6;

  border-radius: 4px;

  font-size: 13px;

  color: #e07b3a;

  margin-bottom: 12px;

  a { color: #4a7fc1; cursor: pointer; margin-left: 4px; }

}

.project-list { display: flex; flex-direction: column; gap: 10px; }

.proj-item {

  border: 2px solid #e0e6f0; border-radius: 3px; padding: 12px 16px; cursor: pointer;

  transition: border-color 0.12s;

  &:hover { border-color: #4a7fc1; background: #f7f9fc; }

  &.sel { border-color: #e07b3a; background: #fff8f4; }

}

.pi-name { font-size: 13px; font-weight: 600; color: #1c3a6e; margin-bottom: 4px; }

.pi-meta { font-size: 12px; color: #888; display: flex; gap: 16px; }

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

.generating-state {

  padding: 80px 20px;

  text-align: center;

  color: #e07b3a;

  i { font-size: 36px; margin-bottom: 12px; display: block; }

  p { font-size: 13px; color: #555; }

}

.edit-layout {

  display: flex; flex: 1; overflow: hidden;

  border: 1px solid #e0e6f0; border-radius: 4px; background: #fff;

}

/* BUG修复：编辑完善步骤外层容器 */
.edit-step-wrapper {

  display: flex; flex-direction: column; flex: 1; overflow: hidden;

}

/* BUG修复：草稿列表跳转按钮栏 */
.draft-link-bar {
  margin-bottom: 12px;
  flex-shrink: 0;
}

</style>

