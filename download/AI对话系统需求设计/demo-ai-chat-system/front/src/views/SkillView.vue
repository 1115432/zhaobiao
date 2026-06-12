<!--
  SkillView.vue - Skill管理页面
  表格展示Skill技能列表，支持新增/编辑/删除/启用禁用
  已对接后端API，移除mock数据
-->
<template>
  <div class="skill-layout">
    <!-- 顶部栏 -->
    <header class="topbar">
      <h2>⚡ Skill 技能管理</h2>
      <div class="topbar-actions">
        <button class="btn btn-primary-violet" @click="openAddModal">+ 新增 Skill</button>
      </div>
    </header>
    <!-- 内容区 -->
    <div class="content">
      <div class="filter-bar">
        <input class="search-input" type="text" placeholder="搜索 Skill..." v-model="filterText">
        <span class="filter-count">共 {{ filteredSkills.length }} 个 Skill</span>
      </div>
      <!-- Skill表格 -->
      <table class="skill-table">
        <thead>
          <tr>
            <th style="width:40px">#</th>
            <th>Skill 名称</th>
            <th>描述</th>
            <th>关联 MCP</th>
            <th>状态</th>
            <th style="width:140px">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="(s, i) in filteredSkills" :key="s.id">
            <td>{{ i + 1 }}</td>
            <td><span class="skill-name">{{ s.skillName }}</span></td>
            <td><span class="skill-desc" :title="s.description">{{ s.description }}</span></td>
            <td>
              <!-- 关联MCP名称 - 后端SkillVO.mcpName冗余字段 -->
              <span v-if="s.mcpName" class="skill-mcp-tag tag-linked">{{ s.mcpName }}</span>
              <span v-else class="skill-mcp-tag tag-independent">独立定义</span>
            </td>
            <td>
              <label class="toggle-switch">
                <input type="checkbox" :checked="s.enabled" @change="toggleEnabled(s)">
                <span class="toggle-slider"></span>
              </label>
              <span :class="['status-badge', s.enabled ? 'status-enabled' : 'status-disabled']">
                {{ s.enabled ? '✓ 启用' : '✗ 禁用' }}
              </span>
            </td>
            <td>
              <div class="action-btns">
                <button class="action-btn" @click="editSkill(s)" title="编辑">✏️</button>
                <button class="action-btn danger" @click="deleteSkill(s)" title="删除">🗑️</button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
    <!-- 编辑弹窗 -->
    <SkillEditModal v-if="showEditModal" :skill="editingSkill" @close="closeEditModal" @save="saveSkill" />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useToast } from '@/composables/useToast'
import { skillApi } from '@/api/chatApi'
import SkillEditModal from '@/components/skill/SkillEditModal.vue'

const { showToast } = useToast()

/* 技能列表 - 从后端加载 */
const skills = ref([])
/* 搜索关键词 */
const filterText = ref('')
/* 编辑弹窗控制 */
const showEditModal = ref(false)
const editingSkill = ref(null)

/**
 * 加载技能列表 - 从后端分页查询
 */
async function loadSkills() {
  try {
    const res = await skillApi.list({ pageNum: 1, pageSize: 100 })
    skills.value = (res.data.list || []).map(s => ({
      ...s,
      /* 后端enabled为Integer(0/1)，转为前端布尔值 */
      enabled: s.enabled === 1
    }))
  } catch (e) {
    console.error('加载Skill列表失败:', e)
  }
}

/* 过滤后的技能列表 - 按名称和描述搜索 */
const filteredSkills = computed(() => {
  const f = filterText.value.toLowerCase()
  return skills.value.filter(s => !f || s.skillName.toLowerCase().includes(f) || (s.description || '').toLowerCase().includes(f))
})

/**
 * 打开新增弹窗
 */
function openAddModal() { editingSkill.value = null; showEditModal.value = true }

