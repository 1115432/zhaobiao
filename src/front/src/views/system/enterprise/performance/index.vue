<template>
  <!-- 企业业绩档案页面：管理企业历史中标项目，支持检索、新增、编辑、AI匹配 -->
  <div class="app-container enterprise-performance">
    <!-- 页面标题栏 -->
    <div class="page-header">
      <div class="page-title">企业业绩档案</div>
      <div>
        <el-button type="primary" size="small" icon="el-icon-plus" @click="handleAdd" v-hasPermi="['system:enterprise:perf:add']">新增业绩</el-button>
        <el-button size="small" icon="el-icon-upload2">批量导入</el-button>
        <el-button size="small" icon="el-icon-download">导出</el-button>
      </div>
    </div>

    <!-- 搜索筛选栏 -->
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" class="filter-bar">
      <el-form-item label="项目名称" prop="name">
        <el-input v-model="queryParams.name" placeholder="请输入项目名称" clearable style="width:160px" @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="业主单位" prop="owner">
        <el-input v-model="queryParams.owner" placeholder="业主单位" clearable style="width:140px" @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="项目类型" prop="type">
        <el-select v-model="queryParams.type" placeholder="全部类型" clearable style="width:130px">
          <el-option label="房建工程" value="房建工程" />
          <el-option label="市政工程" value="市政工程" />
          <el-option label="工业厂房" value="工业厂房" />
          <el-option label="生态修复" value="生态修复" />
          <el-option label="基础设施" value="基础设施" />
        </el-select>
      </el-form-item>
      <el-form-item label="合同金额">
        <el-input v-model="queryParams.amountMin" placeholder="最小值" style="width:80px" />
        <span style="margin:0 4px;color:#999;">至</span>
        <el-input v-model="queryParams.amountMax" placeholder="最大值" style="width:80px" />
        <span style="margin-left:4px;color:#999;font-size:12px;">万元</span>
      </el-form-item>
      <el-form-item label="完成时间">
        <el-date-picker v-model="queryParams.finishDateRange" type="daterange" value-format="yyyy-MM-dd" range-separator="至" start-placeholder="开始" end-placeholder="结束" style="width:220px" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">查询</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <!-- 统计信息条 -->
    <stats-strip :items="statsItems" />

    <!-- 数据表格 -->
    <el-table v-loading="loading" :data="filteredList" @selection-change="handleSelectionChange" @row-click="openDrawer" style="cursor:pointer;">
      <el-table-column type="selection" width="50" align="center" />
      <el-table-column label="项目名称" prop="name" min-width="200">
        <template slot-scope="scope">
          <strong>{{ scope.row.name }}</strong>
        </template>
      </el-table-column>
      <el-table-column label="业主单位" prop="owner" min-width="180" />
      <el-table-column label="合同金额（万元）" prop="amount" width="130" align="right">
        <template slot-scope="scope">
          <span class="amount-text">{{ scope.row.amount.toLocaleString() }}</span>
        </template>
      </el-table-column>
      <el-table-column label="中标日期" prop="bidDate" width="110" />
      <el-table-column label="合同完成时间" prop="finishDate" width="120" />
      <el-table-column label="项目类型" prop="type" width="100" align="center">
        <template slot-scope="scope">
          <el-tag :type="typeColorMap[scope.row.type] || ''" size="mini" effect="light">{{ scope.row.type }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="AI匹配可用" width="100" align="center">
        <template slot-scope="scope">
          <span v-if="scope.row.ai" style="color:#52c41a;">✔ 可匹配</span>
          <span v-else style="color:#bbb;">✖</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="130" align="center">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-edit" @click.stop="handleUpdate(scope.row)" v-hasPermi="['system:enterprise:perf:edit']">编辑</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" style="color:#ff4d4f" @click.stop="handleDelete(scope.row)" v-hasPermi="['system:enterprise:perf:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页组件 -->
    <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList" />

    <!-- 详情抽屉 -->
    <enterprise-drawer :title="currentRow ? currentRow.name : '业绩详情'" :visible.sync="drawerVisible" drawer-width="480px">
      <template v-if="currentRow">
        <div style="margin-bottom:14px;">
          <el-tag :type="typeColorMap[currentRow.type] || ''" size="small" effect="light">{{ currentRow.type }}</el-tag>
        </div>
        <el-descriptions :column="2" size="small" border>
          <el-descriptions-item label="项目名称" :span="2">
            <strong style="font-size:14px;">{{ currentRow.name }}</strong>
          </el-descriptions-item>
          <el-descriptions-item label="业主单位" :span="2">{{ currentRow.owner }}</el-descriptions-item>
          <el-descriptions-item label="合同金额">
            <span class="amount-text" style="font-size:15px;">¥{{ currentRow.amount.toLocaleString() }} 万元</span>
          </el-descriptions-item>
          <el-descriptions-item label="项目规模">{{ currentRow.scale }}</el-descriptions-item>
          <el-descriptions-item label="中标日期">{{ currentRow.bidDate }}</el-descriptions-item>
          <el-descriptions-item label="合同完成时间">{{ currentRow.finishDate }}</el-descriptions-item>
          <el-descriptions-item label="项目负责人">{{ currentRow.leader }}</el-descriptions-item>
          <el-descriptions-item label="项目地址">{{ currentRow.address }}</el-descriptions-item>
          <el-descriptions-item label="项目简介" :span="2">
            <div style="color:#555;line-height:1.8;">{{ currentRow.intro }}</div>
          </el-descriptions-item>
        </el-descriptions>
        <div style="margin-top:14px;">
          <div style="font-size:11px;color:#999;margin-bottom:8px;">证明文件（{{ currentRow.files.length }}份）</div>
          <div v-for="file in currentRow.files" :key="file" class="file-row">
            <i class="el-icon-document" style="font-size:16px;"></i>
            <span>{{ file }}</span>
            <span class="download-link">下载</span>
          </div>
        </div>
      </template>
      <template slot="footer">
        <el-button type="primary" size="small" @click="handleUpdate(currentRow)">编辑档案</el-button>
        <el-button size="small" @click="drawerVisible = false">关闭</el-button>
      </template>
    </enterprise-drawer>

    <!-- 新增/编辑对话框 -->
    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="620px" append-to-body>
      <el-form ref="perfForm" :model="form" :rules="formRules" label-width="120px" size="small">
        <el-form-item label="项目名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入中标项目名称" />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="业主单位" prop="owner">
              <el-input v-model="form.owner" placeholder="业主单位全称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="项目类型" prop="type">
              <el-select v-model="form.type" placeholder="请选择" style="width:100%">
                <el-option label="房建工程" value="房建工程" />
                <el-option label="市政工程" value="市政工程" />
                <el-option label="工业厂房" value="工业厂房" />
                <el-option label="生态修复" value="生态修复" />
                <el-option label="基础设施" value="基础设施" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="合同金额(万元)" prop="amount">
              <el-input-number v-model="form.amount" :min="0" controls-position="right" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="项目规模">
              <el-input v-model="form.scale" placeholder="如：建筑面积5000㎡" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="中标日期" prop="bidDate">
              <el-date-picker v-model="form.bidDate" type="date" value-format="yyyy-MM-dd" placeholder="选择日期" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="合同完成时间" prop="finishDate">
              <el-date-picker v-model="form.finishDate" type="date" value-format="yyyy-MM-dd" placeholder="选择日期" style="width:100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="项目负责人">
              <el-input v-model="form.leader" placeholder="项目经理姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="项目地址">
              <el-input v-model="form.address" placeholder="项目所在地" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="项目简介（AI投标引用）">
          <el-input v-model="form.intro" type="textarea" :rows="3" placeholder="项目简要介绍，供AI自动生成投标文件时匹配引用" />
        </el-form-item>
        <el-form-item label="上传证明文件">
          <el-upload action="#" :auto-upload="false" :limit="5" accept=".pdf,.jpg,.png">
            <el-button size="small" type="primary" icon="el-icon-upload2">点击上传</el-button>
            <div slot="tip" style="font-size:11px;color:#999;">支持PDF/图片，可多选</div>
          </el-upload>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button size="small" @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" size="small" @click="submitForm">确认保存</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { performanceList, typeColorMap } from '../mock'
import EnterpriseDrawer from '../components/EnterpriseDrawer'
import StatsStrip from '../components/StatsStrip'

export default {
  name: 'EnterprisePerformance',
  components: { EnterpriseDrawer, StatsStrip },
  data() {
    return {
      /** 加载状态 */
      loading: false,
      /** 业绩列表数据 */
      list: [],
      /** 选中数组 */
      ids: [],
      /** 总条数 */
      total: 0,
      /** 查询参数 */
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        name: undefined,
        owner: undefined,
        type: undefined,
        amountMin: undefined,
        amountMax: undefined,
        finishDateRange: []
      },
      /** 项目类型颜色映射 */
      typeColorMap,
      /** 详情抽屉是否可见 */
      drawerVisible: false,
      /** 当前查看的行数据 */
      currentRow: null,
      /** 对话框是否可见 */
      dialogVisible: false,
      /** 对话框标题 */
      dialogTitle: '',
      /** 表单数据 */
      form: {},
      /** 表单校验规则 */
      formRules: {
        name: [{ required: true, message: '项目名称不能为空', trigger: 'blur' }],
        owner: [{ required: true, message: '业主单位不能为空', trigger: 'blur' }],
        type: [{ required: true, message: '请选择项目类型', trigger: 'change' }],
        amount: [{ required: true, message: '合同金额不能为空', trigger: 'blur' }],
        bidDate: [{ required: true, message: '中标日期不能为空', trigger: 'change' }],
        finishDate: [{ required: true, message: '合同完成时间不能为空', trigger: 'change' }]
      }
    }
  },
  computed: {
    /** 根据筛选条件过滤列表 */
    filteredList() {
      let list = this.list
      if (this.queryParams.name) {
        list = list.filter(p => p.name.includes(this.queryParams.name))
      }
      if (this.queryParams.owner) {
        list = list.filter(p => p.owner.includes(this.queryParams.owner))
      }
      if (this.queryParams.type) {
        list = list.filter(p => p.type === this.queryParams.type)
      }
      if (this.queryParams.amountMin) {
        list = list.filter(p => p.amount >= Number(this.queryParams.amountMin))
      }
      if (this.queryParams.amountMax) {
        list = list.filter(p => p.amount <= Number(this.queryParams.amountMax))
      }
      this.total = list.length
      return list
    },
    /** 统计信息项 */
    statsItems() {
      const totalAmount = this.list.reduce((sum, p) => sum + p.amount, 0)
      const fangjian = this.list.filter(p => p.type === '房建工程').length
      const shizheng = this.list.filter(p => p.type === '市政工程').length
      const other = this.list.length - fangjian - shizheng
      return [
        { label: '共', value: this.list.length },
        { label: '累计合同金额', value: '¥' + totalAmount.toLocaleString() + '万' },
        { label: '房建工程', value: fangjian },
        { label: '市政工程', value: shizheng },
        { label: '其他', value: other }
      ]
    }
  },
  created() {
    /** 初始化加载业绩列表 */
    this.getList()
  },
  methods: {
    /** 获取业绩列表（当前使用mock） */
    getList() {
      this.loading = true
      this.list = JSON.parse(JSON.stringify(performanceList))
      this.total = this.list.length
      this.loading = false
    },
    /** 搜索操作 */
    handleQuery() {
      this.queryParams.pageNum = 1
    },
    /** 重置搜索 */
    resetQuery() {
      this.resetForm('queryForm')
      this.queryParams.amountMin = undefined
      this.queryParams.amountMax = undefined
      this.queryParams.finishDateRange = []
      this.handleQuery()
    },
    /** 多选框选中数据 */
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id)
    },
    /** 打开详情抽屉 */
    openDrawer(row) {
      this.currentRow = row
      this.drawerVisible = true
    },
    /** 新增业绩 */
    handleAdd() {
      this.resetForm_data()
      this.dialogTitle = '新增业绩档案'
      this.dialogVisible = true
    },
    /** 编辑业绩 */
    handleUpdate(row) {
      this.resetForm_data()
      const data = row || this.list.find(p => p.id === this.ids[0])
      if (data) {
        this.form = JSON.parse(JSON.stringify(data))
      }
      this.dialogTitle = '编辑业绩档案'
      this.dialogVisible = true
    },
    /** 删除业绩 */
    handleDelete(row) {
      const id = row.id || this.ids
      this.$modal.confirm('是否确认删除该业绩档案？').then(() => {
        this.list = this.list.filter(p => p.id !== id)
        this.$modal.msgSuccess('删除成功')
      }).catch(() => {})
    },
    /** 提交表单 */
    submitForm() {
      this.$refs.perfForm.validate(valid => {
        if (valid) {
          // TODO: 调用API保存
          this.$modal.msgSuccess(this.form.id ? '修改成功' : '新增成功')
          this.dialogVisible = false
          this.getList()
        }
      })
    },
    /** 重置表单数据 */
    resetForm_data() {
      this.form = {
        id: undefined,
        name: '',
        owner: '',
        type: '房建工程',
        amount: 0,
        scale: '',
        bidDate: '',
        finishDate: '',
        leader: '',
        address: '',
        intro: '',
        ai: true,
        files: []
      }
    }
  }
}
</script>

<style lang="scss" scoped>
/* 页面标题栏 */
.page-header {
  background: #fff;
  border-bottom: 1px solid #e0e6f0;
  padding: 14px 20px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: -20px -20px 16px;
}

.page-title {
  font-size: 16px;
  font-weight: bold;
  color: #1c3a6e;
  border-left: 4px solid #1c3a6e;
  padding-left: 10px;
}

/* 搜索栏 */
.filter-bar {
  background: #fff;
  border-bottom: 1px solid #e0e6f0;
  padding: 12px 20px;
  margin: 0 -20px 0;
}

/* 金额文本 */
.amount-text {
  font-weight: bold;
  color: #1c3a6e;
}

/* 文件行 */
.file-row {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 10px;
  border: 1px solid #e0e6f0;
  border-radius: 2px;
  margin-bottom: 6px;
  background: #fafafa;
  font-size: 12px;
}

/* 下载链接 */
.download-link {
  margin-left: auto;
  color: #4a7fc1;
  cursor: pointer;
  font-size: 11px;

  &:hover {
    text-decoration: underline;
  }
}
</style>
