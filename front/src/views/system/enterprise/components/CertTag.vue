<template>
  <!-- 证书/资格标签组件：展示执业资格证书、资质等级等标签 -->
  <el-tag
    :type="tagType"
    size="small"
    :effect="effect"
    :class="['cert-tag', customClass]"
  >
    {{ text }}
  </el-tag>
</template>

<script>
export default {
  name: 'CertTag',
  props: {
    /** 标签文本 */
    text: { type: String, required: true },
    /** 标签类型：primary/success/warning/danger/info */
    tagType: { type: String, default: '' },
    /** 标签效果：dark/light/plain */
    effect: { type: String, default: 'light' },
    /** 自定义CSS类名 */
    customClass: { type: String, default: '' }
  }
}
</script>

<style lang="scss" scoped>
.cert-tag {
  margin: 2px 3px 2px 0;
}
</style>
