<template>
  <!-- 投标文件生成 - 中间内容编辑区 -->
  <div class="content-area">
    <div class="ca-header">
      <div>
        <span class="ca-title">{{ title }}</span>
        <span class="ca-meta">{{ meta }}</span>
      </div>
      <div class="ca-toolbar">
        <el-button v-if="!aiGenerated" type="warning" size="mini" @click="$emit('ai-gen')">AI生成本节</el-button>
        <el-button size="mini" @click="$emit('edit')">手动编辑</el-button>
      </div>
    </div>
    <div class="ca-body">
      <div v-if="content" class="doc-section" v-html="content" />
      <empty-state
        v-else
        icon="el-icon-edit-outline"
        description="本节内容待完善"
        action-text="AI生成初稿"
        action-type="warning"
        @action="$emit('ai-gen')"
      />
    </div>
    <div class="bottom-bar">
      <span class="bb-info">版本 v1.0 · 最后编辑 2026-05-26</span>
      <div class="bb-btns">
        <!-- BUG修复：增加返回上一步按钮，支持从编辑完善环节返回AI生成步骤 -->
        <el-button size="small" @click="$emit('go-back')">返回上一步</el-button>
        <el-button type="warning" size="small" @click="$emit('go-check')">提交智能检查</el-button>
        <el-button type="primary" size="small" @click="$emit('save')">保存草稿</el-button>
      </div>
    </div>
  </div>
</template>

<script>
import EmptyState from './EmptyState'

/**
 * 投标文件生成 - 中间内容编辑面板
 */
export default {
  name: 'GenerateContentPane',
  components: { EmptyState },
  props: {
    title: { type: String, default: '' },
    meta: { type: String, default: '' },
    content: { type: String, default: '' },
    aiGenerated: { type: Boolean, default: false }
  }
}
</script>

<style lang="scss" scoped>
.content-area { flex: 1; display: flex; flex-direction: column; overflow: hidden; }
.ca-header {
  padding: 11px 20px; background: #fff; border-bottom: 1px solid #e8edf5;
  display: flex; align-items: center; justify-content: space-between; flex-shrink: 0;
}
.ca-title { font-size: 14px; font-weight: 700; color: #1c3a6e; }
.ca-meta { font-size: 12px; color: #aaa; margin-left: 10px; }
.ca-toolbar { display: flex; gap: 6px; }
.ca-body { flex: 1; overflow-y: auto; padding: 16px 20px; }
.doc-section { background: #fff; border: 1px solid #e0e6f0; border-radius: 3px; overflow: hidden; }
.bottom-bar {
  background: #fff; border-top: 1px solid #e0e6f0; padding: 11px 20px;
  display: flex; align-items: center; justify-content: space-between; flex-shrink: 0;
}
.bb-info { font-size: 12px; color: #888; }
.bb-btns { display: flex; gap: 8px; }
</style>
