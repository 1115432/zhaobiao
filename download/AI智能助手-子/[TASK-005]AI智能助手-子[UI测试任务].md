# [TASK-005] AI智能助手-子 - UI测试任务

## 一、要做什么？

使用 Chrome DevTools 对 AI 智能助手三页（parse/generate/check）进行 UI 测试，验证页面交互、数据展示及数据库交互的正确性。测试用例置于前后端对接完成后执行。

**E2E 路径**：`tests/ai-assistant-e2e.spec.js`（新增）

## 二、测试用例

### 2.1 招标文件解析页（/ai-assistant/parse）

#### TC-PARSE-01：打开解析页并加载列表

| 步骤 | 操作 | 点击对象 | 验证目标 |
|------|------|---------|---------|
| 1 | 登录系统 | 用户名/密码输入框 + 登录按钮 | 成功进入首页 |
| 2 | 点击左侧菜单「AI 智能助手→招标文件解析」 | 菜单项「招标文件解析」 | 页面加载，显示 KbMountBar 挂载条与解析文件列表 |
| 3 | 验证挂载条 | KbMountBar 区域 | 展示当前项目已挂载知识库名称，与知识库模块一致 |
| 4 | 验证数据库 | — | 查询 bid_parse_result 表，列表条数与页面一致 |

#### TC-PARSE-02：上传并触发 AI 解析

| 步骤 | 操作 | 点击对象 | 验证目标 |
|------|------|---------|---------|
| 1 | 点击上传按钮 | 上传区域或「上传招标文件」按钮 | 弹出文件选择框 |
| 2 | 选择 PDF/Word 测试文件 | 文件选择器 | 上传进度显示 |
| 3 | 点击「开始解析」或自动触发 | executeParse 对应按钮 | 状态变为「解析中」，显示 loading |
| 4 | 等待解析完成 | — | parse_status 变为 parsed，详情 Tab 可切换 |
| 5 | 验证数据库 | — | bid_parse_result 对应记录 parse_status=parsed；project_summary 等字段有值；bid_risk_alert、bid_compliance_item 含 parse_result_id 的新增记录 |

#### TC-PARSE-03：解析详情 Tab 展示

| 步骤 | 操作 | 点击对象 | 验证目标 |
|------|------|---------|---------|
| 1 | 点击解析记录 | 左侧文件列表某行 | 右侧 ParseDetailTabs 加载 |
| 2 | 切换「基本信息」Tab | Tab「基本信息」 | 显示项目名称、编号、预算、工期等结构化字段 |
| 3 | 切换「风险预警」Tab | Tab「风险预警」 | 显示风险列表，含 high/medium/low 级别标签 |
| 4 | 切换「合规审查」Tab | Tab「合规审查」 | 显示合规项列表 |
| 5 | 验证数据库 | — | bid_risk_alert、bid_compliance_item 记录与 Tab 展示条数、内容一致 |

#### TC-PARSE-04：参标决策 - 决定参标

| 步骤 | 操作 | 点击对象 | 验证目标 |
|------|------|---------|---------|
| 1 | 在已 parsed 记录详情页 | — | 显示「决定参标」「放弃参标」按钮 |
| 2 | 点击「决定参标」 | 「决定参标」按钮 | 提示决策成功 |
| 3 | 验证数据库 | — | bid_parse_result.bid_decision=bid；bid_project 对应项目状态为投标准备中 |

#### TC-PARSE-05：参标决策 - 放弃参标

| 步骤 | 操作 | 点击对象 | 验证目标 |
|------|------|---------|---------|
| 1 | 点击「放弃参标」 | 「放弃参标」按钮 | 弹出原因输入框 |
| 2 | 输入放弃原因 | 原因输入框，如「预算不足」 | 输入框显示内容 |
| 3 | 确认提交 | 「确认」按钮 | 提示已放弃参标 |
| 4 | 验证数据库 | — | bid_parse_result.bid_decision=abandon，abandon_reason 与输入一致；bid_project 状态为归档 |

#### TC-PARSE-06：AI 助手面板折叠

| 步骤 | 操作 | 点击对象 | 验证目标 |
|------|------|---------|---------|
| 1 | 点击 PageHeader「AI 助手 ◀/▶」 | 折叠切换按钮 | 右侧 AiChatPanel 展开/收起 |
| 2 | 验证 AiChatPanel | 对话面板 | Mock 对话消息正常显示，头像为圆形不变形 |

### 2.2 投标文件生成页（/ai-assistant/generate）

#### TC-GEN-01：无 parsed 记录阻断

| 步骤 | 操作 | 点击对象 | 验证目标 |
|------|------|---------|---------|
| 1 | 选择无解析记录的项目 | 项目下拉框 | 页面提示需先完成招标文件解析 |
| 2 | 验证数据库 | — | 该项目 bid_parse_result 无 parse_status=parsed 记录 |

#### TC-GEN-02：模板推荐与触发生成

| 步骤 | 操作 | 点击对象 | 验证目标 |
|------|------|---------|---------|
| 1 | 进入生成页，选择已 parsed 项目 | 项目下拉框 | 模板推荐区域加载 |
| 2 | 查看推荐模板 | recommendTemplate 结果列表 | 显示与解析结果匹配的模板 |
| 3 | 选择模板并点击「开始生成」 | 「开始生成」按钮 | generate_status 变为 generating |
| 4 | 等待生成完成 | — | StepBar 步骤完成，草稿编辑区显示 generated_content |
| 5 | 验证数据库 | — | bid_generate_task.generate_status=completed；parse_result_id 有值；version_no 递增；bid_deviation_item 有新增记录；bid_doc_version 新增版本 |

#### TC-GEN-03：偏离表导出

