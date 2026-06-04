<template>
  <!-- 上传/更新行业标准弹窗，字段对齐后端BidKnowledgeItem -->
  <el-dialog title="上传 / 更新行业标准" :visible.sync="dialogVisible" width="480px" @close="handleClose">
    <el-form :model="form" label-width="90px" size="small">
      <el-row :gutter="16">
        <el-col :span="12">
          <el-form-item label="标准名称" required>
            <el-input v-model="form.title" placeholder="请输入标准全称" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="标准编号" required>
            <el-input v-model="form.standardCode" placeholder="如 GB/T 22239-2019" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="适用行业">
            <el-select v-model="form.industry" style="width:100%">
              <el-option label="IT/信息安全" value="IT/信息安全" />
              <el-option label="建筑工程" value="建筑工程" />
              <el-option label="政府/IT" value="政府/IT" />
              <el-option label="医疗卫生" value="医疗卫生" />
              <el-option label="电子政务" value="电子政务" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="上传文件" required>
            <el-upload action="#" :auto-upload="false" :limit="1" accept=".pdf,.doc,.docx">
              <el-button size="small">选择文件</el-button>
            </el-upload>
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
    <div slot="footer">
      <el-button type="primary" size="small" @click="handleSubmit">确认上传</el-button>
      <el-button size="small" @click="handleClose">取消</el-button>
    </div>
  </el-dialog>
</template>

<script>
export default {
  name: 'StandardUploadDialog',
  props: { visible: { type: Boolean, default: false } },
  data() {
    return {
      /** 表单数据，字段名对齐后端BidKnowledgeItem */
      form: { title: '', standardCode: '', industry: '' }
    }
  },
  computed: {
    /** 双向绑定visible */
    dialogVisible: { get() { return this.visible }, set(val) { this.$emit('update:visible', val) } }
  },
  methods: {
    /** 提交表单，校验标准名称和编号必填 */
    handleSubmit() {
      if (!this.form.title || !this.form.standardCode) { this.$message.warning('请填写标准名称和编号'); return }
      this.$emit('submit', this.form)
      this.dialogVisible = false
    },
    /** 关闭弹窗 */
    handleClose() { this.dialogVisible = false }
  }
}
</script>
