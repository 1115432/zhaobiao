<template>
  <!-- 消息与待办主页：左右分栏，左列表右详情 -->
  <div class="app-container workspace-message">

    <!-- 顶部 Tab 分类栏 -->
    <div class="tab-bar">
      <div
        v-for="tab in tabs"
        :key="tab.key"
        class="tab-item"
        :class="{ 'tab-item--active': currentTab === tab.key }"
        @click="switchTab(tab.key)"
      >
        {{ tab.label }}
        <!-- 未读数角标：仅在有未读消息时显示 -->
        <el-badge
          v-if="unreadCounts[tab.key] > 0"
          :value="unreadCounts[tab.key]"
          class="tab-badge"
        />
      </div>

      <!-- 右侧全部标为已读按钮 -->
      <div class="tab-actions">
        <el-button size="mini" @click="handleMarkAllRead">全部标为已读</el-button>
      </div>
    </div>

    <!-- 主体分栏：左消息列表 + 右消息详情 -->
    <div class="body-split">

      <!-- 左侧消息列表 -->
      <div class="list-col">
        <message-list
          :messages="filteredMessages"
          :selected-id="selectedMessage ? selectedMessage.id : null"
          @select="handleSelectMessage"
        />
      </div>

      <!-- 右侧消息详情 -->
      <div class="detail-col">
        <message-detail
          :message="selectedMessage"
          @mark-read="handleMarkRead"
        />
      </div>

    </div>

  </div>
</template>

<script>
import MessageList from './components/MessageList'
import MessageDetail from './components/MessageDetail'
import {
  getMessageList,
  markMessageRead,
  markAllRead,
  getUnreadCounts
} from '@/api/workspace/message'

export default {
  name: 'WorkspaceMessage',
  components: { MessageList, MessageDetail },
  data() {
    return {
      /** Tab 配置列表 */
      tabs: [
        { key: 'all',      label: '全部消息' },
        { key: 'approval', label: '待审批' },
        { key: 'warning',  label: '截止预警' },
        { key: 'collab',   label: '协同任务' },
        { key: 'system',   label: '系统通知' }
      ],
      /** 当前激活的 Tab */
      currentTab: 'all',
      /** 全量消息数据（用于前端过滤） */
      allMessages: [],
      /** 各类型未读数 */
      unreadCounts: {
        all: 0, approval: 0, warning: 0, collab: 0, system: 0
      },
      /** 当前选中的消息 */
      selectedMessage: null
    }
  },
  computed: {
    /** 根据当前 Tab 过滤消息列表 */
    filteredMessages() {
      if (this.currentTab === 'all') return this.allMessages
      return this.allMessages.filter(m => m.type === this.currentTab)
    }
  },
  created() {
    // 初始化加载数据
    this.loadMessages()
    this.loadUnreadCounts()
  },
  methods: {
    /** 加载消息列表 */
    loadMessages() {
      getMessageList({ type: 'all' }).then(res => {
        this.allMessages = res.data
      })
    },

    /** 加载各类型未读数 */
    loadUnreadCounts() {
      getUnreadCounts().then(res => {
        this.unreadCounts = res.data
      })
    },

    /** 切换消息分类 Tab */
    switchTab(key) {
      this.currentTab = key
      // 切换 Tab 时取消消息选中状态
      this.selectedMessage = null
    },

    /** 选中消息并自动标记为已读 */
    handleSelectMessage(msg) {
      this.selectedMessage = { ...msg }
      if (!msg.read) {
        this.handleMarkRead(msg.id)
      }
    },

    /** 标记单条消息已读 */
    handleMarkRead(id) {
      markMessageRead(id).then(() => {
        // 更新本地消息已读状态
        const msg = this.allMessages.find(m => m.id === id)
        if (msg) msg.read = true
        // 若当前选中消息即为该条，同步更新
        if (this.selectedMessage && this.selectedMessage.id === id) {
          this.selectedMessage = { ...this.selectedMessage, read: true }
        }
        this.loadUnreadCounts()
      })
    },

    /** 批量标为已读（当前 Tab 范围） */
    handleMarkAllRead() {
      markAllRead(this.currentTab).then(() => {
        this.allMessages.forEach(m => {
          if (this.currentTab === 'all' || m.type === this.currentTab) {
            m.read = true
          }
        })
        this.loadUnreadCounts()
        this.$message.success('已全部标为已读')
      })
    }
  }
}
</script>

<style lang="scss" scoped>
/* 消息与待办整体容器，填满视口高度 */
.workspace-message {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 110px);
  padding: 0;
  background: #f5f6f8;
}

/* 顶部 Tab 栏 */
.tab-bar {
  background: #fff;
  border-bottom: 1px solid #dce3ef;
  display: flex;
  align-items: stretch;
  padding: 0 16px;
  flex-shrink: 0;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
}

/* Tab 单项 */
.tab-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 0 16px;
  height: 44px;
  font-size: 13px;
  color: #666;
  cursor: pointer;
  border-bottom: 3px solid transparent;
  transition: all 0.15s;
  white-space: nowrap;
  position: relative;

  &:hover {
    color: #1c3a6e;
    background: #f5f7fc;
  }

  &--active {
    color: #1c3a6e;
    font-weight: bold;
    border-bottom-color: #1c3a6e;
  }
}

/* Tab 右侧操作区 */
.tab-actions {
  margin-left: auto;
  display: flex;
  align-items: center;
  padding: 0 4px;
}

/* 主体分栏容器 */
.body-split {
  display: flex;
  flex: 1;
  overflow: hidden;
}

/* 左侧消息列表 */
.list-col {
  width: 360px;
  flex-shrink: 0;
  background: #fff;
  border-right: 1px solid #dce3ef;
  overflow-y: auto;
}

/* 右侧消息详情 */
.detail-col {
  flex: 1;
  overflow-y: auto;
}
</style>
