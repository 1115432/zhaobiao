# 协同与审批模块 - 白盒测试报告

**测试日期**: 2026-06-05  
**测试人员**: AI自动化测试  
**测试范围**: 后端Service/Controller层代码审查、前端Vue组件代码审查

---

## 一、审查文件清单

| 文件 | 类型 | 审查状态 |
|------|------|---------|
| CollabEditController.java | 后端Controller | ✅ 已审查 |
| CollabEditServiceImpl.java | 后端Service | ✅ 已审查 |
| DocVersionController.java | 后端Controller | ✅ 已审查 |
| DocVersionServiceImpl.java | 后端Service | ✅ 已审查 |
| ApprovalFlowController.java | 后端Controller | ✅ 已审查 |
| ApprovalFlowServiceImpl.java | 后端Service | ✅ 已审查 |
| BidCollabDocument.java | 后端Domain | ✅ 已审查 |
| BidDocVersion.java | 后端Domain | ✅ 已审查 |
| BidApprovalFlow.java | 后端Domain | ✅ 已审查 |
| collaboration/index.js | 前端API | ✅ 已审查 |
| edit/index.vue | 前端组件 | ✅ 已审查 |
| version/index.vue | 前端组件 | ✅ 已审查 |
| approval/index.vue | 前端组件 | ✅ 已审查 |

---

## 二、安全问题检查

### 2.1 注入攻击
- [x] **SQL注入**: MyBatis使用`#{}`参数化查询，未发现`${}`拼接，安全 ✅
- [x] **XSS**: 前端使用Vue模板`{{}}`自动转义，安全 ✅
- [x] **命令注入**: 未发现命令执行代码 ✅

### 2.2 认证与授权
- [x] **认证**: 所有Controller接口均使用`@PreAuthorize`注解进行权限控制 ✅
- [x] **授权/IDOR**: 审批通过/退回校验当前用户为节点审批人；撤回校验为发起人 ✅
- ⚠️ **IDOR风险**: `resolveComment`接口仅校验评论ID存在，未校验操作人是否为文档协作者（低风险）

### 2.3 CSRF
- [x] RuoYi框架内置CSRF防护机制 ✅

### 2.4 竞态条件
- ⚠️ **TOCTOU**: `saveDocument`方法先查询文档再更新版本号，高并发下可能产生版本号冲突（中风险）
  - 建议：使用数据库乐观锁或`UPDATE ... WHERE version = ?`原子操作

### 2.5 信息泄露
- [x] 异常信息使用`ServiceException`统一处理，未泄露堆栈 ✅
- ⚠️ `ServiceException("文档不存在: " + docName)`包含业务数据，可能被用于枚举（低风险）

### 2.6 DoS
- ⚠️ `compareVersions`对大文档执行逐行diff，无行数限制，可能导致内存溢出（中风险）
  - 建议：添加最大行数限制或异步处理

---

## 三、代码质量问题

### BUG-WB-001: 审批单号生成可能重复 [中]
- **文件**: `ApprovalFlowServiceImpl.java:276`
- **问题**: `generateFlowNo()`使用`System.currentTimeMillis() % 1000`生成序号，同一秒内并发请求会产生重复单号
- **修复建议**: 使用数据库序列或Redis原子递增生成唯一序号

### BUG-WB-002: saveDocument版本号并发冲突 [中]
- **文件**: `CollabEditServiceImpl.java:136`
- **问题**: 先读取`currentVersion`再+1写入，并发保存时可能丢失版本
- **修复建议**: 使用`UPDATE bid_collab_document SET current_version = current_version + 1 WHERE doc_name = ?`原子操作

### BUG-WB-003: 项目/文件数据模型设计缺陷 [高]
- **文件**: `CollabEditController.java:33`
- **问题**: `listProjects()`调用`listDocuments(null)`返回所有文档，前端将文档ID作为projectId传给`listFiles`，导致文件列表为空
- **修复建议**: 新增项目表或在文档表增加project_id过滤逻辑，项目下拉返回真实项目列表

