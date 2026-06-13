# [TASK-004] 招标文件解析优化升级 - 前后端对接任务

## 1. 要做什么？

将前端静态页面从Mock数据切换为后端API真实数据，完成前后端联调对接。

## 2. 有哪些文件/接口？

### 2.1 前端修改文件

| 文件 | 类型 | 作用 |
|------|------|------|
| front/src/api/docApi.js | 修改 | 新增getProjectDetail方法 |
| front/src/components/ProjectList.vue | 修改 | Mock数据替换为API调用 |
| front/src/data/bidMockData.js | 修改 | 移除Mock数据导入 |

### 2.2 后端对接接口

| 接口 | 方法 | 作用 |
|------|------|------|
| /api/project-detail/{id} | GET | 查询项目4表详情 |
| /api/projects | GET | 分页查询项目列表（含4表数据） |
| /api/extract-business | POST | 业务信息提取入库 |

## 3. 每个的作用是什么？

### 3.1 docApi.js修改

- 新增 `getProjectDetail(projectId)` 方法，调用 `GET /api/project-detail/${projectId}`

### 3.2 ProjectList.vue修改

- 导入新增API方法 `getProjectDetail`
- `toggleExpand` 展开时调用 `getProjectDetail(projectId)` 获取4表数据
- 新增响应式变量 `projectDetail` 存储4表数据
- Tab内容从Mock数据绑定改为 `projectDetail` 数据绑定
- Tab标签条数从Mock计算改为 `projectDetail` 实际条数

### 3.3 Mock数据清理

- 移除 `bidMockData.js` 的Mock数据导入
- ProjectList.vue不再依赖Mock数据

### 3.4 已有组件确认（无需修改）

| 组件 | 作用 |
|------|------|
| BasicInfoTab | 表1：招标基础关键信息键值对表格+来源标注 |
| ClauseTab | 表2：实质性条款列表+类型颜色标签+原文引用 |
| BizReqTab | 表3：商务资质要求+类别标签+关联评分项编号 |
| ScoreTab | 表4：商务评分细则+关联编号标签+分值 |

4个Tab组件已在静态前端阶段创建，仅需确认Props接口与后端返回数据结构一致。
