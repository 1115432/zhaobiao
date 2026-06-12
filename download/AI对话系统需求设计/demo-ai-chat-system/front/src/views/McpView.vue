<!--
  McpView.vue - MCP管理页面
  卡片式展示MCP服务器列表，支持新增/编辑/删除/启用禁用/查看JSON/重新加载
  已对接后端API，移除mock数据
-->
<template>
  <div class="mcp-layout">
    <!-- 顶部栏 -->
    <header class="topbar">
      <h2>🔌 MCP 服务器管理</h2>
      <div class="topbar-actions">
        <button class="btn btn-primary-blue" @click="openAddModal">+ 新增服务器</button>
        <button class="btn btn-secondary" @click="reloadAll">🔄 重新加载全部</button>
      </div>
    </header>
    <!-- 内容区 -->
    <div class="content">
      <!-- 搜索栏 -->
      <div class="filter-bar">
        <input class="search-input" type="text" placeholder="搜索服务器名称..." v-model="filterText">
        <span class="filter-count">共 {{ filteredServers.length }} 个服务器</span>
      </div>
      <!-- 服务器卡片网格 -->
      <div class="mcp-grid">
        <McpCard
          v-for="s in filteredServers"
          :key="s.id"
          :server="s"
          @view-json="viewJson"
          @edit="editMcp"
          @delete="deleteMcp"
          @toggle="toggleEnabled"
        />
      </div>
    </div>
    <!-- 编辑弹窗 -->
    <McpEditModal v-if="showEditModal" :server="editingServer" @close="closeEditModal" @save="saveMcp" />
    <!-- JSON预览弹窗 -->
    <div v-if="showJsonModal" class="modal-mask" @click.self="showJsonModal = false">
      <div class="modal" style="width:600px">
        <div class="modal-header">
          <h3>📄 JSON 配置预览</h3>
          <button class="btn btn-secondary" @click="showJsonModal = false">×</button>
        </div>
        <div class="modal-body">
          <pre class="json-content">{{ jsonContent }}</pre>
        </div>
        <div class="modal-footer">
          <button class="btn btn-secondary" @click="copyJson">复制到剪贴板</button>
          <button class="btn btn-primary-blue" @click="showJsonModal = false">关闭</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useToast } from '@/composables/useToast'
import { mcpApi } from '@/api/chatApi'
import McpCard from '@/components/mcp/McpCard.vue'
import McpEditModal from '@/components/mcp/McpEditModal.vue'

const { showToast } = useToast()

/* 服务器列表数据 - 从后端加载 */
const servers = ref([])
/* 搜索关键词 */
const filterText = ref('')
/* 编辑弹窗控制 */
const showEditModal = ref(false)
const editingServer = ref(null)
/* JSON预览弹窗控制 */
const showJsonModal = ref(false)
const jsonContent = ref('')

/**
 * 加载MCP服务器列表 - 从后端分页查询
 */
async function loadServers() {
  try {
    const res = await mcpApi.list({ pageNum: 1, pageSize: 100 })
    servers.value = (res.data.list || []).map(s => ({
      ...s,
      /* 后端enabled/online为Integer(0/1)，转为前端布尔值 */
      enabled: s.enabled === 1,
      online: s.online === 1
    }))
  } catch (e) {
    console.error('加载MCP列表失败:', e)
  }
}

/* 过滤后的服务器列表 - 按名称和描述搜索 */
const filteredServers = computed(() => {
  const f = filterText.value.toLowerCase()
  return servers.value.filter(s => !f || s.mcpName.toLowerCase().includes(f) || (s.description || '').toLowerCase().includes(f))
})

/**
 * 打开新增弹窗
 */
function openAddModal() {
  editingServer.value = null
  showEditModal.value = true
}

/**
 * 编辑MCP服务器 - 打开弹窗并填充数据
 * @param {Object} server - 待编辑的服务器对象
 */
function editMcp(server) {
  editingServer.value = { ...server }
  showEditModal.value = true
}

