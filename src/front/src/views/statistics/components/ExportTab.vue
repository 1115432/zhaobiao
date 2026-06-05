<template>
  <!-- 数据导出Tab：导出条件设置 + 导出历史记录 -->
  <div class="export-tab">
    <!-- 导出条件设置面板 -->
    <div class="export-panel">
      <div class="export-panel-title">导出条件设置</div>

      <!-- 导出格式 -->
      <div class="form-row">
        <div class="form-item">
          <span class="form-label">导出格式：</span>
          <el-radio-group v-model="exportForm.format" size="small">
            <el-radio label="Excel">Excel 数据明细表</el-radio>
            <el-radio label="PDF">PDF 统计分析报告</el-radio>
          </el-radio-group>
        </div>
      </div>

      <!-- 时间范围 -->
      <div class="form-row">
        <div class="form-item">
          <span class="form-label">时间范围：</span>
          <el-date-picker
            v-model="exportForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            size="small"
            value-format="yyyy-MM-dd"
            style="width:240px;"
          />
        </div>
        <div class="form-item">
          <span class="form-label">快速选择：</span>
          <el-select v-model="exportForm.quickSelect" size="small" style="width:130px;" @change="applyQuickSelect">
            <el-option label="本月" value="month" />
            <el-option label="本季度" value="quarter" />
            <el-option label="本年" value="year" />
            <el-option label="上一年" value="lastYear" />
            <el-option label="自定义" value="custom" />
          </el-select>
        </div>
      </div>

      <!-- 部门范围 & 数据范围 -->
      <div class="form-row">
        <div class="form-item">
          <span class="form-label">部门范围：</span>
          <el-select v-model="exportForm.deptScope" size="small" style="width:130px;">
            <el-option label="全公司" value="all" />
            <el-option v-for="dept in deptOptions" :key="dept" :label="dept" :value="dept" />
          </el-select>
        </div>
        <div class="form-item">
          <span class="form-label">数据范围：</span>
          <el-select v-model="exportForm.dataScope" size="small" style="width:130px;">
            <el-option label="全部项目" value="all" />
            <el-option label="进行中" value="进行中" />
            <el-option label="已中标" value="已中标" />
            <el-option label="未中标" value="未中标" />
            <el-option label="已归档" value="已归档" />
          </el-select>
        </div>
      </div>

      <!-- 操作按钮 -->
      <div class="form-row" style="margin-top:6px;">
        <el-button type="warning" size="small" @click="handleExport">↓ 立即导出</el-button>
        <el-button size="small" @click="resetForm">重置条件</el-button>
      </div>
    </div>

    <!-- 导出历史记录 -->
    <table-card title="导出历史记录">
      <template slot="action">
        <el-button size="mini" @click="loadLogs">刷新</el-button>
      </template>
      <el-table :data="logs" size="small" border style="width:100%">
        <el-table-column type="index" label="序号" width="50" align="center" />
        <el-table-column prop="operator" label="导出人" width="80" align="center" />
        <el-table-column prop="time" label="导出时间" width="150" align="center" />
        <el-table-column label="格式" width="80" align="center">
          <template slot-scope="{ row }">
            <span class="tag" :class="row.format === 'excel' ? 'tag-excel' : 'tag-pdf'">
              {{ row.format === 'excel' ? 'Excel' : 'PDF' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="timeRange" label="时间范围" min-width="180" />
        <el-table-column label="部门范围" width="120" align="center">
          <template slot-scope="{ row }">
            <span class="tag" :class="row.deptScope === '全公司' ? 'tag-all' : 'tag-dept'">
              {{ row.deptScope }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="dataScope" label="数据范围" width="100" align="center" />
        <el-table-column label="操作" width="100" align="center">
          <template slot-scope="{ row }">
            <el-button type="text" size="mini" @click="handleDownload(row)">↓ 下载</el-button>
          </template>
        </el-table-column>
      </el-table>
    </table-card>
  </div>
</template>

<script>
import TableCard from './TableCard'   // 引入表格卡片组件
import { doExport, getExportLogs } from '@/api/statistics' // 引入导出API

export default {
  name: 'ExportTab',
  components: { TableCard },
  data() {
    return {
      /** 导出表单数据（字段名与后端ExportRequest一致） */
      exportForm: {
        format: 'Excel',           // 导出格式（Excel/PDF，与后端ExportRequest.format一致）
        dateRange: null,           // 时间范围（前端用，转成timeRangeStart/timeRangeEnd传后端）
        quickSelect: 'year',       // 快速选择（前端用）
        deptScope: '',             // 部门范围（逗号分隔部门ID，空=全公司，与后端一致）
        dataScope: 'all'           // 数据范围（前端扩展字段，后端暂不支持）
      },
      /** 部门选项列表（后续从后端获取） */
      deptOptions: ['建设事业部', '市政事业部', '环境工程部', '智慧城市部', '综合业务部'],
      /** 导出历史记录（从后端BidStatExportLog转换） */
      logs: [],
      /** 加载状态 */
      loading: false
    }
  },
  methods: {
    /** 父组件通知当前Tab显示时触发，加载导出历史记录 */
    activate() {
      this.fetchExportLogs()
    },

    /** 快速选择时间范围 */
    applyQuickSelect(val) {
      const now = new Date()
      const y = now.getFullYear()
      const m = now.getMonth()
      const pad = (n) => String(n).padStart(2, '0')

      if (val === 'month') {
        this.exportForm.dateRange = [`${y}-${pad(m + 1)}-01`, now.toISOString().split('T')[0]]
      } else if (val === 'quarter') {
        const qStart = Math.floor(m / 3) * 3 + 1
        this.exportForm.dateRange = [`${y}-${pad(qStart)}-01`, now.toISOString().split('T')[0]]
      } else if (val === 'year') {
        this.exportForm.dateRange = [`${y}-01-01`, now.toISOString().split('T')[0]]
      } else if (val === 'lastYear') {
        this.exportForm.dateRange = [`${y - 1}-01-01`, `${y - 1}-12-31`]
      }
    },

    /** 执行导出操作：调用后端POST /stat/export接口 */
    handleExport() {
      // 构建后端ExportRequest请求体
      const requestData = {
        format: this.exportForm.format,   // Excel/PDF
        timeRangeStart: this.exportForm.dateRange ? this.exportForm.dateRange[0] : null,
        timeRangeEnd: this.exportForm.dateRange ? this.exportForm.dateRange[1] : null,
        deptScope: this.exportForm.deptScope === 'all' ? '' : this.exportForm.deptScope
      }
      this.loading = true
      doExport(requestData).then(res => {
        // 后端返回文件名
        const fileName = res.data
        if (fileName) {
          this.$message.success('导出任务已提交，文件：' + fileName)
          // 导出成功后刷新历史记录
          this.fetchExportLogs()
        }
      }).catch(() => {
        this.$message.error('导出失败，请稍后重试')
      }).finally(() => {
        this.loading = false
      })
    },

    /** 重置导出条件 */
    resetForm() {
      this.exportForm = {
        format: 'Excel',
        dateRange: null,
        quickSelect: 'year',
        deptScope: '',
        dataScope: 'all'
      }
    },

    /** 下载导出文件（根据后端返回的fileName） */
    handleDownload(row) {
      // row.fileName为后端生成的文件名
      if (row.fileName) {
        // TODO: 对接后端文件下载接口，当前仅提示
        this.$message.info('正在下载：' + row.fileName)
      } else {
        this.$message.warning('文件不存在或已被清理')
      }
    },

    /** 调用后端接口获取导出历史记录 */
    fetchExportLogs() {
      this.loading = true
      getExportLogs().then(res => {
        // 后端返回 AjaxResult.data = List<BidStatExportLog>
        const list = res.data || []
        // 转换BidStatExportLog为前端表格数据
        this.logs = list.map(item => this.transformExportLog(item))
      }).catch(() => {
        this.$message.error('获取导出历史记录失败')
      }).finally(() => {
        this.loading = false
      })
    },

    /** 将后端BidStatExportLog转换为前端表格行数据 */
    transformExportLog(log) {
      // BidStatExportLog字段: id, operatorId, exportFormat, timeRangeStart, timeRangeEnd, deptScope, fileName, createTime, operatorName
      // 时间范围显示文本
      const timeStart = log.timeRangeStart || ''
      const timeEnd = log.timeRangeEnd || ''
      const timeRangeText = (timeStart && timeEnd) ? (timeStart + ' 至 ' + timeEnd) : ''
      return {
        id: log.id,                               // 主键
        operator: log.operatorName || '',          // 导出人名称
        time: log.createTime || '',                // 导出时间
        format: (log.exportFormat || '').toLowerCase(), // 格式(excel/pdf)
        timeRange: timeRangeText,                  // 时间范围显示文本
        deptScope: log.deptScope || '全公司',       // 部门范围
        dataScope: '全部项目',                      // 数据范围（后端暂不返回此字段）
        fileName: log.fileName || ''               // 文件名（用于下载）
      }
    },

    /** 刷新导出历史记录 */
    loadLogs() {
      this.fetchExportLogs()
    }
  }
}
</script>

<style lang="scss" scoped>
/* 导出条件面板 */
.export-panel {
  background: #fff;
  border: 1px solid #e0e6f0;
  border-radius: 4px;
  padding: 20px 24px;
  margin-bottom: 16px;
}

/* 面板标题 */
.export-panel-title {
  font-size: 13px;
  font-weight: bold;
  color: #1c3a6e;
  margin-bottom: 16px;
  padding-bottom: 10px;
  border-bottom: 1px solid #f0f0f0;
  display: flex;
  align-items: center;
  gap: 8px;

  &::before {
    content: '';
    display: inline-block;
    width: 3px;
    height: 14px;
    background: #c4a825;
    border-radius: 2px;
  }
}

/* 表单行 */
.form-row {
  display: flex;
  align-items: center;
  gap: 24px;
  margin-bottom: 14px;
  flex-wrap: wrap;

  &:last-child { margin-bottom: 0; }
}

/* 表单项 */
.form-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

/* 表单标签 */
.form-label {
  font-size: 12px;
  color: #666;
  white-space: nowrap;
}

/* 格式标签 */
.tag {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 2px;
  font-size: 11px;
  font-weight: 500;
}

.tag-excel { background: #e8f7ee; color: #3aad6e; }
.tag-pdf   { background: #fff0e6; color: #e07b3a; }
.tag-all   { background: #e8f0fc; color: #4a7fc1; }
.tag-dept  { background: #f2eeff; color: #8a5fc8; }
</style>
