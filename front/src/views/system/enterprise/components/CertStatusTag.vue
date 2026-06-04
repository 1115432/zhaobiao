<template>
  <!-- 证书状态标签组件：根据到期日期自动计算并展示证书状态 -->
  <el-tag :type="statusType" size="small" effect="dark">
    {{ statusLabel }}
  </el-tag>
</template>

<script>
import { getCertStatus } from '../mock'

export default {
  name: 'CertStatusTag',
  props: {
    /** 证书到期日期，格式yyyy-MM-dd */
    expireDate: { type: String, required: true }
  },
  computed: {
    /** 计算证书状态信息 */
    statusInfo() {
      return getCertStatus(this.expireDate)
    },
    /** 状态标签类型 */
    statusType() {
      const map = { valid: 'success', expiring: 'warning', expired: 'danger' }
      return map[this.statusInfo.type] || 'info'
    },
    /** 状态标签文本 */
    statusLabel() {
      return this.statusInfo.label
    }
  }
}
</script>
