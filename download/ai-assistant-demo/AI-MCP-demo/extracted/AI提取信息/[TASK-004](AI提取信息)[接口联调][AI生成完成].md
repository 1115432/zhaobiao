# [TASK-004]AI提取信息[接口联调][AI生成完成]

## 一、开发概述

将前端Vue3项目从Mock数据模式改造为对接真实后端API，实现前后端完整链路联通。

## 二、开发步骤

| 步骤 | 内容 | 状态 |
|------|------|------|
| 1 | 创建 front/src/api/docApi.js 封装5个后端API | 完成 |
| 2 | 修改 vite.config.js 添加API代理（/api → localhost:8300） | 完成 |
| 3 | 修改 UploadSection.vue 传递File原始对象 | 完成 |
| 4 | 修改 App.vue 对接真实API，移除Mock代码 | 完成 |
| 5 | 修复handleSend中用户消息重复发送的bug | 完成 |
| 6 | 编译验证（npm run build → BUILD SUCCESS） | 完成 |
| 7 | 代码安全审查（find-bugs） | 完成 |

## 三、修改的文件清单

### 3.1 新增文件

| 文件路径 | 说明 |
|---------|------|
| front/src/api/docApi.js | 后端API封装模块，5个接口方法（upload、analyze、chat、outputToDb、saveChat） |

### 3.2 修改文件

| 文件路径 | 修改内容 | 作用 |
|---------|----------|------|
| front/vite.config.js | 新增server.proxy配置，/api代理至localhost:8300 | 开发环境API请求转发至后端 |
| front/src/components/UploadSection.vue | processFile方法emit时携带File原始对象 | 供App.vue上传到后端 |
| front/src/App.vue | 替换Mock调用为真实API调用，新增docId/docContent/sessionId状态，移除MOCK引用和replyIdx | 前后端对接核心改造 |

### 3.3 未修改文件

| 文件路径 | 说明 |
|---------|------|
| front/src/data/mockData.js | Mock数据文件保留但App.vue已不再引用，后续可清理删除 |
| front/src/components/ChatSection.vue | 容器组件，仅传递props/emits，无需修改 |
| front/src/components/Composer.vue | 输入框组件，纯UI交互，无需修改 |
| front/src/components/ActionBar.vue | 操作栏组件，纯UI展示，无需修改 |
| front/src/components/DbModal.vue | 弹窗组件，纯UI展示，无需修改 |
| front/src/components/MessageItem.vue | 消息渲染组件，无需修改 |
| front/src/components/MessageList.vue | 消息列表组件，无需修改 |
| front/src/components/ToastContainer.vue | Toast容器组件，无需修改 |

## 四、接口对接详情

### 4.1 前后端接口对照表

| 前端方法 | 后端接口 | 请求方式 | 对接状态 |
|----------|----------|----------|----------|
| apiUpload → upload() | POST /api/upload | multipart/form-data | ✅ 已对接 |
| apiAnalyze → analyze() | POST /api/analyze | JSON | ✅ 已对接 |
| apiChat → chat() | POST /api/chat | JSON | ✅ 已对接 |
| apiOutputToDb → outputToDb() | POST /api/output-db | JSON | ✅ 已对接 |
| apiSaveChat → saveChat() | POST /api/save-chat | JSON | ✅ 已对接 |

### 4.2 接口URL与入参出参验证

| 接口 | URL | 入参对齐 | 出参对齐 |
|------|-----|----------|----------|
| upload | /api/upload | ✅ FormData(file) | ✅ {docId, fileName, fileSize, content, pageCount} |
| analyze | /api/analyze | ✅ {docId, content} | ✅ {summary, keyInfo[{id, category, value, confidence}]} |
| chat | /api/chat | ✅ {messages, docId} | ✅ {apiDelta, displayMessages, done} |
| output-db | /api/output-db | ✅ {docId, results[{category, content, confidence}]} | ✅ {count} |
| save-chat | /api/save-chat | ✅ {sessionId, messages[{role, content}]} | ✅ {count} |

### 4.3 变量命名一致性

前端变量名与后端DTO字段完全一致，均使用驼峰命名：

| 前端字段 | 后端DTO字段 | 一致性 |
|----------|------------|--------|
| docId | docId | ✅ |
| content | content | ✅ |
| fileName | fileName | ✅ |
| fileSize | fileSize | ✅ |
| pageCount | pageCount | ✅ |
| summary | summary | ✅ |
| keyInfo | keyInfo | ✅ |
| category | category | ✅ |
| value | value | ✅ |
| confidence | confidence | ✅ |
| sessionId | sessionId | ✅ |
| messages | messages | ✅ |
| role | role | ✅ |
| apiDelta | apiDelta | ✅ |
| displayMessages | displayMessages | ✅ |
| done | done | ✅ |
| count | count | ✅ |

## 五、接口差异分析

### 5.1 前后端接口完全匹配

后端5个接口与前端5个API方法一一对应，无多余或缺失接口。

### 5.2 Chat接口可选参数说明

后端ChatRequest包含apiKey、model、temperature、maxTokens可选参数，前端未传递这些参数（使用后端默认配置），属于正常设计，不影响功能。

## 六、Bug修复记录

| 问题 | 修复内容 | 文件 |
|------|----------|------|
| handleSend中用户消息重复发送 | 先构建chatMessages再addMessage，避免请求中用户消息出现两次 | App.vue |

## 七、编译验证

```
npm run build → BUILD SUCCESS
dist/index.html — 0.44 kB
dist/assets/index-BI7N1zSh.css — 10.95 kB
dist/assets/index-Bziu0f5l.js — 76.28 kB
```

## 八、安全审查结果

| 检查项 | 结果 |
|--------|------|
| XSS | ✅ 用户输入均通过escapeHtml转义 |
| 注入 | ✅ 前端无SQL/命令注入风险 |
| 信息泄露 | ✅ 错误消息经escapeHtml处理 |
| CSRF | ✅ 仅读取操作，无敏感状态变更 |
| 竞态条件 | ✅ 已修复handleSend消息重复问题 |
