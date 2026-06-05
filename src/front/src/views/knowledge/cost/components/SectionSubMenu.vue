<template>
  <div class="sub-menu">
    <div
      v-for="menu in menus"
      :key="menu.key"
      class="sub-menu-item"
      :class="{ active: menu.key === active }"
      @click="handleClick(menu.key)"
    >
      <slot name="label" :menu="menu">
        {{ menu.label }}
      </slot>
    </div>
  </div>
</template>

<script>
export default {
  name: 'CostSectionSubMenu',
  props: {
    /** 菜单项数组 */
    menus: { type: Array, required: true },
    /** 当前激活的菜单 key */
    active: { type: String, required: true }
  },
  methods: {
    handleClick(key) {
      if (key !== this.active) {
        this.$emit('change', key)
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.sub-menu {
  display: flex;
  align-items: center;
  background: #fff;
  border: 1px solid #e0e6f0;
  border-radius: 4px 4px 0 0;
  border-bottom: none;
  padding: 0 16px;
}

.sub-menu-item {
  padding: 10px 20px;
  cursor: pointer;
  font-size: 13px;
  color: #666;
  border-bottom: 2px solid transparent;
  transition: all 0.15s;
  white-space: nowrap;

  &:hover { color: #f56c6c; }
  &.active {
    color: #f56c6c;
    font-weight: bold;
    border-bottom: 2px solid #f56c6c;
  }
}
</style>
