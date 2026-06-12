<!--
  McpCard.vue - MCP服务器卡片组件
  展示单个MCP服务器信息、状态、JSON预览、操作按钮
  字段名已对齐后端McpVO：mcpName/description/command/sseUrl/envVars/connType/enabled/online
-->
<template>
  <div :class="['mcp-card', { disabled: !server.enabled }]">
    <!-- 卡片头部：图标+名称+状态+操作按钮 -->
    <div class="mcp-card-header">
      <div class="mcp-card-title">
        <div :class="['mcp-card-icon', server.online ? 'online' : 'offline']">
          {{ server.connType === 'stdio' ? '⌨️' : '🌐' }}
        </div>
        <div>
          <div class="mcp-card-name">{{ server.mcpName }}</div>
          <span :class="['mcp-card-status', server.online ? 'status-online' : 'status-offline']">
            <span class="status-dot"></span>
            {{ server.online ? '在线' : '离线' }}
          </span>
        </div>
      </div>
      <div class="mcp-card-actions">
        <button class="card-action-btn" @click="$emit('viewJson', server)" title="查看JSON">📄</button>
        <button class="card-action-btn" @click="$emit('edit', server)" title="编辑">✏️</button>
        <button class="card-action-btn danger" @click="$emit('delete', server)" title="删除">🗑️</button>
      </div>
    </div>
    <!-- 卡片内容：描述+元信息 -->
    <div class="mcp-card-body">
      <div class="mcp-card-desc">{{ server.description }}</div>
      <div class="mcp-card-meta">
        <span class="meta-item"><span class="label">连接:</span>{{ server.connType === 'stdio' ? 'Stdio' : 'SSE' }}</span>
        <span v-if="server.connType === 'stdio'" class="meta-item">
          <span class="label">命令:</span>{{ (server.command || '').substring(0, 30) }}{{ (server.command || '').length > 30 ? '...' : '' }}
        </span>
        <span v-else class="meta-item"><span class="label">地址:</span>{{ server.sseUrl }}</span>
        <span class="meta-item"><span class="label">变量:</span>{{ envKeyCount }} 个</span>
      </div>
    </div>
    <!-- 卡片底部：JSON预览+启用开关 -->
    <div class="mcp-card-footer">
      <div class="mcp-json-preview" @click="$emit('viewJson', server)">{{ jsonPreview }}...</div>
      <label class="toggle-switch">
        <input type="checkbox" :checked="server.enabled" @change="$emit('toggle', server)">
        <span class="toggle-slider"></span>
      </label>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  /** MCP服务器数据对象 - 字段与后端McpVO一致 */
  server: { type: Object, required: true }
})

defineEmits(['viewJson', 'edit', 'delete', 'toggle'])

/**
 * 解析envVars JSON获取环境变量数量
 * 后端envVars为JSON字符串，需解析后取key数量
 */
const envKeyCount = computed(() => {
  try {
    const env = JSON.parse(props.server.envVars || '{}')
    return Object.keys(env).length
  } catch {
    return 0
  }
})

/**
 * JSON预览文本 - 截取前120字符
 * 使用后端字段名构建预览JSON
 */
const jsonPreview = computed(() => {
  const json = JSON.stringify({
    mcpName: props.server.mcpName,
    connType: props.server.connType,
    ...(props.server.connType === 'stdio' ? { command: props.server.command } : { sseUrl: props.server.sseUrl }),
    envVars: props.server.envVars,
    description: props.server.description
  }, null, 2)
  return json.substring(0, 120)
})
</script>

<style scoped>
.mcp-card { background: var(--panel); border: 1px solid var(--line); border-radius: 16px; padding: 20px; transition: all .2s; position: relative; }
.mcp-card:hover { box-shadow: 0 8px 24px rgba(15,23,42,.08); border-color: #c7d2e0; }
.mcp-card.disabled { opacity: .55; }
.mcp-card-header { display: flex; align-items: flex-start; justify-content: space-between; margin-bottom: 12px; }
.mcp-card-title { display: flex; align-items: center; gap: 10px; }
.mcp-card-icon { width: 40px; height: 40px; border-radius: 10px; display: flex; align-items: center; justify-content: center; font-size: 18px; flex-shrink: 0; }
.mcp-card-icon.online { background: var(--green-light); color: var(--green); }
.mcp-card-icon.offline { background: #f1f5f9; color: var(--muted); }
.mcp-card-name { font-size: 15px; font-weight: 600; }
.mcp-card-status { display: inline-flex; align-items: center; gap: 4px; padding: 2px 8px; border-radius: 6px; font-size: 11px; font-weight: 600; margin-top: 2px; }
.status-online { background: var(--green-light); color: var(--green); }
.status-offline { background: #f1f5f9; color: var(--muted); }
.status-dot { width: 6px; height: 6px; border-radius: 50%; display: inline-block; }
.status-online .status-dot { background: var(--green); }
.status-offline .status-dot { background: var(--muted); }
.mcp-card-actions { display: flex; gap: 4px; }
.card-action-btn { width: 30px; height: 30px; border-radius: 8px; display: flex; align-items: center; justify-content: center; font-size: 14px; background: transparent; color: var(--muted); transition: all .15s; }
.card-action-btn:hover { background: #f1f5f9; color: var(--text); }
.card-action-btn.danger:hover { background: #fef2f2; color: var(--danger); }
.mcp-card-body { margin-bottom: 12px; }
.mcp-card-desc { font-size: 13px; color: var(--muted); margin-bottom: 10px; line-height: 1.5; }
.mcp-card-meta { display: flex; flex-wrap: wrap; gap: 8px; font-size: 12px; }
.meta-item { display: flex; align-items: center; gap: 4px; color: var(--muted); padding: 3px 8px; background: #f8fafc; border-radius: 6px; }
.meta-item .label { font-weight: 600; color: #475569; }
.mcp-card-footer { padding-top: 12px; border-top: 1px solid var(--line); display: flex; align-items: center; justify-content: space-between; }
.mcp-json-preview { margin-top: 0; padding: 10px 12px; background: #1e293b; color: #e2e8f0; border-radius: 8px; font-size: 11px; font-family: Consolas, monospace; line-height: 1.5; max-height: 80px; overflow-y: auto; cursor: pointer; flex: 1; margin-right: 12px; }
.mcp-json-preview:hover { background: #334155; }
</style>
