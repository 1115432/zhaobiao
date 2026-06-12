<!--
  RuleView.vue - Rule管理页面
  卡片式展示Rule规则列表，支持新增/编辑/删除/启用禁用/优先级排序
  已对接后端API，移除mock数据
  字段名已对齐后端VO：ruleName/ruleContent/priority/priorityOrder/enabled
-->
<template>
  <div class="rule-layout">
    <!-- 顶部栏 -->
    <header class="topbar">
      <h2>📋 Rule 规则管理</h2>
      <div class="topbar-actions">
        <button class="btn btn-primary-amber" @click="openAddModal">+ 新增 Rule</button>
      </div>
    </header>
    <!-- 内容区 -->
    <div class="content">
      <div class="filter-bar">
        <input class="search-input" type="text" placeholder="搜索 Rule..." v-model="filterText">
        <span class="filter-count">共 {{ filteredRules.length }} 条规则</span>
      </div>
      <!-- 规则卡片列表 -->
      <div class="rule-list">
        <div v-for="r in filteredRules" :key="r.id" :class="['rule-card', { disabled: !r.enabled }]">
          <!-- 优先级序号 - 对应后端priorityOrder -->
          <div :class="['rule-priority', r.priority]">{{ r.priorityOrder }}</div>
          <!-- 规则内容 -->
          <div class="rule-body">
            <!-- 规则名称 - 对应后端ruleName -->
            <div class="rule-name">{{ r.ruleName }}</div>
            <!-- 规则内容 - 对应后端ruleContent -->
            <div class="rule-content">{{ r.ruleContent }}</div>
            <div class="rule-meta">
              <!-- 优先级标签 - 对应后端priority -->
              <span :class="['tag', 'tag-' + r.priority]">优先级：{{ priorityLabel(r.priority) }}</span>
              <span :class="['tag', r.enabled ? 'tag-enabled' : 'tag-disabled']">{{ r.enabled ? '启用' : '禁用' }}</span>
            </div>
          </div>
          <!-- 操作按钮 -->
          <div class="rule-actions">
            <!-- 优先级上移/下移 - 调用后端moveUp/moveDown接口 -->
            <button class="rule-action-btn" @click="moveUp(r)" title="上移优先级">⬆️</button>
            <button class="rule-action-btn" @click="moveDown(r)" title="下移优先级">⬇️</button>
            <button class="rule-action-btn" @click="editRule(r)" title="编辑">✏️</button>
            <button class="rule-action-btn danger" @click="deleteRule(r)" title="删除">🗑️</button>
            <label class="toggle-switch" style="margin-top:4px">
              <input type="checkbox" :checked="r.enabled" @change="toggleEnabled(r)">
              <span class="toggle-slider"></span>
            </label>
          </div>
        </div>
      </div>
    </div>
    <!-- 编辑弹窗 -->
    <RuleEditModal v-if="showEditModal" :rule="editingRule" @close="closeEditModal" @save="saveRule" />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useToast } from '@/composables/useToast'
import { ruleApi } from '@/api/chatApi'
import RuleEditModal from '@/components/rule/RuleEditModal.vue'

const { showToast } = useToast()

/* 规则列表 - 从后端加载 */
const rules = ref([])
/* 搜索关键词 */
const filterText = ref('')
/* 编辑弹窗控制 */
const showEditModal = ref(false)
const editingRule = ref(null)

/**
 * 加载规则列表 - 从后端分页查询
 */
async function loadRules() {
  try {
    const res = await ruleApi.list({ pageNum: 1, pageSize: 100 })
    rules.value = (res.data.list || []).map(r => ({
      ...r,
      /* 后端enabled为Integer(0/1)，转为前端布尔值 */
      enabled: r.enabled === 1
    }))
  } catch (e) {
    console.error('加载Rule列表失败:', e)
  }
}

/* 过滤后的规则列表 - 按名称和内容搜索，按优先级排序 */
const filteredRules = computed(() => {
  const f = filterText.value
  const priorityOrder = { high: 0, medium: 1, low: 2 }
  const filtered = rules.value.filter(r => !f || r.ruleName.toLowerCase().includes(f.toLowerCase()) || r.ruleContent.toLowerCase().includes(f.toLowerCase()))
  return filtered.sort((a, b) => priorityOrder[a.priority] - priorityOrder[b.priority] || a.priorityOrder - b.priorityOrder)
})

/**
 * 优先级标签映射
 * @param {string} p - 优先级标识(high/medium/low)
 * @returns {string} 中文标签
 */
function priorityLabel(p) { return { high: '高', medium: '中', low: '低' }[p] || '中' }

/** 打开新增弹窗 */
function openAddModal() { editingRule.value = null; showEditModal.value = true }

/**
 * 编辑规则 - 打开弹窗并填充数据
 * @param {Object} r - 待编辑的规则对象
 */
function editRule(r) { editingRule.value = { ...r }; showEditModal.value = true }

