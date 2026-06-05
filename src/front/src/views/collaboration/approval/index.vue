<template>
  <div class="app-container collab-approval">
    <!-- 顶部工具栏 -->
    <div class="toolbar">
      <el-input v-model="searchKey" size="small" placeholder="搜索审批单号/标题" prefix-icon="el-icon-search" style="width:200px" clearable />
      <el-select v-model="searchStatus" size="small" placeholder="审批状态" style="width:120px" clearable>
        <!-- 审批状态筛选（后端status: 0审批中/1已通过/2已退回/3已撤回） -->
        <el-option label="审批中" value="0" />
        <el-option label="已通过" value="1" />
        <el-option label="已退回" value="2" />
        <el-option label="已撤回" value="3" />
      </el-select>
      <div style="flex:1"></div>
      <el-button type="primary" size="mini" icon="el-icon-plus" @click="openCreateDialog">发起审批</el-button>
    </div>

    <!-- 标签页 -->
    <div class="tab-bar">
      <div v-for="tab in tabs" :key="tab.key"
        class="tab-item" :class="{ active: currentTab === tab.key }"
        @click="switchTab(tab.key)"
      >{{ tab.label }}</div>
    </div>

    <!-- 主体：列表 + 详情 -->
    <div class="content-wrap">
      <!-- 列表区 -->
      <div class="list-area">
        <div class="list-head">
          <span>{{ tabLabel }} · {{ currentList.length }} 条</span>
        </div>
        <div class="list-scroll">
          <approval-row
            v-for="item in currentList"
            :key="item.id"
            :approval="item"
            :selected="selectedApproval === item.id"
            @select="selectApproval(item)"
          />
          <div v-if="currentList.length === 0" class="empty-state">
            <div class="icon">📋</div>
            <div class="text">暂无审批事项</div>
          </div>
        </div>
      </div>

      <!-- 详情面板 -->
      <div class="detail-panel">
        <template v-if="currentDetail">
          <div class="detail-head">
            <span class="detail-title">{{ currentDetail.title }}</span>
            <!-- 审批状态标签（后端status: 0审批中/1已通过/2已退回/3已撤回） -->
            <el-tag size="small" :type="statusTagType">{{ statusTextMap[currentDetail.status] || '未知' }}</el-tag>
          </div>
          <div class="detail-body">
            <!-- 基本信息 -->
            <div class="d-section">
              <h5>基本信息</h5>
              <!-- 基本信息（后端BidApprovalFlow字段：flowNo/docName/applicantName/createTime/projectName） -->
              <div class="d-kv"><span class="d-k">审批单号</span><span class="d-v">{{ currentDetail.flowNo }}</span></div>
              <div class="d-kv"><span class="d-k">关联文件</span><span class="d-v">{{ currentDetail.docName }}</span></div>
              <div class="d-kv"><span class="d-k">发起人</span><span class="d-v">{{ currentDetail.applicantName }}</span></div>
              <div class="d-kv"><span class="d-k">发起时间</span><span class="d-v">{{ currentDetail.createTime }}</span></div>
              <div class="d-kv"><span class="d-k">所属项目</span><span class="d-v">{{ currentDetail.projectName }}</span></div>
            </div>
            <!-- 审批流程图（后端BidApprovalRecord字段：nodeOrder/nodeName/approverName/action/comment/actionTime，records可能为null） -->
            <flow-chart :nodes="currentDetail.records || []" />
          </div>
          <!-- 操作按钮 -->
          <div class="detail-footer">
            <template v-if="currentTab === 'mine'">
              <el-button type="success" size="small" @click="openApprovalAction('pass')">✓ 通 过</el-button>
              <el-button type="danger" size="small" @click="openApprovalAction('reject')">✗ 退 回</el-button>
              <el-button size="small" style="margin-left:auto" @click="goEdit">查看文件</el-button>
            </template>
            <template v-if="currentTab === 'sent'">
              <el-button size="small" @click="recallApproval">撤回审批</el-button>
              <el-button size="small" style="margin-left:auto" @click="goEdit">查看文件</el-button>
            </template>
            <template v-if="currentTab === 'done'">
              <el-button size="small" style="margin-left:auto" @click="goEdit">查看文件</el-button>
            </template>
          </div>
        </template>
        <div v-else class="empty-state">
          <div class="icon">📋</div>
          <div class="text">选择审批单查看详情</div>
        </div>
      </div>
    </div>

    <!-- 发起审批弹窗 -->
    <el-dialog title="发起审批申请" :visible.sync="createDialogVisible" width="520px" append-to-body>
      <el-form :model="createForm" label-width="100px" size="small">
        <el-form-item label="所属项目" required>
          <!-- 所属项目（BidCollabDocument字段：id/docTitle） -->
          <el-select v-model="createForm.projectId" style="width:100%" @change="onProjectChangeInCreate">
            <el-option v-for="p in projectList" :key="p.id" :label="p.docTitle" :value="String(p.id)" />
          </el-select>
        </el-form-item>
        <el-form-item label="审批文件" required>
          <!-- 审批文件（BidCollabDocument字段：id/docTitle/currentVersion） -->
          <el-select v-model="createForm.fileId" style="width:100%">
            <el-option v-for="f in fileList" :key="f.id" :label="f.docTitle + '（V' + f.currentVersion + '）'" :value="String(f.id)" />
          </el-select>
        </el-form-item>
        <el-form-item label="审批流程模板" required>
          <!-- 审批流程模板（BidApprovalFlowTemplate字段：id/templateName/nodes） -->
          <el-select v-model="createForm.templateId" style="width:100%" @change="onTemplateChange">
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
          <el-input v-model="createForm.description" type="textarea" :rows="3" placeholder="请说明本次审批的主要内容及重点关注事项..." />
        </el-form-item>
        <el-form-item label="附件上传">
          <el-upload action="#" :auto-upload="false" :limit="3">
            <el-button size="small">选择文件</el-button>
          </el-upload>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button size="small" @click="createDialogVisible = false">取消</el-button>
        <el-button type="primary" size="small" @click="doCreateApproval">提交审批</el-button>
      </div>
    </el-dialog>

    <!-- 审批操作弹窗 -->
    <el-dialog :title="actionDialogTitle" :visible.sync="actionDialogVisible" width="420px" append-to-body>
      <el-form :model="actionForm" label-width="80px" size="small">
        <el-form-item label="处理结果" required>
          <el-radio-group v-model="actionForm.result">
            <el-radio label="pass">通过</el-radio>
            <el-radio label="reject">退回</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审批意见" required>
          <el-input v-model="actionForm.comment" type="textarea" :rows="3" placeholder="请填写审批意见（必填）..." />
        </el-form-item>
        <el-form-item v-if="actionForm.result === 'reject'" label="退回节点">
          <el-select v-model="actionForm.rejectTarget" style="width:100%">
            <el-option label="退回至发起人（重新提交）" value="initiator" />
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button size="small" @click="actionDialogVisible = false">取消</el-button>
        <el-button :type="actionForm.result === 'pass' ? 'success' : 'danger'" size="small" @click="doApprovalAction">
          {{ actionForm.result === 'pass' ? '确认通过' : '确认退回' }}
        </el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
