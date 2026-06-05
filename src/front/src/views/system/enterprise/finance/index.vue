<template>
  <!-- 财务信息维护页面：管理企业财务信息，含权限保护、文件上传 -->
  <div class="app-container enterprise-finance">
    <!-- 页面标题栏 -->
    <div class="page-header">
      <div class="page-title">财务信息维护</div>
      <div v-if="!isEditing" style="display:flex;gap:8px;align-items:center;">
        <el-tag type="warning" size="mini" effect="plain">🔒 仅财务人员/管理员可操作</el-tag>
        <el-button type="primary" size="small" icon="el-icon-edit" @click="enterEdit">编辑财务信息</el-button>
      </div>
      <div v-else>
        <el-tag type="warning" size="mini" effect="plain">🔒 编辑模式</el-tag>
      </div>
    </div>

    <!-- 权限提示 -->
    <div class="perm-notice">
      <i class="el-icon-lock"></i>
      <span>本模块数据属于敏感财务信息，仅财务人员和系统管理员可查看完整内容及执行编辑操作。</span>
    </div>

    <!-- 查看模式 -->
    <div v-if="!isEditing">
      <!-- 基本财务信息卡片 -->
      <el-card shadow="never" class="info-card">
        <div slot="header" class="card-header">
          <span class="card-title">基本财务信息</span>
        </div>
        <div class="card-body">
          <div class="form-grid">
            <div class="form-item">
              <label>年营业额（2023年度）</label>
              <div class="view-val">¥{{ form.revenue2023.toLocaleString() }} 万元</div>
            </div>
            <div class="form-item">
              <label>年营业额（2024年度）</label>
              <div class="view-val">¥{{ form.revenue2024.toLocaleString() }} 万元</div>
            </div>
            <div class="form-item">
              <label>注册资本</label>
              <div class="view-val">{{ form.registeredCapital.toLocaleString() }} 万元</div>
            </div>
            <div class="form-item">
              <label>实缴资本</label>
              <div class="view-val">{{ form.paidCapital.toLocaleString() }} 万元</div>
            </div>
            <div class="form-item">
              <label>资产总额</label>
              <div class="view-val">¥{{ form.totalAssets.toLocaleString() }} 万元</div>
            </div>
            <div class="form-item">
              <label>净资产</label>
              <div class="view-val">¥{{ form.netAssets.toLocaleString() }} 万元</div>
            </div>
          </div>
        </div>
      </el-card>

      <!-- 银行账户信息卡片 -->
      <el-card shadow="never" class="info-card">
        <div slot="header" class="card-header">
          <span class="card-title">银行账户信息</span>
        </div>
        <div class="card-body">
          <div class="form-grid">
            <div class="form-item">
              <label>开户银行</label>
              <div class="view-val">{{ form.bankName }}</div>
            </div>
            <div class="form-item">
              <label>银行账号</label>
              <div class="view-val">
                <span v-if="acctRevealed">{{ form.bankAccount }}</span>
                <span v-else class="mask-text">{{ maskedAccount }}</span>
                <el-button type="text" size="mini" @click="acctRevealed = !acctRevealed">
                  {{ acctRevealed ? '隐藏账号' : '查看完整账号' }}
                </el-button>
              </div>
            </div>
            <div class="form-item">
              <label>开户行行号</label>
              <div class="view-val">{{ form.bankCode }}</div>
            </div>
            <div class="form-item">
              <label>纳税人识别号</label>
              <div class="view-val">{{ form.taxId }}</div>
            </div>
            <div class="form-item">
              <label>一般纳税人资格</label>
              <div class="view-val">{{ form.taxpayerType }}</div>
            </div>
            <div class="form-item">
              <label>税率类型</label>
              <div class="view-val">{{ form.taxRate }}</div>
            </div>
          </div>
        </div>
      </el-card>

      <!-- 财务附件文件卡片 -->
      <el-card shadow="never" class="info-card">
        <div slot="header" class="card-header">
          <span class="card-title">财务附件文件</span>
          <el-button size="mini" icon="el-icon-plus" @click="openUploadDialog">上传文件</el-button>
        </div>
        <div class="card-body">
          <el-table :data="form.files" size="small">
            <el-table-column label="文件名称" min-width="200">
              <template slot-scope="scope">
                <i :class="scope.row.ext === 'pdf' ? 'el-icon-document' : 'el-icon-s-grid'" style="margin-right:6px;"></i>
                {{ scope.row.name }}
              </template>
            </el-table-column>
            <el-table-column label="文件类型" prop="type" width="120" />
            <el-table-column label="年度" prop="year" width="80" />
            <el-table-column label="上传时间" prop="uploaded" width="110" />
            <el-table-column label="上传人" prop="uploader" width="100" />
            <el-table-column label="操作" width="130" align="center">
              <template slot-scope="scope">
                <el-button size="mini" type="text">预览</el-button>
                <el-button size="mini" type="text">下载</el-button>
                <el-button size="mini" type="text" style="color:#ff4d4f" @click="handleDeleteFile(scope.row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-card>

      <!-- 更新记录卡片 -->
      <el-card shadow="never" class="info-card">
        <div slot="header" class="card-header">
          <span class="card-title">更新记录</span>
        </div>
        <div class="card-body">
          <el-table :data="form.updateLogs" size="small">
            <el-table-column label="修改时间" prop="time" width="160" />
            <el-table-column label="修改内容" prop="content" />
            <el-table-column label="操作人" prop="operator" width="140" />
          </el-table>
        </div>
      </el-card>
    </div>

    <!-- 编辑模式 -->
    <div v-else>
      <el-form ref="editForm" :model="form" :rules="rules" label-width="170px" size="small">
        <!-- 基本财务信息 -->
        <el-card shadow="never" class="info-card">
          <div slot="header" class="card-header">
            <span class="card-title">基本财务信息</span>
          </div>
          <div class="card-body">
            <div class="form-grid">
              <el-form-item label="年营业额（2023年度，万元）" prop="revenue2023" class="grid-item">
                <el-input-number v-model="form.revenue2023" :min="0" controls-position="right" style="width:100%" />
              </el-form-item>
              <el-form-item label="年营业额（2024年度，万元）" prop="revenue2024" class="grid-item">
                <el-input-number v-model="form.revenue2024" :min="0" controls-position="right" style="width:100%" />
              </el-form-item>
              <el-form-item label="注册资本（万元）" prop="registeredCapital" class="grid-item">
                <el-input-number v-model="form.registeredCapital" :min="0" controls-position="right" style="width:100%" />
              </el-form-item>
              <el-form-item label="实缴资本（万元）" prop="paidCapital" class="grid-item">
                <el-input-number v-model="form.paidCapital" :min="0" controls-position="right" style="width:100%" />
              </el-form-item>
              <el-form-item label="资产总额（万元）" class="grid-item">
                <el-input-number v-model="form.totalAssets" :min="0" controls-position="right" style="width:100%" />
              </el-form-item>
              <el-form-item label="净资产（万元）" class="grid-item">
                <el-input-number v-model="form.netAssets" :min="0" controls-position="right" style="width:100%" />
              </el-form-item>
            </div>
          </div>
        </el-card>

        <!-- 银行账户信息 -->
        <el-card shadow="never" class="info-card">
          <div slot="header" class="card-header">
            <span class="card-title">银行账户信息</span>
          </div>
          <div class="card-body">
            <div class="form-grid">
              <el-form-item label="开户银行" prop="bankName" class="grid-item">
                <el-input v-model="form.bankName" placeholder="请输入开户银行" />
              </el-form-item>
              <el-form-item label="银行账号" prop="bankAccount" class="grid-item">
                <el-input v-model="form.bankAccount" placeholder="请输入银行账号" />
              </el-form-item>
              <el-form-item label="开户行行号" class="grid-item">
                <el-input v-model="form.bankCode" placeholder="请输入开户行行号" />
              </el-form-item>
              <el-form-item label="纳税人识别号" class="grid-item">
                <el-input v-model="form.taxId" placeholder="请输入纳税人识别号" />
              </el-form-item>
              <el-form-item label="一般纳税人资格" class="grid-item">
                <el-select v-model="form.taxpayerType" style="width:100%">
                  <el-option label="是（一般纳税人）" value="是（一般纳税人）" />
                  <el-option label="否（小规模纳税人）" value="否（小规模纳税人）" />
                </el-select>
              </el-form-item>
              <el-form-item label="税率类型" class="grid-item">
                <el-select v-model="form.taxRate" style="width:100%">
                  <el-option label="增值税 9%（建筑服务）" value="增值税 9%（建筑服务）" />
                  <el-option label="增值税 6%" value="增值税 6%" />
                  <el-option label="增值税 3%" value="增值税 3%" />
                </el-select>
              </el-form-item>
            </div>
          </div>
        </el-card>
      </el-form>

      <!-- 底部操作栏 -->
      <div class="edit-footer">
        <el-button type="primary" size="small" @click="saveEdit">保存修改</el-button>
        <el-button size="small" @click="cancelEdit">取消</el-button>
      </div>
    </div>

    <!-- 上传文件对话框 -->
    <el-dialog title="上传财务文件" :visible.sync="uploadDialogVisible" width="420px" append-to-body>
      <el-form label-width="90px" size="small">
        <el-form-item label="文件类型" required>
          <el-select v-model="uploadForm.type" style="width:100%">
            <el-option label="年度审计报告" value="年度审计报告" />
            <el-option label="年度财务报表" value="年度财务报表" />
            <el-option label="资产负债表" value="资产负债表" />
            <el-option label="利润表" value="利润表" />
            <el-option label="现金流量表" value="现金流量表" />
            <el-option label="银行流水" value="银行流水" />
            <el-option label="其他财务文件" value="其他财务文件" />
          </el-select>
        </el-form-item>
        <el-form-item label="所属年度" required>
          <el-select v-model="uploadForm.year" style="width:100%">
            <el-option label="2025年" value="2025年" />
            <el-option label="2024年" value="2024年" />
            <el-option label="2023年" value="2023年" />
            <el-option label="2022年" value="2022年" />
          </el-select>
        </el-form-item>
        <el-form-item label="上传文件">
          <el-upload action="#" :auto-upload="false" :limit="1" accept=".pdf,.xlsx,.xls">
            <el-button size="small" icon="el-icon-upload2">点击选择文件</el-button>
            <div slot="tip" style="font-size:11px;color:#999;">支持 PDF、Excel，单文件不超过20MB</div>
          </el-upload>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button size="small" @click="uploadDialogVisible = false">取消</el-button>
        <el-button type="primary" size="small" @click="submitUpload">确认上传</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { financeInfo } from '../mock'

