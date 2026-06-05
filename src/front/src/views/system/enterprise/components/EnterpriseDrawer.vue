<template>
  <!-- 企业信息模块通用右侧抽屉组件 -->
  <el-drawer
    :title="title"
    :visible.sync="visible"
    :size="drawerWidth"
    :before-close="handleClose"
    :wrapper-closable="false"
    custom-class="enterprise-drawer"
  >
    <div class="drawer-body">
      <slot></slot>
    </div>
    <div class="drawer-footer" v-if="showFooter">
      <slot name="footer">
        <el-button size="small" @click="handleClose">关闭</el-button>
      </slot>
    </div>
  </el-drawer>
</template>

<script>
export default {
  name: 'EnterpriseDrawer',
  props: {
    /** 抽屉标题 */
    title: { type: String, default: '' },
    /** 是否显示抽屉 */
    visible: { type: Boolean, default: false },
    /** 抽屉宽度 */
    drawerWidth: { type: String, default: '480px' },
    /** 是否显示底部按钮区 */
    showFooter: { type: Boolean, default: true }
  },
  methods: {
    /** 关闭抽屉 */
    handleClose() {
      this.$emit('update:visible', false)
      this.$emit('close')
    }
  }
}
</script>

<style lang="scss" scoped>
/* 抽屉主体区域 */
.drawer-body {
  padding: 16px 20px;
  overflow-y: auto;
  height: calc(100% - 60px);
}

/* 底部按钮区 */
.drawer-footer {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 12px 20px;
  border-top: 1px solid #e0e6f0;
  background: #fff;
  display: flex;
  gap: 8px;
}
</style>
