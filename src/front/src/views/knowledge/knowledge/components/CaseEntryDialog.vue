<template>
  <!-- 入案例库弹窗：将中标项目档案入库为案例 -->
  <el-dialog title="案例入库" :visible.sync="dialogVisible" width="580px" :close-on-click-modal="false" @close="handleClose">
    <el-form v-if="archive" :model="form" label-width="100px" size="small">
      <el-row :gutter="16">
        <el-col :span="12">
          <el-form-item label="案例名称">
            <el-input v-model="form.title" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="所属行业">
            <el-select v-model="form.industry" style="width:100%">
              <el-option v-for="ind in industryList" :key="ind" :label="ind" :value="ind" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="案例亮点说明" required>
            <el-input v-model="form.highlight" type="textarea" :rows="4" placeholder="请填写本案例的评分亮点、创新点、评分策略等..." />
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
    <div slot="footer">
      <el-button type="primary" size="small" @click="handleSubmit">确认入库</el-button>
      <el-button size="small" @click="handleClose">取消</el-button>
    </div>
  </el-dialog>
</template>

<script>
/** 行业列表常量（对齐后端industry字段） */
const INDUSTRY_LIST = ['政府/公共服务', '医疗卫生', '金融', '制造业', '交通运输', 'IT/科技', '大数据/AI', '建筑工程']

export default {
  name: 'CaseEntryDialog',
  props: {
    /** 弹窗是否可见 */
    visible: { type: Boolean, default: false },
    /** 来源档案数据 */
    archive: { type: Object, default: null }
  },
  data() {
    return {
      /** 行业列表 */
      industryList: INDUSTRY_LIST,
      /** 表单数据，字段名对齐后端BidKnowledgeItem */
      form: { title: '', industry: '', highlight: '' }
    }
  },
  computed: {
    /** 双向绑定visible */
    dialogVisible: {
      get() { return this.visible },
      set(val) { this.$emit('update:visible', val) }
    }
  },
  watch: {
    /** 当档案数据变化时，初始化表单（title来自档案的title） */
    archive(val) {
      if (val) {
        this.form = {
          title: val.title ? val.title.replace('项目', '优秀案例') : '',
          industry: val.industry || '',
          highlight: ''
        }
      }
    }
  },
  methods: {
    /** 提交入库，校验必填项 */
    handleSubmit() {
      if (!this.form.highlight) {
        this.$message.warning('请填写案例亮点说明')
        return
      }
      this.$emit('submit', this.form)
      this.dialogVisible = false
    },

    /** 关闭弹窗 */
    handleClose() {
      this.dialogVisible = false
    }
  }
}
</script>
