# [TASK-004] AI提取信息 - 前后端对接任务

## 一、要做什么？

将前端Vue3项目从Mock数据模式改造为对接真实后端API，包括新增API调用文件、修改App.vue事件处理逻辑、修改UploadSection.vue传递参数。

## 二、文件/组件清单

### 2.1 新增文件

| 文件路径 | 作用 |
|----------|------|
| front/src/api/docApi.js | 封装5个后端API调用方法（upload、analyze、chat、outputToDb、saveChat） |

### 2.2 修改文件

| 文件路径 | 修改内容 | 作用 |
|----------|----------|------|
| front/src/App.vue | handleFileUploaded：Mock定时器 → 调用api.uploadFile + api.analyzeDocument | 文件上传改为真实API调用 |
| front/src/App.vue | handleSend：Mock轮转回复 → 调用api.chat | 对话发送改为真实API调用 |
| front/src/App.vue | handleConfirmDb：Mock延时 → 调用api.outputToDb | 入库操作改为真实API调用 |
| front/src/App.vue | handleSaveChat：Mock延时 → 调用api.saveChat | 保存对话改为真实API调用 |
| front/src/App.vue | 新增状态：docId、docContent、sessionId | 存储当前文档ID、文档全文、会话ID |
| front/src/App.vue | 移除：MOCK_ANALYSIS引用、MOCK_REPLIES引用、replyIdx计数器 | 清除Mock相关代码 |
| front/src/components/UploadSection.vue | processFile方法emit时携带File原始对象（而非仅name/size） | 供App.vue上传到后端 |

### 2.3 无需修改的组件

| 组件 | 说明 |
|------|------|
| ChatSection.vue | 容器组件，仅传递props/emits，无需修改 |
| Composer.vue | 输入框组件，纯UI交互，无需修改 |
| ActionBar.vue | 操作栏组件，纯UI展示，无需修改 |
| DbModal.vue | 弹窗组件，纯UI展示，无需修改 |
| MessageItem.vue | 消息渲染组件，无需修改 |
| MessageList.vue | 消息列表组件，无需修改 |
| ToastContainer.vue | Toast容器组件，无需修改 |

## 三、API方法清单

| 方法名 | 对应接口 | 请求方式 | 作用 |
|--------|----------|----------|------|
| upload | /api/upload | POST multipart/form-data | 上传.docx文件 |
| analyze | /api/analyze | POST JSON | AI文档结构化分析 |
| chat | /api/chat | POST JSON | 多轮对话 |
| outputToDb | /api/output-db | POST JSON | 分析结果写入数据库 |
| saveChat | /api/save-chat | POST JSON | 对话记录写入数据库 |

## 四、对接要点

- 前端开发服务器需配置代理，将/api请求转发至后端FastAPI服务
- 所有API调用需处理loading状态和错误提示（使用现有Toast机制）
- docId在upload成功后获取并存储，后续analyze/chat/outputToDb均依赖此docId
- sessionId在首次对话时生成，规则为sess_{timestamp}_{random}
