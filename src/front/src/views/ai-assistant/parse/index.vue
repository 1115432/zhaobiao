<template>

  <!-- 招标文件解析页面：知识库挂载条 + 文件列表 + 解析详情 -->

  <div class="app-container ai-parse">

    <div class="bc">AI 智能助手 <span>›</span> <span>招标文件解析</span></div>



    <kb-mount-bar :project-id="effectiveProjectId" @mounted-change="mountedKbCount = $event" />



    <page-header title="招标文件解析">

      <el-button size="small" @click="aiPanelVisible = !aiPanelVisible">

        {{ aiPanelVisible ? 'AI 助手 ◀' : 'AI 助手 ▶' }}

      </el-button>

      <el-button type="warning" size="small" icon="el-icon-upload2" @click="openUploadDialog">上传文件</el-button>

    </page-header>



    <parse-intro-card v-if="!activeFile" />



    <div class="parse-main-wrap">

      <div class="parse-layout">

        <parse-file-panel

          :files="filteredFiles"

          :active-file="activeFile"

          :search-key.sync="searchKey"

          @select="selectFile"

        />



        <div class="detail-panel">

        <div v-if="activeFile && activeFile.status === 'ing'" class="parsing-tip">

          <i class="el-icon-loading" />

          <span>AI 正在解析该文件，预计1-3分钟完成...</span>

        </div>



        <div v-if="activeFile && activeFile.status === 'fail'" class="fail-tip">

          <i class="el-icon-warning-outline" />

          <span>解析失败：文件可能已加密或格式不支持，请解密后重新上传。</span>

          <el-button type="text" size="mini" @click="handleStartParse">重新解析</el-button>

        </div>



        <empty-state

          v-if="activeFile && activeFile.status === 'wait'"

          icon="el-icon-document"

          description="该文件尚未解析"

          action-text="立即启动 AI 解析"

          action-type="warning"

          @action="handleStartParse"

        />



        <template v-if="activeFile && activeFile.status === 'ok' && parseResult">

          <parse-info-cards :parse-result="parseResult" />

          <parse-detail-tabs

            :parse-result="parseResult"

            :active-tab.sync="activeTab"

            :project-id="parseResult.projectId"

          />

          <div class="decision-bar">

            <el-button type="danger" size="small" @click="handleDecision('abandon')">放弃参标</el-button>

            <el-button type="success" size="small" @click="handleDecision('bid')">决定参标</el-button>

          </div>

        </template>



        <empty-state v-if="!activeFile" icon="el-icon-folder-opened" description="请从左侧选择文件查看解析结果" />

        </div>

      </div>



      <ai-chat-panel

        :visible.sync="aiPanelVisible"

        :project-id="effectiveProjectId"

        :parse-result-id="chatParseResultId"

        :parse-status="chatParseStatus"

        :active-file-name="activeFile ? activeFile.name : ''"

        :mounted-kb-count="mountedKbCount"

      />

    </div>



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

              <el-option

                v-for="proj in projectOptions"

                :key="proj.projectId"

                :label="proj.projectCode + ' ' + proj.projectName"

                :value="proj.projectId"

              />

            </el-select>

          </el-form-item>

        </el-form>

      </div>

      <span slot="footer">

        <el-button size="small" @click="showUploadDialog = false">取消</el-button>

        <el-button type="primary" size="small" :loading="uploading" @click="handleUpload">确认上传并启动解析</el-button>

      </span>

    </el-dialog>

  </div>

</template>



<script>

import PageHeader from '../components/PageHeader'

import EmptyState from '../components/EmptyState'

import KbMountBar from '../components/KbMountBar'

import ParseIntroCard from '../components/ParseIntroCard'

import ParseFilePanel from '../components/ParseFilePanel'

import ParseInfoCards from '../components/ParseInfoCards'

import ParseDetailTabs from '../components/ParseDetailTabs'

import AiChatPanel from '../components/AiChatPanel'

import {

  listParseFiles,

  getParseResult,

  startParse,

  executeParse,

  submitBidDecision,

  uploadCommonFile

} from '@/api/ai-assistant'

import { mapParseStatus, transformParseResult } from '@/utils/ai-assistant-mapper'

import { getMineList } from '@/api/project'



/**

 * 招标文件解析页面

 * 对接后端 /ai-assistant/parse 及编排 execute/decision 接口

 */

