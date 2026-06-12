<template>
  <!-- 实质性条款汇总表（表2） -->
  <div class="tab-pane-content">
    <!-- 空状态提示 -->
    <div v-if="!clauses || clauses.length === 0" class="empty-tip">暂无实质性条款数据</div>
    <!-- 条款列表表格 -->
    <table v-else class="result-table">
      <thead>
        <tr>
          <th>编号</th>
          <th>所属包</th>
          <th>条款类型</th>
          <th>条款内容</th>
          <th>响应要求</th>
          <th>来源章节</th>
          <th>来源页码</th>
          <th>原文片段</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="c in clauses" :key="c.clauseNo">
          <!-- 条款编号 -->
          <td class="col-no">{{ c.clauseNo }}</td>
          <!-- 所属包（最多20字，超出省略+tooltip） -->
          <td class="col-pkg" :title="c.packageName || '—'">{{ c.packageName || '—' }}</td>
          <!-- 条款类型标签（颜色区分），API直接返回中文类型值 -->
          <td>
            <span class="tag" :class="tagClass(c.clauseType)">{{ c.clauseType }}</span>
          </td>
          <!-- 条款内容 -->
          <td>{{ c.clauseContent }}</td>
          <!-- 响应要求 -->
          <td>{{ c.requireContent }}</td>
          <!-- 来源章节 -->
          <td class="col-no">{{ c.sourceChapter }}</td>
          <!-- 来源页码 -->
          <td class="col-no">{{ c.sourcePage }}</td>
          <!-- 原文片段引用 -->
          <td><div class="origin-text">{{ c.originText }}</div></td>
        </tr>
      </tbody>
    </table>
  </div>
</template>

<script setup>
/**
 * ClauseTab组件
 * 实质性条款汇总表（表2）
 * 展示否决性/硬性约束/实质性响应条款，每条标注来源和原文
 */

import { CLAUSE_TYPE_TAG_MAP } from '../data/bidMockData.js'

/** 组件属性定义 */
defineProps({
  /** 实质性条款数组，字段名与后端API一致（clauseNo/clauseType/clauseContent等） */
  clauses: { type: Array, default: () => [] }
})

/**
 * 获取条款类型对应标签CSS类名
 * @param {string} clauseType - 条款类型（API中文值：否决性/硬性约束/实质性响应）
 * @returns {string} CSS类名
 */
function tagClass(clauseType) {
  return CLAUSE_TYPE_TAG_MAP[clauseType] || ''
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

/* 条款类型标签通用样式 */
.tag {
  display: inline-block;
  padding: 1px 7px;
  border-radius: 4px;
  font-size: 11px;
  font-weight: 600;
  white-space: nowrap;
}

/* 否决性条款标签：红色 */
.tag-deny {
  background: #fef2f2;
  color: var(--danger);
  border: 1px solid #fecaca;
}

/* 硬性约束标签：橙色 */
.tag-hard {
  background: var(--amber-light);
  color: var(--amber);
  border: 1px solid var(--amber-border);
}

/* 实质性响应标签：蓝色 */
.tag-must {
  background: var(--blue-light);
  color: var(--blue);
  border: 1px solid var(--blue-border);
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
