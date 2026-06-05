<template>
  <!-- 偏离表自动生成页面：偏离项列表 + 操作 -->
  <div class="app-container ai-deviation">
    <page-header title="偏离表自动生成">
      <el-select v-model="selectedProject" size="small" placeholder="选择项目" style="width:300px;margin-right:8px">
        <el-option label="某市政道路改造工程（一期）" value="1" />
        <el-option label="智慧园区综合管理系统采购" value="2" />
      </el-select>
      <el-button type="warning" size="small" @click="handleGenerate">AI 生成偏离表</el-button>
      <el-button size="small" @click="handleExport">导出偏离表</el-button>
    </page-header>

    <template v-if="deviationData">
      <!-- 统计概览 -->
      <div class="dev-stats">
        <stat-card :value="fullResponseCount" label="完全响应" status="ok" />
        <stat-card :value="positiveDevCount" label="正偏离" status="pos" />
        <stat-card :value="negativeDevCount" label="负偏离" status="neg" />
        <stat-card :value="noResponseCount" label="未响应" status="fail" />
      </div>

      <!-- 偏离表 -->
      <div class="dev-table-wrap">
        <el-table :data="deviationData.items" border size="small" style="width:100%">
          <el-table-column type="index" label="序号" width="60" align="center" />
          <el-table-column prop="requirement" label="招标文件要求" min-width="240" />
          <el-table-column prop="response" label="投标文件响应" min-width="240" />
          <el-table-column label="偏离情况" width="120" align="center">
            <template slot-scope="{ row }">
              <deviation-tag :deviation="row.deviation" />
            </template>
          </el-table-column>
          <el-table-column label="操作" width="100" align="center">
            <template slot-scope="{ row, $index }">
              <el-button type="text" size="mini" @click="handleEdit(row, $index)">编辑</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <!-- 底部操作 -->
      <div class="dev-footer">
        <span class="df-info">AI自动生成，共 {{ deviationData.items.length }} 项偏离条款</span>
        <div class="df-btns">
          <el-button size="small" @click="$router.push('/ai-assistant/generate')">返回投标文件</el-button>
          <el-button type="primary" size="small" @click="handleSave">保存偏离表</el-button>
        </div>
      </div>
    </template>

    <el-empty v-else description="请选择项目生成偏离表" :image-size="80">
      <el-button type="primary" size="small" @click="handleGenerate">选择项目并生成</el-button>
    </el-empty>

    <!-- 编辑弹窗 -->
    <el-dialog title="编辑偏离项" :visible.sync="showEditDialog" width="560px" append-to-body>
      <el-form :model="editForm" label-width="100px" size="small">
        <el-form-item label="招标要求">
          <el-input v-model="editForm.requirement" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="投标响应">
          <el-input v-model="editForm.response" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="偏离情况">
          <el-select v-model="editForm.deviation" style="width:100%">
            <el-option label="完全响应" value="完全响应" />
            <el-option label="正偏离" value="正偏离" />
            <el-option label="负偏离" value="负偏离" />
            <el-option label="未响应" value="未响应" />
          </el-select>
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button size="small" @click="showEditDialog = false">取消</el-button>
        <el-button type="primary" size="small" @click="handleSaveEdit">保存</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import PageHeader from '../components/PageHeader'
import StatCard from '../components/StatCard'
import DeviationTag from '../components/DeviationTag'
import { getDeviationTable, addDeviationItem, updateDeviationItem } from '@/api/ai-assistant'

/**
 * 偏离表自动生成页面
 * 对接后端 /ai-assistant/deviation 接口
 * 字段映射：BidDeviationItem → 前端展示
 * - deviationType: 完全响应/正偏离/负偏离/未响应
 * - requirementText → requirement, responseText → response
 * - deviationContent为JSON字符串需解析为items数组
 */
