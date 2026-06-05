<template>
  <!-- 档案详情弹窗：查看历史项目档案的完整信息 -->
  <el-dialog title="档案详情" :visible.sync="dialogVisible" width="720px" :close-on-click-modal="false" @close="handleClose">
    <div v-if="archive" class="detail-content">
      <!-- 基本信息网格，字段对齐后端BidKnowledgeItem -->
      <div class="info-grid">
        <div class="info-item">
          <span class="info-label">项目名称</span>
          <span class="info-value name-value">{{ archive.title }}</span>
        </div>
        <div class="info-item">
          <span class="info-label">所属行业</span>
          <span class="info-value">{{ archive.industry }}</span>
        </div>
        <div class="info-item">
          <span class="info-label">归档状态</span>
          <span class="info-value">
            <el-tag :type="statusTagMap[archive.status]" size="mini">{{ statusLabelMap[archive.status] || archive.status }}</el-tag>
          </span>
        </div>
        <div class="info-item">
          <span class="info-label">引用次数</span>
          <span class="info-value">{{ archive.refCount }}</span>
        </div>
        <div class="info-item">
          <span class="info-label">归档时间</span>
          <span class="info-value">{{ archive.createTime }}</span>
        </div>
      </div>

      <!-- 归档说明 -->
      <div class="section">
        <h4 class="section-title">归档说明</h4>
        <p class="section-text">{{ archive.highlight }}</p>
      </div>

      <!-- 关联文件 -->
      <div class="section">
        <h4 class="section-title">关联文件</h4>
        <div class="file-list">
          <span v-if="archive.fileName" class="file-btn" @click="handleDownload(archive.fileName)">
            <i class="el-icon-document" /> {{ archive.fileName }}
          </span>
          <span v-else class="no-file">暂无关联文件</span>
        </div>
      </div>
    </div>

    <div slot="footer">
      <el-button v-if="archive && archive.status === 'APPROVED'" type="primary" size="small" @click="handleToCase">入案例库</el-button>
      <el-button size="small" @click="handleClose">关闭</el-button>
    </div>
  </el-dialog>
</template>

<script>
export default {
  name: 'ArchiveDetailDialog',
  props: {
    /** 弹窗是否可见 */
    visible: { type: Boolean, default: false },
    /** 档案数据对象 */
    archive: { type: Object, default: null }
  },
  data() {
    return {
      /** 状态中文映射（对齐后端status枚举） */
      statusLabelMap: { APPROVED: '中标', REJECTED: '未中标', IN_REVIEW: '审核中', DISABLED: '已停用' },
      /** 状态Tag颜色映射 */
      statusTagMap: { APPROVED: 'success', REJECTED: 'danger', IN_REVIEW: 'warning', DISABLED: 'info' }
    }
  },
  computed: {
    /** 双向绑定visible */
    dialogVisible: {
      get() { return this.visible },
      set(val) { this.$emit('update:visible', val) }
    }
  },
  methods: {
    /** 关闭弹窗 */
    handleClose() {
      this.dialogVisible = false
    },

    /** 点击入案例库按钮 */
    handleToCase() {
      this.dialogVisible = false
      this.$emit('to-case', this.archive)
    },

    /** 下载文件 */
    handleDownload(fileName) {
      this.$message.info(`正在下载：${fileName}`)
    }
  }
}
</script>

<style lang="scss" scoped>
/* 详情内容区 */
.detail-content {
  padding: 0 4px;
}

/* 信息网格 */
.info-grid {
  display: grid;
  grid-template-columns: 110px 1fr 110px 1fr;
  gap: 6px 0;
  margin-bottom: 16px;
}

/* 信息项 */
.info-item {
  display: contents;

  .info-label {
    font-size: 12px;
    color: #999;
    padding: 4px 0;
  }

  .info-value {
    font-size: 12px;
    color: #333;
    padding: 4px 12px 4px 0;

    &.name-value {
      font-size: 14px;
      font-weight: bold;
      color: #1c3a6e;
    }
  }
}

/* 章节区块 */
.section {
  margin-bottom: 14px;
}

/* 章节标题 */
.section-title {
  font-size: 13px;
  color: #1c3a6e;
  border-bottom: 1px solid #e8edf5;
  padding-bottom: 5px;
  margin-bottom: 9px;
}

/* 章节正文 */
.section-text {
  font-size: 12px;
  color: #444;
  line-height: 1.8;
}

/* 文件列表 */
.file-list {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

/* 文件按钮 */
.file-btn {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 10px;
  border: 1px solid #d9d9d9;
  border-radius: 2px;
  font-size: 12px;
  color: #555;
  cursor: pointer;
  background: #fafafa;

  &:hover {
    border-color: #8a5fc8;
    color: #8a5fc8;
  }
}
</style>
