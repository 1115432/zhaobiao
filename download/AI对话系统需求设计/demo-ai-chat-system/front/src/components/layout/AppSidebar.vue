<!--
  AppSidebar.vue - 左侧导航侧边栏
  包含系统标题、导航菜单、底部用户信息
-->
<template>
  <aside class="sidebar">
    <!-- 系统标题 -->
    <div class="sidebar-header">
      <h1><span class="logo">AI</span> AI 对话系统</h1>
    </div>
    <!-- 导航菜单 -->
    <nav class="sidebar-nav">
      <div
        v-for="item in navItems"
        :key="item.path"
        :class="['nav-item', { active: currentRoute === item.path }]"
        @click="navigate(item.path)"
      >
        <span class="icon">{{ item.icon }}</span>
        {{ item.label }}
      </div>
    </nav>
    <!-- 底部信息 -->
    <div class="sidebar-footer">👤 用户 &nbsp;|&nbsp; v1.0</div>
  </aside>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'

const router = useRouter()
const route = useRoute()

/* 导航菜单项配置 */
const navItems = [
  { path: '/chat', icon: '💬', label: '对话' },
  { path: '/mcp', icon: '🔌', label: 'MCP 管理' },
  { path: '/skill', icon: '⚡', label: 'Skill 管理' },
  { path: '/rule', icon: '📋', label: 'Rule 管理' },
  { path: '/chat-manage', icon: '\uD83D\uDCC2', label: '对话管理' }
]

/* 当前路由路径 */
const currentRoute = computed(() => route.path)

/**
 * 导航跳转
 * @param {string} path - 目标路由路径
 */
function navigate(path) {
  router.push(path)
}
</script>

<style scoped>
.sidebar { width: var(--sidebar-w); background: #1e293b; color: #e2e8f0; display: flex; flex-direction: column; flex-shrink: 0; }
.sidebar-header { padding: 18px 16px 14px; border-bottom: 1px solid #334155; display: flex; align-items: center; gap: 8px; }
.sidebar-header h1 { font-size: 16px; font-weight: 700; color: #fff; display: flex; align-items: center; gap: 8px; }
.sidebar-header .logo { width: 28px; height: 28px; background: var(--blue); border-radius: 8px; display: flex; align-items: center; justify-content: center; font-size: 14px; color: #fff; }
.sidebar-nav { padding: 8px 0; border-bottom: 1px solid #334155; }
.nav-item { padding: 10px 16px; display: flex; align-items: center; gap: 10px; font-size: 13px; cursor: pointer; transition: background .15s; color: #94a3b8; }
.nav-item:hover { background: #334155; color: #e2e8f0; }
.nav-item.active { background: #334155; color: #fff; font-weight: 600; }
.nav-item .icon { font-size: 16px; width: 20px; text-align: center; }
.sidebar-footer { padding: 12px 16px; border-top: 1px solid #334155; font-size: 12px; color: #64748b; margin-top: auto; }
</style>
