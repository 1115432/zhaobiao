<template>
  <!-- 业务信息提取入库确认弹窗 -->
  <div v-if="visible" class="modal-mask" @click.self="$emit('close')">
    <div class="modal">
      <!-- 弹窗头部 -->
      <div class="modal-header">
        <h3>📊 业务信息提取 — 即将写入数据库</h3>
        <button class="btn btn-secondary" @click="$emit('close')">×</button>
      </div>
      <!-- 弹窗主体：业务信息结构说明 -->
      <div class="modal-body">
        <p class="modal-hint">
          系统将通过AI分析当前对话内容，提取投标业务信息并写入数据库表 <code>bid_project</code> 和 <code>bid_package</code>：
        </p>
        <div class="struct-section">
          <h4>项目信息（bid_project）</h4>
          <table class="db-table">
            <thead>
              <tr>
                <th>字段</th>
                <th>说明</th>
              </tr>
            </thead>
            <tbody>
              <tr><td>项目名称</td><td>投标项目全称</td></tr>
              <tr><td>采购预算</td><td>项目总预算金额</td></tr>
              <tr><td>采购单位</td><td>采购方名称</td></tr>
              <tr><td>采购代理机构</td><td>代理机构名称</td></tr>
              <tr><td>磋商截止时间</td><td>投标截止日期</td></tr>
              <tr><td>磋商保证金</td><td>保证金金额</td></tr>
              <tr><td>供应商资格要求</td><td>资质要求描述</td></tr>
              <tr><td>服务期限</td><td>服务时间范围</td></tr>
              <tr><td>评审办法</td><td>评审方式说明</td></tr>
              <tr><td>扩展字段</td><td>其他无法归入固定字段的信息</td></tr>
            </tbody>
          </table>
        </div>
        <div class="struct-section">
          <h4>包信息（bid_package）</h4>
          <table class="db-table">
            <thead>
              <tr>
                <th>字段</th>
                <th>说明</th>
              </tr>
            </thead>
            <tbody>
              <tr><td>包名称</td><td>如：包一、包二</td></tr>
              <tr><td>包预算金额</td><td>该包的预算金额</td></tr>
              <tr><td>服务内容摘要</td><td>该包的服务范围描述</td></tr>
              <tr><td>扩展字段</td><td>商务/技术等详情（JSON）</td></tr>
            </tbody>
          </table>
        </div>
        <p class="modal-hint" style="margin-top:12px">
          ⚠️ AI将自动判断是否匹配已有项目，匹配则更新，否则新建。
        </p>
      </div>
      <!-- 弹窗底部：取消和确认按钮 -->
      <div class="modal-footer">
        <button class="btn btn-secondary" @click="$emit('close')">取消</button>
        <button class="btn btn-success" @click="$emit('confirm')">确认提取入库</button>
      </div>
    </div>
  </div>
</template>

<script setup>
/**
 * DbModal组件
 * 业务信息提取入库确认弹窗
 * 展示即将写入数据库的业务信息结构说明
 * 用户确认后由后端LLM分析对话并提取入库
 */

/** 组件属性定义 */
defineProps({
  /** 是否显示弹窗 */
  visible: { type: Boolean, default: false },
  /** 待写入的数据列表（保留兼容，当前未使用） */
  data: { type: Array, default: () => [] }
})

/** 组件事件定义 */
defineEmits(['close', 'confirm'])
</script>

<style scoped>
/* 遮罩层：半透明背景覆盖全屏 */
.modal-mask {
  position: fixed;
  inset: 0;
  background: rgba(15, 23, 42, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  animation: fadeUp 0.2s;
}

/* 弹窗主体 */
.modal {
  background: #fff;
  border-radius: 18px;
  box-shadow: 0 20px 60px rgba(15, 23, 42, 0.2);
  width: 560px;
  max-height: 80vh;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

/* 弹窗头部 */
.modal-header {
  padding: 16px 20px;
  border-bottom: 1px solid var(--line);
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.modal-header h3 { font-size: 15px; }

/* 弹窗内容区 */
.modal-body {
  padding: 20px;
  overflow-y: auto;
  flex: 1;
}

.modal-hint {
  margin-bottom: 12px;
  color: var(--muted);
  font-size: 13px;
}

.modal-hint code {
  background: #f1f5f9;
  padding: 1px 5px;
  border-radius: 4px;
  font-size: 13px;
  font-family: Consolas, monospace;
}

/* 结构说明区块 */
.struct-section {
  margin-bottom: 16px;
}

.struct-section h4 {
  font-size: 13px;
  color: var(--blue);
  margin-bottom: 8px;
}

/* 数据库预览表格 */
.db-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 13px;
}

.db-table th, .db-table td {
  padding: 8px 12px;
  border: 1px solid var(--line);
  text-align: left;
}

.db-table th {
  background: #f1f5f9;
  font-weight: 600;
  font-size: 12px;
  color: #475569;
}

.db-table tr:hover td { background: #fafbfe; }

/* 弹窗底部 */
.modal-footer {
  padding: 14px 20px;
  border-top: 1px solid var(--line);
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}

@keyframes fadeUp {
  from { opacity: 0; transform: translateY(8px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>