/** 关闭编辑弹窗 */
function closeEditModal() { showEditModal.value = false; editingRule.value = null }

/**
 * 保存规则 - 调用后端新增或更新接口
 * @param {Object} data - 表单数据（已对齐后端字段名）
 */
async function saveRule(data) {
  try {
    if (editingRule.value) {
      /* 更新已有规则 - PUT /api/rule/update/{id} */
      await ruleApi.update(editingRule.value.id, data)
      showToast('Rule 已更新')
    } else {
      /* 新增规则 - POST /api/rule/add */
      await ruleApi.add(data)
      showToast('Rule 已新增')
    }
    /* 保存成功后刷新列表 */
    await loadRules()
  } catch (e) {
    showToast('保存失败：' + e.message, 'err')
  }
  closeEditModal()
}

/**
 * 删除规则 - 需二次确认，调用后端删除接口
 * @param {Object} r - 待删除的规则
 */
async function deleteRule(r) {
  if (!confirm('确定删除该 Rule 吗？')) return
  try {
    await ruleApi.delete(r.id)
    showToast('Rule 已删除')
    await loadRules()
  } catch (e) {
    showToast('删除失败：' + e.message, 'err')
  }
}

/**
 * 启用/禁用规则 - 调用后端切换接口
 * @param {Object} r - 目标规则
 */
async function toggleEnabled(r) {
  try {
    await ruleApi.toggleEnabled(r.id)
    showToast(r.enabled ? '已禁用 ' + r.ruleName : '已启用 ' + r.ruleName)
    await loadRules()
  } catch (e) {
    showToast('操作失败：' + e.message, 'err')
  }
}

/**
 * 规则优先级上移 - 调用后端moveUp接口
 * @param {Object} r - 目标规则
 */
async function moveUp(r) {
  try {
    await ruleApi.moveUp(r.id)
    showToast('优先级已调整')
    await loadRules()
  } catch (e) {
    showToast('上移失败：' + e.message, 'err')
  }
}

/**
 * 规则优先级下移 - 调用后端moveDown接口
 * @param {Object} r - 目标规则
 */
async function moveDown(r) {
  try {
    await ruleApi.moveDown(r.id)
    showToast('优先级已调整')
    await loadRules()
  } catch (e) {
    showToast('下移失败：' + e.message, 'err')
  }
}

/* 页面挂载时加载规则列表 */
onMounted(() => {
  loadRules()
})
</script>

<style scoped>
.rule-layout { flex: 1; display: flex; flex-direction: column; min-height: 0; }
.topbar { padding: 14px 24px; border-bottom: 1px solid var(--line); background: var(--panel); display: flex; align-items: center; justify-content: space-between; }
.topbar h2 { font-size: 16px; display: flex; align-items: center; gap: 8px; }
.topbar-actions { display: flex; gap: 8px; }
.content { flex: 1; padding: 24px; overflow-y: auto; }
.filter-bar { display: flex; align-items: center; gap: 12px; margin-bottom: 20px; }
.filter-count { font-size: 12px; color: var(--muted); }
.rule-list { display: flex; flex-direction: column; gap: 10px; }
.rule-card { background: var(--panel); border: 1px solid var(--line); border-radius: 14px; padding: 16px 20px; display: flex; align-items: flex-start; gap: 14px; transition: all .2s; }
.rule-card:hover { box-shadow: 0 4px 16px rgba(15,23,42,.06); border-color: #d1a76a; }
.rule-card.disabled { opacity: .55; }
.rule-priority { width: 36px; height: 36px; border-radius: 10px; display: flex; align-items: center; justify-content: center; font-weight: 700; font-size: 14px; flex-shrink: 0; }
.rule-priority.high { background: #fef2f2; color: var(--danger); border: 1px solid #fecaca; }
.rule-priority.medium { background: var(--amber-light); color: var(--amber); border: 1px solid var(--amber-border); }
.rule-priority.low { background: #f1f5f9; color: var(--muted); border: 1px solid #e2e8f0; }
.rule-body { flex: 1; min-width: 0; }
.rule-name { font-size: 14px; font-weight: 600; margin-bottom: 4px; }
.rule-content { font-size: 13px; color: var(--muted); line-height: 1.5; margin-bottom: 8px; white-space: pre-wrap; max-height: 60px; overflow: hidden; }
.rule-meta { display: flex; align-items: center; gap: 10px; font-size: 12px; }
.rule-meta .tag { display: inline-block; padding: 2px 8px; border-radius: 6px; font-size: 11px; font-weight: 600; }
.rule-actions { display: flex; flex-direction: column; gap: 4px; flex-shrink: 0; }
.rule-action-btn { width: 28px; height: 28px; border-radius: 6px; display: flex; align-items: center; justify-content: center; font-size: 13px; background: transparent; color: var(--muted); transition: all .15s; }
.rule-action-btn:hover { background: #f1f5f9; color: var(--text); }
.rule-action-btn.danger:hover { background: #fef2f2; color: var(--danger); }
</style>
