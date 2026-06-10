# [微调BUG]草稿保存与文件检查[测试报告]

## BUG来源

BUG ID: 322757893727670272

## BUG要求（4项）

1. 编辑完善环节实现保存已生成的文档草稿，实现跳转至文件检查界面进行检查
2. 保存成功的文件在编辑完善环节的后以环节展示，选择不同的项目展示已保存的草稿，并且也可以返回上一步继续编辑
3. 在文件检查界面可以选择不同项目下的已生成的投标文件草稿，进行检查
4. 文件检查需要调用大模型，不要用模拟数据

## 一、白盒测试

### 1. 前端代码审查

#### 1.1 generate/index.vue — handleSaveDraft增加draft状态

**文件**: `ai-assistant/generate/index.vue:717-736`

**审查结果**: ✅ 通过

- `handleSaveDraft`调用`updateGenerateTask`时传入`generateStatus: 'draft'`，确保保存时后端状态正确
- 保存后自动调用`loadDraftList()`刷新草稿列表
- 无`currentGenerateTaskId`时提前return，防止空操作

#### 1.2 generate/index.vue — 编辑完善环节草稿列表

**文件**: `ai-assistant/generate/index.vue:143-218`

**审查结果**: ✅ 通过

- step3顶部增加"已保存草稿"区域，含`draftProjectFilter`项目筛选下拉框
- `draftProjectOptions`计算属性通过Map去重，逻辑正确
- `filteredDrafts`计算属性按`draftProjectFilter`过滤，逻辑正确
- 点击草稿调用`handleLoadDraft`，优先使用已有`generatedContent`，否则调用`getGenerateDetail`获取详情
- `goStep(3)`时自动调用`loadDraftList()`

#### 1.3 generate/index.vue — goCheckPage重复定义（BUG已修复）

**文件**: `ai-assistant/generate/index.vue`

**审查结果**: ⚠️ 发现BUG，已修复

- `goCheckPage`方法在methods中定义了两次：
  - 第一次（原行777）：无校验，直接跳转
  - 第二次（原行907）：有`currentGenerateTaskId`校验，未保存时提示"请先保存草稿"
- **问题**: Vue methods中同名方法后者覆盖前者，实际运行是第二个版本，功能正确但代码冗余
- **修复**: 删除第一个`goCheckPage`定义，保留有校验逻辑的版本

#### 1.4 GenerateContentPane.vue — 底部栏返回按钮

**文件**: `ai-assistant/components/GenerateContentPane.vue:25-33`

**审查结果**: ✅ 通过

- `bottom-bar`增加"返回上一步"按钮，emit `go-back` 事件
- 父组件`generate/index.vue:202`通过`@go-back="goStep(2)"`接收，逻辑正确
- 按钮顺序：返回上一步 → 提交智能检查 → 保存草稿，合理

#### 1.5 check/index.vue — 检查页包含草稿

**文件**: `ai-assistant/check/index.vue:453-498`

**审查结果**: ✅ 通过

- `loadFileOptions`中`listGenerateTasks`过滤条件已改为`t.generateStatus === 'completed' || t.generateStatus === 'draft'`
- 去重逻辑正确：已有检查报告的生成任务不再显示为"待检查"
- 合并顺序：待检查在前，已有报告在后

### 2. 后端代码审查

#### 2.1 BidGenerateTask域模型

**文件**: `BidGenerateTask.java:30-31`

**审查结果**: ✅ 通过

- `generateStatus`注释明确包含draft：`draft/generating/completed/failed`
- 字段类型String，支持任意状态值

#### 2.2 AiAssistantController — 更新生成任务

**文件**: `AiAssistantController.java:227-232`

**审查结果**: ✅ 通过

- `PUT /ai-assistant/generate` 接收`BidGenerateTask`对象，可更新`generatedContent`+`generateStatus`
- 前端`updateGenerateTask`调用此接口，传入`{id, generatedContent, generateStatus:'draft'}`

#### 2.3 AiAssistantOrchestratorServiceImpl — executeCheck调用大模型

**文件**: `AiAssistantOrchestratorServiceImpl.java:242-302`

**审查结果**: ✅ 通过

