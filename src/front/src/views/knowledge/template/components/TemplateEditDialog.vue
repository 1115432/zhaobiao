<template>
  <!-- 新增/编辑模板弹窗，字段对齐后端BidTemplate -->
  <el-dialog :title="templateData ? '编辑模板' : '新增模板'" :visible.sync="dialogVisible" width="620px" @close="handleClose">
    <el-form :model="form" label-width="90px" size="small">
      <el-row :gutter="16">
        <el-col :span="12">
          <el-form-item label="模板名称" required>
            <el-input v-model="form.templateName" placeholder="请输入模板名称" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="模板分类" required>
            <el-select v-model="form.categoryId" style="width:100%">
              <el-option v-for="c in categoryList" :key="c.id" :label="c.categoryName" :value="c.id" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="模板类型">
            <el-select v-model="form.templateType" style="width:100%">
              <el-option label="标准模板" value="标准模板" />
              <el-option label="案例模板" value="案例模板" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="状态">
            <el-select v-model="form.status" style="width:100%">
              <el-option label="启用" value="ACTIVE" />
              <el-option label="停用" value="DISABLED" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="模板说明">
            <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请填写模板用途、适用场景、核心章节说明..." />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="上传文件" required>
            <el-upload action="#" :auto-upload="false" :limit="1" accept=".docx,.doc,.pdf">
              <el-button size="small">选择文件</el-button>
              <span slot="tip" class="el-upload__tip" style="margin-left:8px">支持 .docx / .doc / .pdf 格式</span>
            </el-upload>
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
    <div slot="footer">
      <el-button type="primary" size="small" @click="handleSubmit">保存</el-button>
      <el-button size="small" @click="handleClose">取消</el-button>
    </div>
  </el-dialog>
</template>

<script>
export default {
  name: 'TemplateEditDialog',
  props: {
    /** 弹窗是否可见 */
    visible: { type: Boolean, default: false },
    /** 模板数据（编辑时传入） */
    templateData: { type: Object, default: null },
    /** 分类列表 */
    categoryList: { type: Array, default: () => [] }
  },
  data() {
    return {
      /** 表单数据，字段名对齐后端BidTemplate */
      form: { templateName: '', categoryId: '', templateType: '标准模板', status: 'ACTIVE', description: '' }
    }
  },
  computed: {
    /** 双向绑定visible */
    dialogVisible: { get() { return this.visible }, set(val) { this.$emit('update:visible', val) } }
  },
  watch: {
    /** 当模板数据变化时，初始化表单 */
    templateData(val) {
      if (val) {
        this.form = {
          templateName: val.templateName || '',
          categoryId: val.categoryId || '',
          templateType: val.templateType || '标准模板',
          status: val.status || 'ACTIVE',
          description: val.description || ''
        }
      } else {
        this.form = { templateName: '', categoryId: '', templateType: '标准模板', status: 'ACTIVE', description: '' }
      }
    }
  },
  methods: {
    /** 提交表单，校验模板名称和分类必填 */
    handleSubmit() {
      if (!this.form.templateName || !this.form.categoryId) { this.$message.warning('请填写模板名称和分类'); return }
      this.$emit('submit', this.form)
      this.dialogVisible = false
    },
    /** 关闭弹窗 */
    handleClose() { this.dialogVisible = false }
  }
}
</script>
