<template>
  <div class="app-container collab-version">
    <!-- 顶部工具栏 -->
    <div class="toolbar">
      <label>项目：</label>
      <!-- 项目选择（BidProject字段：projectId/projectName） -->
      <el-select v-model="currentProject" size="small" style="width:200px" @change="onProjectChange">
        <el-option v-for="p in projectList" :key="p.projectId" :label="p.projectName" :value="String(p.projectId)" />
      </el-select>
      <label>文件：</label>
      <!-- 文件选择（BidCollabDocument字段：id/docTitle/docName） -->
      <el-select v-model="currentFile" size="small" style="width:180px" @change="onFileChange">
        <el-option v-for="f in fileList" :key="f.id" :label="f.docTitle" :value="f.docName" />
      </el-select>
      <div class="t-div"></div>
      <el-button v-if="!compareMode" size="mini" style="margin-left:auto" @click="enterCompareMode">版本对比</el-button>
      <template v-if="compareMode">
        <el-button v-if="checkedVers.length === 2" type="primary" size="mini" @click="startCompare">比较版本</el-button>
        <span v-if="checkedVers.length > 0" class="cmp-hint">已选 <b>{{ checkedVers.length }}</b> 个版本，请选择2个进行对比</span>
        <el-button size="mini" @click="cancelCompare">退出对比</el-button>
      </template>
      <el-button v-if="!compareMode" size="mini" style="margin-left:8px" @click="goEdit">进入协同编辑</el-button>
    </div>

    <div class="main-body">
      <!-- 左侧版本列表 -->
      <div class="ver-list">
        <div class="ver-list-head">
          <span class="title">版本历史</span>
          <span class="hint">共 {{ versionList.length }} 个版本</span>
        </div>
        <div class="ver-scroll">
          <version-item
            v-for="v in versionList"
            :key="v.id"
            :version="v"
            :selected="selectedVer === v.id"
            :show-check="compareMode"
            :is-checked="checkedVers.includes(v.id)"
            @select="selectVer(v.id)"
            @rollback="onRollback"
            @add-label="onAddLabel"
            @check-change="onCheckChange"
          />
        </div>
      </div>

      <!-- 右侧内容区 -->
      <div class="ver-content">
        <div class="content-head">
          <span class="page-title">{{ contentTitle }}</span>
          <el-button v-if="!isCurrentVersion" type="warning" size="mini" @click="onRollback(versionList.find(v=>v.id===selectedVer))">回滚至此版本</el-button>
        </div>
        <div class="content-body">
          <!-- 单版本预览 -->
          <div v-show="!compareMode" class="single-preview">
            <!-- 版本信息卡片 -->
            <div class="info-card">
              <h4>版本信息</h4>
              <div class="info-grid">
                <!-- 版本信息（BidDocVersion字段：versionNo/operatorName/createTime/fileSize） -->
                <div class="info-item"><span class="k">版本号</span><span class="v">V{{ currentVersionInfo.versionNo }}</span></div>
                <div class="info-item"><span class="k">操作人</span><span class="v">{{ currentVersionInfo.operatorName }}</span></div>
                <div class="info-item"><span class="k">保存时间</span><span class="v">{{ currentVersionInfo.createTime }}</span></div>
                <div class="info-item"><span class="k">文件大小</span><span class="v">{{ currentVersionInfo.fileSize }}</span></div>
              </div>
              <!-- 版本标签和备注（BidDocVersion字段：versionLabel/remark） -->
              <div v-if="currentVersionInfo.versionLabel" class="info-remark">标签：{{ currentVersionInfo.versionLabel }}</div>
              <div v-if="currentVersionInfo.remark" class="info-remark">{{ currentVersionInfo.remark }}</div>
            </div>
            <!-- 文档预览（BidDocVersion字段：contentText，后端返回纯文本或HTML） -->
            <div class="doc-preview">
              <div class="doc-preview-head">📄 文档预览</div>
              <div class="doc-preview-body" v-html="currentVersionInfo.contentText || '暂无内容'">
              </div>
            </div>
          </div>

          <!-- 对比视图（后端compareVersions返回Map含oldContent/newContent/diffHtml） -->
          <div v-show="compareMode" class="compare-view">
            <div class="cmp-panel">
              <div class="cmp-head" style="background:#fff3f3;border-bottom-color:#ffd0d0">
                <span class="cmp-badge old">旧版本</span>
                <span class="cmp-meta">{{ compareResult.oldMeta || '' }}</span>
              </div>
              <div class="cmp-body" v-html="compareResult.oldContent || '暂无内容'">
              </div>
            </div>
            <div class="cmp-sep"></div>
            <div class="cmp-panel">
              <div class="cmp-head" style="background:#f0fff6;border-bottom-color:#c0ecd0">
                <span class="cmp-badge new">新版本</span>
                <span class="cmp-meta">{{ compareResult.newMeta || '' }}</span>
              </div>
              <div class="cmp-body" v-html="compareResult.newContent || '暂无内容'">
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 回滚确认弹窗 -->
    <el-dialog title="确认回滚" :visible.sync="rollbackDialogVisible" width="420px" append-to-body>
      <p class="warn-text">确定要将文件回滚至 <b>{{ rollbackTarget }}</b> 吗？</p>
      <div class="warn-box">
        ⚠ 回滚后，文件内容将恢复至所选版本。本次回滚操作将自动生成一条新的版本记录，原版本历史不会丢失。
      </div>
      <div slot="footer">
        <el-button size="small" @click="rollbackDialogVisible = false">取消</el-button>
        <el-button type="danger" size="small" @click="doRollback">确认回滚</el-button>
      </div>
    </el-dialog>

    <!-- 添加标签弹窗 -->
    <el-dialog title="版本标签" :visible.sync="labelDialogVisible" width="400px" append-to-body>
      <el-form :model="labelForm" label-width="80px" size="small">
        <el-form-item label="版本号">
          <el-input v-model="labelForm.version" readonly />
        </el-form-item>
        <el-form-item label="标签名称">
          <el-input v-model="labelForm.labelName" placeholder="如：提交审批版、初稿版本、终稿" />
        </el-form-item>
        <el-form-item label="版本备注">
          <el-input v-model="labelForm.remark" placeholder="简述本版本主要变更内容" />
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button size="small" @click="labelDialogVisible = false">取消</el-button>
        <el-button type="primary" size="small" @click="saveLabel">保存标签</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
