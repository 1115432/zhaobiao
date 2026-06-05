<template>
  <!-- 企业基本信息页面：查看与编辑企业标识、资质、系统参数 -->
  <div class="app-container enterprise-info">
    <!-- 页面标题栏 -->
    <div class="page-header">
      <div class="page-title">企业基本信息</div>
      <div v-if="!isEditing">
        <el-button type="primary" size="small" icon="el-icon-edit" @click="enterEdit">编辑信息</el-button>
      </div>
    </div>

    <!-- 查看模式 -->
    <div v-if="!isEditing" class="content-area">
      <!-- 企业标识与基本信息卡片 -->
      <el-card shadow="never" class="info-card">
        <div slot="header" class="card-header">
          <span class="card-title">企业标识与基本信息</span>
          <el-tag type="success" size="mini" effect="dark">信息完整</el-tag>
        </div>
        <div class="card-body">
          <!-- Logo与基本信息 -->
          <div class="logo-row">
            <div class="logo-section">
              <div class="label-text">企业Logo</div>
              <div class="logo-box">
                <div v-if="form.logo" class="logo-img-wrap">
                  <el-image :src="form.logo" fit="contain" class="logo-img" />
                </div>
                <div v-else class="logo-placeholder">
                  <i class="el-icon-office-building"></i>
                  <span>企业Logo</span>
                </div>
              </div>
            </div>
            <div class="form-grid">
              <div class="form-item">
                <label>企业全称</label>
                <div class="view-val">{{ form.fullName }}</div>
              </div>
              <div class="form-item">
                <label>统一社会信用代码</label>
                <div class="view-val">{{ form.creditCode }}</div>
              </div>
              <div class="form-item">
                <label>企业注册地址</label>
                <div class="view-val">{{ form.regAddress }}</div>
              </div>
              <div class="form-item">
                <label>办公地址</label>
                <div class="view-val">{{ form.officeAddress }}</div>
              </div>
            </div>
          </div>
          <el-divider />
          <!-- 联系信息 -->
          <div class="form-grid">
            <div class="form-item">
              <label>法定代表人</label>
              <div class="view-val">{{ form.legalPerson }}</div>
            </div>
            <div class="form-item">
              <label>对外联系人</label>
              <div class="view-val">{{ form.contactPerson }}</div>
            </div>
            <div class="form-item">
              <label>联系电话</label>
              <div class="view-val">{{ form.contactPhone }}</div>
            </div>
            <div class="form-item">
              <label>企业邮箱</label>
              <div class="view-val">{{ form.email }}</div>
            </div>
            <div class="form-item">
              <label>传真号码</label>
              <div class="view-val">{{ form.fax }}</div>
            </div>
            <div class="form-item">
              <label>邮政编码</label>
              <div class="view-val">{{ form.postalCode }}</div>
            </div>
          </div>
        </div>
      </el-card>

      <!-- 资质与行业信息卡片 -->
      <el-card shadow="never" class="info-card">
        <div slot="header" class="card-header">
          <span class="card-title">资质与行业信息</span>
        </div>
        <div class="card-body">
          <div class="form-grid">
            <div class="form-item">
              <label>企业类型</label>
              <div class="view-val">{{ form.companyType }}</div>
            </div>
            <div class="form-item">
              <label>成立日期</label>
              <div class="view-val">{{ form.foundedDate }}</div>
            </div>
            <div class="form-item">
              <label>主营业务</label>
              <div class="view-val">{{ form.mainBusiness }}</div>
            </div>
            <div class="form-item">
              <label>主要资质等级</label>
              <div class="view-val">
                <el-tag size="small" effect="light">{{ form.qualificationLevel }}</el-tag>
              </div>
            </div>
            <div class="form-item full">
              <label>企业简介（投标文件自动引用）</label>
              <div class="view-val intro-text">{{ form.introduction }}</div>
            </div>
          </div>
        </div>
      </el-card>

      <!-- 系统使用信息卡片 -->
      <el-card shadow="never" class="info-card">
        <div slot="header" class="card-header">
          <span class="card-title">系统使用信息</span>
        </div>
        <div class="card-body">
          <div class="form-grid">
            <div class="form-item">
              <label>证书到期预警提前天数</label>
              <div class="view-val">{{ form.certWarningDays }} 天</div>
            </div>
            <div class="form-item">
              <label>最后修改时间</label>
              <div class="view-val">{{ form.lastModifyTime }}</div>
            </div>
            <div class="form-item">
              <label>修改人</label>
              <div class="view-val">{{ form.lastModifier }}</div>
            </div>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 编辑模式 -->
    <div v-else class="content-area">
      <el-form ref="editForm" :model="form" :rules="rules" label-width="160px" size="small">
        <!-- 企业标识与基本信息 -->
        <el-card shadow="never" class="info-card">
          <div slot="header" class="card-header">
            <span class="card-title">企业标识与基本信息</span>
          </div>
          <div class="card-body">
            <div class="logo-row">
              <div class="logo-section">
                <div class="label-text">企业Logo</div>
                <div class="logo-box" @click="handleLogoUpload">
                  <div v-if="form.logo" class="logo-img-wrap">
                    <el-image :src="form.logo" fit="contain" class="logo-img" />
                  </div>
                  <div v-else class="logo-placeholder">
                    <i class="el-icon-office-building"></i>
                    <span>点击更换</span>
                  </div>
                </div>
              </div>
              <div class="form-grid">
                <el-form-item label="企业全称" prop="fullName" class="grid-item">
                  <el-input v-model="form.fullName" placeholder="请输入企业全称" />
                </el-form-item>
                <el-form-item label="统一社会信用代码" prop="creditCode" class="grid-item">
                  <el-input v-model="form.creditCode" placeholder="请输入统一社会信用代码" />
                </el-form-item>
                <el-form-item label="企业注册地址" prop="regAddress" class="grid-item">
                  <el-input v-model="form.regAddress" placeholder="请输入企业注册地址" />
                </el-form-item>
                <el-form-item label="办公地址" class="grid-item">
                  <el-input v-model="form.officeAddress" placeholder="请输入办公地址" />
                </el-form-item>
              </div>
            </div>
            <el-divider />
            <div class="form-grid">
              <el-form-item label="法定代表人" class="grid-item">
                <el-input v-model="form.legalPerson" placeholder="请输入法定代表人" />
              </el-form-item>
              <el-form-item label="对外联系人" prop="contactPerson" class="grid-item">
                <el-input v-model="form.contactPerson" placeholder="请输入对外联系人" />
              </el-form-item>
              <el-form-item label="联系电话" prop="contactPhone" class="grid-item">
                <el-input v-model="form.contactPhone" placeholder="请输入联系电话" />
              </el-form-item>
              <el-form-item label="企业邮箱" class="grid-item">
                <el-input v-model="form.email" placeholder="请输入企业邮箱" />
              </el-form-item>
              <el-form-item label="传真号码" class="grid-item">
                <el-input v-model="form.fax" placeholder="请输入传真号码" />
              </el-form-item>
              <el-form-item label="邮政编码" class="grid-item">
                <el-input v-model="form.postalCode" placeholder="请输入邮政编码" />
              </el-form-item>
            </div>
          </div>
        </el-card>

        <!-- 资质与行业信息 -->
        <el-card shadow="never" class="info-card">
          <div slot="header" class="card-header">
            <span class="card-title">资质与行业信息</span>
          </div>
          <div class="card-body">
            <div class="form-grid">
              <el-form-item label="企业类型" class="grid-item">
                <el-select v-model="form.companyType" placeholder="请选择企业类型">
                  <el-option label="有限责任公司" value="有限责任公司" />
                  <el-option label="股份有限公司" value="股份有限公司" />
                  <el-option label="国有企业" value="国有企业" />
                  <el-option label="合伙企业" value="合伙企业" />
                </el-select>
              </el-form-item>
              <el-form-item label="成立日期" class="grid-item">
                <el-date-picker v-model="form.foundedDate" type="date" value-format="yyyy-MM-dd" placeholder="选择成立日期" style="width:100%" />
              </el-form-item>
              <el-form-item label="主营业务" class="grid-item">
                <el-input v-model="form.mainBusiness" placeholder="请输入主营业务" />
              </el-form-item>
              <el-form-item label="主要资质等级" class="grid-item">
                <el-input v-model="form.qualificationLevel" placeholder="请输入主要资质等级" />
              </el-form-item>
              <el-form-item label="企业简介（投标文件自动引用）" class="grid-item full-item">
                <el-input v-model="form.introduction" type="textarea" :rows="5" placeholder="请输入企业简介" />
              </el-form-item>
            </div>
          </div>
        </el-card>

        <!-- 系统参数设置 -->
        <el-card shadow="never" class="info-card">
          <div slot="header" class="card-header">
            <span class="card-title">系统参数设置</span>
          </div>
          <div class="card-body">
            <el-form-item label="证书到期预警提前天数" prop="certWarningDays">
              <el-input-number v-model="form.certWarningDays" :min="1" :max="365" controls-position="right" />
              <span style="margin-left:8px;color:#666;">天</span>
            </el-form-item>
          </div>
        </el-card>
      </el-form>

      <!-- 底部操作栏 -->
      <div class="edit-footer">
        <el-button type="primary" size="small" @click="saveEdit">保存修改</el-button>
        <el-button size="small" @click="cancelEdit">取消</el-button>
      </div>
    </div>
  </div>