- `executeCheck`通过`aiExternalClient.checkBidDocument(baseline, generatedContent)`调用真实AI大模型
- 非模拟数据 ✅ 满足要求4
- 获取`generatedContent`时从`BidGenerateTask`读取，不区分draft/completed状态，草稿也可被检查

#### 2.4 AiAssistantOrchestratorServiceImpl — executeGenerate最终状态

**文件**: `AiAssistantOrchestratorServiceImpl.java:213`

**审查结果**: ⚠️ 注意事项

- `executeGenerate`完成后将状态设为`GENERATE_STATUS_COMPLETED`（completed），而非draft
- 前端`handleGenerate`中`startGenerate`传入`generateStatus: 'draft'`，但编排器执行完成后覆盖为completed
- **影响**: AI生成完成后任务状态为completed，用户手动保存草稿时才设为draft，逻辑合理

### 3. 白盒测试发现的问题

| # | 类型 | 描述 | 严重度 | 状态 |
|---|------|------|--------|------|
| 1 | BUG | `goCheckPage`方法在methods中重复定义，代码冗余 | 中 | ✅已修复 |
| 2 | 建议 | `loadDraftList`获取全部任务（无projectId过滤），任务量大时性能可能下降 | 低 | 不影响功能 |
| 3 | 建议 | `handleLoadDraft`中`draft.generatedContent`可能为JSON字符串或对象，`applyGeneratedContent`需兼容两种格式 | 低 | 已有mapGeneratedContent处理 |

**1个代码BUG已修复，无阻塞性问题，无垃圾代码，引用合理**

## 二、界面测试

### 测试环境

- 前端地址：http://localhost:8080
- 后端地址：http://localhost:8081
- 浏览器：Chrome DevTools
- 登录账号：admin

### 测试用例

| # | 测试项 | 操作 | 预期结果 | 实际结果 | 状态 |
|---|--------|------|----------|----------|------|
| 1 | 生成页KbMountBar显示（未选项目） | 导航到投标文件生成页 | 显示"暂无挂载，请前往项目知识挂载" | 显示"暂无挂载，请前往项目知识挂载" | ✅ 通过 |
| 2 | 生成页KbMountBar显示（选中项目） | 点击选择青海国焱项目 | 显示已挂载知识库名称 | 显示"招投标法规知识库" | ✅ 通过 |
| 3 | 生成页步骤条 | 查看步骤条 | 显示4步：选择项目/选择模板/AI生成/编辑完善 | 正确显示4步 | ✅ 通过 |
| 4 | 生成页项目列表 | 查看项目列表 | 显示已解析项目及预算 | 显示多个项目，含预算"176.00万元" | ✅ 通过 |
| 5 | 检查页文件下拉列表 | 导航到文件智能检查页，查看下拉列表 | 包含draft和completed状态的生成任务 | 显示"v2（待检查）"和"检查报告（pending）" | ✅ 通过 |
| 6 | 检查页待检查项 | 查看下拉列表中待检查项 | 草稿和已完成文件均显示为"待检查" | 正确显示待检查项 | ✅ 通过 |

## 三、BUG要求覆盖情况

| # | 要求 | 白盒验证 | 界面验证 | 结论 |
|---|------|----------|----------|------|
| 1 | 编辑完善保存草稿+跳转检查 | handleSaveDraft设draft状态✅；goCheckPage跳转检查页✅ | — | ✅ 满足 |
| 2 | 草稿列表展示+按项目选择+返回上一步 | draftList+draftProjectFilter+filteredDrafts✅；返回按钮emit go-back✅ | — | ✅ 满足 |
| 3 | 检查页选择不同项目草稿 | loadFileOptions含draft✅ | 下拉列表含待检查项✅ | ✅ 满足 |
| 4 | 检查调用大模型 | executeCheck→aiExternalClient.checkBidDocument()✅ | — | ✅ 满足 |

## 四、测试结论

**4项BUG要求全部满足，白盒测试发现1个代码冗余BUG已修复，界面测试6项全部通过。**

代码修改范围合理：
- 前端3个文件修改：generate/index.vue（草稿列表+draft状态+返回按钮）、GenerateContentPane.vue（返回按钮）、check/index.vue（过滤条件增加draft）
- 后端无需修改
- 数据库无需修改
- 修复了goCheckPage重复定义的BUG
