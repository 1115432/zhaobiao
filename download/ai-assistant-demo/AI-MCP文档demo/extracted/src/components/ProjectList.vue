<template>
  <!-- 项目列表按钮+弹窗组件 -->
  <div class="project-list-btn">
    <button class="btn btn-secondary" @click="openModal">📋 已入库项目</button>
  </div>

  <!-- 项目列表弹窗 -->
  <div v-if="modalVisible" class="modal-mask" @click.self="closeModal">
    <div class="modal">
      <div class="modal-header">
        <h3>📋 已入库项目列表</h3>
        <button class="btn btn-secondary" @click="closeModal">×</button>
      </div>
      <div class="modal-body">
        <!-- 加载状态 -->
        <div v-if="loading" class="empty-state">加载中...</div>
        <!-- 空状态 -->
        <div v-else-if="projects.length === 0" class="empty-state">暂无入库项目数据</div>
        <!-- 项目列表表格 -->
        <template v-else>
          <table class="project-table">
            <thead>
              <tr>
                <th>项目名称</th>
                <th>采购预算</th>
                <th>采购单位</th>
                <th>截止时间</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <template v-for="project in projects" :key="project.id">
                <!-- 项目概要行（点击展开） -->
                <tr class="project-row" @click="toggleExpand(project.id)">
                  <td class="project-name-cell" :title="project.projectName || '未命名项目'">{{ project.projectName || '未命名项目' }}</td>
                  <td>{{ project.budget || '-' }}</td>
                  <td>{{ project.purchaser || '-' }}</td>
                  <td>{{ project.deadline || '-' }}</td>
                  <td><span class="expand-link">{{ expandedId === project.id ? '收起' : '详情' }}</span></td>
                </tr>
                <!-- 展开详情行：Tab导航 + 4表内容 -->
                <tr v-if="expandedId === project.id" class="detail-row">
                  <td colspan="5">
                    <div class="detail-content">
                      <!-- Tab导航栏 -->
                      <div class="tab-nav">
                        <button
                          v-for="tab in tabs"
                          :key="tab.key"
                          class="tab-btn"
                          :class="{ active: activeTab === tab.key }"
                          @click.stop="switchTab(tab.key)"
                        >
                          {{ tab.label }}
                        </button>
                      </div>

                      <!-- 4表详情加载中提示 -->
                      <div v-if="detailLoading && activeTab !== 'package'" class="detail-loading">
                        加载中...
                      </div>

                      <!-- Tab1：招标基础关键信息表，数据来自getProjectDetail接口 -->
                      <div v-if="activeTab === 'basic' && !detailLoading" class="tab-pane active">
                        <BasicInfoTab :info="projectDetail?.basicInfo" />
                      </div>

                      <!-- Tab2：实质性条款汇总表，数据来自getProjectDetail接口 -->
                      <div v-if="activeTab === 'clause' && !detailLoading" class="tab-pane active">
                        <ClauseTab :clauses="projectDetail?.clauses || []" />
                      </div>

                      <!-- Tab3：商务资质&人员&业绩要求表，数据来自getProjectDetail接口 -->
                      <div v-if="activeTab === 'biz' && !detailLoading" class="tab-pane active">
                        <BizReqTab :requirements="projectDetail?.bizRequirements || []" />
                      </div>

                      <!-- Tab4：商务评分细则关联表，数据来自getProjectDetail接口 -->
                      <div v-if="activeTab === 'score' && !detailLoading" class="tab-pane active">
                        <ScoreTab :scores="projectDetail?.scoreRules || []" />
                      </div>

                      <!-- Tab5：包列表（保留原有功能） -->
                      <div v-if="activeTab === 'package'" class="tab-pane active">
                        <div v-if="project.packages && project.packages.length > 0" class="package-section">
                          <h4>📦 包列表（{{ project.packages.length }}个）</h4>
                          <table class="package-table">
                            <thead>
                              <tr>
                                <th>包名称</th>
                                <th>包预算金额</th>
                                <th>服务内容摘要</th>
                                <th>操作</th>
                              </tr>
                            </thead>
                            <tbody>
                              <template v-for="pkg in project.packages" :key="pkg.id">
                                <tr>
                                  <td>{{ pkg.packageName }}</td>
                                  <td>{{ pkg.packageBudget || '-' }}</td>
                                  <td class="service-content">{{ pkg.serviceContent || '-' }}</td>
                                  <td><span class="ext-link" @click.stop="togglePkgExt(pkg.id)">{{ expandedPkgIds.has(pkg.id) ? '收起' : '详情' }}</span></td>
                                </tr>
                                <!-- 包扩展信息展开行 -->
                                <tr v-if="expandedPkgIds.has(pkg.id)" class="ext-row">
                                  <td colspan="4">
                                    <div class="ext-content">
                                      <ExtDataTable :ext-data="pkg.extData" />
                                    </div>
                                  </td>
                                </tr>
                              </template>
                            </tbody>
                          </table>
                        </div>
                        <div v-else class="no-packages">暂无包信息</div>
                        <!-- 项目扩展信息 -->
                        <div v-if="project.extData && hasKeys(project.extData)" class="ext-section">
                          <h4>📎 项目扩展信息</h4>
                          <ExtDataTable :ext-data="project.extData" />
                        </div>
                      </div>
                    </div>
                  </td>
                </tr>
              </template>
            </tbody>
          </table>
        </template>
      </div>
      <div class="modal-footer">
        <Pagination
          v-if="totalPages > 0"
          :page="page"
          :size="size"
          :total-pages="totalPages"
          @change="handlePageChange"
        />
        <button class="btn btn-secondary" @click="closeModal">关闭</button>
      </div>
    </div>
  </div>
