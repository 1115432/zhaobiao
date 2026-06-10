<template>
  <!-- 环形评分圆：conic-gradient 进度 + 内圆白底，保证正圆不变形 -->
  <div class="score-circle" :style="circleStyle">
    <div class="score-inner">
      <span class="score-num">{{ score }}</span>
      <span class="score-total">/100</span>
    </div>
  </div>
</template>

<script>
/**
 * 环形评分圆组件
 * 根据分数动态计算 conic-gradient 角度，修复固定角度导致的显示问题
 */
export default {
  name: 'ScoreCircle',
  props: {
    /** 分数 0-100 */
    score: { type: Number, default: 0 },
    /** 进度条颜色 */
    color: { type: String, default: '#27a65a' }
  },
  computed: {
    /**
     * 外圆 conic-gradient 样式
     * @returns {Object}
     */
    circleStyle() {
      const deg = Math.min(100, Math.max(0, this.score)) * 3.6
      return {
        background: `conic-gradient(${this.color} 0deg ${deg}deg, #e0e6f0 ${deg}deg)`
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.score-circle {
  width: 64px;
  height: 64px;
  min-width: 64px;
  min-height: 64px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  box-sizing: border-box;
}
.score-inner {
  width: 50px;
  height: 50px;
  min-width: 50px;
  min-height: 50px;
  border-radius: 50%;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-direction: column;
  box-sizing: border-box;
}
.score-num { font-size: 18px; font-weight: 700; color: #1c3a6e; line-height: 1; }
.score-total { font-size: 10px; color: #aaa; }
</style>
