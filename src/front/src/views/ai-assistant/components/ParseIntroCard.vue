<template>
  <!-- 招标文件解析功能说明卡片（对齐 HTML 原型） -->
  <div class="intro-card">
    <p class="intro-main">
      上传招标文件后，AI 将结合<strong>已挂载知识库</strong>进行语义检索（MCP：get_file_by_rag），辅助解析关键条款与风险点。
    </p>
    <p class="intro-hint">演示：挂载/卸载知识库后，顶部「已挂载知识库」状态将同步变化。</p>
  </div>
</template>

<script>
/**
 * 招标文件解析说明卡片
 * 展示 RAG 知识库辅助解析的功能说明
 */
export default {
  name: 'ParseIntroCard'
}
</script>

<style lang="scss" scoped>
.intro-card {
  background: #fff;
  border: 1px solid #e0e6f0;
  border-radius: 3px;
  padding: 16px 20px;
  margin-bottom: 14px;
}
.intro-main {
  font-size: 12px;
  color: #666;
  line-height: 1.8;
  margin-bottom: 8px;
}
.intro-hint {
  font-size: 12px;
  color: #888;
  margin: 0;
}
</style>
