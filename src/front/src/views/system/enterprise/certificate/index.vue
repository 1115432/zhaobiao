<template>
  <!-- 企业证书管理页面：管理企业资质证书，含到期预警、检索、新增、编辑 -->
  <div class="app-container enterprise-certificate">
    <!-- 页面标题栏 -->
    <div class="page-header">
      <div class="page-title">企业证书管理</div>
      <div>
        <el-button type="primary" size="small" icon="el-icon-plus" @click="handleAdd" v-hasPermi="['system:enterprise:cert:add']">新增证书</el-button>
        <el-button size="small" icon="el-icon-download">导出清单</el-button>
      </div>
    </div>

    <!-- 到期预警提示条 -->
    <div v-if="warningCount.expiring > 0 || warningCount.expired > 0" class="alert-bar">
      <i class="el-icon-warning"></i>
      <span>当前有 <strong style="color:#d46b08;">{{ warningCount.expiring }}</strong> 张证书将在30天内到期，<strong style="color:#cf1322;">{{ warningCount.expired }}</strong> 张证书已过期，请及时处理。</span>
      <el-button type="text" size="mini" @click="filterExpiring">查看即将到期</el-button>
    </div>

    <!-- 搜索筛选栏 -->
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" class="filter-bar">
      <el-form-item label="证书名称" prop="name">
        <el-input v-model="queryParams.name" placeholder="请输入证书名称" clearable style="width:160px" @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="发证机构" prop="issuer">
        <el-input v-model="queryParams.issuer" placeholder="请输入发证机构" clearable style="width:140px" @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="状态" prop="statusFilter">
        <el-select v-model="queryParams.statusFilter" placeholder="全部" clearable style="width:120px" @change="handleQuery">
          <el-option label="有效" value="valid" />
          <el-option label="即将到期" value="expiring" />
          <el-option label="已过期" value="expired" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">查询</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <!-- 统计信息条 -->
    <stats-strip :items="statsItems" />

    <!-- 数据表格 -->
    <el-table v-loading="loading" :data="filteredList" @selection-change="handleSelectionChange" @row-click="openDrawer" :row-class-name="tableRowClassName" style="cursor:pointer;">
      <el-table-column type="selection" width="50" align="center" />
      <el-table-column label="证书名称" prop="name" min-width="200">
        <template slot-scope="scope">
          <strong>{{ scope.row.name }}</strong>
        </template>
      </el-table-column>
      <el-table-column label="证书编号" prop="code" min-width="140">
        <template slot-scope="scope">
          <span style="font-family:monospace;font-size:11px;">{{ scope.row.code }}</span>
        </template>
      </el-table-column>
      <el-table-column label="发证机构" prop="issuer" min-width="180" />
      <el-table-column label="发证日期" prop="issuedDate" width="110" />
      <el-table-column label="有效期至" prop="expireDate" width="110" />
      <el-table-column label="剩余天数" width="110" align="center">
        <template slot-scope="scope">
          <span :class="getDaysClass(scope.row)">{{ getDaysText(scope.row) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="100" align="center">
        <template slot-scope="scope">
          <cert-status-tag :expire-date="scope.row.expireDate" />
        </template>
      </el-table-column>
      <el-table-column label="操作" width="160" align="center">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-edit" @click.stop="handleUpdate(scope.row)" v-hasPermi="['system:enterprise:cert:edit']">编辑</el-button>
          <el-button size="mini" type="text" @click.stop="handleRenew(scope.row)">续期</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" style="color:#ff4d4f" @click.stop="handleDelete(scope.row)" v-hasPermi="['system:enterprise:cert:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页组件 -->
    <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList" />

    <!-- 详情抽屉 -->
    <enterprise-drawer :title="currentRow ? currentRow.name : '证书详情'" :visible.sync="drawerVisible" drawer-width="460px">
      <template v-if="currentRow">
        <div style="margin-bottom:16px;">
          <cert-status-tag :expire-date="currentRow.expireDate" />
        </div>
        <el-descriptions :column="1" size="small" border>
          <el-descriptions-item label="证书名称">
            <strong>{{ currentRow.name }}</strong>
          </el-descriptions-item>
          <el-descriptions-item label="证书编号">
            <span style="font-family:monospace;">{{ currentRow.code }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="发证机构">{{ currentRow.issuer }}</el-descriptions-item>
          <el-descriptions-item label="发证日期">{{ currentRow.issuedDate }}</el-descriptions-item>
          <el-descriptions-item label="有效期至">{{ currentRow.expireDate }}</el-descriptions-item>
        </el-descriptions>
        <div style="margin-top:14px;">
          <div style="font-size:11px;color:#999;margin-bottom:8px;">证书扫描件</div>
          <div class="file-preview">
            <i class="el-icon-document" style="font-size:20px;"></i>
            <div>
              <div style="font-size:12px;font-weight:500;">{{ currentRow.file }}</div>
              <div style="font-size:11px;color:#999;margin-top:2px;">点击预览 / 下载</div>
            </div>
          </div>
        </div>
      </template>
      <template slot="footer">
        <el-button type="primary" size="small" @click="handleUpdate(currentRow)">编辑</el-button>
        <el-button type="warning" size="small" @click="handleRenew(currentRow)">续期</el-button>
        <el-button size="small" @click="drawerVisible = false">关闭</el-button>
      </template>
    </enterprise-drawer>

    <!-- 新增/编辑对话框 -->
    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="580px" append-to-body>
      <el-form ref="certForm" :model="form" :rules="formRules" label-width="100px" size="small">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="证书名称" prop="name">
              <el-input v-model="form.name" placeholder="请输入证书全称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="证书编号" prop="code">
              <el-input v-model="form.code" placeholder="证书编号" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="发证机构" prop="issuer">
              <el-input v-model="form.issuer" placeholder="发证机构全称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="证书类型">
              <el-select v-model="form.type" placeholder="请选择" style="width:100%">
                <el-option label="资质证书" value="资质证书" />
                <el-option label="许可证" value="许可证" />
                <el-option label="认证证书" value="认证证书" />
                <el-option label="荣誉证书" value="荣誉证书" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="发证日期" prop="issuedDate">
              <el-date-picker v-model="form.issuedDate" type="date" value-format="yyyy-MM-dd" placeholder="选择日期" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="有效期至" prop="expireDate">
              <el-date-picker v-model="form.expireDate" type="date" value-format="yyyy-MM-dd" placeholder="选择日期" style="width:100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="备注说明（选填）" />
        </el-form-item>
        <el-form-item label="上传证书扫描件">
          <el-upload
            class="upload-zone"
            action="#"
            :auto-upload="false"
            :limit="1"
            accept=".pdf,.jpg,.png"
          >
            <i class="el-icon-upload2"></i>
            <div style="font-size:12px;color:#666;">点击上传证书扫描件</div>
            <div style="font-size:11px;color:#999;">支持 PDF、JPG、PNG，单文件不超过 10MB</div>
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
import { certificateList, getCertStatus } from '../mock'
import EnterpriseDrawer from '../components/EnterpriseDrawer'
import CertStatusTag from '../components/CertStatusTag'
import StatsStrip from '../components/StatsStrip'

export default {
  name: 'EnterpriseCertificate',
  components: { EnterpriseDrawer, CertStatusTag, StatsStrip },
  data() {
    return {
      /** 加载状态 */
      loading: false,
      /** 证书列表数据 */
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
        issuer: undefined,
        statusFilter: ''
      },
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
        name: [{ required: true, message: '证书名称不能为空', trigger: 'blur' }],
        code: [{ required: true, message: '证书编号不能为空', trigger: 'blur' }],
        issuer: [{ required: true, message: '发证机构不能为空', trigger: 'blur' }],
        issuedDate: [{ required: true, message: '发证日期不能为空', trigger: 'change' }],
        expireDate: [{ required: true, message: '有效期不能为空', trigger: 'change' }]
      }
    }
  },
  computed: {
    /** 根据筛选条件过滤列表 */
    filteredList() {
      let list = this.list
      if (this.queryParams.name) {
        list = list.filter(c => c.name.includes(this.queryParams.name))
      }
      if (this.queryParams.issuer) {
        list = list.filter(c => c.issuer.includes(this.queryParams.issuer))
      }
      if (this.queryParams.statusFilter) {
        list = list.filter(c => getCertStatus(c.expireDate).type === this.queryParams.statusFilter)
      }
      this.total = list.length
      return list
    },
    /** 预警计数 */
    warningCount() {
      let expiring = 0, expired = 0
      this.list.forEach(c => {
        const st = getCertStatus(c.expireDate)
        if (st.type === 'expiring') expiring++
        if (st.type === 'expired') expired++
      })
      return { expiring, expired }
    },
    /** 统计信息项 */
    statsItems() {
      const valid = this.list.filter(c => getCertStatus(c.expireDate).type === 'valid').length
      return [
        { label: '共', value: this.list.length },
        { label: '有效', value: valid },
        { label: '即将到期（30天内）', value: this.warningCount.expiring, color: '#fa8c16' },
        { label: '已过期', value: this.warningCount.expired, color: '#ff4d4f' }
      ]
    }
  },
  created() {
    /** 初始化加载证书列表 */
    this.getList()
  },
  methods: {
    /** 获取证书列表（当前使用mock） */
    getList() {
      this.loading = true
      this.list = JSON.parse(JSON.stringify(certificateList))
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
      this.queryParams.statusFilter = ''
      this.handleQuery()
    },
    /** 多选框选中数据 */
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id)
    },
    /** 表格行类名（根据状态高亮） */
    tableRowClassName({ row }) {
      const st = getCertStatus(row.expireDate)
      if (st.type === 'expired') return 'row-expired'
      if (st.type === 'expiring') return 'row-expiring'
      return ''
    },
    /** 获取剩余天数文本 */
    getDaysText(row) {
      const st = getCertStatus(row.expireDate)
      if (st.days < 0) return '已逾期' + Math.abs(st.days) + '天'
      if (st.days <= 30) return '剩余' + st.days + '天'
      return '剩余' + st.days + '天'
    },
    /** 获取剩余天数样式类 */
    getDaysClass(row) {
      const st = getCertStatus(row.expireDate)
      if (st.days < 0) return 'days-expired'
      if (st.days <= 30) return 'days-warn'
      return ''
    },
    /** 筛选即将到期证书 */
    filterExpiring() {
      this.queryParams.statusFilter = 'expiring'
    },
    /** 打开详情抽屉 */
    openDrawer(row) {
      this.currentRow = row
      this.drawerVisible = true
    },
    /** 新增证书 */
    handleAdd() {
      this.resetForm_data()
      this.dialogTitle = '新增证书'
      this.dialogVisible = true
    },
    /** 编辑证书 */
    handleUpdate(row) {
      this.resetForm_data()
      const data = row || this.list.find(c => c.id === this.ids[0])
      if (data) {
        this.form = JSON.parse(JSON.stringify(data))
      }
      this.dialogTitle = '编辑证书'
      this.dialogVisible = true
    },
    /** 续期操作 */
    handleRenew(row) {
      this.$message.info('续期功能待后端接口对接')
    },
    /** 删除证书 */
    handleDelete(row) {
      const id = row.id || this.ids
      this.$modal.confirm('是否确认删除该证书？').then(() => {
        this.list = this.list.filter(c => c.id !== id)
        this.$modal.msgSuccess('删除成功')
      }).catch(() => {})
    },
    /** 提交表单 */
    submitForm() {
      this.$refs.certForm.validate(valid => {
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
        code: '',
        issuer: '',
        type: '资质证书',
        issuedDate: '',
        expireDate: '',
        file: '',
        remark: ''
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

/* 预警提示条 */
.alert-bar {
  background: #fffbe6;
  border-bottom: 2px solid #ffe58f;
  padding: 9px 20px;
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: #856404;
  margin: 0 -20px 0;
}

/* 搜索栏 */
.filter-bar {
  background: #fff;
  border-bottom: 1px solid #e0e6f0;
  padding: 12px 20px;
  margin: 0 -20px 0;
}

/* 剩余天数样式 */
.days-warn {
  color: #fa8c16;
  font-weight: bold;
}

.days-expired {
  color: #ff4d4f;
  font-weight: bold;
}

/* 文件预览 */
.file-preview {
  border: 1px solid #e0e6f0;
  border-radius: 4px;
  padding: 10px;
  background: #fafafa;
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 12px;
}

/* 上传区域 */
.upload-zone {
  border: 2px dashed #d9d9d9;
  border-radius: 4px;
  padding: 20px;
  text-align: center;
  background: #fafafa;

  &:hover {
    border-color: #4a7fc1;
  }
}
</style>

<style lang="scss">
/* 表格行状态高亮（非scoped） */
.enterprise-certificate {
  .row-expiring td {
    background: #fffbf0 !important;
  }
  .row-expired td {
    background: #fff2f0 !important;
  }
}
</style>