/**
 * 编辑技能 - 打开弹窗并填充数据
 * @param {Object} s - 待编辑的技能对象
 */
function editSkill(s) { editingSkill.value = { ...s }; showEditModal.value = true }

/**
 * 关闭编辑弹窗
 */
function closeEditModal() { showEditModal.value = false; editingSkill.value = null }

/**
 * 保存技能 - 调用后端新增或更新接口
 * @param {Object} data - 表单数据（已对齐后端字段名）
 */
async function saveSkill(data) {
  try {
    if (editingSkill.value) {
      /* 更新已有技能 - PUT /api/skill/update/{id} */
      await skillApi.update(editingSkill.value.id, data)
      showToast('Skill 已更新')
    } else {
      /* 新增技能 - POST /api/skill/add */
      await skillApi.add(data)
      showToast('Skill 已新增')
    }
    /* 保存成功后刷新列表 */
    await loadSkills()
  } catch (e) {
    showToast('保存失败：' + e.message, 'err')
  }
  closeEditModal()
}

/**
 * 删除技能 - 需二次确认，调用后端删除接口
 * @param {Object} s - 待删除的技能
 */
async function deleteSkill(s) {
  if (!confirm('确定删除该 Skill 吗？')) return
  try {
    await skillApi.delete(s.id)
    showToast('Skill 已删除')
    await loadSkills()
  } catch (e) {
    showToast('删除失败：' + e.message, 'err')
  }
}

/**
 * 启用/禁用技能 - 调用后端切换接口
 * @param {Object} s - 目标技能
 */
async function toggleEnabled(s) {
  try {
    await skillApi.toggleEnabled(s.id)
    showToast(s.enabled ? '已禁用 ' + s.skillName : '已启用 ' + s.skillName)
    await loadSkills()
  } catch (e) {
    showToast('操作失败：' + e.message, 'err')
  }
}

/* 页面挂载时加载技能列表 */
onMounted(() => {
  loadSkills()
})
</script>

<style scoped>
.skill-layout { flex: 1; display: flex; flex-direction: column; min-height: 0; }
.topbar { padding: 14px 24px; border-bottom: 1px solid var(--line); background: var(--panel); display: flex; align-items: center; justify-content: space-between; }
.topbar h2 { font-size: 16px; display: flex; align-items: center; gap: 8px; }
.topbar-actions { display: flex; gap: 8px; }
.content { flex: 1; padding: 24px; overflow-y: auto; }
.filter-bar { display: flex; align-items: center; gap: 12px; margin-bottom: 20px; }
.filter-count { font-size: 12px; color: var(--muted); }
.skill-table { width: 100%; border-collapse: collapse; background: var(--panel); border-radius: 14px; overflow: hidden; box-shadow: 0 4px 16px rgba(15,23,42,.06); }
.skill-table th, .skill-table td { padding: 12px 16px; text-align: left; border-bottom: 1px solid var(--line); font-size: 13px; }
.skill-table th { background: #f8fafc; font-weight: 600; color: #475569; font-size: 12px; text-transform: uppercase; letter-spacing: .3px; }
.skill-table tr:hover td { background: #fafbfe; }
.skill-table tr:last-child td { border-bottom: none; }
.skill-name { font-weight: 600; color: var(--text); }
.skill-desc { color: var(--muted); font-size: 12px; max-width: 280px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.skill-mcp-tag { display: inline-block; padding: 2px 8px; border-radius: 6px; font-size: 11px; font-weight: 600; }
.tag-linked { background: var(--blue-light); color: var(--blue); }
.tag-independent { background: #f1f5f9; color: var(--muted); }
.status-badge { display: inline-flex; align-items: center; gap: 4px; padding: 3px 10px; border-radius: 8px; font-size: 12px; font-weight: 600; margin-left: 8px; }
.status-enabled { background: var(--green-light); color: var(--green); }
.status-disabled { background: #f1f5f9; color: var(--muted); }
</style>
