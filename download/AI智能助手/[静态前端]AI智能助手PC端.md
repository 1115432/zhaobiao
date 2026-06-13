# [静态前端] AI智能助手（PC端）

## 模块概述

AI智能助手（PC端）模块，包含招标文件解析、投标文件生成、文件智能检查、风险预警、合规性审查、偏离表自动生成6个子功能页面。基于HTML原型转换为Vue2+Element UI前端组件，使用mock数据驱动。

## 技术栈

- **框架**：Vue 2.6.12 + Vue Router 3.4.9 + Vuex 3.6.0
- **UI库**：Element UI 2.15.14
- **图表**：ECharts 5.4.0
- **样式**：SCSS（scoped）
- **构建**：Vue CLI 4.4.6
- **规范**：RuoYi-Vue前端开发规范

## 文件清单

### 页面文件

| 文件路径 | 功能 | 说明 |
|---------|------|------|
| `src/views/ai-assistant/parse/index.vue` | 招标文件解析 | 左侧文件列表+右侧解析详情（信息卡片/风险预警/评分标准/历史对比Tab），上传弹窗，参标决策 |
| `src/views/ai-assistant/generate/index.vue` | 投标文件生成 | 步骤条（选项目→选模板→AI生成→编辑完善），三栏布局（大纲+内容+AI助手面板），章节内容预览 |
| `src/views/ai-assistant/check/index.vue` | 文件智能检查 | 评分圆环+维度卡片(6维度)+问题列表(可展开详情)+检查报告摘要，导出报告弹窗 |
| `src/views/ai-assistant/risk/index.vue` | 风险点预警 | 左侧风险列表+右侧详情面板，等级筛选，AI建议 |
| `src/views/ai-assistant/compliance/index.vue` | 合规性审查 | 评分概览+分类审查列表（资质/文件/工期/人员/报价），状态图标标记 |
| `src/views/ai-assistant/deviation/index.vue` | 偏离表自动生成 | 统计概览+偏离表表格，编辑弹窗，导出功能 |

### 公共组件

| 文件路径 | 功能 | 说明 |
|---------|------|------|
| `src/views/ai-assistant/components/FileStatusTag.vue` | 文件状态标签 | ok/ing/wait/fail四种状态映射 |
| `src/views/ai-assistant/components/RiskLevelTag.vue` | 风险等级标签 | high/med/low三级风险 |
| `src/views/ai-assistant/components/SeverityTag.vue` | 严重程度标签 | high/med/low三级严重程度 |
| `src/views/ai-assistant/components/ScoreBar.vue` | 评分进度条 | 分数/满分，自动变色 |

### API与Mock

| 文件路径 | 功能 | 说明 |
|---------|------|------|
| `src/api/ai-assistant/index.js` | API接口+Mock数据 | 11个API函数，内含mockDelay/mockPageQuery工具，5条mock数据集 |

## 核心业务逻辑

### 招标文件解析

1. 加载文件列表，按状态(ok/ing/wait/fail)显示标签
2. 选中文件后加载解析结果，展示6个信息卡片（项目名称/编号/预算/截止日期/工期/评标方法）
3. Tab切换查看：结构化信息、风险预警(表格)、评分标准(覆盖状态)、历史对比(ECharts柱状图)
4. 上传弹窗支持拖拽上传+关联项目选择
5. 参标决策：放弃参标(二次确认) / 决定参标(跳转生成页)

### 投标文件生成

1. 步骤1：选择已解析项目（卡片选择）
2. 步骤2：选择模板（网格卡片，显示匹配度，推荐标签）
3. 步骤3：AI生成中（进度条动画）
4. 步骤4：三栏编辑布局
   - 左侧：文档大纲（13章节，AI已生成/待完善标记）
   - 中间：章节内容预览（投标函/技术方案/偏离表/报价清单等HTML内容）
   - 右侧：AI助手面板（资质填充状态、偏离表摘要）
5. 底部：提交智能检查 / 保存草稿

### 文件智能检查

1. 顶部：评分圆环(82分) + 严重/中等/提示问题数统计
2. 左侧上：6维度卡片（完整性95/一致性78/错误检测85/合规性70/敏感信息100/评分覆盖80）
3. 左侧下：问题列表（可按维度/严重程度筛选，点击展开详情和修复建议）
4. 右侧：检查报告摘要（维度评分、AI修复建议、历史对比）
5. 导出报告弹窗（PDF/Word/Excel格式选择）

### 风险预警

1. 左侧风险列表（5条mock数据，等级筛选）
2. 右侧详情（项目/内容/来源/时间/AI建议）
3. 标记已处理 / 查看解析详情

### 合规性审查

1. 评分概览（圆形评分+通过/警告/不通过统计）
2. 分类审查列表（资质合规/文件规范/工期合规/人员合规/报价合规）
3. 状态图标+标签标记（pass/warn/fail）

### 偏离表自动生成

1. 统计概览（完全响应4/正偏离1/负偏离0/未响应1）
2. 偏离表表格（序号/招标要求/投标响应/偏离情况）
3. 编辑弹窗（修改偏离项内容和偏离状态）
4. 导出/保存功能

## Mock数据说明

所有API函数内嵌mock数据，返回`{ code: 200, data }`格式，延迟300ms模拟网络请求。对接后端时替换为真实request调用即可。

主要mock数据集：
- `parseFileListData`：5条招标文件列表
- `parseResultData`：1条完整解析结果（含4条风险项、7条评分项）
- `templateListData`：4条模板数据
- `generateDetailData`：13章节文档结构
- `checkResultData`：6维度评分+10条问题+3条历史记录
- `deviationData`：6条偏离项
- `riskListData`：5条风险预警
- `complianceData`：8条合规审查项

## 样式规范

- 主色调：`#1c3a6e`（深蓝）、`#e07b3a`（橙色强调）
- 背景色：`#f5f6f8`
- 边框色：`#e0e6f0`
- 成功色：`#27a65a`、警告色：`#e07b3a`、危险色：`#c45757`
- 字体：12-16px，中文注释约30%
- 布局：flex为主，三栏/两栏/单栏自适应

## 编译结果

`npm run build:prod` 编译通过，无错误，dist目录已生成。
