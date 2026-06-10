<template>
  <!-- 解析结果顶部信息卡片组 -->
  <div class="info-cards">
    <div v-for="item in cardItems" :key="item.label" class="icard">
      <div class="icard-label">{{ item.label }}</div>
      <div class="icard-val" :class="{ warn: item.warn }">{{ item.value }}</div>
    </div>
  </div>
</template>

<script>
/**
 * 解析结果信息卡片组件
 * 展示项目名称、编号、预算等结构化摘要
 */
export default {
  name: 'ParseInfoCards',
  props: {
    /** 解析结果对象 */
    parseResult: { type: Object, required: true }
  },
  computed: {
    /**
     * 将解析结果映射为卡片展示项
     * @returns {Array<{label: string, value: string, warn?: boolean}>}
     */
    cardItems() {
      const r = this.parseResult
      return [
        { label: '项目名称', value: r.projectName || '—' },
        { label: '招标编号', value: r.bidNo || '—' },
        { label: '预算金额', value: r.budget || '—', warn: true },
        { label: '截止日期', value: r.deadline || '—' },
        { label: '工期要求', value: r.duration || '—' },
        { label: '评标方法', value: r.evaluation || '—' }
      ]
    }
  }
}
</script>

<style lang="scss" scoped>
.info-cards {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-bottom: 16px;
}
.icard {
  background: #f7f9fc;
  border: 1px solid #e0e6f0;
  border-radius: 3px;
  padding: 8px 14px;
  min-width: 130px;
}
.icard-label { font-size: 11px; color: #888; margin-bottom: 3px; }
.icard-val { font-size: 13px; color: #1c3a6e; font-weight: 600; }
.icard-val.warn { color: #e07b3a; }
</style>
