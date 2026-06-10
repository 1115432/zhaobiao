# [TASK-004] RAG知识库 - 前后端对接任务

## 一、要做什么？

RAG 知识库、项目知识挂载、知识子库语义检索相关前端页面已开发完成（Mock 驱动），本任务将 Mock 替换为真实后端 API，完成前后端联调。

**前端现状**：RAG 双 Tab 页面、挂载页面、知识子库 CaseTab/StandardTab 已实现，数据源为 `src/front/src/mock/rag.js`。

## 二、有哪些页面/组件/API？

### 2.1 RAG 知识库页面（修改）

**页面路径**：`src/front/src/views/knowledge/rag/index.vue`

| 组件 | 状态 | 改造内容 |
|------|------|----------|
| KbManageTab.vue | 修改 | 对接列表/创建/编辑/删除 API；容量条读 /rag/capacity |
| KbFileTab.vue | 修改 | 对接上传/列表/删除/重解析；轮询解析/向量化状态 |
| CreateKbDialog.vue | 引用 | 表单提交改调 create API |
| EditKbDialog.vue | 引用 | 表单提交改调 update API |
| RagSearchDrawer.vue | 引用 | 数据源改调 /rag/search |
| CapacityBar.vue | 引用 | 接收 capacity API 数据 |
| KbAttrTag.vue / KbIcon.vue 等 | 引用 | 无改动 |

**KbManageTab 业务流程**

| 步骤 | 对接内容 |
|------|----------|
| 页面加载 | 请求知识库列表与容量信息 |
| 创建 | 弹窗填写 → POST /rag/knowledge-base → 刷新列表 |
| 删除 | 二次确认 → DELETE /rag/knowledge-base/{id} → 刷新列表 |
| 点击库名 | 触发 goto-file 事件切换文件 Tab |

**KbFileTab 业务流程**

| 步骤 | 对接内容 |
|------|----------|
| 选择知识库 | GET /rag/files?kbId= 加载文件列表 |
| 上传 | multipart POST /rag/files/upload → 展示解析/向量化状态 |
| 状态轮询 | 解析中/向量化中文件定时刷新状态 |
| 语义检索 | GET /rag/search → RagSearchDrawer 展示结果 |
| 重新解析 | POST /rag/files/{fileId}/reparse（仅失败文件） |

### 2.2 项目知识挂载页面（修改）

**页面路径**：`src/front/src/views/knowledge/mount/index.vue`

| 改造项 | 说明 |
|--------|------|
| 数据源 | 由 mock/rag.js 改为 /project/mount/list 与 /project/mount/available |
| 项目选择 | 对接 bid_project 列表 API（引用招投标项目模块） |
| 挂载/卸载 | 调用 POST/DELETE /project/mount |

**业务流程**

| 步骤 | 对接内容 |
|------|----------|
| 选择投标项目 | 加载已挂载与可挂载列表 |
| 挂载 | POST /project/mount → Toast 成功 → 刷新双列表 |
| 解除挂载 | 确认 → DELETE /project/mount → Toast 提示 AI 状态已同步 |

### 2.3 知识子库语义检索（修改）

| 组件 | 改造内容 |
|------|----------|
| CaseTab.vue | 语义检索按钮改调 /knowledge/semantic-search?itemType=CASE |
| StandardTab.vue | 语义检索按钮改调 /knowledge/semantic-search?itemType=STANDARD |
| RagSearchDrawer.vue | 引用，复用 RAG 模块抽屉展示结果 |

### 2.4 API 文件（新增）

**路径**：`src/front/src/api/knowledge/ragApi.js`

| 函数 | 后端路径 | 用途 |
|------|----------|------|
| listKnowledgeBases | GET /rag/knowledge-base | 知识库列表 |
| createKnowledgeBase | POST /rag/knowledge-base | 创建知识库 |
| updateKnowledgeBase | PUT /rag/knowledge-base/{id} | 编辑知识库 |
| deleteKnowledgeBase | DELETE /rag/knowledge-base/{id} | 删除知识库 |
| getCapacity | GET /rag/capacity | 查询容量 |
| uploadFile | POST /rag/files/upload | 上传文件 |
| listFiles | GET /rag/files | 文件列表 |
| deleteFile | DELETE /rag/files/{fileId} | 删除文件 |
| reparseFile | POST /rag/files/{fileId}/reparse | 重新解析 |
| semanticSearch | GET /rag/search | 单库语义检索 |
| listMounted | GET /project/mount/list | 已挂载列表 |
| listAvailable | GET /project/mount/available | 可挂载列表 |
| mount | POST /project/mount | 挂载知识库 |
| unmount | DELETE /project/mount | 解除挂载 |
| semanticSearchKnowledge | GET /knowledge/semantic-search | 知识子库语义检索 |

**相似文件**：`src/front/src/api/knowledge/index.js`（引用）管理知识子库，独立新建 ragApi.js。

### 2.5 路由与菜单（引用）

| 文件 | 状态 | 说明 |
|------|------|------|
| router/index.js | 引用 | /knowledge/rag、/knowledge/mount 路由已存在 |
| knowledge/index.vue | 引用 | 五菜单侧栏已配置 |

## 三、Mock 替换范围

| Mock 文件 | 替换目标 |
|-----------|----------|
| src/front/src/mock/rag.js | ragApi.js 真实 API 调用 |

## 四、联调验证点

| 场景 | 验证内容 |
|------|----------|
| 创建知识库 | 列表刷新，Milvus 集合创建 |
| PDF 上传 | 状态流转待解析→成功，vector_count>0 |
| 解析失败重试 | 重新解析后状态恢复 |
| 项目挂载 | 已挂载/可挂载列表联动 |
| 案例库语义检索 | 抽屉展示 SearchResultVO 结果 |
| 容量 100% | 上传被阻断并提示 |
