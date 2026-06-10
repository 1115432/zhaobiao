<template>
  <!-- 语义检索结果抽屉：展示 RAG 向量匹配片段 -->
  <el-drawer
    :visible.sync="drawerVisible"
    title="语义检索结果"
    direction="rtl"
    size="400px"
    :append-to-body="true"
    @close="handleClose"
  >
    <div v-if="!results.length" class="empty-tip">暂无检索结果，请调整关键词后重试</div>
    <div v-for="(item, index) in results" :key="index" class="sr-item">
      <div class="sr-title">{{ item.title }}</div>
      <div class="sr-snippet">{{ item.snippet }}</div>
      <div class="sr-meta">
        <span>来源：{{ item.file }}</span>
        <span class="sr-score">相关度 {{ item.score }}%</span>
      </div>
    </div>
  </el-drawer>
</template>

<script>
export default {
  name: 'RagSearchDrawer',
  props: {
    /** 抽屉是否可见 */
    visible: { type: Boolean, default: false },
    /** 检索结果列表 */
    results: { type: Array, default: () => [] }
  },
  computed: {
    /** 双向绑定 visible */
    drawerVisible: {
      get() { return this.visible },
      set(val) { this.$emit('update:visible', val) }
    }
  },
  methods: {
    /** 关闭抽屉时通知父组件 */
    handleClose() {
      this.$emit('update:visible', false)
    }
  }
}
</script>

<style lang="scss" scoped>
.empty-tip {
  text-align: center;
  color: #aaa;
  font-size: 13px;
  padding: 40px 0;
}

.sr-item {
  border: 1px solid #e8edf5;
  border-radius: 4px;
  padding: 10px 12px;
  margin-bottom: 10px;
}

.sr-title {
  font-size: 13px;
  font-weight: bold;
  color: #1c3a6e;
  margin-bottom: 4px;
}

.sr-snippet {
  font-size: 12px;
  color: #555;
  line-height: 1.6;
  margin-bottom: 6px;
}

.sr-meta {
  font-size: 11px;
  color: #888;
  display: flex;
  justify-content: space-between;
}

.sr-score {
  color: #8a5fc8;
  font-weight: bold;
}
</style>