/**
 * 关闭编辑弹窗
 */
function closeEditModal() {
  showEditModal.value = false
  editingServer.value = null
}

/**
 * 保存MCP服务器配置 - 调用后端新增或更新接口
 * @param {Object} data - 表单数据（已对齐后端字段名）
 */
async function saveMcp(data) {
  try {
    if (editingServer.value) {
      /* 更新已有服务器 - PUT /api/mcp/update/{id} */
      await mcpApi.update(editingServer.value.id, data)
      showToast('服务器配置已更新')
    } else {
      /* 新增服务器 - POST /api/mcp/add */
      await mcpApi.add(data)
      showToast('服务器已新增')
    }
    /* 保存成功后刷新列表 */
    await loadServers()
  } catch (e) {
    showToast('保存失败：' + e.message, 'err')
  }
  closeEditModal()
}

/**
 * 删除MCP服务器 - 需二次确认，调用后端删除接口
 * @param {Object} server - 待删除的服务器
 */
async function deleteMcp(server) {
  if (!confirm('确定删除该 MCP 服务器配置吗？')) return
  try {
    await mcpApi.delete(server.id)
    showToast('服务器已删除')
    await loadServers()
  } catch (e) {
    showToast('删除失败：' + e.message, 'err')
  }
}

/**
 * 启用/禁用MCP服务器 - 调用后端切换接口
 * @param {Object} server - 目标服务器
 */
async function toggleEnabled(server) {
  try {
    await mcpApi.toggleEnabled(server.id)
    showToast(server.enabled ? '已禁用 ' + server.mcpName : '已启用 ' + server.mcpName)
    await loadServers()
  } catch (e) {
    showToast('操作失败：' + e.message, 'err')
  }
}

/**
 * 查看JSON配置 - 调用后端接口获取
 * @param {Object} server - 目标服务器
 */
async function viewJson(server) {
  try {
    const res = await mcpApi.viewJson(server.id)
    jsonContent.value = res.data || ''
    showJsonModal.value = true
  } catch (e) {
    showToast('获取JSON失败：' + e.message, 'err')
  }
}

/**
 * 复制JSON到剪贴板
 */
function copyJson() {
  navigator.clipboard.writeText(jsonContent.value).then(() => showToast('JSON 已复制到剪贴板')).catch(() => showToast('复制失败，请手动复制', 'err'))
}

/**
 * 重新加载全部MCP服务器 - 调用后端接口检测连通性
 */
async function reloadAll() {
  showToast('正在重新加载所有 MCP 服务器...', 'warn')
  try {
    const res = await mcpApi.reloadAll()
    /* 根据返回的状态更新服务器在线状态 */
    const statusList = res.data || []
    statusList.forEach(st => {
      const s = servers.value.find(x => x.id === st.id)
      if (s) s.online = st.online === 1
    })
    showToast('MCP 服务器已重新加载')
  } catch (e) {
    showToast('重新加载失败：' + e.message, 'err')
  }
}

/* 页面挂载时加载服务器列表 */
onMounted(() => {
  loadServers()
})
</script>

<style scoped>
.mcp-layout { flex: 1; display: flex; flex-direction: column; min-height: 0; }
.topbar { padding: 14px 24px; border-bottom: 1px solid var(--line); background: var(--panel); display: flex; align-items: center; justify-content: space-between; }
.topbar h2 { font-size: 16px; display: flex; align-items: center; gap: 8px; }
.topbar-actions { display: flex; gap: 8px; }
.content { flex: 1; padding: 24px; overflow-y: auto; }
.filter-bar { display: flex; align-items: center; gap: 12px; margin-bottom: 20px; }
.filter-count { font-size: 12px; color: var(--muted); }
.mcp-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(380px, 1fr)); gap: 16px; }
.json-content { background: #1e293b; color: #e2e8f0; padding: 16px; border-radius: 10px; font-size: 12px; font-family: Consolas, monospace; line-height: 1.6; white-space: pre-wrap; max-height: 400px; overflow-y: auto; }
</style>
