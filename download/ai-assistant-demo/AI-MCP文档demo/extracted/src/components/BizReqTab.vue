<template>
  <!-- 商务资质&人员&业绩要求表（表3） -->
  <div class="tab-pane-content">
    <!-- 空状态提示 -->
    <div v-if="!requirements || requirements.length === 0" class="empty-tip">暂无商务资质要求数据</div>
    <!-- 商务要求列表表格 -->
    <table v-else class="result-table">
      <thead>
        <tr>
          <th>编号</th>
          <th>所属包</th>
          <th>要求类别</th>
          <th>具体要求</th>
          <th>资质等级</th>
          <th>关联评分项</th>
          <th>来源章节</th>
          <th>来源页码</th>
          <th>原文片段</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="b in requirements" :key="b.reqNo">
          <!-- 要求编号 -->
          <td class="col-no">{{ b.reqNo }}</td>
          <!-- 所属包（最多20字，超出省略+tooltip） -->
          <td class="col-pkg" :title="b.packageName || '—'">{{ b.packageName || '—' }}</td>
          <!-- 要求类别标签（颜色区分），API直接返回中文类别值 -->
          <td>
            <span class="tag" :class="tagClass(b.reqCategory)">{{ b.reqCategory }}</span>
          </td>
          <!-- 具体要求内容 -->
          <td>{{ b.reqContent }}</td>
          <!-- 资质等级 -->
          <td class="col-no">{{ b.levelDesc }}</td>
          <!-- 关联评分项编号 -->
          <td class="col-no">
            <template v-if="b.relScoreNo">
              <span class="ref-num">{{ b.relScoreNo }}</span>
            </template>
            <template v-else>—</template>
          </td>
          <!-- 来源章节 -->
          <td class="col-no">{{ b.sourceChapter }}</td>
          <!-- 来源页码 -->
          <td class="col-no">{{ b.sourcePage }}</td>
          <!-- 原文片段引用 -->
          <td><div class="origin-text">{{ b.originText }}</div></td>
        </tr>
      </tbody>
    </table>
  </div>
</template>

<script setup>
/**
 * BizReqTab组件
 * 商务资质&人员&业绩要求表（表3）
 * 展示企业资质、人员资质、业绩、财务、商务限制要求
 * 每条标注关联评分项编号和来源溯源
 */

import { BIZ_CAT_TAG_MAP } from '../data/bidMockData.js'

/** 组件属性定义 */
defineProps({
  /** 商务要求数组，字段名与后端API一致（reqNo/reqCategory/reqContent等） */
  requirements: { type: Array, default: () => [] }
})

/**
 * 获取要求类别对应标签CSS类名
 * @param {string} reqCategory - 要求类别（API中文值：企业资质/人员资质/业绩/财务/商务限制）
 * @returns {string} CSS类名
 */
function tagClass(reqCategory) {
  return BIZ_CAT_TAG_MAP[reqCategory] || ''
}
</script>

<style scoped>
/* Tab内容区容器 */
.tab-pane-content {
  padding: 4px 0;
}

/* 通用解析结果表格 */
.result-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 12px;
}

/* 表头样式 */
.result-table th {
  background: #f1f5f9;
  padding: 8px 10px;
  border: 1px solid var(--line);
  font-weight: 600;
  color: #475569;
  white-space: nowrap;
  text-align: left;
}

/* 数据单元格 */
.result-table td {
  padding: 7px 10px;
  border: 1px solid var(--line);
  vertical-align: top;
  color: #334155;
  line-height: 1.5;
}

/* 行悬浮高亮 */
.result-table tr:hover td {
  background: #f8fafc;
}

/* 编号列：不换行 */
.col-no {
  white-space: nowrap;
}

/* 所属包列 */
.col-pkg {
  max-width: 150px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-size: 11px;
  color: #7c3aed;
  background: #f5f3ff;
  font-weight: 600;
}

/* 类别标签通用样式 */
.tag {
  display: inline-block;
  padding: 1px 7px;
  border-radius: 4px;
  font-size: 11px;
  font-weight: 600;
  white-space: nowrap;
}

/* 企业资质标签：紫色 */
.tag-ent {
  background: #f3e8ff;
  color: #7c3aed;
  border: 1px solid #ddd6fe;
}

/* 人员资质标签：绿色 */
.tag-per {
  background: var(--green-light);
  color: var(--green);
  border: 1px solid var(--green-border);
}

/* 业绩要求标签：橙色 */
.tag-perf {
  background: #fff7ed;
  color: #c2410c;
  border: 1px solid #fed7aa;
}

/* 财务要求标签：深绿 */
.tag-fin {
  background: #f0fdf4;
  color: #15803d;
  border: 1px solid #bbf7d0;
}

/* 商务限制标签：灰色 */
.tag-biz {
  background: #f8fafc;
  color: #64748b;
  border: 1px solid var(--line);
}

/* 关联编号标签 */
.ref-num {
  display: inline-block;
  padding: 0 5px;
  background: #f0f4ff;
  border: 1px solid var(--blue-border);
  border-radius: 3px;
  font-size: 11px;
  color: var(--blue);
  margin: 1px 2px;
}

/* 原文片段引用样式 */
.origin-text {
  font-size: 11px;
  color: var(--muted);
  background: #f8fafc;
  border-left: 2px solid var(--blue-border);
  padding: 3px 8px;
  margin-top: 3px;
  border-radius: 0 4px 4px 0;
}

/* 空状态提示 */
.empty-tip {
  text-align: center;
  padding: 30px 0;
  color: var(--muted);
  font-size: 13px;
}
</style>
