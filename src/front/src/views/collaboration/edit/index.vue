<template>
  <div class="app-container collab-edit">
    <!-- 顶部工具栏 -->
    <!-- 工具栏：传入项目列表、文件列表、在线成员 -->
    <collab-toolbar
      ref="toolbar"
      :projects="projectList"
      :files="fileList"
      :members="onlineMembers"
      :project-id="currentProjectId"
      :file-id="currentDocName"
      @project-change="onProjectChange"
      @file-change="onFileChange"
    >
      <template #actions>
        <el-button type="primary" size="mini" icon="el-icon-document-checked" @click="saveDoc">保 存</el-button>
        <el-button size="mini" icon="el-icon-time" @click="goVersion">历史版本</el-button>
        <el-button type="success" size="mini" icon="el-icon-s-check" @click="submitApproval">提交审批</el-button>
        <el-button size="mini" icon="el-icon-plus" @click="openTaskDialog">新建任务</el-button>
      </template>
    </collab-toolbar>

    <!-- 主体区域：编辑器 + 协同面板 -->
    <div class="main-body">
      <!-- 编辑区 -->
      <div class="editor-wrap">
        <collab-editor
          ref="collabEditor"
          :doc-name="currentDocName"
          :initial-content="docContent"
          :min-height="500"
          @connection-change="onConnectionChange"
          @content-change="onContentChange"
          @ready="onEditorReady"
        />
      </div>

      <!-- 协同面板 -->
      <div class="collab-panel">
        <!-- 面板Tab -->
        <div class="p-tabs">
          <div v-for="tab in panelTabs" :key="tab.key"
            class="p-tab" :class="{ active: activeTab === tab.key }"
            @click="activeTab = tab.key"
          >{{ tab.label }}</div>
        </div>

        <!-- 批注列表 -->
        <div v-show="activeTab === 'comment'" class="p-body">
          <comment-item
            v-for="c in commentList"
            :key="c.id"
            :comment="c"
            @toggle-status="onToggleComment"
          />
          <div v-if="commentList.length === 0" class="empty-hint">暂无批注</div>
        </div>

        <!-- 任务列表 -->
        <div v-show="activeTab === 'task'" class="p-body">
          <task-item
            v-for="t in taskList"
            :key="t.id"
            :task="t"
            @click="onTaskClick"
          />
          <div v-if="taskList.length === 0" class="empty-hint">暂无任务</div>
        </div>

        <!-- 在线成员（后端返回List<String>，展示用户名列表） -->
        <div v-show="activeTab === 'member'" class="p-body">
          <div v-for="(m, idx) in onlineMembers" :key="idx" class="m-item">
            <div class="m-ava-lg online" :style="{ background: getUserColor(m) }">
              {{ m.charAt(0) }}
            </div>
            <div class="m-info">
              <div class="m-name">{{ m }}</div>
              <div class="m-stat" style="color: #3aad6e;">● 在线协同</div>
            </div>
          </div>
          <div v-if="onlineMembers.length === 0" class="empty-hint">暂无在线成员</div>
        </div>

        <!-- 添加批注区域 -->
        <div v-show="activeTab === 'comment'" class="add-c-area">
          <el-input v-model="newComment" type="textarea" :rows="2" placeholder="输入批注内容，@提及成员..." resize="none" />
          <div class="add-c-foot">
            <el-button size="mini" @click="newComment = ''">取消</el-button>
            <el-button type="primary" size="mini" @click="submitComment">提交批注</el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- 底部状态栏 -->
    <div class="status-bar">
      <span><span class="s-dot" style="background:#3aad6e;"></span>自动保存：{{ saveTimeText }}</span>
      <span>当前版本：V{{ fileList.length > 0 && fileList.find(f => f.docName === currentDocName) ? fileList.find(f => f.docName === currentDocName).currentVersion : '--' }}</span>
      <span>文档字数：约 {{ wordCount }} 字</span>
      <span><span class="s-dot" style="background:#25aac4;"></span>{{ onlineMembers.length }}人在线协同</span>
    </div>

    <!-- 新建任务弹窗 -->
    <el-dialog title="新建协同任务" :visible.sync="taskDialogVisible" width="480px" append-to-body>
      <el-form :model="taskForm" label-width="80px" size="small">
        <el-form-item label="任务标题" required>
          <el-input v-model="taskForm.title" placeholder="请输入任务内容描述" />
        </el-form-item>
        <el-row :gutter="10">
          <el-col :span="12">
            <el-form-item label="指派给" required>
              <!-- 指派人选择（后端需要assigneeId和assigneeName） -->
              <el-select v-model="taskForm.assignee" style="width:100%" @change="onAssigneeChange">
                <el-option v-for="(m, idx) in onlineMembers" :key="idx" :label="m" :value="m" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="截止日期" required>
              <el-date-picker v-model="taskForm.deadline" type="date" value-format="yyyy-MM-dd" style="width:100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="任务说明">
          <el-input v-model="taskForm.description" type="textarea" :rows="2" placeholder="补充任务详情或注意事项..." />
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button size="small" @click="taskDialogVisible = false">取消</el-button>
        <el-button type="primary" size="small" @click="createTask">创建任务</el-button>
      </div>
    </el-dialog>

    <!-- 提交审批弹窗 -->
    <el-dialog title="提交审批" :visible.sync="approvalDialogVisible" width="520px" append-to-body>
      <el-form :model="approvalForm" label-width="100px" size="small">
        <el-form-item label="审批文件">
          <!-- 审批文件（显示当前选中文档标题和版本号） -->
          <el-input :value="currentDocTitle" readonly />
        </el-form-item>
        <el-form-item label="审批流程模板" required>
          <!-- 审批流程模板（后端BidApprovalFlowTemplate字段：id/templateName/nodes） -->
          <el-select v-model="approvalForm.templateId" style="width:100%" @change="onTemplateChange">
            <el-option v-for="t in flowTemplates" :key="t.id" :label="t.templateName" :value="String(t.id)" />
          </el-select>
        </el-form-item>
        <!-- 流程预览 -->
        <div class="flow-preview">
          <div class="flow-preview-title">审批流程预览：</div>
          <div class="flow-preview-nodes">
            <template v-for="(node, idx) in previewNodes">
              <!-- 流程预览节点（BidApprovalNodeTemplate字段：nodeOrder/nodeName/approverName） -->
              <span :key="'n'+idx" class="fpn" :class="idx === 0 ? 'fpn-origin' : 'fpn-next'">
                {{ node.nodeOrder }} {{ node.approverName }} {{ node.nodeName }}
              </span>
              <span v-if="idx < previewNodes.length - 1" :key="'a'+idx" class="fpn-arrow">→</span>
            </template>
          </div>
        </div>
        <el-form-item label="审批说明" required>
          <el-input v-model="approvalForm.description" type="textarea" :rows="3" placeholder="请说明本次审批的背景及重点关注事项..." />
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button size="small" @click="approvalDialogVisible = false">取消</el-button>
        <el-button type="primary" size="small" @click="doSubmitApproval">提交审批</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
