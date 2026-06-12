<!--
  ModelSelector.vue - 模型选择器组件
  下拉选择DeepSeek/GLM/Kimi三种大语言模型
-->
<template>
  <div class="model-selector">
    <!-- 触发按钮 -->
    <div :class="['model-btn', { open: showDropdown }]" @click="toggleDropdown">
      <div :class="['model-icon-mini', currentModelInfo.cls]">{{ currentModelInfo.icon }}</div>
      <span class="model-name">{{ currentModelInfo.name }}</span>
      <span class="arrow">▼</span>
    </div>
    <!-- 下拉面板 -->
    <div v-show="showDropdown" class="model-dropdown">
      <div class="model-dropdown-header">选择大语言模型</div>
      <div
        v-for="(m, key) in MODEL_MAP"
        :key="key"
        :class="['model-option', { selected: currentModel === key }]"
        @click="selectModel(key)"
      >
        <div :class="['model-icon', m.cls]">{{ m.icon }}</div>
        <div class="model-info">
          <h4>{{ m.name }}</h4>
          <p>{{ m.desc }}</p>
          <span :class="['tag', m.tagCls]">{{ m.name }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { MODEL_MAP } from '@/utils/helpers'
import { useToast } from '@/composables/useToast'

const props = defineProps({
  /** 当前选中的模型key */
  currentModel: { type: String, default: 'deepseek' }
})

const emit = defineEmits(['update:currentModel', 'change'])

const { showToast } = useToast()
const showDropdown = ref(false)

/* 当前模型信息 */
const currentModelInfo = computed(() => MODEL_MAP[props.currentModel] || MODEL_MAP.deepseek)

/**
 * 切换下拉面板显示状态
 */
function toggleDropdown() {
  showDropdown.value = !showDropdown.value
}

/**
 * 选择模型 - 通知父组件更新
 * @param {string} key - 模型标识
 */
function selectModel(key) {
  emit('update:currentModel', key)
  emit('change', key)
  showDropdown.value = false
  showToast('已切换至 ' + MODEL_MAP[key].name)
}

/**
 * 点击外部关闭下拉面板
 */
function handleClickOutside(e) {
  if (!e.target.closest('.model-selector')) {
    showDropdown.value = false
  }
}

onMounted(() => document.addEventListener('click', handleClickOutside))
onUnmounted(() => document.removeEventListener('click', handleClickOutside))
</script>

<style scoped>
.model-selector { position: relative; }
.model-btn { padding: 8px 16px; border-radius: 12px; background: var(--blue-light); color: var(--blue); font-size: 13px; font-weight: 600; display: flex; align-items: center; gap: 8px; border: 1px solid var(--blue-border); cursor: pointer; }
.model-btn:hover { background: #dbeafe; }
.model-btn .arrow { font-size: 10px; transition: transform .2s; }
.model-btn.open .arrow { transform: rotate(180deg); }
.model-icon-mini { width: 24px; height: 24px; border-radius: 6px; display: flex; align-items: center; justify-content: center; font-size: 11px; font-weight: 700; }
.model-icon-mini.deepseek { background: #dbeafe; color: #1e40af; }
.model-icon-mini.glm { background: #d1fae5; color: #065f46; }
.model-icon-mini.kimi { background: #ede9fe; color: #5b21b6; }
.model-name { font-size: 13px; }
.model-dropdown { position: absolute; top: calc(100% + 6px); left: 0; width: 320px; background: var(--panel); border: 1px solid var(--line); border-radius: 14px; box-shadow: 0 12px 32px rgba(15,23,42,.12); z-index: 100; overflow: hidden; }
.model-dropdown-header { padding: 12px 16px; border-bottom: 1px solid var(--line); font-size: 12px; color: var(--muted); font-weight: 600; }
.model-option { padding: 14px 16px; display: flex; align-items: flex-start; gap: 12px; cursor: pointer; transition: background .15s; }
.model-option:hover { background: #f8fafc; }
.model-option.selected { background: var(--blue-light); }
.model-icon { width: 36px; height: 36px; border-radius: 10px; display: flex; align-items: center; justify-content: center; font-size: 16px; flex-shrink: 0; }
.model-icon.deepseek { background: #dbeafe; color: #1e40af; }
.model-icon.glm { background: #d1fae5; color: #065f46; }
.model-icon.kimi { background: #ede9fe; color: #5b21b6; }
.model-info h4 { font-size: 14px; margin-bottom: 2px; }
.model-info p { font-size: 12px; color: var(--muted); line-height: 1.4; }
.model-info .tag { display: inline-block; padding: 1px 6px; border-radius: 4px; font-size: 10px; font-weight: 600; margin-top: 4px; }
</style>