export default {
  name: 'EnterpriseFinance',
  data() {
    return {
      /** 是否处于编辑模式 */
      isEditing: false,
      /** 表单数据 */
      form: {},
      /** 银行账号是否已显示 */
      acctRevealed: false,
      /** 上传对话框是否可见 */
      uploadDialogVisible: false,
      /** 上传表单数据 */
      uploadForm: {
        type: '年度审计报告',
        year: '2024年'
      },
      /** 表单校验规则 */
      rules: {
        revenue2023: [{ required: true, message: '年营业额不能为空', trigger: 'blur' }],
        revenue2024: [{ required: true, message: '年营业额不能为空', trigger: 'blur' }],
        registeredCapital: [{ required: true, message: '注册资本不能为空', trigger: 'blur' }],
        paidCapital: [{ required: true, message: '实缴资本不能为空', trigger: 'blur' }],
        bankName: [{ required: true, message: '开户银行不能为空', trigger: 'blur' }],
        bankAccount: [{ required: true, message: '银行账号不能为空', trigger: 'blur' }]
      }
    }
  },
  computed: {
    /** 银行账号脱敏显示 */
    maskedAccount() {
      if (!this.form.bankAccount) return ''
      const acct = this.form.bankAccount
      if (acct.length > 8) {
        return acct.substring(0, 4) + ' **** **** ' + acct.substring(acct.length - 4)
      }
      return acct
    }
  },
  created() {
    /** 初始化加载财务信息 */
    this.loadData()
  },
  methods: {
    /** 加载财务信息数据（当前使用mock） */
    loadData() {
      this.form = JSON.parse(JSON.stringify(financeInfo))
    },
    /** 进入编辑模式 */
    enterEdit() {
      this.isEditing = true
    },
    /** 取消编辑 */
    cancelEdit() {
      this.isEditing = false
      this.loadData()
    },
    /** 保存编辑 */
    saveEdit() {
      this.$refs.editForm.validate(valid => {
        if (valid) {
          // TODO: 调用API保存
          this.$modal.msgSuccess('财务信息已保存')
          this.isEditing = false
        }
      })
    },
    /** 打开上传对话框 */
    openUploadDialog() {
      this.uploadDialogVisible = true
    },
    /** 提交上传 */
    submitUpload() {
      // TODO: 调用API上传
      this.$modal.msgSuccess('文件上传成功')
      this.uploadDialogVisible = false
    },
    /** 删除财务文件 */
    handleDeleteFile(row) {
      this.$modal.confirm('是否确认删除该文件？').then(() => {
        this.form.files = this.form.files.filter(f => f.id !== row.id)
        this.$modal.msgSuccess('删除成功')
      }).catch(() => {})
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

/* 权限提示 */
.perm-notice {
  background: #fff2f0;
  border: 1px solid #ffa39e;
  border-radius: 4px;
  padding: 10px 14px;
  font-size: 12px;
  color: #cf1322;
  margin-bottom: 16px;
  display: flex;
  align-items: center;
  gap: 6px;
}

/* 信息卡片 */
.info-card {
  margin-bottom: 16px;
  border: 1px solid #e0e6f0;

  .card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  .card-title {
    font-size: 14px;
    font-weight: bold;
    color: #1c3a6e;
  }
}

/* 表单网格布局 */
.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0 24px;
}

/* 查看模式值 */
.view-val {
  font-size: 13px;
  color: #333;
  padding: 6px 0;
  min-height: 32px;
}

/* 银行账号脱敏样式 */
.mask-text {
  letter-spacing: 4px;
  color: #bbb;
}

/* 编辑模式网格项 */
.grid-item {
  margin-bottom: 18px;
}

/* 编辑底部操作栏 */
.edit-footer {
  padding: 16px 20px;
  background: #fff;
  border-top: 1px solid #e0e6f0;
  display: flex;
  gap: 8px;
}
</style>
