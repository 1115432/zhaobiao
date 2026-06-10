<template>
  <div class="page-container">
    <!-- 页头 -->
    <div class="page-header">
      <div class="page-header-left">
        <h2>知识库管理</h2>
        <p>管理您的 RAG 知识库，上传文档供 AI 对话引用</p>
      </div>
      <el-button type="primary" @click="openCreateDialog">
        <el-icon style="margin-right:4px"><Plus /></el-icon>新建知识库
      </el-button>
    </div>

    <!-- 容量概览 -->
    <div class="capacity-bar">
      <span class="cap-label">存储容量</span>
      <div class="cap-progress">
        <el-progress
          :percentage="capacityPercent"
          :color="capacityColor"
          :stroke-width="10"
          :show-text="false"
        />
      </div>
      <span class="cap-text">{{ usedMB }} MB / {{ totalMB }} MB</span>
      <el-button size="small" type="primary" plain class="cap-upgrade">升级容量</el-button>
    </div>

    <!-- 属性筛选栏 -->
    <div class="filter-bar">
      <span class="filter-label">属性：</span>
      <el-radio-group v-model="filterAttr" size="small">
        <el-radio-button value="">全部</el-radio-button>
        <el-radio-button value="global">🌐 全局</el-radio-button>
        <el-radio-button value="project">📁 项目</el-radio-button>
        <el-radio-button value="personal">👤 个人</el-radio-button>
      </el-radio-group>
      <el-input v-model="searchText" placeholder="搜索知识库名称" clearable size="small" style="width:200px;margin-left:auto" />
    </div>

    <!-- 知识库卡片列表 -->
    <div class="kb-grid">
      <!-- 新建卡片 -->
      <div class="kb-card-new" @click="openCreateDialog">
        <div class="new-icon">＋</div>
        <div class="new-text">新建知识库</div>
      </div>

      <!-- 空状态 -->
      <el-empty
        v-if="filteredKbList.length === 0"
        description="暂无知识库，点击上方按钮创建"
        :image-size="120"
        style="grid-column: 1 / -1;"
      />

      <!-- 知识库卡片 -->
      <div
        v-for="kb in filteredKbList"
        :key="kb.id"
        class="kb-card"
        @click="openDrawer(kb)"
      >
        <!-- 属性标签（右上角） -->
        <div class="kb-card-attr">
          <el-tag :type="attrTagType(kb.attr)" size="small" round>{{ attrLabel(kb.attr) }}</el-tag>
        </div>

        <div class="kb-card-header">
          <div :class="['kb-card-icon', 'color-' + (kb.iconColor || 'blue')]">{{ kb.icon || '📚' }}</div>
          <div class="kb-card-title-wrap">
            <div class="kb-card-name">{{ kb.name }}</div>
            <div class="kb-card-desc">{{ kb.description }}</div>
            <div v-if="kb.attr === 'project' && kb.mountedCount > 0" class="kb-mounted-hint">
              🔗 已被 {{ kb.mountedCount }} 个项目挂载
            </div>
          </div>
        </div>

        <div class="kb-card-meta">
          <div class="meta-item">
            <div class="meta-val">{{ kb.fileCount }}</div>
            <div class="meta-key">文件数</div>
          </div>
          <div class="meta-item">
            <div class="meta-val">{{ formatSize(kb.totalSize) }}</div>
            <div class="meta-key">已用容量</div>
          </div>
          <div class="meta-item">
            <div class="meta-val">{{ kb.vectorCount }}</div>
            <div class="meta-key">向量片段</div>
          </div>
        </div>

        <div class="kb-card-footer" @click.stop>
          <span class="kb-card-time">{{ formatDate(kb.createTime) }}</span>
          <div class="kb-card-actions">
            <el-button size="small" link type="primary" @click="openEditDialog(kb)">编辑</el-button>
            <el-button size="small" link type="danger" @click="confirmDelete(kb)">删除</el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- 文件管理抽屉 -->
    <el-drawer
      v-model="drawerVisible"
      :title="currentKb ? currentKb.name : ''"
      size="680px"
      :with-header="true"
      :close-on-click-modal="false"
    >
      <template v-if="currentKb">
        <!-- 工具栏 -->
        <div class="file-toolbar">
          <el-input
            v-model="fileSearch"
            placeholder="搜索文件名"
            clearable
            class="search-input"
            prefix-icon="Search"
          />
          <el-button type="primary" :disabled="capacityPercent >= 100" @click="uploadAreaVisible = !uploadAreaVisible">
            <el-icon style="margin-right:4px"><Upload /></el-icon>上传文件
          </el-button>
        </div>

        <!-- 容量已满提示 -->
        <div v-if="capacityPercent >= 100" style="margin-bottom:12px;padding:8px 12px;background:#fff2f0;border:1px solid #ffccc7;border-radius:6px;font-size:13px;color:#ff4d4f;display:flex;align-items:center;gap:6px">
          <el-icon><WarningFilled /></el-icon>
          容量已用尽，请升级套餐后再上传文件
        </div>

        <!-- 上传区域 -->
        <div v-if="uploadAreaVisible && capacityPercent < 100" class="upload-zone">
          <input
            ref="fileInputRef"
            class="upload-input"
            type="file"
            @change="handleFileChange"
            accept=".md,.txt,.doc,.docx,.pdf,.xls,.xlsx,.csv,.ppt,.pptx,.html,.htm,.json,.yaml,.xml"
          />
          <div class="upload-icon">📂</div>
          <div>拖拽文件到此处，或 <span style="color:#409eff;cursor:pointer">点击选择</span></div>
          <div style="margin-top:6px;font-size:12px;color:#bbb">
            支持 .md .txt .doc .docx .pdf .xls .xlsx .csv .ppt .pptx .html .json .yaml .xml，单文件 ≤ 20MB
          </div>
          <el-button size="small" style="margin-top:10px" @click.stop="uploadAreaVisible = false">关闭</el-button>
        </div>

        <!-- 文件列表 -->
        <el-table
          :data="filteredFiles"
          border
          stripe
          size="small"
          :header-cell-style="{ background:'#fafafa', color:'#333', fontWeight:'600', fontSize:'13px' }"
        >
          <el-table-column label="文件名" min-width="200">
            <template #default="{ row }">
              <div style="display:flex;align-items:center;gap:8px">
                <span :class="['file-type-tag', getFileTypeClass(row.fileType)]">{{ row.fileType }}</span>
                <span style="font-size:13px">{{ row.fileName }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="大小" width="80" align="center">
            <template #default="{ row }">
              <span style="font-size:12px;color:#666">{{ formatSize(row.fileSize) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="解析状态" width="100" align="center">
            <template #default="{ row }">
              <span class="status-dot">
                <span :class="['dot', getParseStatusClass(row.parseStatus)]"></span>
                {{ getParseStatusText(row.parseStatus) }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="上传时间" width="140" align="center">
            <template #default="{ row }">
              <span style="font-size:12px;color:#888">{{ formatDate(row.createTime) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120" align="center" fixed="right">
            <template #default="{ row }">
              <el-button v-if="row.parseStatus === 3" size="small" link type="warning" @click="handleReparse(row)">重新解析</el-button>
              <el-button size="small" link type="danger" @click="handleDeleteFile(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <!-- 分页 -->
        <div class="pagination-container">
          <el-pagination
            background
            layout="total, prev, pager, next"
            :total="filteredFiles.length"
            :page-size="10"
            small
          />
        </div>
      </template>
    </el-drawer>

    <!-- 新建/编辑 知识库对话框 -->
    <el-dialog
      v-model="kbDialogVisible"
      :title="isEdit ? '编辑知识库' : '新建知识库'"
      width="480px"
      :close-on-click-modal="false"
    >
      <el-form :model="kbForm" label-width="80px" style="margin-top:8px">
        <el-form-item label="名称" required>
          <el-input v-model="kbForm.name" placeholder="请输入知识库名称" maxlength="30" show-word-limit />
        </el-form-item>
        <el-form-item label="描述">
          <el-input
            v-model="kbForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入知识库描述（可选）"
            maxlength="100"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="属性" required>
          <el-select v-model="kbForm.attr" style="width:100%">
            <el-option label="个人（仅本人可见）" value="personal" />
            <el-option label="项目（可被项目挂载）" value="project" />
            <el-option v-if="isAdmin" label="全局（全平台可见，需管理员权限）" value="global" />
          </el-select>
          <div class="attr-hint">
            <span v-if="kbForm.attr === 'personal'">个人属性：仅创建者本人可见和使用，无法被项目挂载。</span>
            <span v-if="kbForm.attr === 'project'">项目属性：可被项目挂载使用，项目成员均可通过 AI 对话引用。</span>
            <span v-if="kbForm.attr === 'global'">全局属性：所有用户均可见，由管理员统一维护。</span>
          </div>
          <div v-if="isEdit && editingKbAttr === 'project' && kbForm.attr === 'personal' && editingKbMountedCount > 0" class="warn-box">
            <span>⚠️</span>
            <span>该知识库已被 <strong>{{ editingKbMountedCount }}</strong> 个项目挂载，请先解除所有挂载关系后再切换为「个人」属性。</span>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="kbDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="kbSubmitting" @click="handleKbSubmit">确认</el-button>
      </template>
    </el-dialog>

    <!-- 删除确认对话框 -->
    <el-dialog v-model="deleteDialogVisible" title="删除确认" width="400px">
      <div style="display:flex;align-items:flex-start;gap:12px">
        <el-icon style="color:#ff4d4f;font-size:22px;margin-top:2px"><WarningFilled /></el-icon>
        <div>
          <div style="font-weight:600;margin-bottom:6px">确定删除「{{ deleteTarget?.name }}」？</div>
          <div style="font-size:13px;color:#888">删除后，库内所有文件和向量数据将被永久清除，不可恢复。</div>
          <div v-if="deleteTarget?.mountedCount > 0"
            style="margin-top:10px;padding:8px 12px;background:#fff7e6;border:1px solid #ffd591;border-radius:6px;font-size:13px;color:#d48806">
            ⚠️ 该知识库已被 <strong>{{ deleteTarget.mountedCount }}</strong> 个项目挂载，请先解除所有挂载关系后再删除。
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="deleteDialogVisible = false">取消</el-button>
        <el-button type="danger" :disabled="deleteTarget?.mountedCount > 0" @click="handleDeleteKb">确认删除</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Upload, WarningFilled } from '@element-plus/icons-vue'
import { ragKbApi } from '@/api/ragKbApi'

// ==================== 工具方法 ====================
const formatSize = (bytes) => {
  if (bytes == null || bytes === 0) return '0 B'
  if (bytes < 1024) return bytes + ' B'
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB'
  if (bytes < 1024 * 1024 * 1024) return (bytes / (1024 * 1024)).toFixed(1) + ' MB'
  return (bytes / (1024 * 1024 * 1024)).toFixed(1) + ' GB'
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const d = new Date(dateStr)
  const pad = (n) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`
}

const getFileTypeClass = (fileType) => {
  const map = { MD: 'type-md', TXT: 'type-txt', PDF: 'type-pdf', DOC: 'type-word', DOCX: 'type-word', XLS: 'type-excel', XLSX: 'type-excel', CSV: 'type-excel', PPT: 'type-ppt', PPTX: 'type-ppt', HTML: 'type-txt', HTM: 'type-txt', JSON: 'type-txt', YAML: 'type-txt', XML: 'type-txt' }
  return map[(fileType || '').toUpperCase()] || 'type-txt'
}

const getParseStatusText = (status) => {
  const map = { 1: '解析中', 2: '解析完成', 3: '解析失败' }
  return map[status] || '未知'
}

const getParseStatusClass = (status) => {
  const map = { 1: 'dot-loading', 2: 'dot-ok', 3: 'dot-fail' }
  return map[status] || ''
}

// ==================== 属性筛选 ====================
const filterAttr = ref('')
const searchText = ref('')
const isAdmin = ref(false)

const filteredKbList = computed(() =>
  knowledgeBases.value.filter(kb => {
    if (filterAttr.value && kb.attr !== filterAttr.value) return false
    if (searchText.value && !kb.name.includes(searchText.value)) return false
    return true
  })
)

const attrLabel = (attr) => ({ global: '全局', project: '项目', personal: '个人' })[attr] || '个人'
const attrTagType = (attr) => ({ global: 'danger', project: 'primary', personal: 'info' })[attr] || 'info'

// ==================== 容量管理 ====================
const usedMB = ref(0)
const totalMB = ref(100)
const capacityPercent = computed(() => totalMB.value > 0 ? Math.round(usedMB.value / totalMB.value * 100) : 0)
const capacityColor = computed(() => {
  if (capacityPercent.value >= 90) return '#ff4d4f'
  if (capacityPercent.value >= 70) return '#faad14'
  return '#52c41a'
})

const loadCapacity = async () => {
  try {
    const data = await ragKbApi.capacity()
    totalMB.value = Math.round((data.totalCapacity || 104857600) / (1024 * 1024))
    usedMB.value = Math.round((data.usedCapacity || 0) / (1024 * 1024))
  } catch (e) {
    console.error('获取容量信息失败', e)
  }
}

// ==================== 知识库列表 ====================
const knowledgeBases = ref([])

const loadKbList = async () => {
  try {
    const data = await ragKbApi.list()
    knowledgeBases.value = data || []
  } catch (e) {
    console.error('获取知识库列表失败', e)
  }
}

// ==================== 文件列表 ====================
const allFiles = ref([])

const fileSearch = ref('')
const filteredFiles = computed(() =>
  allFiles.value.filter(f => (f.fileName || '').toLowerCase().includes(fileSearch.value.toLowerCase()))
)

const loadFiles = async (kbId) => {
  try {
    const data = await ragKbApi.fileList(kbId)
    allFiles.value = data || []
  } catch (e) {
    console.error('获取文件列表失败', e)
    allFiles.value = []
  }
}

// ==================== 抽屉 ====================
const drawerVisible = ref(false)
const currentKb = ref(null)
const uploadAreaVisible = ref(false)

const openDrawer = async (kb) => {
  currentKb.value = kb
  drawerVisible.value = true
  uploadAreaVisible.value = false
  fileSearch.value = ''
  await loadFiles(kb.id)
}

// ==================== 文件上传 ====================
const fileInputRef = ref(null)
const handleFileChange = async (e) => {
  const file = e.target.files[0]
  if (!file) return
  // 校验文件大小
  if (file.size > 20 * 1024 * 1024) {
    ElMessage.error('文件大小超过限制（最大20MB）')
    e.target.value = ''
    return
  }
  // 校验容量
  const usedBytes = usedMB.value * 1024 * 1024
  const totalBytes = totalMB.value * 1024 * 1024
  if (usedBytes + file.size > totalBytes) {
    ElMessage.error('容量已用尽，请升级套餐')
    e.target.value = ''
    return
  }
  try {
    const fd = new FormData()
    fd.append('file', file)
    await ragKbApi.uploadFile(currentKb.value.id, fd)
    ElMessage.success('上传成功')
    await loadFiles(currentKb.value.id)
    await loadKbList()
    await loadCapacity()
  } catch (err) {
    console.error('上传文件失败', err)
  }
  e.target.value = ''
}

// ==================== 新建/编辑知识库 ====================
const kbDialogVisible = ref(false)
const isEdit = ref(false)
const kbSubmitting = ref(false)
const kbForm = ref({ name: '', description: '', attr: 'personal' })
const editingKbId = ref(null)
const editingKbAttr = ref('')
const editingKbMountedCount = ref(0)

const openCreateDialog = () => {
  isEdit.value = false
  editingKbId.value = null
  editingKbAttr.value = ''
  editingKbMountedCount.value = 0
  kbForm.value = { name: '', description: '', attr: 'personal' }
  kbDialogVisible.value = true
}

const openEditDialog = (kb) => {
  isEdit.value = true
  editingKbId.value = kb.id
  editingKbAttr.value = kb.attr || 'personal'
  editingKbMountedCount.value = kb.mountedCount || 0
  kbForm.value = { name: kb.name, description: kb.description || '', attr: kb.attr || 'personal' }
  kbDialogVisible.value = true
}

const handleKbSubmit = async () => {
  if (!kbForm.value.name.trim()) {
    ElMessage.warning('请输入知识库名称')
    return
  }

  kbSubmitting.value = true
  try {
    if (isEdit.value) {
      await ragKbApi.update(editingKbId.value, {
        name: kbForm.value.name.trim(),
        description: kbForm.value.description.trim(),
        attr: kbForm.value.attr
      })
      ElMessage.success('编辑成功')
    } else {
      await ragKbApi.create({
        name: kbForm.value.name.trim(),
        description: kbForm.value.description.trim(),
        icon: '📚',
        iconColor: 'blue',
        attr: kbForm.value.attr
      })
      ElMessage.success('创建成功')
    }
    kbDialogVisible.value = false
    await loadKbList()
  } catch (err) {
    console.error('操作失败', err)
  } finally {
    kbSubmitting.value = false
  }
}

// ==================== 删除知识库 ====================
const deleteDialogVisible = ref(false)
const deleteTarget = ref(null)

const confirmDelete = (kb) => {
  deleteTarget.value = kb
  deleteDialogVisible.value = true
}

const handleDeleteKb = async () => {
  try {
    await ragKbApi.delete(deleteTarget.value.id)
    ElMessage.success('删除成功')
    deleteDialogVisible.value = false
    await loadKbList()
    await loadCapacity()
  } catch (err) {
    console.error('删除知识库失败', err)
  }
}

// ==================== 文件操作 ====================
const handleReparse = async (file) => {
  try {
    await ragKbApi.reparse(file.id)
    file.parseStatus = 1
    ElMessage.info('已发起重新解析')
  } catch (err) {
    console.error('重新解析失败', err)
  }
}

const handleDeleteFile = (file) => {
  ElMessageBox.confirm(`确定删除文件"${file.fileName}"？删除后将同步清除向量数据。`, '确认删除', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await ragKbApi.deleteFile(file.id)
      ElMessage.success('文件已删除')
      await loadFiles(currentKb.value.id)
      await loadKbList()
      await loadCapacity()
    } catch (err) {
      console.error('删除文件失败', err)
    }
  }).catch(() => {})
}

// ==================== 用户信息 ====================
const initUserInfo = () => {
  const info = localStorage.getItem('user_info')
  if (info) {
    try {
      const user = JSON.parse(info)
      isAdmin.value = user.userType === 0
    } catch (e) {
      console.error(e)
    }
  }
}

// ==================== 初始化 ====================
onMounted(async () => {
  initUserInfo()
  await loadKbList()
  await loadCapacity()
})
</script>

<style scoped>
.page-container {
  padding: 20px;
  background-color: #fff;
  border-radius: 8px;
  height: calc(100vh - 140px);
  overflow-y: auto;
  box-sizing: border-box;
}

/* 页头 */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f0f0f0;
}
.page-header-left h2 { font-size: 18px; font-weight: 600; color: #1a1a1a; margin: 0; }
.page-header-left p { font-size: 13px; color: #888; margin-top: 4px; }

/* 容量概览条 */
.capacity-bar {
  display: flex;
  align-items: center;
  gap: 16px;
  background: #f6f8ff;
  border: 1px solid #dce6ff;
  border-radius: 8px;
  padding: 12px 20px;
  margin-bottom: 20px;
}
.capacity-bar .cap-label { font-size: 13px; color: #555; white-space: nowrap; }
.capacity-bar .cap-progress { flex: 1; }
.capacity-bar .cap-text { font-size: 13px; color: #333; white-space: nowrap; font-weight: 500; }
.cap-upgrade { white-space: nowrap; }

/* 属性筛选栏 */
.filter-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}
.filter-label { font-size: 13px; color: #555; white-space: nowrap; }

/* 知识库卡片列表 */
.kb-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 16px;
  margin-top: 4px;
}

/* 新建卡片 */
.kb-card-new {
  border: 2px dashed #c0ccda;
  border-radius: 10px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 180px;
  cursor: pointer;
  color: #999;
  transition: all 0.2s;
  background: #fafafa;
}
.kb-card-new:hover { border-color: #409eff; color: #409eff; background: #f0f7ff; }
.kb-card-new .new-icon { font-size: 32px; margin-bottom: 8px; }
.kb-card-new .new-text { font-size: 14px; }

/* 知识库卡片 */
.kb-card {
  border: 1px solid #e8e8e8;
  border-radius: 10px;
  padding: 20px;
  background: #fff;
  transition: box-shadow 0.2s;
  cursor: pointer;
  position: relative;
}

/* 属性标签（右上角绝对定位） */
.kb-card-attr {
  position: absolute;
  top: 12px;
  right: 12px;
}
.kb-card:hover { box-shadow: 0 4px 16px rgba(0,0,0,0.08); border-color: #d0e8ff; }

.kb-card-header {
  display: flex;
  align-items: flex-start;
  margin-bottom: 10px;
  padding-right: 62px;
}
.kb-card-icon {
  width: 40px; height: 40px;
  border-radius: 8px;
  display: flex; align-items: center; justify-content: center;
  font-size: 20px;
  margin-right: 12px;
  flex-shrink: 0;
}
.kb-card-title-wrap { flex: 1; }
.kb-card-name { font-size: 15px; font-weight: 600; color: #1a1a1a; margin-bottom: 4px; }
.kb-card-desc { font-size: 12px; color: #888; line-height: 1.5; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
.kb-mounted-hint { font-size: 11px; color: #888; margin-top: 4px; }

/* 属性说明 */
.attr-hint {
  margin-top: 6px;
  font-size: 12px;
  color: #909399;
  line-height: 1.5;
}

/* 警告框 */
.warn-box {
  margin-top: 8px;
  padding: 8px 12px;
  background: #fff7e6;
  border: 1px solid #ffd591;
  border-radius: 6px;
  font-size: 12px;
  color: #d48806;
  display: flex;
  align-items: flex-start;
  gap: 6px;
}

.kb-card-meta {
  display: flex;
  gap: 16px;
  margin: 12px 0;
  padding: 10px 0;
  border-top: 1px solid #f5f5f5;
  border-bottom: 1px solid #f5f5f5;
}
.meta-item { text-align: center; flex: 1; }
.meta-item .meta-val { font-size: 16px; font-weight: 600; color: #333; }
.meta-item .meta-key { font-size: 11px; color: #aaa; margin-top: 2px; }

.kb-card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 12px;
}
.kb-card-time { font-size: 12px; color: #bbb; }
.kb-card-actions { display: flex; gap: 4px; }

/* 颜色主题 */
.color-blue   { background: #e8f4fd; color: #1976d2; }
.color-green  { background: #e8f5e9; color: #2e7d32; }
.color-purple { background: #f3e5f5; color: #7b1fa2; }
.color-orange { background: #fff3e0; color: #e65100; }
.color-pink   { background: #fce4ec; color: #c62828; }
.color-teal   { background: #e0f2f1; color: #00695c; }

/* 文件工具栏 */
.file-toolbar {
  display: flex; gap: 10px; align-items: center;
  margin-bottom: 16px;
}
.file-toolbar .search-input { flex: 1; }

/* 上传区 */
.upload-zone {
  border: 2px dashed #d9d9d9;
  border-radius: 8px;
  padding: 20px;
  text-align: center;
  color: #aaa;
  font-size: 13px;
  cursor: pointer;
  margin-bottom: 16px;
  transition: all 0.2s;
  background: #fafafa;
  position: relative;
}
.upload-zone:hover { border-color: #409eff; color: #409eff; background: #f0f7ff; }
.upload-zone .upload-icon { font-size: 28px; margin-bottom: 6px; }

.upload-input {
  position: absolute;
  inset: 0;
  opacity: 0;
  cursor: pointer;
}

/* 文件类型标签 */
.file-type-tag { display: inline-block; padding: 1px 6px; border-radius: 3px; font-size: 11px; font-weight: 600; }
.type-md   { background: #e8f5e9; color: #2e7d32; }
.type-pdf  { background: #fce4ec; color: #c62828; }
.type-word { background: #e3f2fd; color: #1565c0; }
.type-excel{ background: #e8f5e9; color: #2e7d32; }
.type-ppt  { background: #fff3e0; color: #e65100; }
.type-txt  { background: #f5f5f5; color: #555; }

/* 解析状态 */
.status-dot { display: inline-flex; align-items: center; gap: 4px; font-size: 12px; }
.dot { width: 6px; height: 6px; border-radius: 50%; display: inline-block; }
.dot-ok { background: #52c41a; }
.dot-loading { background: #faad14; animation: blink 1s infinite; }
.dot-fail { background: #ff4d4f; }
@keyframes blink { 0%,100%{opacity:1} 50%{opacity:0.3} }

/* 分页 */
.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

/* 表格圆角 */
:deep(.el-table) {
  border-radius: 8px;
  overflow: hidden;
}
:deep(.el-table__header-wrapper) {
  border-radius: 8px 8px 0 0;
}
:deep(.el-pagination) {
  font-weight: 500;
}
</style>
