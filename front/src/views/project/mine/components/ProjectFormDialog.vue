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
          <el-form-item label="负责人">
            <el-input value="创建人即为项目负责人" disabled />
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
            <el-select v-model="form.deptId" placeholder="请选择部门" style="width: 100%;">
              <el-option
                v-for="d in deptOptions"
                :key="d.deptId"
                :label="d.deptName"
                :value="d.deptId"
              />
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
import { createProject, updateProject } from '@/api/project'
import { listDept } from '@/api/system/dept'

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
        priority: '中',
        deptId: '',
        description: ''
      },
      /** 部门下拉选项 */
      deptOptions: [],
      /** 表单校验规则 */
      rules: {
        name: [{ required: true, message: '请输入项目名称', trigger: 'blur' }],
        client: [{ required: true, message: '请输入招标单位', trigger: 'blur' }],
        deadline: [{ required: true, message: '请选择截止日期', trigger: 'change' }]
      },
      /** 提交中 */
      submitting: false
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
          priority: val.priority || '中',
          deptId: val.deptId || '',
          description: val.description || ''
        }
      } else {
        this.resetForm()
      }
    }
  },
  created() {
    this.loadDeptOptions()
  },
  methods: {
    /** 加载部门下拉选项 */
    loadDeptOptions() {
      listDept().then(res => {
        this.deptOptions = (res.data || []).filter(d => d.status === '0')
      }).catch(() => {
        this.deptOptions = []
      })
    },

    /** 提交表单 */
    handleSubmit() {
      this.$refs.form.validate(valid => {
        if (!valid) return
        this.submitting = true
        // 构造后端字段（ownerOrg=client, budget=数字, deptId=Long）
        const data = {
          projectName: this.form.name,
          ownerOrg: this.form.client,
          budget: this.form.budget ? Number(this.form.budget) : null,
          deadline: this.form.deadline ? this.form.deadline + ' 00:00:00' : null,
          priority: this.form.priority,
          deptId: this.form.deptId ? Number(this.form.deptId) : null,
          description: this.form.description
        }

        const promise = this.isEdit
          ? updateProject(this.project.id, data)
          : createProject(data)

        promise.then(() => {
          this.$message.success(this.isEdit ? '项目修改成功' : '项目创建成功')
          this.$emit('saved', { ...this.form })
          this.handleClose()
        }).catch(() => {
          this.$message.error(this.isEdit ? '修改失败，请重试' : '创建失败，请重试')
        }).finally(() => {
          this.submitting = false
        })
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
        priority: '中',
        deptId: '',
        description: ''
      }
    }
  }
}
</script>
