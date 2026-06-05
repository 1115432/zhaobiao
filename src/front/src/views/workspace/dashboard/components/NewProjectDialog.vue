<template>
  <!-- 新建项目弹窗：填写并提交新招投标项目信息 -->
  <el-dialog
    title="新建招投标项目"
    :visible="visible"
    width="640px"
    append-to-body
    @close="handleClose"
  >
    <el-form ref="form" :model="form" :rules="rules" label-width="88px" size="small">
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="项目名称" prop="name">
            <el-input v-model="form.name" placeholder="请输入项目名称" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="项目编号" prop="code">
            <el-input v-model="form.code" placeholder="如 TBD-2026-XX-001" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="招标单位" prop="owner">
            <el-input v-model="form.owner" placeholder="请输入招标单位" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="预算金额（万元）" prop="budget">
            <el-input v-model="form.budget" placeholder="请输入预算金额" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="投标截止日期" prop="deadline">
            <el-date-picker
              v-model="form.deadline"
              type="date"
              value-format="yyyy-MM-dd"
              placeholder="选择截止日期"
              style="width: 100%;"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="项目负责人" prop="manager">
            <el-select v-model="form.manager" placeholder="请选择" style="width: 100%;">
              <el-option label="张三（项目经理）" value="张三" />
              <el-option label="李明（项目经理）" value="李明" />
              <el-option label="王芳（投标专员）" value="王芳" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="项目类型">
            <el-select v-model="form.type" style="width: 100%;">
              <el-option label="信息化建设" value="信息化建设" />
              <el-option label="软件开发" value="软件开发" />
              <el-option label="系统集成" value="系统集成" />
              <el-option label="咨询服务" value="咨询服务" />
              <el-option label="运维服务" value="运维服务" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="项目备注">
            <el-input
              v-model="form.remark"
              type="textarea"
              :rows="3"
              placeholder="请输入项目备注信息（选填）"
            />
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>

    <div slot="footer">
      <el-button type="primary" size="small" @click="handleSubmit">创建项目</el-button>
      <el-button size="small" @click="handleClose">取 消</el-button>
    </div>
  </el-dialog>
</template>

<script>
export default {
  name: 'NewProjectDialog',
  props: {
    /** 弹窗显示控制 */
    visible: { type: Boolean, default: false }
  },
  data() {
    return {
      /** 表单数据 */
      form: {
        name: '',
        code: '',
        owner: '',
        budget: '',
        deadline: '',
        manager: '',
        type: '信息化建设',
        remark: ''
      },
      /** 表单校验规则 */
      rules: {
        name:     [{ required: true, message: '请输入项目名称', trigger: 'blur' }],
        code:     [{ required: true, message: '请输入项目编号', trigger: 'blur' }],
        owner:    [{ required: true, message: '请输入招标单位', trigger: 'blur' }],
        deadline: [{ required: true, message: '请选择截止日期', trigger: 'change' }],
        manager:  [{ required: true, message: '请选择负责人', trigger: 'change' }]
      }
    }
  },
  methods: {
    /** 提交新建项目表单 */
    handleSubmit() {
      this.$refs.form.validate(valid => {
        if (!valid) return
        // 模拟提交成功
        this.$emit('created', this.form.name)
        this.handleClose()
      })
    },

    /** 关闭弹窗并重置表单 */
    handleClose() {
      this.$refs.form && this.$refs.form.resetFields()
      this.$emit('update:visible', false)
    }
  }
}
</script>
