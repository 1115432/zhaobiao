<template>
  <!-- 新增/编辑分类弹窗，字段对齐后端BidTemplateCategory -->
  <el-dialog :title="category ? '编辑分类' : '新增分类'" :visible.sync="dialogVisible" width="460px" @close="handleClose">
    <el-form :model="form" label-width="90px" size="small">
      <el-row :gutter="16">
        <el-col :span="12">
          <el-form-item label="分类名称" required>
            <el-input v-model="form.categoryName" placeholder="请输入分类名称" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="关联行业" required>
            <el-select v-model="form.industry" style="width:100%">
              <el-option v-for="ind in industryList" :key="ind" :label="ind" :value="ind" />
            <!-- 行业列表与知识库一致 -->
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="分类说明">
            <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请填写分类适用场景说明..." />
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
/** 行业列表常量（对齐后端industry字段） */
const INDUSTRY_LIST = ['政府/公共服务', '医疗卫生', '金融', '制造业', '交通运输', 'IT/科技', '大数据/AI', '建筑工程']

export default {
  name: 'CategoryEditDialog',
  props: {
    visible: { type: Boolean, default: false },
    category: { type: Object, default: null }
  },
  data() {
    return {
      /** 行业列表 */
      industryList: INDUSTRY_LIST,
      /** 表单数据，字段名对齐后端BidTemplateCategory */
      form: { categoryName: '', industry: '', description: '' }
    }
  },
  computed: {
    dialogVisible: { get() { return this.visible }, set(val) { this.$emit('update:visible', val) } }
  },
  watch: {
    /** 当分类数据变化时，初始化表单 */
    category(val) {
      if (val) { this.form = { categoryName: val.categoryName || '', industry: val.industry || '', description: val.description || '' } }
      else { this.form = { categoryName: '', industry: '', description: '' } }
    }
  },
  methods: {
    /** 提交表单，校验分类名称和关联行业必填 */
    handleSubmit() {
      if (!this.form.categoryName || !this.form.industry) { this.$message.warning('请填写分类名称和关联行业'); return }
      this.$emit('submit', this.form)
      this.dialogVisible = false
    },
    /** 关闭弹窗 */
    handleClose() { this.dialogVisible = false }
  }
}
</script>