/**
 * 版本管理页面
 * 包含版本列表、版本预览、版本对比、回滚、标签管理
 * 已对接后端DocVersionController接口
 */
import VersionItem from '@/components/collaboration/VersionItem'
import {
  listProjects, listFiles,
  listVersions, getVersion, compareVersions, rollbackVersion, addVersionLabel
} from '@/api/collaboration'

export default {
  name: 'CollabVersion',
  components: { VersionItem },
  data() {
    return {
      /* 基础数据 - 从后端接口获取 */
      projectList: [],          // 项目列表（BidCollabDocument）
      fileList: [],             // 文件列表
      /* 版本数据 - 后端字段：id/docName/versionNo/versionLabel/contentText/fileSize/operatorName/remark/createTime */
      versionList: [],          // 版本历史列表
      currentProject: '',       // 当前选中项目ID
      currentFile: '',          // 当前选中文档docName
      selectedVer: null,        // 当前选中版本ID
      /* 对比模式 */
      compareMode: false,      // 是否处于对比模式
      checkedVers: [],          // 已勾选用于对比的版本ID列表（最多2个）
      compareResult: {},         // 对比结果数据（后端返回Map含差异内容），初始化为空对象避免模板访问null属性
      /* 版本详情数据 */
      currentVersionData: null, // 当前版本详情（BidDocVersion）
      /* 回滚弹窗 */
      rollbackDialogVisible: false,
      rollbackTarget: '',       // 回滚目标版本号
      rollbackVerId: '',        // 回滚目标版本ID
      /* 标签弹窗 */
      labelDialogVisible: false,
      labelForm: { id: '', version: '', labelName: '', remark: '' }
    }
  },
  computed: {
    /** 内容区标题（根据对比模式或版本详情动态显示） */
    contentTitle() {
      if (this.compareMode) {
        return '版本对比'
      }
      const ver = this.versionList.find(v => v.id === this.selectedVer)
      return ver ? '版本详情 · V' + ver.versionNo + (ver.versionLabel ? '（' + ver.versionLabel + '）' : '') : '版本详情'
    },
    /** 当前版本信息（用于右侧信息卡片展示） */
    currentVersionInfo() {
      return this.currentVersionData || {}
    },
    /** 是否为当前最新版本（最新版本不可回滚） */
    isCurrentVersion() {
      if (!this.currentVersionData || this.versionList.length === 0) return false
      // 版本号最大的即为当前版本
      return this.currentVersionData.id === this.versionList[0].id
    }
  },
  created() {
    // 页面初始化时加载项目列表
    this.loadProjects()
  },
  methods: {
    /** 加载项目列表（调用listProjects接口） */
    loadProjects() {
      listProjects().then(res => {
        this.projectList = res.data || []
        // 默认选中第一个项目
        if (this.projectList.length > 0) {
          this.currentProject = String(this.projectList[0].projectId)
          this.loadFiles(this.currentProject)
        }
      })
    },
    /** 项目切换（重新加载文件列表） */
    onProjectChange(projectId) {
      this.currentProject = projectId
      this.fileList = []
      this.versionList = []
      this.loadFiles(projectId)
    },
    /** 文件切换（重新加载版本列表） */
    onFileChange(docName) {
      this.currentFile = docName
      this.versionList = []
      this.loadVersionList(docName)
    },
    /** 加载项目下文件列表（调用listFiles接口） */
    loadFiles(projectId) {
      listFiles(projectId).then(res => {
        this.fileList = res.data || []
        // 默认选中第一个文件并加载版本列表
        if (this.fileList.length > 0) {
          this.currentFile = this.fileList[0].docName
          this.loadVersionList(this.currentFile)
        }
      })
    },
    /** 加载版本历史列表（调用listVersions接口，参数为docName）
     * 修复：加载版本列表时先清空当前版本数据，避免切换文件后残留旧数据
     */
    loadVersionList(docName) {
      this.currentVersionData = null
      listVersions(docName).then(res => {
        this.versionList = res.data || []
        // 默认选中最新版本（第一条）
        if (this.versionList.length > 0) {
          this.selectedVer = this.versionList[0].id
          this.loadVersionDetail(this.versionList[0].id)
        }
      })
    },
    /** 加载版本详情（调用getVersion接口）
     * 修复：添加错误处理，防止API失败时页面无响应
     */
    loadVersionDetail(id) {
      getVersion(id).then(res => {
        if (res.data) {
          this.currentVersionData = res.data
        } else {
          this.currentVersionData = {}
        }
      }).catch(() => {
        this.currentVersionData = {}
      })
    },
    /** 选择版本（非对比模式下切换选中版本）
     * 修复：切换版本时先清空currentVersionData再加载，避免旧数据残留
     */
    selectVer(verId) {
      if (this.compareMode) return
      this.selectedVer = verId
      this.currentVersionData = null
      this.loadVersionDetail(verId)
    },
    /** 勾选变更（对比模式下，最多选2个版本） */
    onCheckChange(verId, checked) {
      if (checked) {
        if (!this.checkedVers.includes(verId)) this.checkedVers.push(verId)
      } else {
        this.checkedVers = this.checkedVers.filter(v => v !== verId)
      }
    },
    /** 开始对比（调用compareVersions接口，传入两个版本ID） */
    startCompare() {
      if (this.checkedVers.length !== 2) return
      compareVersions(this.checkedVers[0], this.checkedVers[1]).then(res => {
        this.compareResult = res.data || {}
        this.compareMode = true
      })
    },
    /** 进入版本对比模式（修复：对比模式入口不可达的BUG，添加显式入口按钮） */
    enterCompareMode() {
      this.compareMode = true
      this.checkedVers = []
      this.compareResult = {}
    },
    /** 退出对比模式 */
    cancelCompare() {
      this.compareMode = false
      this.checkedVers = []
      this.compareResult = {}
    },
    /** 回滚操作（打开确认弹窗） */
    onRollback(ver) {
      if (!ver) return
      this.rollbackTarget = 'V' + ver.versionNo
      this.rollbackVerId = ver.id
      this.rollbackDialogVisible = true
    },
    /** 执行回滚（调用rollbackVersion接口，后端创建新版本记录标记为回滚操作）
     * 修复：回滚后同步更新协同编辑页面使用的文档状态
     * 修复：添加错误处理，确保回滚失败时也能关闭弹窗
     */
    doRollback() {
      rollbackVersion({
        docName: this.currentFile,
        versionId: this.rollbackVerId
      }).then(res => {
        this.rollbackDialogVisible = false
        this.$message.success('已回滚至 ' + this.rollbackTarget)
        // 重新加载版本列表
        this.loadVersionList(this.currentFile)
      }).catch(() => {
        this.rollbackDialogVisible = false
        this.$message.error('回滚操作失败')
      })
    },
    /** 添加标签（打开标签弹窗） */
    onAddLabel(ver) {
      if (!ver) return
      this.labelForm = {
        id: ver.id,
        version: 'V' + ver.versionNo,
        labelName: ver.versionLabel || '',
        remark: ver.remark || ''
      }
      this.labelDialogVisible = true
    },
    /** 保存标签（调用addVersionLabel接口） */
    saveLabel() {
      addVersionLabel({
        id: this.labelForm.id,
        versionLabel: this.labelForm.labelName,
        remark: this.labelForm.remark
      }).then(() => {
        // 更新本地版本列表中的标签
        const ver = this.versionList.find(v => v.id === this.labelForm.id)
        if (ver) {
          ver.versionLabel = this.labelForm.labelName
          ver.remark = this.labelForm.remark
        }
        this.labelDialogVisible = false
        this.$message.success('标签已保存')
      })
    },
    /** 跳转协同编辑页面 */
    goEdit() {
      this.$router.push('/collaboration/edit')
    }
  }
}
</script>

