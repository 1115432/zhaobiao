<template>
  <!-- 项目人员信息库页面：管理人员档案，支持检索、新增、编辑、查看详情 -->
  <div class="app-container enterprise-personnel">
    <!-- 页面标题栏 -->
    <div class="page-header">
      <div class="page-title">项目人员信息库</div>
      <div>
        <el-button type="primary" size="small" icon="el-icon-plus" @click="handleAdd" v-hasPermi="['system:enterprise:personnel:add']">新增人员档案</el-button>
        <el-button size="small" icon="el-icon-upload2">批量导入</el-button>
        <el-button size="small" icon="el-icon-download">导出</el-button>
      </div>
    </div>

    <!-- 搜索筛选栏 -->
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" class="filter-bar">
      <el-form-item label="姓名" prop="name">
        <el-input v-model="queryParams.name" placeholder="请输入姓名" clearable style="width:120px" @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="职称" prop="title">
        <el-input v-model="queryParams.title" placeholder="请输入职称" clearable style="width:140px" @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="执业资格" prop="certType">
        <el-select v-model="queryParams.certType" placeholder="全部类型" clearable style="width:150px">
          <el-option label="一级建造师" value="一级建造师" />
          <el-option label="二级建造师" value="二级建造师" />
          <el-option label="注册造价工程师" value="注册造价工程师" />
          <el-option label="注册安全工程师" value="注册安全工程师" />
          <el-option label="招标师" value="招标师" />
          <el-option label="监理工程师" value="监理工程师" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="全部" clearable style="width:100px">
          <el-option label="在职" value="active" />
          <el-option label="离职" value="inactive" />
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
    <el-table v-loading="loading" :data="filteredList" @selection-change="handleSelectionChange" @row-click="openDrawer" style="cursor:pointer;">
      <el-table-column type="selection" width="50" align="center" />
      <el-table-column label="姓名" prop="name" min-width="80">
        <template slot-scope="scope">
          <strong>{{ scope.row.name }}</strong>
        </template>
      </el-table-column>
      <el-table-column label="职称" prop="title" min-width="100" />
      <el-table-column label="主要执业资格证书" min-width="200">
        <template slot-scope="scope">
          <cert-tag v-for="cert in scope.row.certs" :key="cert" :text="cert" />
        </template>
      </el-table-column>
      <el-table-column label="从业年限" prop="years" width="90" align="center">
        <template slot-scope="scope">
          {{ scope.row.years }} 年
        </template>
      </el-table-column>
      <el-table-column label="所属部门" prop="dept" min-width="90" />
      <el-table-column label="状态" prop="status" width="80" align="center">
        <template slot-scope="scope">
          <el-tag :type="scope.row.status === 'active' ? 'success' : 'info'" size="mini" effect="dark">
            {{ scope.row.status === 'active' ? '在职' : '离职' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="AI匹配可用" width="100" align="center">
        <template slot-scope="scope">
          <span v-if="scope.row.ai" style="color:#52c41a;">✔ 可匹配</span>
          <span v-else style="color:#bbb;">✖ 不可用</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="140" align="center">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-edit" @click.stop="handleUpdate(scope.row)" v-hasPermi="['system:enterprise:personnel:edit']">编辑</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" @click.stop="handleDelete(scope.row)" v-hasPermi="['system:enterprise:personnel:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页组件 -->
    <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList" />

    <!-- 详情抽屉 -->
    <enterprise-drawer title="人员详情" :visible.sync="drawerVisible" drawer-width="480px">
      <template v-if="currentRow">
        <div class="person-header">
          <div class="avatar-lg">{{ currentRow.name[0] }}</div>
          <div class="person-meta">
            <div class="person-name">{{ currentRow.name }}</div>
            <div class="person-sub">{{ currentRow.title }} · {{ currentRow.dept }}</div>
            <el-tag :type="currentRow.status === 'active' ? 'success' : 'info'" size="mini" effect="dark" style="margin-top:6px;">
              {{ currentRow.status === 'active' ? '在职' : '离职' }}
            </el-tag>
          </div>
        </div>
        <el-divider />
        <div class="info-section">
          <div class="section-title">基本信息</div>
          <el-descriptions :column="2" size="small" border>
            <el-descriptions-item label="性别">{{ currentRow.gender }}</el-descriptions-item>
            <el-descriptions-item label="联系方式">{{ currentRow.phone }}</el-descriptions-item>
            <el-descriptions-item label="学历">{{ currentRow.education }}</el-descriptions-item>
            <el-descriptions-item label="所学专业">{{ currentRow.major }}</el-descriptions-item>
            <el-descriptions-item label="从业年限">{{ currentRow.years }} 年</el-descriptions-item>
            <el-descriptions-item label="AI匹配状态">
              <span v-if="currentRow.ai" style="color:#52c41a;">✔ 可用于AI自动匹配</span>
              <span v-else style="color:#bbb;">暂不参与匹配</span>
            </el-descriptions-item>
          </el-descriptions>
        </div>
        <div class="info-section">
          <div class="section-title">执业资格证书</div>
          <div class="cert-list">
            <div v-for="cert in currentRow.certs" :key="cert" class="cert-row">
              <cert-tag :text="cert" tag-type="" />
              <span style="color:#52c41a;font-size:11px;">有效</span>
            </div>
          </div>
        </div>
        <div class="info-section">
          <div class="section-title">从业经历摘要</div>
          <div class="exp-text">{{ currentRow.experience }}</div>
        </div>
      </template>
      <template slot="footer">
        <el-button type="primary" size="small" @click="handleUpdate(currentRow)">编辑档案</el-button>
        <el-button size="small" @click="drawerVisible = false">关闭</el-button>
      </template>
    </enterprise-drawer>

    <!-- 新增/编辑对话框 -->
    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="600px" append-to-body>
      <el-form ref="personForm" :model="form" :rules="formRules" label-width="110px" size="small">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="姓名" prop="name">
              <el-input v-model="form.name" placeholder="请输入姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="性别" prop="gender">
              <el-select v-model="form.gender" placeholder="请选择" style="width:100%">
                <el-option label="男" value="男" />
                <el-option label="女" value="女" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="职称" prop="title">
              <el-input v-model="form.title" placeholder="如：项目经理、技术总工" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="从业年限" prop="years">
              <el-input-number v-model="form.years" :min="0" controls-position="right" style="width:100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="所属部门">
              <el-select v-model="form.dept" placeholder="请选择部门" style="width:100%">
                <el-option label="投标部" value="投标部" />
                <el-option label="工程部" value="工程部" />
                <el-option label="财务部" value="财务部" />
                <el-option label="行政部" value="行政部" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系方式">
              <el-input v-model="form.phone" placeholder="手机号" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="学历">
              <el-select v-model="form.education" placeholder="请选择" style="width:100%">
                <el-option label="本科" value="本科" />
                <el-option label="硕士" value="硕士" />
                <el-option label="博士" value="博士" />
                <el-option label="专科" value="专科" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="专业">
              <el-input v-model="form.major" placeholder="所学专业" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-divider content-position="left">执业资格证书</el-divider>
        <div v-for="(cert, idx) in form.certList" :key="idx" class="cert-form-row">
          <el-row :gutter="16">
            <el-col :span="11">
              <el-input v-model="cert.name" placeholder="证书名称" />
            </el-col>
            <el-col :span="11">
              <el-input v-model="cert.code" placeholder="注册编号" />
            </el-col>
            <el-col :span="2">
              <el-button type="text" icon="el-icon-delete" @click="removeCert(idx)" v-if="form.certList.length > 1" />
            </el-col>
          </el-row>
        </div>
        <el-button type="text" icon="el-icon-plus" @click="addCertField">添加证书</el-button>
        <el-form-item label="从业经历摘要" style="margin-top:14px;">
          <el-input v-model="form.experience" type="textarea" :rows="3" placeholder="简要描述主要项目经历（供AI投标文件生成时引用）" />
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
import { personnelList } from '../mock'
import EnterpriseDrawer from '../components/EnterpriseDrawer'
import CertTag from '../components/CertTag'
import StatsStrip from '../components/StatsStrip'

export default {
  name: 'EnterprisePersonnel',
  components: { EnterpriseDrawer, CertTag, StatsStrip },
  data() {
    return {
      /** 加载状态 */
      loading: false,
      /** 人员列表数据 */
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
        title: undefined,
        certType: undefined,
        status: undefined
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
        name: [{ required: true, message: '姓名不能为空', trigger: 'blur' }],
        gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
        title: [{ required: true, message: '职称不能为空', trigger: 'blur' }],
        years: [{ required: true, message: '从业年限不能为空', trigger: 'blur' }]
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
      if (this.queryParams.title) {
        list = list.filter(p => p.title.includes(this.queryParams.title))
      }
      if (this.queryParams.certType) {
        list = list.filter(p => p.certs.some(c => c.includes(this.queryParams.certType)))
      }
      if (this.queryParams.status) {
        list = list.filter(p => p.status === this.queryParams.status)
      }
      this.total = list.length
      return list
    },
    /** 统计信息项 */
    statsItems() {
      const active = this.list.filter(p => p.status === 'active').length
      const inactive = this.list.filter(p => p.status === 'inactive').length
      const certified = this.list.filter(p => p.certs.length > 0).length
      return [
        { label: '共', value: this.list.length },
        { label: '在职', value: active },
        { label: '离职', value: inactive },
        { label: '持证人员', value: certified }
      ]
    }
  },
  created() {
    /** 初始化加载人员列表 */
    this.getList()
  },
  methods: {
    /** 获取人员列表（当前使用mock） */
    getList() {
      this.loading = true
      this.list = JSON.parse(JSON.stringify(personnelList))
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
    /** 新增人员 */
    handleAdd() {
      this.resetForm_data()
      this.dialogTitle = '新增人员档案'
      this.dialogVisible = true
    },
    /** 编辑人员 */
    handleUpdate(row) {
      this.resetForm_data()
      const data = row || this.list.find(p => p.id === this.ids[0])
      if (data) {
        this.form = {
          ...JSON.parse(JSON.stringify(data)),
          certList: data.certs.map(c => ({ name: c, code: '' }))
        }
      }
      this.dialogTitle = '编辑人员档案'
      this.dialogVisible = true
    },
    /** 删除人员 */
    handleDelete(row) {
      const id = row.id || this.ids
      this.$modal.confirm('是否确认删除该人员档案？').then(() => {
        this.list = this.list.filter(p => p.id !== id)
        this.$modal.msgSuccess('删除成功')
      }).catch(() => {})
    },
    /** 提交表单 */
    submitForm() {
      this.$refs.personForm.validate(valid => {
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
        gender: '男',
        title: '',
        years: 0,
        dept: '',
        phone: '',
        education: '本科',
        major: '',
        experience: '',
        status: 'active',
        ai: true,
        certList: [{ name: '', code: '' }]
      }
    },
    /** 添加证书字段 */
    addCertField() {
      this.form.certList.push({ name: '', code: '' })
    },
    /** 移除证书字段 */
    removeCert(idx) {
      this.form.certList.splice(idx, 1)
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

/* 人员头部信息 */
.person-header {
  display: flex;
  align-items: center;
  gap: 14px;
  padding-bottom: 16px;
}

/* 头像 */
.avatar-lg {
  width: 52px;
  height: 52px;
  border-radius: 50%;
  background: #1c3a6e;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  font-weight: bold;
  flex-shrink: 0;
}

.person-meta {
  .person-name {
    font-size: 16px;
    font-weight: bold;
    color: #1c3a6e;
  }
  .person-sub {
    font-size: 12px;
    color: #666;
    margin-top: 4px;
  }
}

/* 信息区块 */
.info-section {
  margin-bottom: 16px;

  .section-title {
    font-size: 12px;
    font-weight: bold;
    color: #1c3a6e;
    margin-bottom: 10px;
    padding-bottom: 6px;
    border-bottom: 1px solid #f0f0f0;
  }
}

/* 证书列表行 */
.cert-list {
  .cert-row {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 8px 0;
    border-bottom: 1px dashed #f0f0f0;
    font-size: 12px;

    &:last-child {
      border-bottom: none;
    }
  }
}

/* 从业经历文本 */
.exp-text {
  font-size: 12px;
  color: #555;
  line-height: 1.8;
}

/* 证书表单行 */
.cert-form-row {
  margin-bottom: 10px;
}
</style>
