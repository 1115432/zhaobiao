<template>
  <!-- 新建/编辑项目弹窗：填写并提交项目信息 -->
  <el-dialog
    :title="isEdit ? '编辑项目' : '新建招投标项目'"
    :visible="visible"
    width="640px"
    append-to-body
    @close="handleClose"
  >
    <el-form ref="form" :model="form" :rules="rules" label-width="100px" size="small">
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="项目编号" prop="code">
            <el-input v-model="form.code" placeholder="系统自动生成" :disabled="isEdit" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="项目名称" prop="name">
            <el-input v-model="form.name" placeholder="请输入项目名称" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="招标单位" prop="client">
            <el-input v-model="form.client" placeholder="请输入招标单位" />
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
          <el-form-item label="负责人" prop="manager">
            <el-select v-model="form.manager" placeholder="请选择" style="width: 100%;">
              <el-option label="李明（项目经理）" value="李明" />
              <el-option label="王丽华（项目经理）" value="王丽华" />
              <el-option label="陈伟（项目经理）" value="陈伟" />
              <el-option label="张明（项目经理）" value="张明" />
              <el-option label="赵阳（项目经理）" value="赵阳" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="优先级">
            <el-select v-model="form.priority" style="width: 100%;">
              <el-option label="高" value="高" />
              <el-option label="中" value="中" />
              <el-option label="低" value="低" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="所属部门">
            <el-select v-model="form.dept" style="width: 100%;">
              <el-option label="交通事业部" value="交通事业部" />
              <el-option label="能源事业部" value="能源事业部" />
              <el-option label="环保事业部" value="环保事业部" />
              <el-option label="智慧城市事业部" value="智慧城市事业部" />
              <el-option label="技术中心" value="技术中心" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="项目摘要">
            <el-input
              v-model="form.description"
              type="textarea"
              :rows="3"
              placeholder="请输入项目描述信息（选填）"
            />
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>

    <div slot="footer">
      <el-button type="primary" size="small" @click="handleSubmit">
        {{ isEdit ? '保存修改' : '创建项目' }}
      </el-button>
      <el-button size="small" @click="handleClose">取 消</el-button>
    </div>
  </el-dialog>
</template>

<script>
export default {
  name: 'ProjectFormDialog',
  props: {
    /** 弹窗显示控制 */
    visible: { type: Boolean, default: false },
    /** 编辑目标项目（null 表示新建） */
    project: { type: Object, default: null }
  },
  data() {
    return {
      /** 表单数据 */
      form: {
        code: '',
        name: '',
        client: '',
        budget: '',
        deadline: '',
        manager: '',
        priority: '中',
        dept: '',
        description: ''
      },
      /** 表单校验规则 */
      rules: {
        name: [{ required: true, message: '请输入项目名称', trigger: 'blur' }],
        client: [{ required: true, message: '请输入招标单位', trigger: 'blur' }],
        deadline: [{ required: true, message: '请选择截止日期', trigger: 'change' }],
        manager: [{ required: true, message: '请选择负责人', trigger: 'change' }]
      }
    }
  },
  computed: {
    /** 是否编辑模式 */
    isEdit() {
      return this.project !== null
    }
  },
  watch: {
    /** 项目变化时填充表单 */
    project(val) {
      if (val) {
        this.form = {
          code: val.code || '',
          name: val.name || '',
          client: val.client || '',
          budget: val.budget || '',
          deadline: val.deadline || '',
          manager: val.manager || '',
          priority: val.priority || '中',
          dept: val.dept || '',
          description: val.description || ''
        }
      } else {
        this.resetForm()
      }
    }
  },
  methods: {
    /** 提交表单 */
    handleSubmit() {
      this.$refs.form.validate(valid => {
        if (!valid) return
        // 模拟提交成功
        this.$emit('saved', { ...this.form })
        this.handleClose()
      })
    },

    /** 关闭弹窗并重置表单 */
    handleClose() {
      this.$refs.form && this.$refs.form.resetFields()
      this.resetForm()
      this.$emit('update:visible', false)
    },

    /** 重置表单数据 */
    resetForm() {
      this.form = {
        code: '',
        name: '',
        client: '',
        budget: '',
        deadline: '',
        manager: '',
        priority: '中',
        dept: '',
        description: ''
      }
    }
  }
}
</script>