### BUG-WB-004: 任务指派人仅限在线成员 [高]
- **文件**: `edit/index.vue` (前端)
- **问题**: 新建任务对话框的指派人下拉数据源为`onlineMembers`，WebSocket未对接时始终为空
- **修复建议**: 指派人应从系统用户列表获取，可调用`/system/user/list`接口

### BUG-WB-005: compareResult空值访问 [中] (已修复)
- **文件**: `version/index.vue:161`
- **问题**: `compareResult`初始值为null，Vue模板无条件访问`compareResult.oldMeta`导致TypeError
- **状态**: 已修复，初始值改为`{}`

### BUG-WB-006: 版本对比返回格式不匹配 [中] (已修复)
- **文件**: `DocVersionServiceImpl.java:126-131`
- **问题**: 后端返回`version1`/`version2`/`diffLines`，前端期望`oldMeta`/`newMeta`/`oldContent`/`newContent`
- **状态**: 已修复，添加前端所需字段

### BUG-WB-007: cancelCompare重置compareResult为null [低] (已修复)
- **文件**: `version/index.vue:276`
- **问题**: 退出对比模式后`compareResult`被重置为null，再次渲染时可能报错
- **状态**: 已修复，改为`{}`

### BUG-WB-008: saveDocument contentText始终为null [低]
- **文件**: `CollabEditController.java:111`
- **问题**: `saveDocument`调用时`contentText`参数传null，版本记录中无文本内容，导致版本对比无内容可比较
- **修复建议**: 前端保存时应传递文档文本内容

---

## 四、业务逻辑审查

### 4.1 协同编辑
- ✅ 文档创建幂等（docName已存在则返回已有文档）
- ✅ 保存文档事务完整（快照+版本+文档更新在同一事务）
- ✅ 评论提交校验文档存在
- ✅ 任务创建校验文档存在并创建待办

### 4.2 版本管理
- ✅ 版本回滚创建新版本记录（非覆盖），保留历史
- ✅ 版本对比逐行diff算法正确
- ⚠️ 版本内容为空时对比结果无意义（因BUG-WB-008）

### 4.3 审批流程
- ✅ 审批发起校验文档和模板存在
- ✅ 审批通过自动推进到下一节点，最后节点通过则完成
- ✅ 审批退回直接终止流程
- ✅ 撤回校验发起人和审批中状态
- ✅ 超时催办逻辑完整
- ⚠️ 退回时不支持退回到指定节点重新审批（前端有退回节点选择但后端未实现）

---

## 五、修复代码清单

| BUG编号 | 文件 | 修改内容 |
|---------|------|---------|
| BUG-WB-005 | version/index.vue:161 | `compareResult: null` → `compareResult: {}` |
| BUG-WB-007 | version/index.vue:276 | `this.compareResult = null` → `this.compareResult = {}` |
| BUG-WB-006 | DocVersionServiceImpl.java:126-137 | 添加oldMeta/newMeta/oldContent/newContent字段 |

---

## 六、待修复问题优先级

| 优先级 | BUG编号 | 描述 |
|--------|---------|------|
| P0 | BUG-WB-003 | 项目/文件数据模型设计缺陷 |
| P0 | BUG-WB-004 | 任务指派人仅限在线成员 |
| P1 | BUG-WB-001 | 审批单号生成可能重复 |
| P1 | BUG-WB-002 | saveDocument版本号并发冲突 |
| P1 | BUG-WB-008 | saveDocument contentText为null |
| P2 | BUG-WB-005/006/007 | 版本对比相关BUG（已修复） |

---

## 七、测试结论

白盒测试共发现8个代码质量问题，其中3个已修复。剩余5个问题中，2个为高优先级（数据模型设计缺陷），3个为中低优先级（并发安全、功能完善）。建议优先解决P0级别问题后再进行下一轮测试。