/**
 * 审批流程页面
 * 包含待我审批、我发起的、已处理三个Tab
 * 支持发起审批、审批通过/退回、撤回等操作
 * 已对接后端ApprovalFlowController接口
 */
import ApprovalRow from '@/components/collaboration/ApprovalRow'
import FlowChart from '@/components/collaboration/FlowChart'
import {
  listProjects, listFiles, listFlowTemplates,
  listMyApprovals, listSentApprovals, listDoneApprovals,
  getApproval, createApproval, passApproval, rejectApproval, recallApproval
} from '@/api/collaboration'

export default {
  name: 'CollabApproval',
  components: { ApprovalRow, FlowChart },
  data() {
    return {
      /* 基础数据 - 从后端接口获取 */
      projectList: [],          // 项目列表（BidCollabDocument）
      fileList: [],             // 文件列表
      flowTemplates: [],        // 审批流程模板列表（BidApprovalFlowTemplate含nodes）
      /* 审批数据 - 按Tab分类存储，后端字段：id/flowNo/templateId/title/description/docName/projectId/applicantId/applicantName/currentNode/status/urgentFlag/createTime/projectName/records */
      mineList: [],             // 待我审批列表
      sentList: [],             // 我发起的审批列表
      doneList: [],             // 已处理审批列表
      /* Tab配置 */
      tabs: [
        { key: 'mine', label: '待我审批' },
        { key: 'sent', label: '我发起的' },
        { key: 'done', label: '已处理' }
      ],
      currentTab: 'mine',
      /* 搜索条件 */
      searchKey: '',
      searchStatus: '',
      /* 状态文字映射（后端status: 0审批中/1已通过/2已退回/3已撤回） */
      statusTextMap: { 0: '审批中', 1: '已通过', 2: '已退回', 3: '已撤回' },
      /* 当前选中的审批ID */
      selectedApproval: null,
      /* 审批详情（BidApprovalFlow含records列表） */
      currentDetail: null,
      /* 发起审批弹窗 */
      createDialogVisible: false,
      createForm: { projectId: '', fileId: '', templateId: '', description: '' },
      previewNodes: [],
      /* 审批操作弹窗 */
      actionDialogVisible: false,
      actionForm: { result: 'pass', comment: '', rejectTarget: 'initiator' }
    }
  },
  computed: {
    /** 当前Tab标签文字 */
    tabLabel() {
      const map = { mine: '待我审批', sent: '我发起的', done: '已处理' }
      return map[this.currentTab]
    },
    /** 当前列表数据（根据Tab切换返回对应列表） */
    currentList() {
      const map = { mine: this.mineList, sent: this.sentList, done: this.doneList }
      return map[this.currentTab] || []
    },
    /** 状态标签类型（后端status: 0审批中/1已通过/2已退回/3已撤回） */
    statusTagType() {
      if (!this.currentDetail) return 'info'
      const map = {
        0: 'warning',    // 审批中
        1: 'success',    // 已通过
        2: 'danger',     // 已退回
        3: 'info'        // 已撤回
      }
      return map[this.currentDetail.status] || 'info'
    },
    /** 审批操作弹窗标题 */
    actionDialogTitle() {
      return this.actionForm.result === 'pass' ? '审批通过' : '退回审批'
    }
  },
  created() {
    // 页面初始化时加载基础数据和审批列表
    this.loadBaseData()
    this.loadApprovalList()
  },
  methods: {
    /** 加载基础数据（项目列表、文件列表、审批模板） */
    loadBaseData() {
      listProjects().then(res => { this.projectList = res.data || [] })
      listFlowTemplates().then(res => {
        this.flowTemplates = res.data || []
        // 默认选中第一个模板用于预览
        if (this.flowTemplates.length > 0) {
          this.createForm.templateId = String(this.flowTemplates[0].id)
          this.previewNodes = this.flowTemplates[0].nodes || []
        }
      })
    },
    /** 加载审批列表（根据当前Tab调用对应接口） */
    loadApprovalList() {
      const tab = this.currentTab
      if (tab === 'mine') {
        listMyApprovals().then(res => {
          this.mineList = res.data || []
          // 自动选中第一条
          if (this.mineList.length > 0) {
            this.selectApproval(this.mineList[0])
          }
        })
      } else if (tab === 'sent') {
        listSentApprovals(this.searchStatus).then(res => {
          this.sentList = res.data || []
          if (this.sentList.length > 0) {
            this.selectApproval(this.sentList[0])
          }
        })
      } else {
        listDoneApprovals().then(res => {
          this.doneList = res.data || []
          if (this.doneList.length > 0) {
            this.selectApproval(this.doneList[0])
          }
        })
      }
    },
    /** 切换Tab（重新加载对应列表） */
    switchTab(tab) {
      this.currentTab = tab
      this.selectedApproval = null
      this.currentDetail = null
      this.loadApprovalList()
    },
    /** 选择审批单（调用getApproval接口获取详情含records） */
    selectApproval(item) {
      this.selectedApproval = item.id
      // 获取审批详情（含审批记录列表）
      getApproval(item.id).then(res => {
        this.currentDetail = res.data || item
      })
    },
    /** 跳转协同编辑页面 */
    goEdit() {
      this.$router.push('/collaboration/edit')
    },
    /** 打开发起审批弹窗 */
    openCreateDialog() {
      this.createForm = { projectId: '', fileId: '', templateId: this.flowTemplates.length > 0 ? String(this.flowTemplates[0].id) : '', description: '' }
      this.previewNodes = this.flowTemplates.length > 0 ? (this.flowTemplates[0].nodes || []) : []
      this.createDialogVisible = true
      // 加载项目列表和文件列表
      listProjects().then(res => { this.projectList = res.data || [] })
    },
    /** 项目变更时加载文件列表 */
    onProjectChangeInCreate(projectId) {
      this.createForm.fileId = ''
      listFiles(projectId).then(res => { this.fileList = res.data || [] })
    },
    /** 模板切换（更新流程预览节点） */
    onTemplateChange(val) {
      const template = this.flowTemplates.find(t => String(t.id) === String(val))
      this.previewNodes = template ? template.nodes : []
    },
    /** 执行发起审批（调用createApproval接口，后端自动注入applicantId/applicantName） */
    doCreateApproval() {
      if (!this.createForm.projectId || !this.createForm.fileId || !this.createForm.description) {
        this.$message.warning('请填写必填项')
        return
      }
      // 根据fileId查找docName
      const file = this.fileList.find(f => String(f.id) === String(this.createForm.fileId))
      createApproval({
        templateId: this.createForm.templateId,
        title: file ? file.docTitle : '文档审批',
        description: this.createForm.description,
        docName: file ? file.docName : '',
        projectId: this.createForm.projectId
      }).then(() => {
        this.createDialogVisible = false
        this.$message.success('审批申请已提交')
        // 刷新当前Tab列表
        this.loadApprovalList()
      })
    },
    /** 打开审批操作弹窗（type: pass/reject） */
    openApprovalAction(type) {
      this.actionForm = { result: type, comment: '', rejectTarget: 'initiator' }
      this.actionDialogVisible = true
    },
    /** 执行审批操作（调用passApproval或rejectApproval接口） */
    doApprovalAction() {
      if (!this.actionForm.comment) {
        this.$message.warning('请填写审批意见')
        return
      }
      if (!this.currentDetail) return
      const flowId = this.currentDetail.id
      if (this.actionForm.result === 'pass') {
        passApproval({ flowId: flowId, comment: this.actionForm.comment }).then(() => {
          this.actionDialogVisible = false
          this.$message.success('审批已通过')
          this.loadApprovalList()
        })
      } else {
        rejectApproval({ flowId: flowId, comment: this.actionForm.comment }).then(() => {
          this.actionDialogVisible = false
          this.$message.info('审批已退回')
          this.loadApprovalList()
        })
      }
    },
    /** 撤回审批（调用recallApproval接口，仅发起人且审批中状态可撤回） */
    recallApproval() {
      if (!this.currentDetail) return
      this.$confirm('确定撤回该审批申请吗？撤回后审批流程将终止，文件可重新编辑。', '确认撤回', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        recallApproval(this.currentDetail.id).then(() => {
          this.$message.success('审批已撤回')
          this.loadApprovalList()
        })
      }).catch(() => {})
    }
  }
}
</script>

