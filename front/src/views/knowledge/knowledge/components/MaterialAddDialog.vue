<template>
  <!-- 新增素材弹窗，字段对齐后端BidKnowledgeItem -->
  <el-dialog title="新增素材" :visible.sync="dialogVisible" width="480px" @close="handleClose">
    <el-form :model="form" label-width="90px" size="small">
      <el-row :gutter="16">
        <el-col :span="12">
          <el-form-item label="素材名称" required>
            <el-input v-model="form.title" placeholder="请输入素材名称" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="素材类型" required>
            <el-select v-model="form.materialType" style="width:100%">
              <el-option v-for="t in materialTypes" :key="t" :label="t" :value="t" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="有效期至">
            <el-date-picker v-model="form.validUntil" type="date" value-format="yyyy-MM-dd" placeholder="选择日期" style="width:100%" />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="上传文件" required>
            <el-upload action="#" :auto-upload="false" :limit="1">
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
/** 素材类型列表（对齐后端materialType字段） */
const MATERIAL_TYPES = ['营业执照', '资质证书', '财务报表', '业绩证明', '人员证书', '其他']

export default {
  name: 'MaterialAddDialog',
  props: { visible: { type: Boolean, default: false } },
  data() {
    return {
      /** 素材类型列表 */
      materialTypes: MATERIAL_TYPES,
      /** 表单数据，字段名对齐后端BidKnowledgeItem */
      form: { title: '', materialType: '', validUntil: '' }
    }
  },
  computed: {
    /** 双向绑定visible */
    dialogVisible: { get() { return this.visible }, set(val) { this.$emit('update:visible', val) } }
  },
  methods: {
    /** 提交表单，校验素材名称和类型必填 */
    handleSubmit() {
      if (!this.form.title || !this.form.materialType) { this.$message.warning('请填写素材名称和类型'); return }
      this.$emit('submit', this.form)
      this.dialogVisible = false
    },
    /** 关闭弹窗 */
    handleClose() { this.dialogVisible = false }
  }
}
</script>
