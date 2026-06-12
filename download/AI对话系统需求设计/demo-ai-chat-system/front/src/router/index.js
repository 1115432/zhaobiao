/**
 * 路由配置 - 定义5个页面的路由映射
 * 对话页面为默认首页，其余为管理页面
 */
import { createRouter, createWebHistory } from 'vue-router'

/* 路由定义 */
const routes = [
  {
    path: '/',
    redirect: '/chat'
  },
  {
    path: '/chat',
    name: 'Chat',
    component: () => import('@/views/ChatView.vue'),
    meta: { title: '多模型对话', icon: '💬' }
  },
  {
    path: '/mcp',
    name: 'Mcp',
    component: () => import('@/views/McpView.vue'),
    meta: { title: 'MCP管理', icon: '🔌' }
  },
  {
    path: '/skill',
    name: 'Skill',
    component: () => import('@/views/SkillView.vue'),
    meta: { title: 'Skill管理', icon: '⚡' }
  },
  {
    path: '/rule',
    name: 'Rule',
    component: () => import('@/views/RuleView.vue'),
    meta: { title: 'Rule管理', icon: '📋' }
  },
  {
    path: '/chat-manage',
    name: 'ChatManage',
    component: () => import('@/views/ChatManageView.vue'),
    meta: { title: '对话管理', icon: '📂' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
