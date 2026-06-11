<template>

  <!-- 已挂载知识库状态条（对齐 HTML 原型 mount-bar） -->

  <div class="mount-bar">

    <span class="mount-label">📚 已挂载知识库：</span>

    <div class="mount-tags">

      <span v-for="name in mountedLibs" :key="name" class="mtag">{{ name }}</span>

      <span v-if="!mountedLibs.length" class="mount-empty">暂无挂载，请前往项目知识挂载</span>

    </div>

    <el-button type="text" class="mount-link" @click="goManage">管理挂载 →</el-button>

  </div>

</template>



<script>

import { listProjectKbMounts } from '@/api/ai-assistant'



/** localStorage 降级键名（后端挂载接口未就绪时使用） */

const KB_MOUNTED_STORAGE_KEY = 'kb_mounted_libs'



/**

 * 知识库挂载状态条组件

 * 优先调用 /project/mount/list，失败时降级 localStorage

 */

export default {

  name: 'KbMountBar',

  props: {

    /** 当前项目ID，用于查询挂载列表 */

    projectId: { type: String, default: '' }

  },

  data() {

    return {

      /** 当前已挂载的知识库名称列表 */

      mountedLibs: []

    }

  },

  watch: {

    projectId() {

      this.refreshMount()

    }

  },

  mounted() {

    this.refreshMount()

    window.addEventListener('storage', this.refreshMount)

    this.pollTimer = setInterval(this.refreshMount, 30000)

  },

  beforeDestroy() {

    window.removeEventListener('storage', this.refreshMount)

    if (this.pollTimer) clearInterval(this.pollTimer)

  },

  methods: {

    /**

     * 从 localStorage 读取降级挂载列表

     * @returns {string[]}

     */

    readLocalMounts() {

      try {

        const raw = localStorage.getItem(KB_MOUNTED_STORAGE_KEY)

        if (raw) {

          const list = JSON.parse(raw)

          if (Array.isArray(list)) return list

        }

      } catch (e) {

        /* 解析失败忽略 */

      }

      return []

    },

    /**

     * 刷新已挂载知识库列表

     */

    async refreshMount() {

      if (!this.projectId) {

        this.mountedLibs = this.readLocalMounts()

        this.$emit('mounted-change', this.mountedLibs.length)

        return

      }

      try {

        const res = await listProjectKbMounts(this.projectId)

        const rows = res.data || res.rows || []

        if (Array.isArray(rows) && rows.length) {

          this.mountedLibs = rows.map(item => item.kbName || item.name || item.knowledgeBaseName || String(item))

        } else {

          this.mountedLibs = this.readLocalMounts()

        }

        this.$emit('mounted-change', this.mountedLibs.length)

      } catch (e) {

        this.mountedLibs = this.readLocalMounts()

        this.$emit('mounted-change', this.mountedLibs.length)

      }

    },

    /**

     * 跳转至 RAG 知识库管理页

     */

    goManage() {

      this.$router.push('/knowledge/mount')

    }

  }

}

</script>



<style lang="scss" scoped>

.mount-bar {

  display: flex;

  align-items: center;

  gap: 10px;

  padding: 10px 20px;

  background: #f3eeff;

  border-bottom: 1px solid #e0d4f5;

  font-size: 12px;

  color: #5a3d8a;

  flex-shrink: 0;

}

.mount-label b { color: #8a5fc8; }

.mount-tags { display: flex; gap: 6px; flex-wrap: wrap; flex: 1; }

.mtag {

  background: #fff;

  border: 1px solid #d4c4f0;

  color: #8a5fc8;

  padding: 2px 10px;

  border-radius: 10px;

  font-size: 11px;

}

.mount-empty { color: #999; font-size: 11px; }

.mount-link {

  margin-left: auto;

  font-size: 12px;

  color: #4a7fc1;

  padding: 0;

}

</style>