<style lang="scss" scoped>
.collab-approval {
  background: #f5f6f8; height: 100%; display: flex; flex-direction: column; overflow: hidden;
  padding: 0;
}
.toolbar {
  background: #fff; border-bottom: 1px solid #dce3ef;
  padding: 8px 16px; display: flex; align-items: center; gap: 8px; flex-shrink: 0;
}

/* 标签页 */
.tab-bar { background: #fff; border-bottom: 1px solid #dce3ef; display: flex; padding: 0 16px; flex-shrink: 0; }
.tab-item {
  padding: 10px 18px; font-size: 13px; color: #666;
  cursor: pointer; border-bottom: 2px solid transparent; transition: all 0.15s; white-space: nowrap;
}
.tab-item.active { color: #25aac4; border-bottom-color: #25aac4; font-weight: bold; }
.tab-item:hover { color: #25aac4; background: #f5fdff; }

.content-wrap { display: flex; flex: 1; overflow: hidden; }

/* 列表区 */
.list-area { flex: 1; display: flex; flex-direction: column; overflow: hidden; }
.list-head { padding: 10px 16px; background: #fff; border-bottom: 1px solid #eef0f5; flex-shrink: 0; font-size: 12px; color: #888; }
.list-scroll { flex: 1; overflow-y: auto; padding: 12px 16px; }
.list-scroll::-webkit-scrollbar { width: 5px; }
.list-scroll::-webkit-scrollbar-thumb { background: #ccc; border-radius: 3px; }

/* 详情面板 */
.detail-panel {
  width: 400px; background: #fff; border-left: 1px solid #dce3ef;
  display: flex; flex-direction: column; flex-shrink: 0;
}
.detail-head {
  padding: 12px 16px; border-bottom: 1px solid #eef0f5;
  display: flex; align-items: center; justify-content: space-between; flex-shrink: 0;
}
.detail-title { font-size: 14px; font-weight: bold; color: #1c3a6e; }
.detail-body { flex: 1; overflow-y: auto; }
.detail-body::-webkit-scrollbar { width: 4px; }
.detail-body::-webkit-scrollbar-thumb { background: #ccc; border-radius: 2px; }
.d-section { padding: 12px 16px; border-bottom: 1px solid #eef0f5; }
.d-section h5 { font-size: 12px; color: #999; margin-bottom: 8px; font-weight: normal; text-transform: uppercase; letter-spacing: 0.5px; }
.d-kv { display: flex; margin-bottom: 6px; }
.d-k { font-size: 12px; color: #888; width: 72px; flex-shrink: 0; }
.d-v { font-size: 12px; color: #333; flex: 1; }
.detail-footer { padding: 12px 16px; border-top: 1px solid #eef0f5; display: flex; gap: 8px; flex-shrink: 0; }

/* 空状态 */
.empty-state { flex: 1; display: flex; align-items: center; justify-content: center; flex-direction: column; gap: 10px; color: #bbb; }
.empty-state .icon { font-size: 48px; }
.empty-state .text { font-size: 13px; }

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
</style>
