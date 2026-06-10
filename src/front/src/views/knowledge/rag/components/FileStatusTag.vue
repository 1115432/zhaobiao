<template>
  <!-- 文件解析/向量化状态标签 -->
  <el-tag :type="tagType" size="mini">{{ status }}</el-tag>
</template>

<script>
import { PARSE_STATUS_TAG, VECTOR_STATUS_TAG } from '@/constants/rag'

export default {
  name: 'FileStatusTag',
  props: {
    /** 状态文本 */
    status: { type: String, required: true },
    /** 状态类型：parse / vector */
    kind: {
      type: String,
      default: 'parse',
      validator: val => ['parse', 'vector'].includes(val)
    }
  },
  computed: {
    /** 根据状态类型返回 Tag 颜色 */
    tagType() {
      const map = this.kind === 'vector' ? VECTOR_STATUS_TAG : PARSE_STATUS_TAG
      return map[this.status] || 'info'
    }
  }
}
</script>
