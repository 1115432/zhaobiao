<template>
  <!-- 文件上传区域面板 -->
  <section class="panel upload-section" :class="{ collapsed: isCollapsed }">
    <!-- 上传区头部：标题 + 展开/收起按钮 -->
    <div class="upload-header">
      <h2>
        <span class="icon-upload">📄</span>
        文件上传
      </h2>
      <!-- 收起状态下显示展开按钮 -->
      <button v-if="isCollapsed" class="upload-toggle" @click="toggleCollapse">
        展开上传
      </button>
    </div>

    <!-- 上传区主体内容 -->
    <div class="upload-body">
      <!-- 拖拽/点击上传区域 -->
      <div
        class="drop-zone"
        :class="{ dragover: isDragover }"
        @click="triggerFileInput"
        @dragover.prevent="isDragover = true"
        @dragleave="isDragover = false"
        @drop.prevent="handleDrop"
      >
        <div class="icon-big">📁</div>
        <p><strong>拖拽 Word 文件到这里，或点击选择文件</strong></p>
        <p class="hint">支持 .docx 和 .doc 格式，文件上传后将自动开始 AI 分析</p>
        <input
          ref="fileInputRef"
          type="file"
          accept=".docx,.doc"
          style="display: none"
          @change="handleFileChange"
        />
      </div>

      <!-- 已上传文件信息展示 -->
      <div v-if="fileName" class="file-info show">
        <span>📎</span>
        <span class="fname">{{ fileName }}</span>
        <span class="fsize">{{ fileSize }}</span>
        <button class="remove-btn" @click="removeFile">移除</button>
      </div>
    </div>
  </section>
</template>

<script setup>
/**
 * UploadSection组件
 * 负责Word文件(.docx)的上传功能
 * 支持拖拽上传和点击选择，上传后自动收起并触发分析流程
 */
import { ref } from 'vue'
import { showToast } from '@/composables/useToast'
import { formatFileSize } from '@/utils/helpers'

/** 组件事件定义 */
const emit = defineEmits(['file-uploaded'])

/** 文件输入框DOM引用 */
const fileInputRef = ref(null)
/** 上传区是否收起 */
const isCollapsed = ref(false)
/** 拖拽悬停状态 */
const isDragover = ref(false)
/** 已上传文件名 */
const fileName = ref('')
/** 已上传文件大小（格式化后） */
const fileSize = ref('')

/**
 * 触发文件选择对话框
 * 点击上传区域时调用隐藏的file input
 */
function triggerFileInput() {
  fileInputRef.value?.click()
}

/**
 * 处理文件选择变更
 * 从file input获取选中文件并处理
 */
function handleFileChange() {
  const file = fileInputRef.value?.files?.[0]
  if (file) processFile(file)
}

/**
 * 处理拖拽放下事件
 * 从拖拽数据中获取文件并处理
 * @param {DragEvent} e - 拖拽事件对象
 */
function handleDrop(e) {
  isDragover.value = false
  const file = e.dataTransfer?.files?.[0]
  if (file) processFile(file)
}

/**
 * 处理文件上传
 * 校验文件格式，显示文件信息，收起上传区并触发分析
 * @param {File} file - 上传的文件对象
 */
function processFile(file) {
  /* 校验文件格式必须为.docx或.doc */
  if (!file.name.endsWith('.docx') && !file.name.endsWith('.doc')) {
    showToast('请上传 .docx 或 .doc 格式的 Word 文件', 'warn')
    return
  }
  /* 显示文件信息 */
  fileName.value = file.name
  fileSize.value = formatFileSize(file.size)
  /* 延迟收起上传区，触发文件上传完成事件（携带File原始对象供后端上传） */
  setTimeout(() => {
    isCollapsed.value = true
    emit('file-uploaded', { name: file.name, size: file.size, file })
  }, 600)
}

/**
 * 移除已上传文件
 * 清空文件信息和file input，恢复上传区展开状态
 */
function removeFile() {
  if (fileInputRef.value) fileInputRef.value.value = ''
  fileName.value = ''
  fileSize.value = ''
  isCollapsed.value = false
}

/**
 * 切换上传区展开/收起状态
 */
function toggleCollapse() {
  isCollapsed.value = !isCollapsed.value
}

/**
 * 重置上传区状态（供父组件调用）
 * 清空文件信息，恢复初始状态
 */
function reset() {
  removeFile()
}

/** 暴露reset方法给父组件 */
defineExpose({ reset, isCollapsed })
</script>

<style scoped>
/* 上传区面板过渡动画 */
.upload-section {
  transition: all 0.3s ease;
}

/* 收起状态：限制最大高度隐藏内容 */
.upload-section.collapsed {
  max-height: 56px;
  overflow: hidden;
}

/* 上传区头部布局 */
.upload-header {
  padding: 16px 20px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid var(--line);
}

.upload-header h2 {
  font-size: 16px;
  display: flex;
  align-items: center;
  gap: 8px;
}

/* 上传图标容器 */
.icon-upload {
  width: 32px;
  height: 32px;
  background: var(--blue-light);
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--blue);
  font-size: 16px;
}

/* 展开/收起按钮 */
.upload-toggle {
  padding: 6px 14px;
  border-radius: 10px;
  background: #f1f5f9;
  color: var(--muted);
  font-size: 12px;
  cursor: pointer;
  border: none;
}

/* 收起时隐藏主体内容 */
.upload-section.collapsed .upload-body {
  display: none;
}

.upload-body {
  padding: 24px 20px;
}

/* 拖拽上传区域样式 */
.drop-zone {
  border: 2px dashed var(--line);
  border-radius: var(--radius);
  padding: 40px 20px;
  text-align: center;
  color: var(--muted);
  transition: all 0.2s;
  background: #fafbfd;
  cursor: pointer;
}

/* 拖拽悬停和鼠标悬停高亮 */
.drop-zone:hover,
.drop-zone.dragover {
  border-color: var(--blue);
  background: var(--blue-light);
  color: var(--blue);
}

/* 大图标样式 */
.icon-big {
  font-size: 36px;
  margin-bottom: 12px;
  color: var(--blue);
  opacity: 0.6;
}

.drop-zone p { margin: 6px 0; font-size: 13px; }
.drop-zone .hint { font-size: 12px; color: #94a3b8; }

/* 已上传文件信息条 */
.file-info {
  margin-top: 14px;
  padding: 12px 16px;
  background: var(--green-light);
  border: 1px solid var(--green-border);
  border-radius: 12px;
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 13px;
}

.file-info .fname { font-weight: 600; color: var(--green); flex: 1; }
.file-info .fsize { color: var(--muted); font-size: 12px; }

/* 移除文件按钮 */
.remove-btn {
  padding: 4px 10px;
  border-radius: 8px;
  background: #fef2f2;
  color: var(--danger);
  font-size: 12px;
  cursor: pointer;
  border: none;
}
</style>
