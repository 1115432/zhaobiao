<template>
  <!-- 版本列表项组件 -->
  <div class="ver-item" :class="itemClass" @click="$emit('select', version)">
    <!-- 版本顶部信息 -->
    <div class="ver-top">
      <!-- 版本号（BidDocVersion字段：versionNo） -->
      <span class="ver-num">V{{ version.versionNo }}</span>
      <!-- 版本标签（BidDocVersion字段：versionLabel） -->
      <span v-if="version.versionLabel" class="ver-badge badge-label">{{ version.versionLabel }}</span>
      <div v-if="showCheck" class="ver-check">
        <el-checkbox v-model="checked" @change="onCheckChange" @click.native.stop />
      </div>
    </div>
    <!-- 版本详情 -->
    <!-- 操作人和时间（BidDocVersion字段：operatorName/createTime） -->
    <div class="ver-info">{{ version.operatorName }} | {{ version.createTime }}</div>
    <div v-if="version.remark" class="ver-remark">{{ version.remark }}</div>
    <!-- 选中时显示操作按钮 -->
    <!-- 选中时显示操作按钮（最新版本不可回滚） -->
    <div v-if="selected" class="ver-actions">
      <el-button type="warning" size="mini" @click.stop="$emit('rollback', version)">回滚</el-button>
      <el-button type="primary" size="mini" @click.stop="$emit('add-label', version)">标签</el-button>
    </div>
  </div>
</template>

<script>
/**
 * 版本列表项组件
 * 展示版本号、标签、操作人、备注，支持选中/勾选
 */
export default {
  name: 'VersionItem',
  props: {
    /** 版本数据对象 */
    version: { type: Object, required: true },
    /** 是否选中 */
    selected: { type: Boolean, default: false },
    /** 是否显示勾选框（对比模式） */
    showCheck: { type: Boolean, default: false },
    /** 是否已勾选 */
    isChecked: { type: Boolean, default: false }
  },
  data() {
    return { checked: this.isChecked }
  },
  computed: {
    /** 项样式类 */
    itemClass() {
      return {
        selected: this.selected,
        current: this.version.labelType === 'current',
        compared: this.checked
      }
    }
  },
  watch: {
    isChecked(val) { this.checked = val }
  },
  methods: {
    /** 勾选变更事件 */
    onCheckChange(val) { this.$emit('check-change', this.version.id, val) }
  }
}
</script>

<style lang="scss" scoped>
.ver-item {
  padding: 10px 14px 10px 12px; border-left: 3px solid transparent;
  cursor: pointer; transition: all 0.12s; position: relative; margin-bottom: 2px;
}
.ver-item:hover { background: #f5fdff; }
.ver-item.selected { background: #eef9fd; border-left-color: #25aac4; }
.ver-item.current { border-left-color: #3aad6e; }
.ver-item.compared { background: #fff8e6; border-left-color: #c4a825; }
.ver-top { display: flex; align-items: center; gap: 6px; margin-bottom: 4px; }
.ver-num { font-size: 13px; font-weight: bold; color: #1c3a6e; }
.ver-badge { font-size: 10px; padding: 1px 6px; border-radius: 2px; }
.badge-current { background: #e8f8ef; color: #3aad6e; }
.badge-approval { background: #e8f3ff; color: #4a7fc1; }
.badge-label { background: #fff8e6; color: #c4a825; }
.ver-check { position: absolute; top: 10px; right: 12px; }
.ver-info { font-size: 11px; color: #888; line-height: 1.6; }
.ver-remark { font-size: 11px; color: #555; margin-top: 3px; font-style: italic; }
.ver-actions { display: flex; gap: 6px; margin-top: 6px; }
</style>
