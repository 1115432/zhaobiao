<template>
  <!-- 商务评分细则关联表（表4） -->
  <div class="tab-pane-content">
    <!-- 空状态提示 -->
    <div v-if="!scores || scores.length === 0" class="empty-tip">暂无商务评分细则数据</div>
    <!-- 评分细则列表表格 -->
    <table v-else class="result-table">
      <thead>
        <tr>
          <th>评分项</th>
          <th>所属包</th>
          <th>评分因素</th>
          <th>评分内容</th>
          <th>分值</th>
          <th>关联资质要求</th>
          <th>关联人员要求</th>
          <th>关联业绩要求</th>
          <th>来源章节</th>
          <th>来源页码</th>
          <th>原文片段</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="s in scores" :key="s.scoreNo">
          <!-- 评分项编号 -->
          <td class="col-no">{{ s.scoreNo }}</td>
          <!-- 所属包（最多20字，超出省略+tooltip） -->
          <td class="col-pkg" :title="s.packageName || '—'">{{ s.packageName || '—' }}</td>
          <!-- 评分因素 -->
          <td class="col-no">{{ s.scoreFactor }}</td>
          <!-- 评分内容描述 -->
          <td>{{ s.scoreContent }}</td>
          <!-- 分値（加粗显示） -->
          <td class="col-no text-center"><strong>{{ s.scoreValue }}</strong> 分</td>
          <!-- 关联资质要求编号，处理null值 -->
          <td>
            <template v-if="s.relBizNo">
              <span v-for="id in splitRef(s.relBizNo)" :key="id" class="ref-num">{{ id }}</span>
            </template>
            <template v-else>—</template>
          </td>
          <!-- 关联人员要求编号，处理null值 -->
          <td>
            <template v-if="s.relPersonNo">
              <span v-for="id in splitRef(s.relPersonNo)" :key="id" class="ref-num">{{ id }}</span>
            </template>
            <template v-else>—</template>
          </td>
          <!-- 关联业绩要求编号，处理null值 -->
          <td>
            <template v-if="s.relPerfNo">
              <span v-for="id in splitRef(s.relPerfNo)" :key="id" class="ref-num">{{ id }}</span>
            </template>
            <template v-else>—</template>
          </td>
          <!-- 来源章节 -->
          <td class="col-no">{{ s.sourceChapter }}</td>
          <!-- 来源页码 -->
          <td class="col-no">{{ s.sourcePage }}</td>
          <!-- 原文片段引用 -->
          <td><div class="origin-text">{{ s.originText }}</div></td>
        </tr>
      </tbody>
    </table>
  </div>
</template>

<script setup>
/**
 * ScoreTab组件
 * 商务评分细则关联表（表4）
 * 展示评分项、评分因素、分值，以及与表3的关联编号
 * 每条标注来源溯源信息
 */

/** 组件属性定义 */
defineProps({
  /** 评分细则数组，字段名与后端API一致（scoreNo/scoreFactor/scoreValue等） */
  scores: { type: Array, default: () => [] }
})

/**
 * 拆分关联编号字符串为数组
 * 将逗号分隔的编号字符串拆分为数组，用于渲染多个ref-num标签
 * @param {string} refStr - 逗号分隔的编号字符串（如"B001,B002"）
 * @returns {string[]} 编号数组
 */
function splitRef(refStr) {
  if (!refStr || refStr === '—') return []
  return refStr.split(',').map(s => s.trim())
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

/* 居中对齐 */
.text-center {
  text-align: center;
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
