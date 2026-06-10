<template>

  <!-- 编辑知识库弹窗：提交字段对齐 RagKbCreateRequest -->

  <el-dialog

    title="编辑知识库"

    :visible.sync="dialogVisible"

    width="520px"

    :close-on-click-modal="false"

    append-to-body

    @close="handleClose"

  >

    <el-form ref="formRef" :model="form" :rules="rules" label-width="90px" size="small">

      <el-form-item label="知识库名称" prop="name">

        <el-input v-model="form.name" placeholder="请输入名称" maxlength="50" />

      </el-form-item>

      <el-form-item label="描述">

        <el-input v-model="form.description" type="textarea" :rows="3" placeholder="知识库用途说明" />

      </el-form-item>

      <el-form-item label="属性" prop="attr">

        <el-select v-model="form.attr" placeholder="请选择属性" style="width:100%">

          <el-option v-for="a in attrOptions" :key="a.value" :label="a.label" :value="a.value" />

        </el-select>

      </el-form-item>

      <el-form-item label="图标">

        <el-select v-model="form.icon" placeholder="选择图标" style="width:120px">

          <el-option v-for="item in iconOptions" :key="item" :label="item" :value="item" />

        </el-select>

      </el-form-item>

      <el-form-item label="图标颜色">

        <el-color-picker v-model="form.iconColor" />

      </el-form-item>

    </el-form>

    <div slot="footer">

      <el-button size="small" @click="dialogVisible = false">取消</el-button>

      <el-button type="primary" size="small" @click="handleSubmit">保存</el-button>

    </div>

  </el-dialog>

</template>



<script>

import { KB_ATTR_OPTIONS, KB_ICON_OPTIONS, attrToValue } from '@/constants/rag'



export default {

  name: 'EditKbDialog',

  props: {

    /** 弹窗是否可见 */

    visible: { type: Boolean, default: false },

    /** 待编辑的知识库数据 */

    kbData: { type: Object, default: null }

  },

  data() {

    return {

      attrOptions: KB_ATTR_OPTIONS,

      iconOptions: KB_ICON_OPTIONS,

      form: {

        id: null,

        name: '',

        description: '',

        attr: 'global',

        icon: '📚',

        iconColor: '#8a5fc8'

      },

      rules: {

        name: [{ required: true, message: '请输入知识库名称', trigger: 'blur' }],

        attr: [{ required: true, message: '请选择属性', trigger: 'change' }]

      }

    }

  },

  computed: {

    /** 双向绑定 visible */

    dialogVisible: {

      get() { return this.visible },

      set(val) { this.$emit('update:visible', val) }

    }

  },

  watch: {

    kbData: {

      immediate: true,

      handler(val) {

        if (val) {

          this.form = {

            id: val.id,

            name: val.name,

            description: val.description || '',

            attr: val.attrValue || attrToValue(val.attr),

            icon: val.icon || '📚',

            iconColor: val.iconColor || '#8a5fc8'

          }

        }

      }

    }

  },

  methods: {

    /** 关闭弹窗 */

    handleClose() {

      this.$nextTick(() => {

        if (this.$refs.formRef) this.$refs.formRef.clearValidate()

      })

    },



    /** 校验并提交编辑 */

    handleSubmit() {

      this.$refs.formRef.validate(valid => {

        if (!valid) return

        this.$emit('submit', {

          ...this.form,

          attrValue: this.form.attr

        })

        this.dialogVisible = false

      })

    }

  }

}

</script>