export default {

  name: 'AiParse',

  components: {

    PageHeader,

    EmptyState,

    KbMountBar,

    ParseIntroCard,

    ParseFilePanel,

    ParseInfoCards,

    ParseDetailTabs,

    AiChatPanel

  },

  data() {

    return {

      /** 搜索关键词 */

      searchKey: '',

      /** 文件列表 */

      fileList: [],

      /** 当前选中文件 */

      activeFile: null,

      /** 解析结果详情 */

      parseResult: null,

      /** 当前 Tab */

      activeTab: 'info',

      /** 上传弹窗 */

      showUploadDialog: false,

      /** 上传关联项目 */

      uploadProjectId: '',

      /** 待上传文件名 */

      pendingFileName: '',

      /** 待上传本地文件对象 */

      pendingFile: null,

      /** 路由项目 ID 过滤 */

      currentProjectId: '',

      /** AI 对话面板是否展开（当次会话记忆） */

      aiPanelVisible: sessionStorage.getItem('aiParsePanelVisible') !== 'false',

      /** 已挂载知识库数量 */

      mountedKbCount: 0,

      /** 上传/解析进行中 */

      uploading: false,

      /** 解析轮询定时器 */

      pollTimer: null,

      /** 上传弹窗项目选项（从 bid_project 动态加载） */

      projectOptions: []

    }

  },

  computed: {

    /**

     * 按文件名过滤列表

     * @returns {Array}

     */

    filteredFiles() {

      if (!this.searchKey) return this.fileList

      const key = this.searchKey.trim()

      return this.fileList.filter(f => f.name && f.name.includes(key))

    },

    /**

     * 有效项目 ID：路由参数优先，否则取当前文件或列表首项

     * @returns {string}

     */

    effectiveProjectId() {

      if (this.currentProjectId) return this.currentProjectId

      if (this.activeFile && this.activeFile.projectId) return String(this.activeFile.projectId)

      if (this.fileList.length && this.fileList[0].projectId) return String(this.fileList[0].projectId)

      return ''

    },

    /**

     * 传给 AI 面板的解析文件 ID（仅已解析文件）

     * @returns {string}

     */

    chatParseResultId() {

      if (this.activeFile && this.activeFile.status === 'ok') return String(this.activeFile.id)

      return ''

    },

    /**

     * 传给 AI 面板的解析状态（后端 parseStatus 原值）

     * @returns {string}

     */

    chatParseStatus() {

      if (!this.activeFile) return ''

      return this.activeFile.parseStatus || (this.activeFile.status === 'ok' ? 'parsed' : '')

    }

  },

  watch: {

    /** 面板展开状态写入 sessionStorage */

    aiPanelVisible(val) {

      sessionStorage.setItem('aiParsePanelVisible', val ? 'true' : 'false')

    }

  },

  created() {

    this.currentProjectId = this.$route.query.projectId || ''

    this.loadFiles()

    this.loadProjectOptions()

  },

  beforeDestroy() {

    this.clearPollTimer()

  },

  methods: {

    /**

     * 加载项目选项列表（供上传弹窗使用）

     */

    async loadProjectOptions() {

      try {

        const res = await getMineList({ pageNum: 1, pageSize: 200 })

        const rows = res.rows || []

        this.projectOptions = rows.map(item => ({

          projectId: String(item.projectId),

          projectName: item.projectName || '',

          projectCode: item.projectCode || ''

        }))

      } catch (e) {

        this.projectOptions = []

      }

    },

    /**

     * 清除状态轮询定时器

     */

    clearPollTimer() {

      if (this.pollTimer) {

        clearInterval(this.pollTimer)

        this.pollTimer = null

      }

    },

    /**

     * 加载文件列表

     */

    async loadFiles() {

      const query = { pageNum: 1, pageSize: 100 }

      const res = await listParseFiles(query)

      const rows = res.rows || []

      this.fileList = rows.map(item => ({

        ...item,

        id: String(item.id),

        projectId: item.projectId != null ? String(item.projectId) : null,

        status: mapParseStatus(item.parseStatus),

        name: item.fileName,

        date: item.createTime

      }))

    },

    /**

     * 选中文件并加载解析详情

     * @param {Object} file 文件项

     */

    async selectFile(file) {

      this.activeFile = file

      this.parseResult = null

      this.activeTab = 'info'

      if (file.status === 'ok') {

        await this.loadParseDetail(file.id)

      } else if (file.status === 'ing') {

        this.startParsePolling(file.id)

      }

    },

    /**

     * 加载解析详情

     * @param {string} id 解析记录ID

     */

    async loadParseDetail(id) {

      const res = await getParseResult(id)

      const data = res.data

      if (data) {

        this.parseResult = transformParseResult(data)

      }

    },

    /**

     * 解析中状态轮询

     * @param {string} id 解析记录ID

     */

    startParsePolling(id) {

      this.clearPollTimer()

      let count = 0

      this.pollTimer = setInterval(async () => {

        count++

        const res = await getParseResult(id)

        const data = res.data

        if (!data) return

        const status = mapParseStatus(data.parseStatus)

        if (status !== 'ing' || count >= 30) {

          this.clearPollTimer()

          await this.loadFiles()

          const file = this.fileList.find(f => String(f.id) === String(id))

          if (file) {

            this.activeFile = file

            if (status === 'ok') {

              this.parseResult = transformParseResult(data)

            }

          }

        }

      }, 2000)

    },

    /**

     * 启动 AI 解析（调用编排 execute 接口）

     */

    async handleStartParse() {

      if (!this.activeFile || !this.activeFile.id) return

      try {

        this.activeFile.status = 'ing'

        this.activeFile.parseStatus = 'parsing'

        await executeParse(this.activeFile.id)

        this.$message.success('AI解析已完成')

        await this.loadFiles()

        const file = this.fileList.find(f => String(f.id) === String(this.activeFile.id))

        if (file) {

          this.activeFile = file

          if (file.status === 'ok') {

            await this.loadParseDetail(file.id)

          }

        }

      } catch (e) {

        this.activeFile.status = 'fail'

        this.$message.error('AI解析失败，请重试')

        await this.loadFiles()

      }

    },

    /**

     * 上传弹窗文件选择

     * @param {Object} file Element 上传对象

     */

    openUploadDialog() {
      this.uploadProjectId = this.currentProjectId || this.uploadProjectId
      if (!this.projectOptions.length) this.loadProjectOptions()
      this.showUploadDialog = true
    },

    handleFileChange(file) {

      this.pendingFile = file.raw

      this.pendingFileName = file.name

      this.$message.info('文件已选择：' + file.name)

    },

    /**

     * 确认上传并启动解析

     */

    async handleUpload() {

      if (!this.pendingFile) {

        this.$message.warning('请先选择要上传的文件')

        return

      }

      this.uploading = true

      try {

        const uploadRes = await uploadCommonFile(this.pendingFile)

        const fileUrl = uploadRes.fileName || uploadRes.url

        if (!fileUrl) {

          throw new Error('文件上传未返回有效路径')

        }

        const data = {

          projectId: this.uploadProjectId || this.currentProjectId || '',

          fileName: uploadRes.originalFilename || this.pendingFileName,

          fileUrl: fileUrl

        }

        const res = await startParse(data)

        const newId = res.data != null ? String(res.data) : ''

        if (!newId) {

          throw new Error('创建解析记录未返回有效ID')

        }

        await executeParse(newId)

        const uploadedName = data.fileName

        this.showUploadDialog = false

        this.pendingFileName = ''

        this.pendingFile = null

        this.$message.success('文件上传成功，AI解析已完成')

        await this.loadFiles()

        const uploaded = this.fileList.find(f => String(f.id) === newId || f.name === uploadedName)

        if (uploaded) {

          await this.selectFile(uploaded)

        }

      } catch (e) {

        const msg = (e && e.message) || (typeof e === 'string' ? e : '上传或解析失败')

        this.$message.error(msg)

      } finally {

        this.uploading = false

      }

    },

    /**

     * 参标决策

     * @param {string} type abandon|bid

     */

    handleDecision(type) {

      if (!this.activeFile || !this.activeFile.id) return

      if (type === 'abandon') {

        this.$prompt('请输入放弃参标原因', '确认放弃参标', {

          confirmButtonText: '确认放弃',

          cancelButtonText: '取消',

          inputPlaceholder: '如：预算不足、资质不符'

        }).then(async ({ value }) => {

          await submitBidDecision(this.activeFile.id, {

            decision: 'abandon',

            reason: value || ''

          })

          this.$message.success('已放弃参标，项目已归档')

        }).catch(() => {})

      } else {

        submitBidDecision(this.activeFile.id, { decision: 'bid' }).then(() => {

          this.$message.success('已决定参标，请前往投标文件生成模块')

          this.$router.push('/ai-assistant/generate')

        })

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

.bc {

  font-size: 12px;

  color: #888;

  padding: 0 0 10px;

  span { color: #1c3a6e; }

}

.parse-main-wrap {

  display: flex;

  flex: 1;

  overflow: hidden;

  height: 800px;

  margin-top: 10px;

}

.parse-layout {

  display: flex;

  flex: 1;

  overflow: hidden;

  border: 1px solid #e0e6f0;

  border-radius: 4px;

  background: #fff;

  min-width: 0;

}

.detail-panel {

  flex: 1;

  display: flex;

  flex-direction: column;

  overflow-y: auto;

  padding: 16px 20px;

  height: 100%;

  &::-webkit-scrollbar { width: 5px; }
  &::-webkit-scrollbar-thumb { background: #ccc; border-radius: 3px; }
  &::-webkit-scrollbar-track { background: transparent; }

}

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

.fail-tip {

  background: #fde8e8;

  border: 1px solid #f5c6c6;

  border-radius: 3px;

  padding: 14px;

  display: flex;

  align-items: center;

  gap: 10px;

  font-size: 13px;

  color: #c45757;

  margin-bottom: 16px;

}

.decision-bar {

  padding: 16px 0 0;

  display: flex;

  justify-content: flex-end;

  gap: 10px;

  border-top: 1px solid #e0e6f0;

  margin-top: auto;

}

</style>

