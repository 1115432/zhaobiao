<template>
  <!-- 新增/编辑竞争对手弹窗，字段对齐后端BidCompetitor -->
  <el-dialog :title="rival ? '编辑竞争对手档案' : '新增竞争对手档案'" :visible.sync="dialogVisible" width="580px" @close="handleClose">
    <el-form :model="form" label-width="110px" size="small">
      <el-row :gutter="16">
        <el-col :span="12">
          <el-form-item label="企业名称" required>
            <el-input v-model="form.companyName" placeholder="请输入企业名称" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="所属行业" required>
            <el-select v-model="form.industry" style="width:100%">
              <el-option label="IT/科技" value="IT/科技" />
              <el-option label="大数据/AI" value="大数据/AI" />
              <el-option label="建筑工程" value="建筑工程" />
              <el-option label="其他" value="其他" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="竞争关系类型">
            <el-select v-model="form.competitionType" style="width:100%">
              <el-option label="直接竞争" value="DIRECT" />
              <el-option label="间接竞争" value="INDIRECT" />
              <el-option label="潜在竞争" value="POTENTIAL" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="企业性质">
            <el-input v-model="form.companyNature" placeholder="如：央企/民企/外企" />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="竞争优势">
            <el-input v-model="form.advantage" type="textarea" :rows="3" placeholder="请填写该对手的竞争优势..." />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="竞争劣势">
            <el-input v-model="form.weakness" type="textarea" :rows="3" placeholder="请填写该对手的竞争劣势..." />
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
  name: 'RivalEditDialog',
  props: {
    /** 弹窗是否可见 */
    visible: { type: Boolean, default: false },
    /** 竞争对手数据（编辑时传入） */
    rival: { type: Object, default: null }
  },
  data() {
    return {
      /** 表单数据，字段名对齐后端BidCompetitor */
      form: { companyName: '', industry: '', competitionType: '', companyNature: '', advantage: '', weakness: '' }
    }
  },
  computed: {
    /** 双向绑定visible */
    dialogVisible: { get() { return this.visible }, set(val) { this.$emit('update:visible', val) } }
  },
  watch: {
    /** 当竞争对手数据变化时，初始化表单 */
    rival(val) {
      if (val) {
        this.form = {
          companyName: val.companyName || '',
          industry: val.industry || '',
          competitionType: val.competitionType || '',
          companyNature: val.companyNature || '',
          advantage: val.advantage || '',
          weakness: val.weakness || ''
        }
      } else {
        this.form = { companyName: '', industry: '', competitionType: '', companyNature: '', advantage: '', weakness: '' }
      }
    }
  },
  methods: {
    /** 提交表单，校验企业名称必填 */
    handleSubmit() {
      if (!this.form.companyName) { this.$message.warning('请输入企业名称'); return }
      this.$emit('submit', this.form)
      this.dialogVisible = false
    },
    /** 关闭弹窗 */
    handleClose() { this.dialogVisible = false }
  }
}
</script>
