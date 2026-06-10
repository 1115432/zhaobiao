<template>
  <!-- 投标文件生成 - 左侧文档大纲 -->
  <div class="outline-panel">
    <div class="op-header">
      <div>文档大纲</div>
      <div class="op-sub">共 {{ sections.length }} 章节</div>
    </div>
    <div class="outline-list">
      <div
        v-for="sec in sections"
        :key="sec.key"
        class="ol-item"
        :class="{ active: activeSection === sec.key }"
        @click="$emit('select', sec.key)"
      >
        {{ sec.title }}
        <span v-if="sec.aiGenerated" class="ai-gen-badge">AI已生成</span>
        <span v-else class="pending-badge">待完善</span>
      </div>
    </div>
  </div>
</template>

<script>
/**
 * 投标文件生成 - 文档大纲面板
 */
export default {
  name: 'GenerateOutlinePanel',
  props: {
    sections: { type: Array, default: () => [] },
    activeSection: { type: String, default: '' }
  }
}
</script>

<style lang="scss" scoped>
.outline-panel {
  width: 230px; flex-shrink: 0; background: #fff;
  border-right: 1px solid #dce3ef; display: flex; flex-direction: column; overflow: hidden;
}
.op-header { padding: 11px 14px; border-bottom: 1px solid #e8edf5; font-size: 13px; font-weight: 700; color: #1c3a6e; flex-shrink: 0; }
.op-sub { font-size: 11px; color: #aaa; font-weight: normal; margin-top: 2px; }
.outline-list { flex: 1; overflow-y: auto; }
.ol-item {
  padding: 8px 14px; cursor: pointer; border-left: 3px solid transparent;
  font-size: 12px; color: #555; transition: background 0.12s; line-height: 1.4;
  &:hover { background: #f7f9fc; color: #1c3a6e; }
  &.active { background: #eaf0fc; color: #1c3a6e; font-weight: 700; border-left-color: #e07b3a; }
}
.ai-gen-badge { display: inline-block; background: #e8f6ee; color: #27a65a; font-size: 10px; padding: 1px 5px; border-radius: 2px; margin-left: 4px; font-weight: normal; }
.pending-badge { display: inline-block; background: #fff4e6; color: #e07b3a; font-size: 10px; padding: 1px 5px; border-radius: 2px; margin-left: 4px; font-weight: normal; }
</style>