</template>

<script>
import { enterpriseInfo } from '../mock'

export default {
  name: 'EnterpriseInfo',
  data() {
    return {
      /** 是否处于编辑模式 */
      isEditing: false,
      /** 表单数据 */
      form: {},
      /** 表单校验规则 */
      rules: {
        fullName: [{ required: true, message: '企业全称不能为空', trigger: 'blur' }],
        creditCode: [{ required: true, message: '统一社会信用代码不能为空', trigger: 'blur' }],
        regAddress: [{ required: true, message: '企业注册地址不能为空', trigger: 'blur' }],
        contactPerson: [{ required: true, message: '对外联系人不能为空', trigger: 'blur' }],
        contactPhone: [{ required: true, message: '联系电话不能为空', trigger: 'blur' }],
        certWarningDays: [{ required: true, message: '预警天数不能为空', trigger: 'blur' }]
      }
    }
  },
  created() {
    /** 初始化：加载企业信息 */
    this.loadData()
  },
  methods: {
    /** 加载企业信息数据（当前使用mock） */
    loadData() {
      this.form = JSON.parse(JSON.stringify(enterpriseInfo))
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
          this.$modal.msgSuccess('企业信息已保存')
          this.isEditing = false
        }
      })
    },
    /** 处理Logo上传 */
    handleLogoUpload() {
      this.$message.info('Logo上传功能待后端接口对接')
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
  margin: -20px -20px 20px;
}