/**
 * 协同编辑页面
 * 包含富文本编辑器、评论批注面板、任务管理面板、在线成员面板
 * 支持新建任务、提交审批等操作
 * 已对接后端CollabEditController和ApprovalFlowController接口
 */
import CollabToolbar from '@/components/collaboration/CollabToolbar'
import CommentItem from '@/components/collaboration/CommentItem'
import TaskItem from '@/components/collaboration/TaskItem'
import {
  listProjects, listFiles, listOnlineMembers,
  listComments, addComment, resolveComment,
  listTasks, addTask, saveDocument, getDocumentContent,
  createApproval, listFlowTemplates
} from '@/api/collaboration'

/** 用户颜色映射（与Demo保持一致） */
const USER_COLORS = [
  '#1c3a6e', '#25aac4', '#3aad6e', '#8a5fc8', '#e07b3a',
  '#c45757', '#4a7fc1', '#2d8c5a', '#d4a843', '#7b6db5'
]

/** 根据用户名哈希获取颜色 */
function getUserColor(name) {
  let hash = 0
  for (let i = 0; i < name.length; i++) {
    hash = name.charCodeAt(i) + ((hash << 5) - hash)
  }
  return USER_COLORS[Math.abs(hash) % USER_COLORS.length]
}

export default {
  name: 'CollabEdit',
  components: { CollabToolbar, CommentItem, TaskItem, CollabEditor: () => import('@/components/CollabEditor') },
  data() {
    return {
      /* 基础数据 - 从后端接口获取 */
      projectList: [],          // 项目列表（BidCollabDocument，projectId=null时返回全部）
      fileList: [],             // 当前项目下的文件列表
      onlineMembers: [],        // 在线成员列表（后端返回List<String>）
      commentList: [],          // 评论批注列表（BidCollabComment）
      taskList: [],             // 协同任务列表（BidCollabTask）
      flowTemplates: [],        // 审批流程模板列表（BidApprovalFlowTemplate含nodes）
      /* 当前选中的文档标识（对应后端docName字段） */
      currentProjectId: '',     // 当前选中项目ID
      currentDocName: '',       // 当前选中文档docName
      /* 编辑器内容 */
      docContent: '',
      /* 上次保存的内容（用于判断是否有未保存修改） */
      lastSavedContent: '',
      /* 是否有未保存的修改 */
      hasUnsavedChanges: false,
      /* 面板Tab配置 */
      panelTabs: [
        { key: 'comment', label: '评论批注' },
        { key: 'task', label: '任务列表' },
        { key: 'member', label: '在线成员' }
      ],
      activeTab: 'comment',
      /* 新建批注输入框 */
      newComment: '',
      /* 保存时间显示文本 */
      saveTimeText: '未保存',
      /* 加载状态 */
      loading: false,
      /* 新建任务弹窗 */
      taskDialogVisible: false,
      taskForm: { title: '', assignee: '', assigneeName: '', deadline: '', description: '' },
      /* 提交审批弹窗 */
      approvalDialogVisible: false,
      approvalForm: { templateId: '', description: '' },
      previewNodes: []
    }
  },
  computed: {
    /** 文档字数统计（去除HTML标签后统计纯文本字符数） */
    wordCount() {
      const text = this.docContent.replace(/<[^>]+>/g, '').replace(/&nbsp;/g, ' ').replace(/&lt;/g, '<').replace(/&gt;/g, '>').replace(/&amp;/g, '&').trim()
      if (text.length === 0) return 0
      // 中文按字数统计，英文/数字按空格分词统计
      let count = 0
      let inWord = false
      for (let i = 0; i < text.length; i++) {
        const code = text.charCodeAt(i)
        // 中文字符范围
        if (code >= 0x4E00 && code <= 0x9FFF) {
          count++
          inWord = false
        } else if (code === 32 || code === 10 || code === 13) {
          // 空格/换行
          inWord = false
        } else {
          // 英文/数字/标点等，连续算一个词
          if (!inWord) {
            count++
            inWord = true
          }
        }
      }
      return count
    },
    /** 当前文档标题（用于审批弹窗显示） */
    currentDocTitle() {
      const file = this.fileList.find(f => f.docName === this.currentDocName)
      if (file) {
        return file.docTitle + '（V' + file.currentVersion + '）'
      }
      return '未选择文档'
    }
  },
  created() {
    // 页面初始化时加载项目列表和审批模板
    this.loadProjects()
    this.loadFlowTemplates()
  },
  methods: {
    /** 加载项目列表（调用listProjects接口，返回BidProject列表）
     * 修复：初始时不带projectId请求文件列表，避免undefined类型不匹配
     */
    loadProjects() {
      listProjects().then(res => {
        this.projectList = res.data || []
        // 默认选中第一个项目并加载其文件
        if (this.projectList.length > 0) {
          this.currentProjectId = this.projectList[0].projectId
          // 确保projectId不为undefined再加载文件
          if (this.currentProjectId !== undefined && this.currentProjectId !== null && this.currentProjectId !== '') {
            this.loadFiles(this.currentProjectId)
          }
        }
      })
    },
    /** 加载项目下文件列表（调用listFiles接口，参数为projectId）
     * 修复：校验projectId有效性，防止undefined传入后端导致类型不匹配错误
     * 修复：加载文件后先获取文档内容再设置docName，确保编辑器初始化时能使用initialContent
     * 修复：纯文本内容需转换为HTML格式以适配Quill编辑器
     */
    loadFiles(projectId) {
      // 防止undefined/空字符串传入后端，后端要求Long类型
      if (!projectId && projectId !== 0) {
        this.fileList = []
        return
      }
      listFiles(projectId).then(res => {
        this.fileList = res.data || []
        // 默认选中第一个文件并加载其协同数据
        if (this.fileList.length > 0) {
          const firstDoc = this.fileList[0]
          // 先获取文档内容，再设置docName触发编辑器初始化
          getDocumentContent(firstDoc.docName).then(contentRes => {
            const content = this.ensureHtmlFormat(contentRes.data || '')
            this.docContent = content
            this.lastSavedContent = content
            this.hasUnsavedChanges = false
            // 内容就绪后再设置docName
            this.currentDocName = firstDoc.docName
            this.loadCollabDataOnly(firstDoc.docName)
          })
        }
      })
    },
    /** 加载文档协同数据（批注、任务、在线成员、文档内容）
     * 修复：同时从后端加载最新文档内容，确保保存后重新打开能回显
     * 修复：纯文本内容需转换为HTML格式以适配Quill编辑器
     */
    loadCollabData(docName) {
      this.loading = true
      // 并行加载批注、任务、在线成员、文档内容
      Promise.all([
        listComments(docName).then(res => { this.commentList = res.data || [] }),
        listTasks(docName).then(res => { this.taskList = res.data || [] }),
        listOnlineMembers(docName).then(res => { this.onlineMembers = res.data || [] }),
        getDocumentContent(docName).then(res => {
          const content = this.ensureHtmlFormat(res.data || '')
          if (content) {
            this.docContent = content
            this.lastSavedContent = content
          } else {
            this.docContent = ''
            this.lastSavedContent = ''
          }
          this.hasUnsavedChanges = false
        })
      ]).finally(() => { this.loading = false })
    },
    /** 加载审批流程模板（调用listFlowTemplates接口） */
    loadFlowTemplates() {
      listFlowTemplates().then(res => {
        this.flowTemplates = res.data || []
        // 默认选中第一个模板用于预览
        if (this.flowTemplates.length > 0) {
          this.approvalForm.templateId = String(this.flowTemplates[0].id)
          this.previewNodes = this.flowTemplates[0].nodes || []
        }
      })
    },
    /** 项目切换（重新加载文件列表）
     * 修复：检查是否有未保存的修改，有则弹窗确认
     */
    onProjectChange(id) {
      if (this.hasUnsavedChanges) {
        this.$confirm('当前文档有未保存的修改，是否保存后再切换？', '提示', {
          confirmButtonText: '保存',
          cancelButtonText: '不保存',
          distinguishCancelAndClose: true,
          type: 'warning'
        }).then(() => {
          // 保存后切换（等待保存完成再切换）
          this.saveDoc().then(() => {
            this.doSwitchProject(id)
          })
        }).catch((action) => {
          if (action === 'cancel') {
            // 不保存，直接切换
            this.doSwitchProject(id)
          }
          // action === 'close' 表示点击了关闭按钮，取消切换，恢复下拉框
          if (action === 'close') {
            this.$refs.toolbar && this.$refs.toolbar.resetProjectSelect()
          }
        })
      } else {
        this.doSwitchProject(id)
      }
    },
    /** 执行项目切换 */
    doSwitchProject(id) {
      this.currentProjectId = id
      this.fileList = []
      this.hasUnsavedChanges = false
      this.lastSavedContent = ''
      this.docContent = ''
      this.loadFiles(id)
    },
    /** 文件切换（CollabToolbar emit的val为docName，按docName查找文件并加载协同数据）
     * 修复：检查是否有未保存的修改，有则弹窗确认
     */
    onFileChange(docName) {
      if (docName === this.currentDocName) return
      if (this.hasUnsavedChanges) {
        this.$confirm('当前文档有未保存的修改，是否保存后再切换？', '提示', {
          confirmButtonText: '保存',
          cancelButtonText: '不保存',
          distinguishCancelAndClose: true,
          type: 'warning'
        }).then(() => {
          // 保存后切换（等待保存完成再切换）
          this.saveDoc().then(() => {
            this.doSwitchFile(docName)
          })
        }).catch((action) => {
          if (action === 'cancel') {
            // 不保存，直接切换
            this.doSwitchFile(docName)
          }
          // action === 'close' 表示点击了关闭按钮，取消切换，恢复下拉框
          if (action === 'close') {
            this.$refs.toolbar && this.$refs.toolbar.resetFileSelect()
          }
        })
      } else {
        this.doSwitchFile(docName)
      }
    },
    /** 执行文件切换
     * 修复：先加载文档内容，再设置currentDocName触发编辑器初始化，确保内容能正确回显
     */
    doSwitchFile(docName) {
      const file = this.fileList.find(f => f.docName === docName)
      if (file) {
        this.hasUnsavedChanges = false
        // 先加载最新文档内容，然后再设置currentDocName触发编辑器重建
        getDocumentContent(docName).then(res => {
          const content = this.ensureHtmlFormat(res.data || '')
          this.docContent = content
          this.lastSavedContent = content
          // 内容就绪后再设置docName，触发编辑器初始化并使用initialContent
          this.currentDocName = file.docName
          this.loadCollabDataOnly(docName)
        })
      }
    },
    /** 仅加载协同数据（批注、任务、在线成员），不含文档内容 */
    loadCollabDataOnly(docName) {
      this.loading = true
      Promise.all([
        listComments(docName).then(res => { this.commentList = res.data || [] }),
        listTasks(docName).then(res => { this.taskList = res.data || [] }),
        listOnlineMembers(docName).then(res => { this.onlineMembers = res.data || [] })
      ]).finally(() => { this.loading = false })
    },
    /** 协同编辑器连接状态变化 */
    onConnectionChange(status) {
      if (status === 'connected') {
        // 连接成功后加载在线成员
        if (this.currentDocName) {
          listOnlineMembers(this.currentDocName).then(res => { this.onlineMembers = res.data || [] })
        }
      }
    },
    /** 协同编辑器内容变化
     * 修复：在初始化阶段忽略空内容覆盖
     * 修复：Yjs同步可能用服务器旧状态覆盖数据库内容，需忽略明显劣化的内容
     */
    onContentChange(html) {
      // 忽略Quill默认的空内容覆盖（<p><br></p>是Quill空编辑器的默认HTML）
      if (this.lastSavedContent && (html === '<p><br></p>' || html === '<p></p>' || html === '')) {
        // 如果已经有保存过的内容，忽略空内容覆盖
        return
      }
      // 如果数据库有内容但Yjs同步来的内容明显更少，忽略（防止回滚后Yjs旧状态覆盖数据库内容）
      if (this.lastSavedContent && this.lastSavedContent.length > 50 && html.length < 10) {
        return
      }
      this.docContent = html
      // 检测是否有未保存的修改
      if (this.lastSavedContent && html !== this.lastSavedContent) {
        this.hasUnsavedChanges = true
      }
    },
    /** 协同编辑器就绪
     * 修复：编辑器初始化后显式加载文档内容，确保保存的内容能正确回显
     * 修复：Yjs连接后可能用服务器状态覆盖编辑器内容，需要多次强制同步数据库内容
     */
    onEditorReady() {
      this.$message.success('协同编辑器已连接')
      // 编辑器就绪后，延迟设置文档内容，确保QuillBinding完全初始化
      // 使用多阶段延迟确保Yjs同步完成后强制覆盖内容
      const forceSetContent = () => {
        if (this.docContent && this.$refs.collabEditor) {
          const currentContent = this.$refs.collabEditor.getHTML()
          // 仅当编辑器内容与docContent不一致时才设置（排除Quill空编辑器默认HTML）
          if (currentContent !== this.docContent && this.docContent !== '<p><br></p>') {
            this.$refs.collabEditor.setContent(this.docContent)
          }
        }
      }
      // 首次尝试200ms（QuillBinding初始化）
      setTimeout(forceSetContent, 200)
      // 二次尝试1000ms（Yjs WebSocket同步可能在此后覆盖内容）
      setTimeout(forceSetContent, 1000)
    },
    /** 保存文档（调用saveDocument接口，后端自动创建版本快照）
     * 修复：传递HTML内容而非纯文本，确保内容能正确持久化和回显
     */
    saveDoc() {
      if (!this.currentDocName) {
        this.$message.warning('请先选择文档')
        return Promise.reject('未选择文档')
      }
      // 获取协同编辑器当前HTML内容
      const contentHtml = this.$refs.collabEditor ? this.$refs.collabEditor.getHTML() : ''
      const contentText = this.$refs.collabEditor ? this.$refs.collabEditor.getText() : ''
      return saveDocument({ docName: this.currentDocName, contentText: contentHtml || contentText }).then(() => {
        this.saveTimeText = '刚刚'
        this.lastSavedContent = contentHtml
        this.hasUnsavedChanges = false
        this.$message.success('文档已保存')
        // 轻量级刷新文件列表以更新版本号显示
        listFiles(this.currentProjectId).then(res => { this.fileList = res.data || [] })
      })
    },
    /** 跳转版本管理页面 */
    goVersion() {
      this.$router.push('/collaboration/version')
    },
    /** 切换评论状态（调用resolveComment接口将status从0更新为1） */
    onToggleComment(commentId, newStatus) {
      if (newStatus === 'resolved' || newStatus === 1) {
        resolveComment(commentId).then(() => {
          const c = this.commentList.find(item => item.id === commentId)
          if (c) c.status = 1
          this.$message.success('批注已标记为已解决')
        })
      }
    },
    /** 提交批注（调用addComment接口，后端自动注入userId/userName） */
    submitComment() {
      if (!this.newComment.trim()) return
      addComment({
        docName: this.currentDocName,
        content: this.newComment
      }).then(res => {
        // BUG修复：使用Vuex中实际登录用户昵称代替硬编码的“当前用户”
        const currentUserNickName = this.$store.getters.nickName || this.$store.getters.name || '当前用户'
        // 将新批注添加到列表头部
        this.commentList.unshift({
          id: res.data,
          docName: this.currentDocName,
          userName: currentUserNickName,
          content: this.newComment,
          status: 0,
          createTime: new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
        })
        this.newComment = ''
        this.$message.success('批注已提交')
      })
    },
    /** 指派人变更时同步assigneeName */
    onAssigneeChange(val) {
      this.taskForm.assigneeName = val
    },
    /** 任务点击事件 */
    onTaskClick(task) {
      this.$message.info('任务：' + task.title)
    },
    /** 打开新建任务弹窗 */
    openTaskDialog() {
      this.taskForm = { title: '', assignee: '', assigneeName: '', deadline: '', description: '' }
      this.taskDialogVisible = true
    },
    /** 创建任务（调用addTask接口，后端自动注入creatorId） */
    createTask() {
      if (!this.taskForm.title || !this.taskForm.assignee || !this.taskForm.deadline) {
        this.$message.warning('请填写必填项')
        return
      }
      addTask({
        docName: this.currentDocName,
        title: this.taskForm.title,
        assigneeId: this.taskForm.assignee,
        assigneeName: this.taskForm.assigneeName,
        description: this.taskForm.description,
        deadline: this.taskForm.deadline
      }).then(res => {
        // 将新任务添加到列表头部
        this.taskList.unshift({
          id: res.data,
          docName: this.currentDocName,
          title: this.taskForm.title,
          assigneeName: this.taskForm.assigneeName,
          deadline: this.taskForm.deadline,
          status: 0
        })
        this.taskDialogVisible = false
        this.$message.success('任务已创建')
      })
    },
    /** 打开提交审批弹窗 */
    submitApproval() {
      this.approvalDialogVisible = true
    },
    /** 审批模板切换（更新流程预览节点） */
    onTemplateChange(val) {
      const template = this.flowTemplates.find(t => String(t.id) === String(val))
      this.previewNodes = template ? template.nodes : []
    },
    /** 执行提交审批（调用createApproval接口，后端自动注入applicantId/applicantName） */
    doSubmitApproval() {
      if (!this.approvalForm.description) {
        this.$message.warning('请填写审批说明')
        return
      }
      createApproval({
        templateId: this.approvalForm.templateId,
        title: this.fileList.find(f => f.docName === this.currentDocName)?.docTitle || '文档审批',
        description: this.approvalForm.description,
        docName: this.currentDocName,
        projectId: this.currentProjectId
      }).then(() => {
        this.approvalDialogVisible = false
        this.$message.success('审批已提交')
      })
    },
    /** 确保内容为HTML格式（适配Quill编辑器）
     * 修复：ensureHtmlFormat方法未定义导致内容为undefined，协同编辑页面不显示内容
     * 纯文本内容用<p>标签包裹换行，已有HTML标签的内容直接返回
     */
    ensureHtmlFormat(content) {
      if (!content) return ''
      // 去除首尾空白
      content = String(content).trim()
      if (!content) return ''
      // 如果已经是HTML格式（包含常见HTML标签），直接返回
      if (/<[a-zA-Z][\s\S]*?>/i.test(content)) {
        return content
      }
      // 纯文本内容：将换行符转换为<p>标签
      const lines = content.split('\n')
      return lines.map(line => {
        const text = line.trim()
        return text ? '<p>' + text + '</p>' : '<p><br></p>'
      }).join('')
    }
  }
}
</script>

