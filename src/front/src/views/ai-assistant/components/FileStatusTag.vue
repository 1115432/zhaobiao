<template>
  <!-- 文件解析状态标签组件 -->
  <el-tag :type="tagType" size="mini" effect="dark">{{ label }}</el-tag>
</template>

<script>
/**
 * 文件状态标签组件
 * 根据状态值显示不同颜色的标签
 */
export default {
  name: 'FileStatusTag',
  props: {
    /** 状态值：ok-已完成, ing-解析中, wait-待解析, fail-失败 */
    status: { type: String, default: 'wait' }
  },
  computed: {
    /** 标签类型映射 */
    tagType() {
      const map = { ok: 'success', ing: 'warning', wait: 'info', fail: 'danger' }
      return map[this.status] || 'info'
    },
    /** 标签文本映射 */
    label() {
      const map = { ok: '已完成', ing: '解析中', wait: '待解析', fail: '失败' }
      return map[this.status] || '未知'
    }
  }
}
</script>