<style lang="scss" scoped>
.collab-version {
  background: #f5f6f8; height: 100%; display: flex; flex-direction: column; overflow: hidden;
  padding: 0;
}
.toolbar {
  background: #fff; border-bottom: 1px solid #dce3ef;
  padding: 8px 16px; display: flex; align-items: center; gap: 8px; flex-shrink: 0;
}
.toolbar label { font-size: 12px; color: #666; white-space: nowrap; }
.t-div { width: 1px; height: 20px; background: #e0e6f0; margin: 0 4px; }
.cmp-hint { font-size: 11px; color: #c4a825; }

.main-body { display: flex; flex: 1; overflow: hidden; }

/* 左侧版本列表 */
.ver-list {
  width: 270px; background: #fff; border-right: 1px solid #dce3ef;
  display: flex; flex-direction: column; flex-shrink: 0;
}
.ver-list-head {
  padding: 10px 14px; border-bottom: 1px solid #eef0f5;
  display: flex; align-items: center; justify-content: space-between; flex-shrink: 0;
}
.ver-list-head .title { font-size: 13px; font-weight: bold; color: #1c3a6e; }
.ver-list-head .hint { font-size: 11px; color: #aaa; }
.ver-scroll { flex: 1; overflow-y: auto; padding: 8px 0; }
.ver-scroll::-webkit-scrollbar { width: 4px; }
.ver-scroll::-webkit-scrollbar-thumb { background: #ccc; border-radius: 2px; }

/* 右侧内容区 */
.ver-content { flex: 1; display: flex; flex-direction: column; overflow: hidden; }
.content-head {
  background: #fff; border-bottom: 1px solid #dce3ef;
  padding: 10px 20px; display: flex; align-items: center; gap: 12px; flex-shrink: 0;
}
.page-title { font-size: 14px; font-weight: bold; color: #1c3a6e; border-left: 3px solid #1c3a6e; padding-left: 8px; }
.content-body { flex: 1; overflow-y: auto; padding: 20px; display: flex; gap: 16px; }
.content-body::-webkit-scrollbar { width: 5px; }
.content-body::-webkit-scrollbar-thumb { background: #ccc; border-radius: 3px; }

/* 单版本预览 */
.single-preview { flex: 1; display: flex; flex-direction: column; gap: 12px; }
.info-card { background: #fff; border: 1px solid #dce3ef; border-radius: 4px; padding: 14px 18px; }
.info-card h4 { font-size: 13px; color: #1c3a6e; margin-bottom: 10px; font-weight: bold; }
.info-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 8px; }
.info-item { display: flex; flex-direction: column; gap: 2px; }
.info-item .k { font-size: 11px; color: #999; }
.info-item .v { font-size: 12px; color: #333; font-weight: 500; }
.info-remark { font-size: 11px; color: #555; margin-top: 8px; font-style: italic; padding: 6px 10px; background: #f8f9fc; border-radius: 3px; }
.doc-preview { background: #fff; border: 1px solid #dce3ef; border-radius: 4px; flex: 1; }
.doc-preview-head { padding: 10px 16px; border-bottom: 1px solid #eef0f5; font-size: 12px; color: #666; }
.doc-preview-body { padding: 20px; overflow-y: auto; }
.pre-title { font-size: 15px; font-weight: bold; color: #1c3a6e; text-align: center; margin-bottom: 6px; }
.pre-sub { font-size: 12px; color: #888; text-align: center; margin-bottom: 20px; padding-bottom: 12px; border-bottom: 1px solid #eef0f5; }
.pre-ch { font-size: 13px; font-weight: bold; color: #1c3a6e; margin: 14px 0 6px; border-left: 3px solid #25aac4; padding-left: 8px; }
.pre-p { font-size: 12px; color: #444; line-height: 1.75; margin-bottom: 7px; }

/* 对比视图 */
.compare-view { display: flex; flex: 1; gap: 0; }
.cmp-panel { flex: 1; display: flex; flex-direction: column; border: 1px solid #dce3ef; border-radius: 4px; overflow: hidden; background: #fff; }
.cmp-head { padding: 8px 14px; border-bottom: 1px solid #eef0f5; font-size: 12px; display: flex; align-items: center; gap: 6px; flex-shrink: 0; }
.cmp-badge { padding: 1px 6px; border-radius: 2px; font-size: 11px; font-weight: bold; }
.cmp-badge.old { background: #fdecea; color: #c45757; }
.cmp-badge.new { background: #e8f8ef; color: #3aad6e; }
.cmp-meta { font-size: 11px; color: #888; }
.cmp-body { flex: 1; overflow-y: auto; padding: 16px; }
.cmp-sep { width: 1px; background: #e0e6f0; flex-shrink: 0; margin: 0 12px; }
.diff-add { background: #e8f8ef; border-left: 3px solid #3aad6e; padding: 2px 6px; margin: 2px 0; }
.diff-del { background: #fdecea; border-left: 3px solid #c45757; padding: 2px 6px; margin: 2px 0; text-decoration: line-through; color: #c45757; }
.diff-normal { padding: 2px 0; color: #444; }
.diff-line { font-size: 12px; line-height: 1.7; }

/* 弹窗内容 */
.warn-text { font-size: 13px; color: #555; line-height: 1.6; }
.warn-box { background: #fff8e6; border: 1px solid #ffe699; border-radius: 3px; padding: 10px 12px; margin-top: 10px; font-size: 12px; color: #886a00; }
</style>
