# [静态确认] AI智能助手（PC端）前端页面自检

## 一、自检范围

AI智能助手（PC端）模块下6个Vue页面文件及components目录：

- `views/ai-assistant/parse/index.vue` — 招标文件解析
- `views/ai-assistant/generate/index.vue` — 投标文件生成
- `views/ai-assistant/check/index.vue` — 文件智能检查
- `views/ai-assistant/deviation/index.vue` — 偏离表自动生成
- `views/ai-assistant/compliance/index.vue` — 合规性审查
- `views/ai-assistant/risk/index.vue` — 风险点预警
- `views/ai-assistant/components/` — 公共组件目录

## 二、技术经理检查结果

### 2.1 语法/规范问题

| # | 页面 | 问题描述 | 修复方式 |
|---|------|---------|---------|
| 1 | check/index.vue:113 | "已知晓"按钮三元表达式结果相同，无切换效果 | 未确认时显示"确认知晓"，确认后显示"已知晓" |
| 2 | parse/index.vue:253 | 使用`require('echarts')`而非ES模块import | 改为`import * as echarts from 'echarts'` |
| 3 | generate/index.vue:258 | `setInterval`未在组件销毁时清理，内存泄漏 | 添加`beforeDestroy`钩子清理定时器 |
| 4 | 6个页面 | `.page-header`/`.page-title`/`.page-actions` CSS重复定义 | 抽取PageHeader组件统一管理 |
| 5 | parse/check/deviation/compliance | 统计数值展示HTML/CSS重复 | 抽取StatCard组件 |
| 6 | parse | `.sec`/`.sec-hd`/`.sec-bd` 区块样式内联 | 抽取SectionBlock组件 |
| 7 | generate | 步骤条模板+样式内联于页面 | 抽取StepBar组件 |
| 8 | deviation | `.dev-tag`偏离标签样式内联 | 抽取DeviationTag组件 |
| 9 | parse/generate | 空状态展示HTML/CSS重复 | 抽取EmptyState组件 |

### 2.2 修复后状态

所有语法/规范问题已修复，组件已抽取至`components/`目录。

## 三、产品经理检查结果

### 3.1 交互逻辑问题

| # | 页面 | 问题描述 | 修复方式 |
|---|------|---------|---------|
| 1 | check/index.vue | `selectedFile`变更未触发重新加载检查结果 | 添加`watch: { selectedFile() }`监听 |
| 2 | generate/index.vue:15 | 步骤条可任意点击跳转，无前置校验 | StepBar组件增加`maxReached`属性限制跳转 |
| 3 | check/index.vue:113 | "已知晓"按钮始终显示相同文本，交互反馈缺失 | 未确认→"确认知晓"，已确认→"已知晓" |

### 3.2 修复后状态

所有交互逻辑问题已修复。

## 四、组件抽取清单

### 4.1 新增组件

| 组件名 | 文件路径 | 功能说明 | 使用页面 |
|--------|---------|---------|---------|
| PageHeader | components/PageHeader.vue | 页面标题+操作区布局 | parse, generate, check, deviation, compliance, risk |
| EmptyState | components/EmptyState.vue | 空状态展示（图标+描述+操作按钮） | parse, generate |
| StatCard | components/StatCard.vue | 统计数值卡片（数值+标签+状态色） | check, deviation, compliance |
| SectionBlock | components/SectionBlock.vue | 内容区块（标题+额外插槽+内容） | parse |
| StepBar | components/StepBar.vue | 步骤条导航（支持maxReached校验） | generate |
| DeviationTag | components/DeviationTag.vue | 偏离情况标签 | deviation |

### 4.2 已有组件（保持不变）

| 组件名 | 文件路径 | 功能说明 |
|--------|---------|---------|
| FileStatusTag | components/FileStatusTag.vue | 文件解析状态标签 |
| RiskLevelTag | components/RiskLevelTag.vue | 风险等级标签 |
| SeverityTag | components/SeverityTag.vue | 严重程度标签 |
| ScoreBar | components/ScoreBar.vue | 评分进度条 |

## 五、开发逻辑说明

### 5.1 组件抽取原则

1. **PageHeader**：6个页面共用相同的页面头部结构（标题+操作区），抽取后统一布局和样式，消除CSS重复
2. **EmptyState**：parse和generate页面存在相同的空状态展示模式，抽取后支持图标/描述/操作按钮配置
3. **StatCard**：check/deviation/compliance三个页面均有统计数值展示，抽取后统一数值+标签+状态色逻辑
4. **SectionBlock**：parse页面内4个Tab面板使用相同的区块结构，抽取后通过slot支持标题和内容
5. **StepBar**：generate页面步骤条逻辑复杂，抽取后支持`maxReached`校验防止越级跳转
6. **DeviationTag**：deviation页面偏离标签样式独立，抽取后与RiskLevelTag/SeverityTag形成标签组件族

### 5.2 Bug修复逻辑

1. **已知晓按钮**：原代码`issue.acked ? '已知晓' : '已知晓'`两个分支结果相同，修复为`'确认知晓'`和`'已知晓'`，提供交互反馈
2. **selectedFile watcher**：切换待检查文件后需重新加载检查结果，添加watch监听
3. **setInterval清理**：组件销毁时未清理定时器导致内存泄漏，添加`beforeDestroy`钩子
4. **步骤条校验**：原步骤条`@click="currentStep = idx"`无任何限制，通过`maxReached`属性限制只能跳转到已到达的步骤

## 六、修改文件汇总

| 文件 | 修改类型 |
|------|---------|
| components/PageHeader.vue | 新增 |
| components/EmptyState.vue | 新增 |
| components/StatCard.vue | 新增 |
| components/SectionBlock.vue | 新增 |
| components/StepBar.vue | 新增 |
| components/DeviationTag.vue | 新增 |
| parse/index.vue | 重构：引用PageHeader/EmptyState/SectionBlock，修复echarts import |
| generate/index.vue | 重构：引用PageHeader/StepBar/EmptyState，修复定时器泄漏和步骤校验 |
| check/index.vue | 重构：引用PageHeader/StatCard，修复已知晓按钮和selectedFile watcher |
| deviation/index.vue | 重构：引用PageHeader/StatCard/DeviationTag |
| compliance/index.vue | 重构：引用PageHeader/StatCard |
| risk/index.vue | 重构：引用PageHeader |
