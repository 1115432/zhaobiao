# [TASK-004] AI智能助手 - 前后端对接任务

## 一、任务描述

前端6个Vue页面已开发完成，需将前端页面与后端API进行对接，替换静态Mock数据为真实接口调用，确保前后端数据流通。

## 二、对接页面清单

### 2.1 招标文件解析页（parse/index.vue）

| 对接项 | 前端页面 | 后端接口 |
|--------|----------|----------|
| 文件上传并解析 | 上传按钮 | POST /api/bid/parse/upload |
| 获取解析结果 | 文件列表+详情展示 | GET /api/bid/parse/result/{projectId} |
| 确认/修正解析结果 | 确认按钮 | PUT /api/bid/parse/confirm |
| 历史项目对比图表 | ECharts柱状图 | GET /project（已有，获取历史项目数据） |

### 2.2 投标文件生成页（generate/index.vue）

| 对接项 | 前端页面 | 后端接口 |
|--------|----------|----------|
| 启动生成任务 | 选择模板+生成按钮 | POST /api/bid/generate/start |
| SSE流式获取内容 | 内容区域实时展示 | GET /api/bid/generate/stream/{taskId} |
| 审核生成文件 | 审核按钮 | PUT /api/bid/generate/review/{taskId} |
| 定稿存档 | 定稿按钮 | POST /api/bid/generate/finalize/{taskId} |
| 模板列表加载 | 模板选择卡片 | GET /knowledge/template（已有） |

### 2.3 文件智能检查页（check/index.vue）

| 对接项 | 前端页面 | 后端接口 |
|--------|----------|----------|
| 提交合规检查 | 重新检查按钮 | POST /api/bid/check/submit |
| 获取检查报告 | 评分条+维度卡片+问题列表 | GET /api/bid/check/report/{projectId} |
| 获取检查明细 | 问题展开详情 | GET /api/bid/check/detail/{id} |

### 2.4 偏离表自动生成页（deviation/index.vue）

| 对接项 | 前端页面 | 后端接口 |
|--------|----------|----------|
| 触发偏差分析 | 分析按钮 | POST /api/bid/deviation/analyze |
| 获取偏差结果 | 偏离表展示 | GET /api/bid/deviation/result/{projectId} |

### 2.5 合规性审查页（compliance/index.vue）

| 对接项 | 前端页面 | 后端接口 |
|--------|----------|----------|
| 提交合规审查 | 审查按钮 | POST /api/bid/check/submit |
| 获取审查报告 | 审查结果展示 | GET /api/bid/check/report/{projectId} |
| 获取审查明细 | 明细展开 | GET /api/bid/check/detail/{id} |

### 2.6 风险点预警页（risk/index.vue）

| 对接项 | 前端页面 | 后端接口 |
|--------|----------|----------|
| 触发风险扫描 | 扫描按钮 | POST /api/bid/risk/scan/{projectId} |
| 获取风险列表 | 风险卡片列表 | GET /api/bid/risk/list/{projectId} |
| 处理风险预警 | 处理按钮 | PUT /api/bid/risk/handle/{id} |
| 订阅风险通知 | 订阅开关 | POST /api/bid/risk/subscribe |

## 三、公共组件对接说明

| 组件 | 对接说明 |
|------|----------|
| PageHeader | 无需接口对接，纯展示组件 |
| StatCard | 接口返回统计数值后传入props |
| ScoreBar | 接口返回评分后传入props |
| StepBar | 根据接口状态更新步骤进度 |
| DeviationTag | 根据偏差数据渲染标签 |
| RiskLevelTag | 根据风险等级数据渲染标签 |
| SeverityTag | 根据严重程度数据渲染标签 |
| FileStatusTag | 根据解析/检查状态数据渲染标签 |
| EmptyState | 无数据时展示，无需接口对接 |
| SectionBlock | 纯布局组件，无需接口对接 |

## 四、对接注意事项

- 前端使用Vue2 + Element UI，接口调用使用axios
- SSE流式接口需使用EventSource或类似库
- 所有接口需携带认证Token（复用若依框架的请求拦截器）
- 接口返回格式遵循若依框架统一响应体 {code, msg, data}
- 前端页面已有静态Mock数据，对接时需替换为真实API调用