</template>

<script setup>
/**
 * ProjectList组件
 * 按钮触发弹窗，弹窗内用table展示已入库投标项目列表
 * 点击行展开详情区域，通过Tab导航切换4张解析结果表+包列表
 * 4表：基础信息、实质性条款、商务资质要求、商务评分细则
 * 保留原有包列表和扩展信息功能
 */
import { ref, reactive, computed } from 'vue'
import Pagination from './Pagination.vue'
import ExtDataTable from './ExtDataTable.vue'
import BasicInfoTab from './BasicInfoTab.vue'
import ClauseTab from './ClauseTab.vue'
import BizReqTab from './BizReqTab.vue'
import ScoreTab from './ScoreTab.vue'
import { getProjects, getProjectDetail } from '../api/docApi.js'

/** 弹窗是否可见 */
const modalVisible = ref(false)
/** 项目列表数据 */
const projects = ref([])
/** 当前页码 */
const page = ref(1)
/** 每页条数 */
const size = ref(10)
/** 总页数 */
const totalPages = ref(0)
/** 加载状态 */
const loading = ref(false)
/** 当前展开的项目ID */
const expandedId = ref(null)
/** 当前激活的Tab标识 */
const activeTab = ref('basic')
/** 当前展开ext_data的包ID集合 */
const expandedPkgIds = reactive(new Set())
/** 当前展开项目的4表详情数据 */
const projectDetail = ref(null)
/** 4表详情加载状态 */
const detailLoading = ref(false)

/**
 * Tab导航配置（动态计算）
 * 包含4张解析结果表 + 原有包列表Tab
 * 条款/要求/评分Tab条数来自后端返回的实际数据
 */
const tabs = computed(() => {
  /* 从当前展开4表详情中取各表条数 */
  const clauseCount = projectDetail.value?.clauses?.length || 0
  const bizCount = projectDetail.value?.bizRequirements?.length || 0
  const scoreCount = projectDetail.value?.scoreRules?.length || 0
  return [
    { key: 'basic', label: '📋 招标基础信息' },
    { key: 'clause', label: `⚠️ 实质性条款（${clauseCount}）` },
    { key: 'biz', label: `🏢 商务资质要求（${bizCount}）` },
    { key: 'score', label: `📊 商务评分细则（${scoreCount}）` },
    { key: 'package', label: '📦 包列表' }
  ]
})

