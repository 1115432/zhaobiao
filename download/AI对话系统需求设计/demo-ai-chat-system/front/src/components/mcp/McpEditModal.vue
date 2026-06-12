<!--
  McpEditModal.vue - MCP服务器编辑弹窗
  新增/编辑MCP服务器配置
  字段名已对齐后端DTO：mcpName/description/command/sseUrl/envVars/connType
-->
<template>
  <div class="modal-mask" @click.self="$emit('close')">
    <div class="modal">
      <div class="modal-header">
        <h3>{{ isEdit ? '✏️ 编辑 MCP 服务器' : '🔌 新增 MCP 服务器' }}</h3>
        <button class="btn btn-secondary" @click="$emit('close')">×</button>
      </div>
      <div class="modal-body">
        <!-- 服务器名称 - 对应后端mcpName -->
        <div class="form-group">
          <label>服务器名称 *</label>
          <input v-model="form.mcpName" type="text" placeholder="例如：chrome-devtools">
        </div>
        <!-- 描述 - 对应后端description -->
        <div class="form-group">
          <label>描述</label>
          <input v-model="form.description" type="text" placeholder="简要描述该服务器的功能">
        </div>
        <div class="form-row">
          <!-- 连接方式 - 对应后端connType -->
          <div class="form-group">
            <label>连接方式</label>
            <select v-model="form.connType">
              <option value="stdio">Stdio</option>
              <option value="sse">SSE</option>
            </select>
          </div>
        </div>
        <!-- Stdio模式显示启动命令 - 对应后端command -->
        <div v-show="form.connType === 'stdio'" class="form-group">
          <label>启动命令</label>
          <input v-model="form.command" type="text" placeholder="例如：npx @anthropic-ai/chrome-devtools-mcp">
        </div>
        <!-- SSE模式显示地址 - 对应后端sseUrl -->
        <div v-show="form.connType === 'sse'" class="form-group">
          <label>SSE 地址</label>
          <input v-model="form.sseUrl" type="text" placeholder="例如：http://localhost:4000/sse">
        </div>
        <!-- 环境变量 - 对应后端envVars（JSON字符串） -->
        <div class="form-group">
          <label>环境变量 (JSON)</label>
          <textarea v-model="form.envVars" placeholder='{"KEY": "value"}'></textarea>
          <div class="form-hint">环境变量以JSON格式填写</div>
        </div>
      </div>
      <div class="modal-footer">
        <button class="btn btn-secondary" @click="$emit('close')">取消</button>
        <button class="btn btn-primary-blue" @click="onSave">保存</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, computed, watch } from 'vue'
import { useToast } from '@/composables/useToast'

const props = defineProps({
  /** 编辑时的服务器数据，null表示新增 */
  server: { type: Object, default: null }
})

const emit = defineEmits(['close', 'save'])
const { showToast } = useToast()

/* 是否为编辑模式 */
const isEdit = computed(() => !!props.server)

/* 表单数据 - 字段名与后端McpCreateDTO/McpUpdateDTO一致 */
const form = reactive({
  mcpName: '',
  description: '',
  connType: 'stdio',
  command: '',
  sseUrl: '',
  envVars: '{}'
})

/**
 * 监听server变化，填充表单
 * 将后端VO字段映射到表单
 */
watch(() => props.server, (val) => {
  if (val) {
    form.mcpName = val.mcpName || ''
    form.description = val.description || ''
    form.connType = val.connType || 'stdio'
    form.command = val.command || ''
    form.sseUrl = val.sseUrl || ''
    /* 后端envVars已是JSON字符串，直接使用；若为对象则序列化 */
    form.envVars = typeof val.envVars === 'string' ? val.envVars : JSON.stringify(val.envVars || {}, null, 2)
  } else {
    /* 新增模式重置表单 */
    form.mcpName = ''; form.description = ''; form.connType = 'stdio'; form.command = ''; form.sseUrl = ''; form.envVars = '{}'
  }
}, { immediate: true })

/**
 * 保存配置 - 校验表单并通知父组件
 * emit的data字段名与后端DTO完全一致
 */
function onSave() {
  /* 校验必填项 */
  if (!form.mcpName.trim()) { showToast('请填写服务器名称', 'warn'); return }
  /* 校验环境变量JSON格式 */
  try { JSON.parse(form.envVars || '{}') } catch { showToast('环境变量JSON格式错误', 'err'); return }
  /* 校验stdio方式必填command */
  if (form.connType === 'stdio' && !form.command.trim()) { showToast('Stdio方式需填写启动命令', 'warn'); return }
  /* 校验sse方式必填sseUrl */
  if (form.connType === 'sse' && !form.sseUrl.trim()) { showToast('SSE方式需填写地址', 'warn'); return }

  /* 提交数据 - 字段名与后端DTO对齐 */
  emit('save', {
    mcpName: form.mcpName.trim(),
    description: form.description.trim(),
    connType: form.connType,
    command: form.command.trim(),
    sseUrl: form.sseUrl.trim(),
    envVars: form.envVars
  })
}
</script>
