<template>
  <table class="ext-table">
    <tbody>
      <tr v-for="(val, key) in extData" :key="key">
        <td class="ext-label">{{ labelMap[key] || key }}</td>
        <td class="ext-value">{{ val || '-' }}</td>
      </tr>
    </tbody>
  </table>
</template>

<script setup>
/** ext_data字段中文映射 */
const labelMap = {
  project_number: '项目编号',
  procurement_method: '采购方式',
  small_enterprise_policy: '中小企业政策',
  response_time: '响应截止时间',
  evaluation_details: '评审细则',
  contact_info: '联系方式',
  qualification_requirements: '资格要求',
  deposit: '保证金',
  service_period: '服务期限',
  scoring_details: '评分细则',
  key_personnel: '关键人员',
  technical_requirements: '技术要求',
  response_requirement: '响应要求',
  other: '其他'
}

defineProps({
  extData: { type: Object, default: () => ({}) }
})
</script>

<style>
.ext-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 12px;
}

.ext-table td {
  padding: 5px 10px;
  border-bottom: 1px solid #e2e8f0;
  vertical-align: top;
}

.ext-table .ext-label {
  width: 120px;
  color: var(--muted);
  font-weight: 500;
  white-space: nowrap;
}

.ext-table .ext-value {
  color: #334155;
  word-break: break-all;
}
</style>
