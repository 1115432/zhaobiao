# [静态前端] AI智能助手 - 招标文件解析

## 一、任务概述

将 HTML 原型（招标文件解析页）合并至现有 Vue 前端工程，在保留既有文件列表与解析详情能力的基础上，新增知识库挂载状态条与功能说明卡片，并使用 Mock 数据驱动（后端接口尚未开发）。

**需求范围**：AI智能助手-子 / 招标文件解析  
**路由**：`/ai-assistant/parse`（可选 `?projectId=xxx` 过滤）

---

## 二、开发文件清单

| 文件路径 | 类型 | 说明 |
|---------|------|------|
| `src/front/src/mock/ai-assistant-parse.js` | Mock 数据 | 5 条解析记录、详情、挂载知识库工具函数 |
| `src/front/src/views/ai-assistant/components/KbMountBar.vue` | 组件 | 已挂载知识库状态条（对齐 HTML mount-bar） |
| `src/front/src/views/ai-assistant/components/ParseIntroCard.vue` | 组件 | RAG 辅助解析功能说明卡片 |
| `src/front/src/views/ai-assistant/components/ParseFilePanel.vue` | 组件 | 左侧文件列表面板（搜索 + 状态标签） |
| `src/front/src/views/ai-assistant/components/ParseInfoCards.vue` | 组件 | 解析结果顶部信息卡片组 |
| `src/front/src/views/ai-assistant/components/ParseDetailTabs.vue` | 组件 | 结构化信息 / 风险 / 评分 / 历史对比 Tab |
| `src/front/src/views/ai-assistant/parse/index.vue` | 页面 | 主页面重构：合并原型 + Mock 驱动 |

**复用既有组件**：`PageHeader`、`EmptyState`、`FileStatusTag`、`RiskLevelTag`、`SectionBlock`

---

## 三、开发逻辑

### 3.1 原型合并策略

1. **面包屑**：页面顶部增加 `AI 智能助手 › 招标文件解析`，与 HTML 原型一致。
2. **知识库挂载条**：`KbMountBar` 从 `localStorage` 键 `kb_mounted_libs` 读取挂载列表，默认 `招投标法规知识库`、`智慧城市项目知识库`；每 1.5s 轮询 + `storage` 事件同步；「管理挂载」跳转 `/knowledge/rag`。
3. **功能说明卡片**：`ParseIntroCard` 展示 RAG 语义检索辅助解析说明。
4. **保留既有能力**：左侧文件列表、上传弹窗、解析详情 Tab、参标决策按钮均保留。

### 3.2 Mock 数据设计

- **5 条文件记录**：覆盖 `parsed`×2、`parsing`、`wait`、`failed` 四种前端状态映射。
- **2 条完整解析详情**：市政道路改造、智慧园区采购，含资质、评分、风险、历史对比数据。
- **接口模拟函数**：`mockListParseFiles`、`mockGetParseResult`、`mockStartParse`、`mockUpdateParseStatus`。

### 3.3 组件拆分原则

- 单文件职责：挂载条、说明卡、列表面板、信息卡、详情 Tab 各自独立。
- 页面 `index.vue` 负责数据加载、状态映射、上传与参标决策编排。
- 样式沿用项目既有色板：`#1c3a6e` 主色、`#e07b3a` 强调色、`#f5f6f8` 背景。

### 3.4 后端对接预留

`transformParseResult` 保留 `rawAiResponse`、`scoringCriteria` 等 JSON 字段解析逻辑；后端就绪后可将 `mock*` 调用替换为 `@/api/ai-assistant` 对应方法。

---

## 四、编译验证

```bash
cd src/front
npm run build:prod
```

**结果**：编译成功（exit 0），仅有资源体积与 CSS 顺序警告，无错误。

---

## 五、Mock 数据摘要

| 文件名 | 状态 | 说明 |
|--------|------|------|
| 某市政道路改造工程（一期）招标文件.pdf | 已完成 | 含完整解析详情 |
| 智慧园区综合管理系统采购招标文件.docx | 已完成 | 含完整解析详情 |
| 污水处理厂扩建工程招标文件.pdf | 解析中 | 展示 loading 态 |
| 某医院信息化系统升级招标文件.docx | 待解析 | 可手动启动解析 |
| 办公楼装修工程招标文件（加密）.pdf | 失败 | 展示失败提示 |