.page-title {
  font-size: 16px;
  font-weight: bold;
  color: #1c3a6e;
  border-left: 4px solid #1c3a6e;
  padding-left: 10px;
}

/* 内容区域 */
.content-area {
  padding-bottom: 20px;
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

  .full-item {
    grid-column: 1 / -1;
  }
}

/* 查看模式值 */
.view-val {
  font-size: 13px;
  color: #333;
  padding: 6px 0;
  min-height: 32px;
}

/* Logo行布局 */
.logo-row {
  display: flex;
  gap: 24px;
  margin-bottom: 20px;
  align-items: flex-start;
}

.logo-section {
  flex-shrink: 0;

  .label-text {
    font-size: 12px;
    color: #666;
    margin-bottom: 6px;
  }
}

/* Logo容器 */
.logo-box {
  width: 80px;
  height: 80px;
  border: 2px dashed #d9d9d9;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  background: #fafafa;

  &:hover {
    border-color: #4a7fc1;
  }
}

.logo-img-wrap {
  width: 76px;
  height: 76px;
}

.logo-img {
  width: 76px;
  height: 76px;
}

/* Logo占位符 */
.logo-placeholder {
  text-align: center;
  color: #bbb;
  font-size: 12px;

  i {
    font-size: 24px;
    display: block;
    margin-bottom: 4px;
  }
}

/* 企业简介文本 */
.intro-text {
  line-height: 1.8;
  color: #555;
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
