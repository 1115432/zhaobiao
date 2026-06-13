<template>
  <!-- 招标基础关键信息表（表1） -->
  <div class="tab-pane-content">
    <!-- 空状态提示 -->
    <div v-if="!info" class="empty-tip">暂无基础信息数据</div>
    <!-- 基础信息键值对表格 -->
    <table v-else class="info-table">
      <tbody>
        <!-- 项目名称（带来源标注） -->
        <tr>
          <td class="lbl">项目名称</td>
          <td class="val">
            {{ info.projectName || '未提及' }}
            <span v-if="info.sourceProjectName" class="source-tag">来源：{{ info.sourceProjectName }}</span>
          </td>
        </tr>
        <!-- 采购人 -->
        <tr>
          <td class="lbl">采购人</td>
          <td class="val">
            {{ info.purchaser || '未提及' }}
            <span v-if="info.sourcePurchaser" class="source-tag">来源：{{ info.sourcePurchaser }}</span>
          </td>
        </tr>
        <!-- 采购代理机构 -->
        <tr>
          <td class="lbl">采购代理机构</td>
          <td class="val">
            {{ info.agent || '未提及' }}
            <span v-if="info.sourceAgent" class="source-tag">来源：{{ info.sourceAgent }}</span>
          </td>
        </tr>
        <!-- 报名时间 -->
        <tr>
          <td class="lbl">报名时间</td>
          <td class="val">
            {{ info.signupTime || '未提及' }}
            <span v-if="info.sourceSignupTime" class="source-tag">来源：{{ info.sourceSignupTime }}</span>
          </td>
        </tr>
        <!-- 开标时间 -->
        <tr>
          <td class="lbl">开标时间</td>
          <td class="val">
            {{ info.openTime || '未提及' }}
            <span v-if="info.sourceOpenTime" class="source-tag">来源：{{ info.sourceOpenTime }}</span>
          </td>
        </tr>
        <!-- 预算金额（带来源标注） -->
        <tr>
          <td class="lbl">预算金额</td>
          <td class="val">
            {{ info.budget || '未提及' }}
            <span v-if="info.sourceBudget" class="source-tag">来源：{{ info.sourceBudget }}</span>
          </td>
        </tr>
        <!-- 合同期限 -->
        <tr>
          <td class="lbl">合同期限</td>
          <td class="val">
            {{ info.period || '未提及' }}
            <span v-if="info.sourcePeriod" class="source-tag">来源：{{ info.sourcePeriod }}</span>
          </td>
        </tr>
        <!-- 付款方式（带来源标注） -->
        <tr>
          <td class="lbl">付款方式</td>
          <td class="val">
            {{ info.payMethod || '未提及' }}
            <span v-if="info.sourcePayMethod" class="source-tag">来源：{{ info.sourcePayMethod }}</span>
          </td>
        </tr>
        <!-- 项目概况 -->
        <tr>
          <td class="lbl">项目概况</td>
          <td class="val">
            {{ info.projectScope || '未提及' }}
            <span v-if="info.sourceProjectScope" class="source-tag">来源：{{ info.sourceProjectScope }}</span>
          </td>
        </tr>
      </tbody>
    </table>
  </div>
</template>

<script setup>
/**
 * BasicInfoTab组件
 * 招标基础关键信息表（表1）
 * 以键值对表格展示项目基础信息，每项标注来源章节和页码
 */

/** 组件属性定义 */
defineProps({
  /** 基础信息对象，含项目名称、采购人、预算等字段及sources来源标注 */
  info: { type: Object, default: () => null }
})
</script>

<style scoped>
/* Tab内容区容器 */
.tab-pane-content {
  padding: 4px 0;
}

/* 基础信息键值对表格 */
.info-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 13px;
}

/* 表格单元格 */
.info-table td {
  padding: 8px 12px;
  border-bottom: 1px solid #f1f5f9;
  vertical-align: top;
}

/* 标签列：固定宽度、灰色字 */
.info-table .lbl {
  width: 130px;
  color: var(--muted);
  font-weight: 500;
  white-space: nowrap;
}

/* 值列：深色字 */
.info-table .val {
  color: #334155;
}

/* 来源标注标签 */
.source-tag {
  display: block;
  width: fit-content;
  padding: 1px 6px;
  background: #f0f4ff;
  border: 1px solid var(--blue-border);
  border-radius: 4px;
  font-size: 11px;
  color: var(--blue);
  margin-top: 2px;
}

/* 空状态提示 */
.empty-tip {
  text-align: center;
  padding: 30px 0;
  color: var(--muted);
  font-size: 13px;
}
</style>
