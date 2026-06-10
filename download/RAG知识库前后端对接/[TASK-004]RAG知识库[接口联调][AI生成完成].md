# [TASK-004] RAG知识库[接口联调][AI生成完成]

---

## 一、任务概述

将 RAG 知识库、项目知识挂载、知识子库语义检索相关前端页面从 Mock 数据切换为真实后端 API，完成前后端联调。

**需求 ID**：321335018248425472  
**完成日期**：2026-06-08

---

## 二、Demo 参考分析

### 2.1 Demo 搜索记录

| 次序 | 搜索方式 | 结果 |
|------|----------|------|
| 1 | `get_demo_list` keywords="" size=50 | 共 14 条，命中 **RAG知识库demo**（ID: 315771274277638144） |
| 2 | `search_demos` keywords="RAG 知识库 前端 API" category=frontend | 空 |
| 3 | `search_demos` keywords="向量 语义检索 embedding" category=backend | 空 |
| 4 | `search_demos` keywords="RAG knowledge base vector" | 命中 RAG知识库demo |

### 2.2 解压目录

`E:\Code\bid_cost\download\rag-integration-demo\extracted\RAG知识库Demo\`

（zip 保留于 `E:\Code\bid_cost\download\rag-integration-demo\RAG知识库Demo.zip`，未删除）

### 2.3 Demo 文件与核心逻辑

| 文件/目录 | 核心逻辑 | 与本次任务关联 |
|-----------|----------|----------------|
| `frontend/api/ragKbApi.js` | 封装知识库 CRUD、文件上传、容量查询 | API 分层参考；路径已按本项目 Controller 调整为 `/rag/knowledge-base` |
| `frontend/api/projectKbMountApi.js` | 挂载/卸载/列表 | 路径已调整为 `/project/mount` |
| `backend/controller/RagKbController.java` | 知识库 CRUD、MCP 检索 | 接口职责参考 |
| `backend/controller/RagFileController.java` | 文件上传/删除/重解析 | 向量化流水线参考 |
| `backend/controller/ProjectKbMountController.java` | 项目挂载 | 挂载业务参考 |
| `backend/service/RagKbServiceImpl.java` | Milvus 检索、容量管理 | 核心业务逻辑参考 |
| `mcp/file-processor.js` | get_file_by_rag | MCP 联调参考 |

### 2.4 关联性结论

Demo 的 API 路径（`/rag/kb/list`）与本项目实际 Controller（`/rag/knowledge-base`）不同，本次对接**以本项目 Controller 与接口文档为准**，仅借鉴 Demo 的分层结构与 multipart 上传写法。

---

## 三、变更清单

### 3.1 新增文件

| 路径 | 说明 |
|------|------|
| `src/front/src/api/knowledge/ragApi.js` | RAG 与挂载 API 封装（15 个函数） |
| `src/front/src/constants/rag.js` | 常量、状态映射、字段格式化工具 |

### 3.2 修改文件

| 路径 | 改造内容 |
|------|----------|
| `KbManageTab.vue` | 对接列表/创建/编辑/删除/容量 API |
| `KbFileTab.vue` | 对接上传/列表/删除/重解析/语义检索；3s 状态轮询 |
| `CreateKbDialog.vue` / `EditKbDialog.vue` | attr 改为 global/project/personal |
| `KbAttrTag.vue` / `FileStatusTag.vue` | 常量来源改为 constants/rag |
| `mount/index.vue` | 对接挂载 API + getMineList 项目选择 |
| `CaseTab.vue` / `StandardTab.vue` | 新增语义检索（/knowledge/semantic-search） |
| `utils/request.js` | 雪花 ID 安全解析扩展 kbId/fileId/mountId |

### 3.3 删除文件

| 路径 | 说明 |
|------|------|
| `src/front/src/mock/rag.js` | Mock 数据已完全移除 |

---

## 四、接口对接映射

| 前端函数 | 方法 | URL | 状态 |
|----------|------|-----|------|
| listKnowledgeBases | GET | `/rag/knowledge-base` | ✅ 已对接 |
| createKnowledgeBase | POST | `/rag/knowledge-base` | ✅ 已对接 |
| updateKnowledgeBase | PUT | `/rag/knowledge-base` | ✅ 已对接 |
| deleteKnowledgeBase | DELETE | `/rag/knowledge-base/{id}` | ✅ 已对接 |
| getCapacity | GET | `/rag/capacity` | ✅ 已对接 |
| uploadFile | POST | `/rag/files/upload?kbId=` | ✅ 已对接 |
| listFiles | GET | `/rag/files?kbId=` | ✅ 已对接 |
| deleteFile | DELETE | `/rag/files/{fileId}` | ✅ 已对接 |
| reparseFile | POST | `/rag/files/{fileId}/reparse` | ✅ 已对接 |
| semanticSearch | GET | `/rag/search` | ✅ 已对接 |
| listMounted | GET | `/project/mount/list?projectId=` | ✅ 已对接 |
| listAvailable | GET | `/project/mount/available?projectId=` | ✅ 已对接 |
| mountKnowledgeBase | POST | `/project/mount` | ✅ 已对接 |
| unmountKnowledgeBase | DELETE | `/project/mount` | ✅ 已对接 |
| semanticSearchKnowledge | GET | `/knowledge/semantic-search` | ✅ 已对接 |

---

## 五、接口差异记录（文档与实现）

### 5.1 文档有、后端未实现（前端暂未对接）

| 接口 | 说明 |
|------|------|
| 知识文件预览/下载 | 前端「查看」按钮仅展示元信息，待后端补充 GET 预览或 MinIO 直链 |
| 容量 100% 上传阻断提示 | 依赖后端 upload 返回错误码，前端已透传 axios 错误提示 |

### 5.2 文档描述与后端实现不一致

| 项 | 接口文档 | 实际 Controller | 前端处理 |
|----|----------|-----------------|----------|
| 知识子库语义检索 | 参数含 `itemType=CASE/STANDARD` | 仅 `keyword` + `projectId` + `limit` | 按 Controller 实现，语义检索基于项目挂载库 |
| RagCapacityVO | 含 `usagePercent`、`warning` | 仅 `totalCapacity/usedCapacity/usedPercent` | 前端自行计算 GB 展示 |
| 挂载可挂载范围 | 文档写「全局+个人」 | 后端 `listAvailable` 返回 global+project | 按后端实际返回展示 |

### 5.3 后端有、原任务文档未列

| 接口 | 说明 |
|------|------|
| GET `/rag/knowledge-base/{id}` | 知识库详情，前端暂未单独调用 |
| POST `/rag/kb/mcp/search` | MCP 专用，由 AI 助手/MCP 调用，前端页面不直接使用 |

### 5.4 历史遗留错误路径（非本次改造范围）

| 文件 | 错误路径 | 正确路径 |
|------|----------|----------|
| `api/ai-assistant/index.js` listProjectKbMounts | `/project/kb-mount/list` | `/project/mount/list` |

---

## 六、字段映射说明

| 后端字段 | 前端展示 | 转换位置 |
|----------|----------|----------|
| attr: global/project/personal | 全局/项目/个人 | constants/rag.js |
| parseStatus/vectorStatus: 0~3 | 中文状态文本 | constants/rag.js |
| totalSize/fileSize: Long 字节 | 1.2 MB 格式 | formatFileSize() |
| totalCapacity/usedCapacity | usedGb/totalGb/percent | mapCapacityVo() |
| SearchResultVO | title/snippet/file/score | mapSearchResult() |

---

## 七、编译与验证

```bash
cd src/front
npm run build:prod
```

**结果**：编译成功（3 条 CSS 体积 warning，无 error）

---

## 八、Find-Bugs 审查摘要

| 级别 | 问题 | 处理 |
|------|------|------|
| 低 | 文件上传未做前端格式白名单校验 | 依赖后端校验，与 pytest 用例一致 |
| 低 | 语义检索轮询无上限次数 | 仅在有进行中状态时启动，离开页面自动清除 |
| 低 | projectId/kbId 以字符串传递 | request.js 已扩展雪花 ID 安全解析 |

无 Critical/High 级安全问题。

---

## 九、联调验证清单

| 场景 | 验证方式 |
|------|----------|
| 创建知识库 | 列表刷新，attr 正确显示 |
| PDF 上传 | 状态 0→1→2 轮询可见 |
| 解析失败重试 | reparse 后状态恢复 |
| 项目挂载 | 已挂载/可挂载双列表联动 |
| 案例库语义检索 | 选项目+关键词，抽屉展示结果 |
| 删除知识库 | 二次确认后列表刷新 |

---

*文档版本：v1.0 | 步骤 ID：321585508425093134*