| 步骤 | 操作 | 点击对象 | 验证目标 |
|------|------|---------|---------|
| 1 | 在已 completed 生成任务页 | — | 「导出偏离表」按钮可用 |
| 2 | 选择 Excel 格式并导出 | 「导出偏离表」→ 格式选择 → 「确认」 | 浏览器下载偏离表文件 |
| 3 | 验证数据库 | — | bid_deviation_item 记录数与导出内容行数一致 |

#### TC-GEN-04：跳转检查页

| 步骤 | 操作 | 点击对象 | 验证目标 |
|------|------|---------|---------|
| 1 | 点击「进入智能检查」 | 跳转按钮 | 路由跳转至 /ai-assistant/check，携带 generate_task_id |

### 2.3 文件智能检查页（/ai-assistant/check）

#### TC-CHK-01：选择待检查文件并触发检查

| 步骤 | 操作 | 点击对象 | 验证目标 |
|------|------|---------|---------|
| 1 | 进入检查页 | 菜单「文件智能检查」 | 页面加载，顶部文件选择下拉框 |
| 2 | 选择待检查投标文件版本 | fs-select 下拉框 | 选中 generate 版本 |
| 3 | 点击「重新检查」 | 「重新检查」按钮（btn-orange） | 显示 checking 动画，score-bar 隐藏 |
| 4 | 等待检查完成 | — | ScoreCircle 显示 total_score；高危/中级/低级统计数字更新 |
| 5 | 验证数据库 | — | bid_check_report.check_status=completed；total_score、high_issue_count、medium_issue_count、low_issue_count 与页面一致；check_detail JSON 含 dimensions 六维 |

#### TC-CHK-02：六维卡片与问题列表联动

| 步骤 | 操作 | 点击对象 | 验证目标 |
|------|------|---------|---------|
| 1 | 查看 CheckDimGrid | 六维卡片区域 | 显示完整性/一致性/常见错误/合规/敏感/评分覆盖六张卡片 |
| 2 | 点击「合规性审查」卡片 | dim-card（comply） | 问题列表过滤为合规性问题，卡片 active 高亮 |
| 3 | 点击高危筛选 | filter-btn「高危」 | 仅显示 severity=high 的问题项 |
| 4 | 展开某问题详情 | issue-item 行 | 显示问题位置、招标要求、修复建议 |
| 5 | 验证数据库 | — | check_detail.issues 中 severity/dim 与页面过滤结果一致 |

#### TC-CHK-03：检查报告摘要与导出

| 步骤 | 操作 | 点击对象 | 验证目标 |
|------|------|---------|---------|
| 1 | 查看右侧报告摘要 | report-panel 区域 | 各维度评分详情、评分点覆盖、AI 修复建议摘要 |
| 2 | 点击「导出检查报告」 | 顶部或摘要区「导出检查报告」按钮 | 弹出报告格式选择弹窗 |
| 3 | 选择 PDF 并确认导出 | 格式下拉 + 「确认导出」 | 浏览器下载检查报告 |
| 4 | 验证数据库 | — | bid_check_report.check_detail 内容与导出报告一致 |

#### TC-CHK-04：提交审批

| 步骤 | 操作 | 点击对象 | 验证目标 |
|------|------|---------|---------|
| 1 | 点击「提交审批」 | 顶部「提交审批」按钮（btn-primary） | 提示已提交至审批流程 |
| 2 | 进入协同与审批模块 | 菜单「协同与审批→审批流程」 | 可见对应检查报告审批单 |
| 3 | 验证数据库 | — | bid_approval_flow 新增记录，关联 check_report_id |

#### TC-CHK-05：ScoreCircle 动态渲染

| 步骤 | 操作 | 点击对象 | 验证目标 |
|------|------|---------|---------|
| 1 | 查看综合评分环 | ScoreCircle 组件 | 环形进度角度 = total_score × 3.6°，分数居中显示 |
| 2 | 重新检查后 | 「重新检查」按钮 | ScoreCircle 分数与 conic-gradient 同步更新 |

### 2.4 挂载条一致性（跨页）

#### TC-KB-01：KbMountBar 与知识库一致

| 步骤 | 操作 | 点击对象 | 验证目标 |
|------|------|---------|---------|
| 1 | 在知识库模块为项目挂载知识库 | 项目知识挂载页 | 挂载成功 |
| 2 | 进入解析页 | /ai-assistant/parse | KbMountBar 显示相同知识库名称 |
| 3 | 验证数据库 | — | 项目挂载关系表与 KbMountBar 展示一致 |

### 2.5 闭环串行测试

#### TC-E2E-01：解析→生成→检查全流程

| 步骤 | 操作 | 点击对象 | 验证目标 |
|------|------|---------|---------|
| 1 | 完成 TC-PARSE-02 解析 | — | parse_status=parsed |
| 2 | 参标决策决定参标 | TC-PARSE-04 | bid_decision=bid |
| 3 | 完成 TC-GEN-02 生成 | — | generate_status=completed |
| 4 | 完成 TC-CHK-01 检查 | — | check_status=completed，total_score 有值 |
| 5 | 验证数据库闭环 | — | 同一 project_id 下 parse_result → generate_task（parse_result_id）→ check_report（parse_result_id + generate_task_id）链路完整 |

## 三、人工业务测试（补充）

| 场景 | 验证点 |
|------|--------|
| 解析→生成→检查串行闭环 | 三页数据传递正确 |
| 偏离表 Excel/Word 导出格式 | 文件可正常打开，列与 bid_deviation_item 一致 |
| 检查报告 PDF 导出内容完整性 | 含六维评分、问题列表、修复建议 |
| 提交审批后在协同与审批模块可见 | 审批单状态与关联正确 |
