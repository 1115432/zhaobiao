<template>
  <!-- 知识库与成本管理主入口：左侧菜单 + 右侧内容 -->
  <div class="knowledge-index">
    <!-- 左侧子菜单 -->
    <div class="side-menu">
      <div
        v-for="menu in menuList"
        :key="menu.key"
        class="side-menu-item"
        :class="{ active: activeMenu === menu.key }"
        @click="switchMenu(menu.key)"
      >
        <i :class="menu.icon" />
        <span>{{ menu.label }}</span>
      </div>
    </div>

    <!-- 右侧内容区 -->
    <div class="main-content">
      <router-view />
    </div>
  </div>
</template>

<script>
export default {
  name: 'KnowledgeIndex',
  data() {
    return {
      /** 当前激活的菜单 */
      activeMenu: 'knowledge',
      /** 菜单列表（对齐售前原型五项菜单） */
      menuList: [
        { key: 'rag', label: 'RAG知识库', icon: 'el-icon-coin' },
        { key: 'knowledge', label: '知识子库', icon: 'el-icon-reading' },
        { key: 'template', label: '模板库', icon: 'el-icon-document-copy' },
        { key: 'cost', label: '成本分析', icon: 'el-icon-data-analysis' },
        { key: 'mount', label: '项目知识挂载', icon: 'el-icon-link' }
      ]
    }
  },
  watch: {
    /** 监听路由变化同步菜单高亮 */
    $route: {
      immediate: true,
      handler(route) {
        if (route.path.includes('/knowledge/rag')) this.activeMenu = 'rag'
        else if (route.path.includes('/knowledge/template')) this.activeMenu = 'template'
        else if (route.path.includes('/knowledge/cost')) this.activeMenu = 'cost'
        else if (route.path.includes('/knowledge/mount')) this.activeMenu = 'mount'
        else this.activeMenu = 'knowledge'
      }
    }
  },
  methods: {
    /** 切换菜单并跳转路由 */
    switchMenu(key) {
      this.activeMenu = key
      this.$router.push(`/knowledge/${key}`)
    }
  }
}
</script>

<style lang="scss" scoped>
.knowledge-index {
  display: flex;
  height: 100%;
  background: #f5f6f8;
}

/* 左侧子菜单 */
.side-menu {
  width: 180px;
  background: #fff;
  border-right: 1px solid #e0e6f0;
  padding: 12px 0;
  flex-shrink: 0;
}

.side-menu-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  cursor: pointer;
  font-size: 13px;
  color: #666;
  transition: all 0.15s;

  i { font-size: 16px; }

  &:hover { color: #1c3a6e; background: #f0f4ff; }
  &.active { color: #1c3a6e; font-weight: bold; background: #e8f0fc; border-right: 3px solid #1c3a6e; }
}

/* 右侧内容区 */
.main-content {
  flex: 1;
  overflow: auto;
  padding: 0;
}
</style>
