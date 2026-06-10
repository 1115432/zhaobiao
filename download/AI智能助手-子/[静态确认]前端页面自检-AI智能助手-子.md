# [静态确认] 前端页面自检 - AI智能助手-子

## 一、任务概述

本次执行 **前端页面自检** 任务，范围限定为「AI智能助手-子」模块中上一轮静态前端开发涉及的三个页面（招标文件解析、投标文件生成、文件智能检查）。按技术经理与产品经理双角色分别审查，发现问题后直接修复，并按要求将页面内联区块抽取为 `components` 子组件。

**需求名称**：AI智能助手-子  
**关联路由**：`/ai-assistant/parse`、`/ai-assistant/generate`、`/ai-assistant/check`

---

## 二、双角色检查结论

### 2.1 技术经理检查（语法规范 + 代码结构）

| 检查项 | 发现问题 | 处理结果 |
|--------|----------|----------|
| Vue SFC 组件职责 | `check/index.vue`、`generate/index.vue` 单文件超 500 行，模板/样式/逻辑耦合 | 拆分为 7 个独立子组件 |
| 未使用依赖 | `check/index.vue` 引入 `ScoreBar` 但未使用 | 已移除 |
| 数据驱动 | 检查页 `selectedFile` 默认为空，页面无初始内容 | 改用 mock 并默认选中文件 `1` |
| 圆形元素规范 | `ScoreCircle`、`AiChatPanel` 头像、`GenerateAiPanel` 图标已含 `min-width/min-height` | 保持，符合 flex 防挤压规范 |
| 编译验证 | `npm run build:prod` | 通过（exit 0） |

### 2.2 产品经理检查（布局 + 交互 + 原型对齐）

| 检查项 | 发现问题 | 处理结果 |
|--------|----------|----------|
| 页面命名 | 检查页标题为「文件智能核查」，与需求文档「文件智能检查」不一致 | 已统一为「文件智能检查」 |
| 严重程度标签 | 原型为「高危/警告/提示」，实现为「严重/中等/提示」 | 已对齐原型文案 |
| 统计区文案 | 原型为「高危问题/中级警告/低级提示」 | `CheckScoreBar` 已对齐 |
| 文件下拉选项 | 原型 4 个待检文件，实现仅 2 个 | mock 补全 4 项 |
| 评分点覆盖 | 原型报告区含「评分点覆盖情况」，实现缺失 | `CheckReportPanel` 已补充 |
| 问题操作 | 原型支持「标记为已修复」「定位至文档」 | `CheckIssueList` 已补充 |
| 模板卡片 | 生成页模板缺 `desc`/`match`/`tag` 字段导致展示空白 | 已补全 mock 数据 |
| 生成页三栏布局 | 大纲/内容/AI 助手内联于页面 | 已抽取为三个子组件 |

---

## 三、开发文件清单

### 3.1 新增组件（components 抽取）

| 文件路径 | 说明 |
|---------|------|
| `src/front/src/views/ai-assistant/components/CheckScoreBar.vue` | 检查页整体评分条 |
| `src/front/src/views/ai-assistant/components/CheckDimGrid.vue` | 六大检查维度卡片网格 |
| `src/front/src/views/ai-assistant/components/CheckIssueList.vue` | 问题列表（筛选 + 展开 + 操作） |
| `src/front/src/views/ai-assistant/components/CheckReportPanel.vue` | 检查报告摘要（含评分点覆盖） |
| `src/front/src/views/ai-assistant/components/GenerateOutlinePanel.vue` | 生成页左侧文档大纲 |
| `src/front/src/views/ai-assistant/components/GenerateContentPane.vue` | 生成页中间内容编辑区 |
| `src/front/src/views/ai-assistant/components/GenerateAiPanel.vue` | 生成页右侧 AI 助手信息面板 |

### 3.2 新增 Mock

| 文件路径 | 说明 |
|---------|------|
| `src/front/src/mock/ai-assistant-check.js` | 文件智能检查 mock（4 文件 + 10 问题 + 评分点覆盖） |

### 3.3 修改文件

| 文件路径 | 修改说明 |
|---------|----------|
| `src/front/src/views/ai-assistant/check/index.vue` | 重构为组件编排页，接入 mock，修正命名与交互 |
| `src/front/src/views/ai-assistant/generate/index.vue` | 重构三栏编辑区为子组件，补全模板数据，简化生成流程 mock |
| `src/front/src/views/ai-assistant/components/SeverityTag.vue` | 标签文案对齐原型（高危/警告/提示） |

### 3.4 保持不变（上轮已验收）

| 文件路径 | 说明 |
|---------|------|
| `src/front/src/views/ai-assistant/parse/index.vue` | 已完成组件化（KbMountBar、ParseFilePanel 等） |
| `src/front/src/views/ai-assistant/components/AiChatPanel.vue` | AI 对话面板，圆形头像已修复 |
| `src/front/src/views/ai-assistant/components/ScoreCircle.vue` | 动态环形评分 |

---

## 四、开发逻辑

1. **组件抽取原则**：页面仅作编排（orchestrator），按「评分条 / 维度区 / 问题区 / 报告区」和「大纲 / 内容 / AI 面板」边界拆分；子组件通过 props 入、events 出，样式 `scoped` 封装。
2. **检查页数据流**：`mock/ai-assistant-check.js` 提供与 HTML 原型一致的 6 维度 + 10 问题 + 评分点覆盖数据；页面加载即展示 82 分检查结果。
3. **生成页数据流**：项目列表复用 `mock/ai-assistant-parse.js` 已解析项目；模板选择与 AI 生成采用前端 mock 进度条，编辑步骤展示三栏布局。
4. **原型对齐**：以 MCP 获取的三份 HTML 原型（解析/生成/检查）及售前需求文档为基准，重点校核命名、标签文案、报告区块完整性。

---

## 五、编译验证

```bash
cd src/front
npm run build:prod
```

**结果**：编译成功（exit 0），无错误。

---

## 六、后续对接说明

- 检查页 mock 接口保留与 `api/ai-assistant` 相同的字段结构（`checkResult` JSON、`dimensions`、`issues`、`coverage`），后端就绪后可切换为真实 API。
- 生成页步骤 0-2 的 API 轮询逻辑已简化为 mock，编辑步骤（步骤 3）布局与组件已就绪，待后端 `generatedContent` 对接。