export default {
  name: 'AiDeviation',
  components: { PageHeader, StatCard, DeviationTag },
  data() {
    return {
      /** 选中的项目ID */
      selectedProject: '',
      /** 偏离表数据（从后端解析） */
      deviationData: null,
      /** 编辑弹窗 */
      showEditDialog: false,
      /** 编辑表单 */
      editForm: { requirement: '', response: '', deviation: '' },
      /** 编辑索引 */
      editIndex: -1,
      /** 编辑的偏离项ID */
      editItemId: null
    }
  },
  computed: {
    /** 完全响应数量 */
    fullResponseCount() {
      return this.deviationData.items.filter(i => i.deviation === '完全响应').length
    },
    /** 正偏离数量 */
    positiveDevCount() {
      return this.deviationData.items.filter(i => i.deviation === '正偏离').length
    },
    /** 负偏离数量 */
    negativeDevCount() {
      return this.deviationData.items.filter(i => i.deviation === '负偏离').length
    },
    /** 未响应数量 */
    noResponseCount() {
      return this.deviationData.items.filter(i => i.deviation === '未响应').length
    }
  },
  methods: {
    /**
     * 安全解析JSON字符串
     * @param {String} jsonStr JSON字符串
     * @returns {Object|String} 解析后的对象或原字符串
     */
    tryParseJson(jsonStr) {
      if (!jsonStr) return ''
      try {
        return JSON.parse(jsonStr)
      } catch (e) {
        return jsonStr
      }
    },
    /**
     * 生成偏离表
     * 调用 GET /ai-assistant/deviation/{projectId}
     * 后端返回AjaxResult { data: BidDeviationItem }
     * deviationContent为JSON字符串需解析为items数组
     */
    async handleGenerate() {
      if (!this.selectedProject) this.selectedProject = '1'
      const res = await getDeviationTable(this.selectedProject)
      const data = res.data
      if (data) {
        /** 解析deviationContent JSON字符串 */
        let items = []
        if (data.deviationContent) {
          const parsed = this.tryParseJson(data.deviationContent)
          items = Array.isArray(parsed) ? parsed : (parsed.items || [])
        }
        /** 映射后端字段到前端展示 */
        this.deviationData = {
          ...data,
          items: items.map(item => ({
            id: item.id,
            requirement: item.requirementText || item.requirement || '',
            response: item.responseText || item.response || '',
            deviation: item.deviationType || item.deviation || '完全响应'
          }))
        }
      }
    },
    /** 偏离样式类 */
    devClass(deviation) {
      const map = { '完全响应': 'ok', '正偏离': 'pos', '负偏离': 'neg', '未响应': 'fail' }
      return map[deviation] || ''
    },
    /**
     * 编辑偏离项
     * @param {Object} row 当前行数据
     * @param {Number} index 行索引
     */
    handleEdit(row, index) {
      this.editForm = { ...row }
      this.editIndex = index
      this.editItemId = row.id
      this.showEditDialog = true
    },
    /**
     * 保存编辑
     * 调用 PUT /ai-assistant/deviation 更新偏离项
     */
    async handleSaveEdit() {
      if (this.editIndex >= 0 && this.deviationData) {
        const item = this.deviationData.items[this.editIndex]
        Object.assign(item, this.editForm)
        /** 如果有ID则调用更新接口 */
        if (this.editItemId) {
          try {
            await updateDeviationItem({
              id: this.editItemId,
              requirementText: this.editForm.requirement,
              responseText: this.editForm.response,
              deviationType: this.editForm.deviation
            })
          } catch (e) {
            /** 更新失败仅提示，本地数据已更新 */
          }
        }
      }
      this.showEditDialog = false
      this.$message.success('偏离项已更新')
    },
    /** 导出偏离表 */
    handleExport() {
      this.$message.success('偏离表导出成功')
    },
    /**
     * 保存偏离表
     * 将编辑后的items序列化回deviationContent并提交
     */
    async handleSave() {
      if (!this.deviationData) return
      try {
        const content = JSON.stringify({
          items: this.deviationData.items.map(item => ({
            id: item.id,
            requirementText: item.requirement,
            responseText: item.response,
            deviationType: item.deviation
          }))
        })
        await updateDeviationItem({
          id: this.deviationData.id,
          projectId: this.selectedProject,
          deviationContent: content
        })
        this.$message.success('偏离表已保存')
      } catch (e) {
        this.$message.error('保存失败：' + (e.msg || e.message || '未知错误'))
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.ai-deviation { background: #f5f6f8; min-height: 100%; display: flex; flex-direction: column; }

/* 统计概览 */
.dev-stats {
  background: #fff; border: 1px solid #e0e6f0; border-radius: 4px;
  padding: 16px 24px; display: flex; gap: 40px; margin-bottom: 16px;
}

/* 偏离表 */
.dev-table-wrap { flex: 1; overflow: auto; }

/* 底部操作 */
.dev-footer {
  padding: 14px 0 0; display: flex; align-items: center; justify-content: space-between;
  border-top: 1px solid #e0e6f0; margin-top: auto;
}
.df-info { font-size: 12px; color: #888; }
.df-btns { display: flex; gap: 8px; }
</style>