/**
 * 加载项目列表数据
 * 调用后端接口获取分页项目列表
 */
async function loadProjects() {
  loading.value = true
  try {
    const result = await getProjects(page.value, size.value)
    const data = result.data
    projects.value = data.projects || []
    totalPages.value = data.totalPages || 0
  } catch (err) {
    projects.value = []
    totalPages.value = 0
  } finally {
    loading.value = false
  }
}

/**
 * 打开弹窗
 * 重置展开状态并加载项目列表
 */
function openModal() {
  modalVisible.value = true
  expandedId.value = null
  activeTab.value = 'basic'
  loadProjects()
}

/** 关闭弹窗 */
function closeModal() {
  modalVisible.value = false
}

/**
 * 切换展开/收起项目详情
 * 展开时调用 getProjectDetail 获取 4 表详情数据
 * @param {number} projectId - 项目 ID
 */
async function toggleExpand(projectId) {
  /* 点击已展开项目时收起，清空详情 */
  if (expandedId.value === projectId) {
    expandedId.value = null
    projectDetail.value = null
    expandedPkgIds.clear()
    return
  }
  /* 展开新项目，重置Tab和包详情 */
  expandedId.value = projectId
  activeTab.value = 'basic'
  expandedPkgIds.clear()
  projectDetail.value = null
  /* 调用接口获取 4 表详情数据 */
  detailLoading.value = true
  try {
    const result = await getProjectDetail(projectId)
    /* 防止并发竞争：只有当前展开项目与请求发起时一致才更新数据 */
    if (expandedId.value === projectId) {
      projectDetail.value = result.data
    }
  } catch (err) {
    if (expandedId.value === projectId) {
      projectDetail.value = null
    }
  } finally {
    if (expandedId.value === projectId) {
      detailLoading.value = false
    }
  }
}

/**
 * 切换Tab导航
 * @param {string} tabKey - Tab标识（basic/clause/biz/score/package）
 */
function switchTab(tabKey) {
  activeTab.value = tabKey
}

/**
 * 切换包ext_data展开/收起
 * @param {number} pkgId - 包ID
 */
function togglePkgExt(pkgId) {
  if (expandedPkgIds.has(pkgId)) {
    expandedPkgIds.delete(pkgId)
  } else {
    expandedPkgIds.add(pkgId)
  }
}

/**
 * 判断对象是否有有效key
 * @param {Object} obj - 待判断对象
 * @returns {boolean} 是否有有效属性
 */
function hasKeys(obj) {
  return obj && typeof obj === 'object' && Object.keys(obj).length > 0
}

/**
 * 翻页事件处理
 * 切换页码后重置展开状态并重新加载
 * @param {Object} param - 翻页参数 { page, size }
 */
function handlePageChange({ page: newPage, size: newSize }) {
  page.value = newPage
  size.value = newSize
  expandedId.value = null
  loadProjects()
}

/** 暴露刷新方法供外部调用 */
defineExpose({ loadProjects, openModal })
</script>

<style scoped>
.project-list-btn {
  display: flex;
  align-items: center;
}

