<template>
  <!-- 知识库属性标签：全局/项目/个人（对齐售前原型 badge 配色） -->
  <el-tag :type="tagType" :class="customClass" size="mini">{{ attr }}</el-tag>
</template>

<script>
import { KB_ATTR_TAG } from '@/constants/rag'

export default {
  name: 'KbAttrTag',
  props: {
    /** 知识库属性：全局 / 项目 / 个人 */
    attr: { type: String, required: true }
  },
  computed: {
    /** 根据属性返回 Element Tag 类型 */
    tagType() {
      return KB_ATTR_TAG[this.attr] || 'info'
    },
    /** 项目属性使用紫色自定义样式 */
    customClass() {
      return this.attr === '项目' ? 'attr-project' : ''
    }
  }
}
</script>

<style lang="scss" scoped>
::v-deep .attr-project {
  background: #f3eeff;
  border-color: #e8daff;
  color: #8a5fc8;
}
</style>