<style lang="scss" scoped>
.collab-edit {
  background: #f5f6f8; height: 100%; display: flex; flex-direction: column; overflow: hidden;
  padding: 0;
}
.main-body { display: flex; flex: 1; overflow: hidden; }

/* 编辑区 */
.editor-wrap { flex: 1; display: flex; flex-direction: column; overflow: hidden; background: #eef0f3; padding: 12px; }

/* 协同面板 */
.collab-panel {
  width: 310px; background: #fff; border-left: 1px solid #dce3ef;
  display: flex; flex-direction: column; flex-shrink: 0;
}
.p-tabs { display: flex; border-bottom: 1px solid #dce3ef; flex-shrink: 0; }
.p-tab {
  flex: 1; text-align: center; padding: 9px 4px; font-size: 12px;
  color: #888; cursor: pointer; border-bottom: 2px solid transparent; transition: all 0.15s;
}
.p-tab.active { color: #25aac4; border-bottom-color: #25aac4; font-weight: bold; }
.p-tab:hover { color: #25aac4; background: #f5fdff; }
.p-body { flex: 1; overflow-y: auto; padding: 10px; }
.p-body::-webkit-scrollbar { width: 4px; }
.p-body::-webkit-scrollbar-thumb { background: #ccc; border-radius: 2px; }

/* 在线成员 */
.m-item { display: flex; align-items: center; gap: 9px; padding: 8px; border-radius: 4px; margin-bottom: 5px; }
.m-item:hover { background: #f5fdff; }
.m-ava-lg {
  width: 34px; height: 34px; border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  font-size: 13px; font-weight: bold; color: #fff; flex-shrink: 0; position: relative;
}
.m-ava-lg.online::after {
  content: ''; position: absolute; bottom: 0; right: 0;
  width: 9px; height: 9px; border-radius: 50%;
  background: #3aad6e; border: 2px solid #fff;
}
.m-info { flex: 1; }
.m-name { font-size: 12px; font-weight: bold; color: #333; }
.m-stat { font-size: 11px; color: #888; margin-top: 2px; }
.m-role { font-size: 10px; padding: 1px 6px; border-radius: 2px; white-space: nowrap; }

/* 添加批注 */
.add-c-area {
  padding: 10px; border-top: 1px solid #eef0f5; background: #f8f9fc; flex-shrink: 0;
}
.add-c-foot { display: flex; justify-content: flex-end; gap: 6px; margin-top: 5px; }

/* 状态栏 */
.status-bar {
  background: #f0f4fc; border-top: 1px solid #dce3ef;
  padding: 5px 16px; display: flex; align-items: center; gap: 20px;
  flex-shrink: 0; font-size: 11px; color: #888;
}
.s-dot { width: 6px; height: 6px; border-radius: 50%; display: inline-block; margin-right: 4px; }

/* 流程预览 */
.flow-preview {
  background: #f8faff; border: 1px solid #dce3ef; border-radius: 3px;
  padding: 10px 12px; margin-bottom: 12px;
}
.flow-preview-title { font-size: 11px; color: #888; margin-bottom: 8px; }
.flow-preview-nodes { display: flex; align-items: center; gap: 4px; flex-wrap: wrap; }
.fpn { font-size: 11px; padding: 3px 8px; border-radius: 2px; }
.fpn-origin { background: #eef3fc; color: #1c3a6e; }
.fpn-next { background: #f5f5f5; color: #999; }
.fpn-arrow { color: #ccc; }

/* 空提示 */
.empty-hint { text-align: center; color: #bbb; padding: 20px; font-size: 13px; }
</style>