/* 弹窗遮罩层 */
.modal-mask {
  position: fixed;
  inset: 0;
  background: rgba(15, 23, 42, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  animation: fadeUp 0.2s;
}

/* 弹窗主体：加宽至960px以容纳4表内容 */
.modal {
  background: #fff;
  border-radius: 18px;
  box-shadow: 0 20px 60px rgba(15, 23, 42, 0.2);
  width: 1200px;
  max-width: 96vw;
  max-height: 88vh;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.modal-header {
  padding: 16px 20px;
  border-bottom: 1px solid var(--line);
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.modal-header h3 { font-size: 15px; }

.modal-body {
  padding: 16px 20px;
  overflow-y: auto;
  flex: 1;
}

.modal-footer {
  padding: 14px 20px;
  border-top: 1px solid var(--line);
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 8px;
}

.empty-state {
  text-align: center;
  padding: 40px 0;
  color: var(--muted);
  font-size: 14px;
}

/* 项目列表表格 */
.project-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 13px;
}

.project-table th,
.project-table td {
  padding: 10px 12px;
  border: 1px solid var(--line);
  text-align: left;
}

.project-table th {
  background: #f1f5f9;
  font-weight: 600;
  font-size: 12px;
  color: #475569;
  white-space: nowrap;
}

.project-row {
  cursor: pointer;
  transition: background 0.1s;
}

.project-row:hover td {
  background: #f8fafc;
}

.project-name-cell {
  max-width: 260px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-weight: 600;
}

.expand-link {
  color: var(--blue);
  font-size: 12px;
  white-space: nowrap;
}

.expand-link:hover {
  text-decoration: underline;
}

/* 展开详情行 */
.detail-row td {
  padding: 0 !important;
  border-bottom: 2px solid var(--blue-border);
}

.detail-content {
  padding: 0;
  background: #fafbfe;
}

/* ══════════════════════════════════════════════════
   Tab导航样式
   ══════════════════════════════════════════════════ */
.tab-nav {
  display: flex;
  gap: 2px;
  border-bottom: 2px solid var(--line);
  padding: 0 16px;
  background: #f8fafc;
}

/* Tab按钮基础样式 */
.tab-btn {
  padding: 10px 16px;
  font-size: 13px;
  font-weight: 500;
  color: var(--muted);
  background: none;
  border: none;
  border-bottom: 2px solid transparent;
  margin-bottom: -2px;
  cursor: pointer;
  transition: all 0.15s;
  white-space: nowrap;
}

.tab-btn:hover {
  color: var(--blue);
}

/* Tab激活状态：蓝色下划线 */
.tab-btn.active {
  color: var(--blue);
  border-bottom-color: var(--blue);
  font-weight: 600;
}

/* Tab内容区 */
.tab-pane {
  padding: 16px;
}

.tab-pane.active {
  display: block;
}

/* 4表详情加载中提示 */
.detail-loading {
  padding: 30px 0;
  text-align: center;
  color: var(--muted);
  font-size: 13px;
}

/* ══════════════════════════════════════════════════
   包列表相关样式（保留原有功能）
   ══════════════════════════════════════════════════ */
.package-section {
  margin-top: 8px;
}

.package-section h4 {
  font-size: 13px;
  color: var(--blue);
  margin-bottom: 8px;
}

.package-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 13px;
}

.package-table th,
.package-table td {
  padding: 8px 10px;
  border: 1px solid var(--line);
  text-align: left;
}

.package-table th {
  background: #f1f5f9;
  font-weight: 600;
  font-size: 12px;
  color: #475569;
}

.package-table tr:hover td {
  background: #f8fafc;
}

.service-content {
  max-width: 300px;
  white-space: pre-wrap;
  word-break: break-all;
}

.no-packages {
  font-size: 13px;
  color: var(--muted);
  text-align: center;
  padding: 8px 0;
}

/* 包详情按钮 */
.ext-link {
  color: var(--blue);
  font-size: 12px;
  cursor: pointer;
  white-space: nowrap;
}

.ext-link:hover {
  text-decoration: underline;
}

/* 包ext_data展开行 */
.ext-row td {
  padding: 0 !important;
  border-bottom: 1px solid var(--blue-border);
}

.ext-content {
  padding: 10px 16px;
  background: #f0f4ff;
}

/* 项目扩展信息区 */
.ext-section {
  margin-top: 12px;
}

.ext-section h4 {
  font-size: 13px;
  color: var(--blue);
  margin-bottom: 8px;
}

@keyframes fadeUp {
  from { opacity: 0; transform: translateY(8px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>
