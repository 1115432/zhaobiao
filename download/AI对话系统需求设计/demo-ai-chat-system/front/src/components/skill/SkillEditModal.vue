<!--
  SkillEditModal.vue - Skill编辑弹窗
  新增/编辑Skill技能配置
  字段名已对齐后端DTO：skillName/description/mcpId/skillContent
-->
<template>
  <div class="modal-mask" @click.self="$emit('close')">
    <div class="modal">
      <div class="modal-header">
        <h3>{{ isEdit ? '✏️ 编辑 Skill' : '⚡ 新增 Skill' }}</h3>
        <button class="btn btn-secondary" @click="$emit('close')">×</button>
      </div>
      <div class="modal-body">
        <!-- 技能名称 - 对应后端skillName -->
        <div class="form-group">
          <label>Skill 名称 *</label>
          <input v-model="form.skillName" type="text" placeholder="例如：web_search">
        </div>
        <!-- 描述 - 对应后端description -->
        <div class="form-group">
          <label>描述</label>
          <input v-model="form.description" type="text" placeholder="简要描述该技能的功能">
        </div>
        <div class="form-row">
          <!-- 关联MCP服务器 - 对应后端mcpId -->
          <div class="form-group">
            <label>关联 MCP 服务器</label>
            <select v-model="form.mcpId">
              <option value="">— 无关联（独立定义）—</option>
              <option v-for="s in mcpServers" :key="s.id" :value="s.id">{{ s.mcpName }}</option>
            </select>
          </div>
        </div>
        <!-- 技能内容 - 对应后端skillContent -->
        <div class="form-group">
          <label>Skill 内容 / 定义</label>
          <textarea v-model="form.skillContent" placeholder="定义该技能的触发条件、执行逻辑、输入输出格式等"></textarea>
          <div class="form-hint">可使用自然语言或结构化格式定义技能内容</div>
        </div>
      </div>
      <div class="modal-footer">
        <button class="btn btn-secondary" @click="$emit('close')">取消</button>
        <button class="btn btn-primary-violet" @click="onSave">保存</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, computed, watch, ref, onMounted } from 'vue'
import { useToast } from '@/composables/useToast'
import { mcpApi } from '@/api/chatApi'

const props = defineProps({
  /** 编辑时的Skill数据，null表示新增 */
  skill: { type: Object, default: null }
})

const emit = defineEmits(['close', 'save'])
const { showToast } = useToast()

/* MCP服务器列表 - 从后端加载，供关联选择 */
const mcpServers = ref([])
/* 是否为编辑模式 */
const isEdit = computed(() => !!props.skill)

/* 表单数据 - 字段名与后端SkillCreateDTO/SkillUpdateDTO一致 */
const form = reactive({ skillName: '', description: '', mcpId: '', skillContent: '' })

/**
 * 加载MCP服务器列表 - 供关联选择下拉
 */
async function loadMcpServers() {
  try {
    const res = await mcpApi.list({ pageNum: 1, pageSize: 100 })
    mcpServers.value = res.data.list || []
  } catch (e) {
    console.error('加载MCP列表失败:', e)
  }
}

/**
 * 监听skill变化，填充表单
 * 将后端SkillVO字段映射到表单
 */
watch(() => props.skill, (val) => {
  if (val) {
    form.skillName = val.skillName || ''
    form.description = val.description || ''
    form.mcpId = val.mcpId || ''
    form.skillContent = val.skillContent || ''
  } else {
    /* 新增模式重置表单 */
    form.skillName = ''; form.description = ''; form.mcpId = ''; form.skillContent = ''
  }
}, { immediate: true })

/**
 * 保存配置 - 校验表单并通知父组件
 * emit的data字段名与后端DTO完全一致
 */
function onSave() {
  if (!form.skillName.trim()) { showToast('请填写 Skill 名称', 'warn'); return }
  emit('save', {
    skillName: form.skillName.trim(),
    description: form.description.trim(),
    mcpId: form.mcpId || null,
    skillContent: form.skillContent.trim()
  })
}

/* 弹窗挂载时加载MCP列表 */
onMounted(() => {
  loadMcpServers()
})
</script>
