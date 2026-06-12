<!--
  RuleEditModal.vue - Rule编辑弹窗
  新增/编辑Rule规则配置
  字段名已对齐后端DTO：ruleName/ruleContent/priority
-->
<template>
  <div class="modal-mask" @click.self="$emit('close')">
    <div class="modal">
      <div class="modal-header">
        <h3>{{ isEdit ? '✏️ 编辑 Rule' : '📋 新增 Rule' }}</h3>
        <button class="btn btn-secondary" @click="$emit('close')">×</button>
      </div>
      <div class="modal-body">
        <!-- 规则名称 - 对应后端ruleName -->
        <div class="form-group">
          <label>规则名称 *</label>
          <input v-model="form.ruleName" type="text" placeholder="例如：禁止输出敏感信息">
        </div>
        <div class="form-row">
          <!-- 优先级 - 对应后端priority -->
          <div class="form-group">
            <label>优先级</label>
            <select v-model="form.priority">
              <option value="high">高</option>
              <option value="medium">中</option>
              <option value="low">低</option>
            </select>
          </div>
        </div>
        <!-- 规则内容 - 对应后端ruleContent -->
        <div class="form-group">
          <label>规则内容 *</label>
          <textarea v-model="form.ruleContent" placeholder="详细描述该规则的约束条件与执行逻辑"></textarea>
          <div class="form-hint">规则在对话中按优先级从高到低依次应用，高优先级规则可覆盖低优先级</div>
        </div>
      </div>
      <div class="modal-footer">
        <button class="btn btn-secondary" @click="$emit('close')">取消</button>
        <button class="btn btn-primary-amber" @click="onSave">保存</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, computed, watch } from 'vue'
import { useToast } from '@/composables/useToast'

const props = defineProps({
  /** 编辑时的Rule数据，null表示新增 */
  rule: { type: Object, default: null }
})

const emit = defineEmits(['close', 'save'])
const { showToast } = useToast()

/* 是否为编辑模式 */
const isEdit = computed(() => !!props.rule)

/* 表单数据 - 字段名与后端RuleCreateDTO/RuleUpdateDTO一致 */
const form = reactive({ ruleName: '', priority: 'medium', ruleContent: '' })

/**
 * 监听rule变化，填充表单
 * 将后端RuleVO字段映射到表单
 */
watch(() => props.rule, (val) => {
  if (val) {
    form.ruleName = val.ruleName || ''
    form.priority = val.priority || 'medium'
    form.ruleContent = val.ruleContent || ''
  } else {
    /* 新增模式重置表单 */
    form.ruleName = ''; form.priority = 'medium'; form.ruleContent = ''
  }
}, { immediate: true })

/**
 * 保存配置 - 校验表单并通知父组件
 * emit的data字段名与后端DTO完全一致
 */
function onSave() {
  if (!form.ruleName.trim() || !form.ruleContent.trim()) { showToast('请填写规则名称和内容', 'warn'); return }
  emit('save', {
    ruleName: form.ruleName.trim(),
    priority: form.priority,
    ruleContent: form.ruleContent.trim()
  })
}
</script>
