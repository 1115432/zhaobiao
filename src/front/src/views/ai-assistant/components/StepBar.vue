<template>
  <!-- 步骤条组件：步骤导航 -->
  <div class="step-bar">
    <div
      v-for="(step, idx) in steps"
      :key="step.key"
      class="step"
      :class="{ done: currentStep > idx, active: currentStep === idx, disabled: !canGo(idx) }"
      @click="handleStepClick(idx)"
    >
      <span class="step-num">{{ currentStep > idx ? '✓' : idx + 1 }}</span>
      <span class="step-label">{{ step.label }}</span>
      <div v-if="idx < steps.length - 1" class="step-line" :class="{ done: currentStep > idx }" />
    </div>
  </div>
</template>

<script>
/**
 * 步骤条组件
 * 支持步骤导航，带前置校验
 */
export default {
  name: 'StepBar',
  props: {
    /** 步骤列表 [{key, label}] */
    steps: { type: Array, default: () => [] },
    /** 当前步骤索引 */
    currentStep: { type: Number, default: 0 },
    /** 最大允许到达的步骤索引（用于校验） */
    maxReached: { type: Number, default: 0 }
  },
  methods: {
    /** 判断是否可以跳转到指定步骤 */
    canGo(idx) {
      return idx <= this.maxReached
    },
    /** 处理步骤点击 */
    handleStepClick(idx) {
      if (this.canGo(idx)) {
        this.$emit('update:currentStep', idx)
        this.$emit('change', idx)
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.step-bar {
  background: #fff;
  border-bottom: 1px solid #dce3ef;
  padding: 12px 24px;
  display: flex;
  align-items: center;
  border-radius: 4px;
  margin-bottom: 16px;
}
.step {
  display: flex;
  align-items: center;
  flex: 1;
  cursor: pointer;
  &:hover .step-label { opacity: 0.75; }
  &.disabled { cursor: not-allowed; opacity: 0.5; }
}
.step-num {
  width: 24px; height: 24px; border-radius: 50%;
  background: #e0e6f0; color: #999; font-size: 12px; font-weight: 700;
  display: flex; align-items: center; justify-content: center; flex-shrink: 0;
}
.step-label { font-size: 12px; color: #999; margin-left: 6px; white-space: nowrap; }
.step.done .step-num { background: #27a65a; color: #fff; }
.step.done .step-label { color: #27a65a; }
.step.active .step-num { background: #e07b3a; color: #fff; }
.step.active .step-label { color: #e07b3a; font-weight: 700; }
.step-line { flex: 1; height: 2px; background: #e0e6f0; margin: 0 8px; }
.step-line.done { background: #27a65a; }
</style>
