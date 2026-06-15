# [概要设计]协同与审批（PC端）

## 1. 现状与实施路径

### 1.1 当前现状

当前系统已基于若依框架（ry_vue）完成基础权限管理、项目管理、知识库、竞对管理、消息中心、待办任务等模块。前端使用Vue2 + Element UI，后端使用Spring Boot + MyBatis + JdbcTemplate。

**与协同与审批相关的已有能力：**
- 项目管理（bid_project/bid_project_member）：项目与成员基础数据
- 消息中心（bid_user_message）：支持approval/approval_result/collab等消息类型，已有推送与已读机制
- 待办任务（bid_todo_task）：支持approval/edit/check/submit任务类型，已有创建与状态更新接口
- 前端页面占位：`collaboration/edit`、`collaboration/version`、`collaboration/approval` 三个页面已创建但为空壳

**尚无的能力：**
- 无协同编辑：无WebSocket实时协作、无评论/批注、无协同任务分配
- 无版本管理：无文件版本记录、无差异对比、无回滚机制
- 无审批流程：无审批单、无审批节点配置、无审批流转引擎

### 1.2 需求差异

| 对比项 | 现有情况 | 本次需求 |
|--------|----------|----------|
| 协同编辑 | 无 | 多人在线同时编辑投标文件，评论批注，任务分配与跟踪 |
| 版本管理 | 无 | 版本历史记录，差异对比，标签备注，一键回滚 |
| 审批流程 | 无 | 发起审批，多级顺序签批，退回修改，催办通知，定稿锁定 |
| 消息联动 | 已有消息类型但未对接审批 | 审批待办/催办/结果通知推送至消息中心 |
| 待办联动 | 已有任务类型但未对接审批 | 审批节点自动创建待办任务 |

### 1.3 实现路径

1. **数据库表创建**：新建审批流程模板表、审批单表、审批节点表、文件版本表、协同评论表、协同任务表
2. **后端服务开发**：审批流程服务（模板管理、审批单创建、节点流转、催办计时）、版本管理服务（版本记录、差异对比、回滚）、协同编辑服务（WebSocket会话管理、评论/任务CRUD）
3. **消息与待办对接**：审批流转时自动写入bid_user_message和bid_todo_task，复用现有消息中心和待办机制
4. **前端页面开发**：基于Vue2 + Element UI，实现协同编辑、版本管理、审批流程三个页面，替换现有空壳页面

## 2. 业务设计方案

### 2.1 核心规则

1. **编辑权限控制**：仅被加入项目团队的成员可参与协同编辑，成员编辑权限由项目经理分配
2. **自动保存机制**：系统每隔固定时间间隔自动保存编辑内容为版本记录，防止内容丢失
3. **定稿后锁定**：文件通过审批进入"已定稿"状态后，所有成员不可再编辑
4. **评论留痕原则**：评论仅支持标记为已解决，不支持物理删除，确保协作过程全程留痕
5. **版本不可删除**：历史版本仅可查看和对比，不支持物理删除
6. **回滚生成新版本**：每次回滚操作自动生成新版本记录，原历史不丢失
7. **提交审批版锁定**：文件提交审批时当前版本标记为"审批中"，审批期间不可覆盖
8. **流程配置前置**：审批流程模板由管理员预先配置，发起后不可中途修改节点
9. **逐级顺序审批**：前一节点未完成前，后续节点不可提前介入
10. **退回重新流转**：审批被退回后，重新提交时流程从第一节点重新开始
11. **审批意见必填**：审批人选择通过或退回时，意见字段为必填
12. **意见永久留存**：所有节点审批意见、时间、操作人永久留存，不可修改或删除
13. **超时催办**：审批节点超时未处理，系统自动发送催办通知至审批人及其上级

### 2.2 覆盖场景

- **场景1：多人协同编辑**：项目经理分配编辑任务 → 多成员同时在线编辑 → 工具栏/底部状态栏/在线成员面板实时展示在线人数与成员列表 → 成员对异议段落发起评论讨论 → 问题解决后标记评论已解决 → 编辑完成标记任务完成 → 系统自动保存版本
- **场景2：版本差异对比**：成员进入版本管理 → 选择两个历史版本 → 系统展示增删改差异内容
- **场景3：版本回滚**：成员选择目标历史版本 → 确认回滚 → 文件恢复至该版本 → 回滚操作生成新版本记录
- **场景4：发起审批**：编制完成 → 选择审批流程模板 → 填写审批说明 → 系统按模板生成审批单 → 推送至第一节点审批人
- **场景5：审批通过**：审批人查阅文件 → 填写意见 → 选择通过 → 系统推送至下一节点 → 最终节点通过 → 文件定稿锁定
- **场景6：审批退回**：审批人选择退回 → 文件退回发起人 → 发起人修改后重新提交 → 流程从第一节点重新开始
- **场景7：超时催办**：审批节点超时 → 系统自动催办通知 → 推送至审批人及上级 → 消息中心红色标注

## 3. 系统架构图

```
+------------------------------------------------------------------+
|                     Vue2 + Element UI 前端                        |
|  +--------------------+ +--------------------+ +----------------+ |
|  |   协同编辑页面     | |   版本管理页面     | |  审批流程页面  | |
|  |  编辑器/评论/任务  | |  版本列表/对比/    | |  审批单/签批/  | |
|  |  在线成员面板      | |  回滚/标签备注     | |  流程图/催办   | |
|  +--------+-----------+ +--------+-----------+ +-------+--------+ |
|           |   WebSocket            |  HTTP              |  HTTP    |
+-----------+------------------------+--------------------+----------+
            |                        |                    |
+-----------v-----------+ +----------v----------+ +-------v----------+
|   协同编辑服务        | |   版本管理服务      | |   审批流程服务    |
|  CollabEditService    | |  DocVersionService  | |  ApprovalService |
|  - WebSocket会话管理  | |  - 版本记录生成     | |  - 审批单创建     |
|  - 评论CRUD           | |  - 差异比对算法     | |  - 节点流转       |
|  - 协同任务CRUD       | |  - 版本回滚         | |  - 催办计时       |
|  - 自动保存触发       | |  - 标签备注管理     | |  - 退回重提       |
+-----------+-----------+ +----------+----------+ +-------+----------+
            |                        |                    |
            v                        v                    v
+------------------------------------------------------------------+
|                        数据访问层 (DAO)                            |
|  CollabCommentMapper | CollabTaskMapper | DocVersionMapper        |
|  ApprovalFlowMapper  | ApprovalNodeMapper | ApprovalRecordMapper  |
+------------------------------------------------------------------+
            |                        |                    |
            v                        v                    v
+------------------------------------------------------------------+
|                          MySQL 数据库                             |
|  bid_collab_comment | bid_collab_task | bid_doc_version           |
|  bid_approval_flow  | bid_approval_node | bid_approval_record     |
|  bid_approval_flow_template | bid_approval_node_template         |
+------------------------------------------------------------------+
            |                                             |
            v                                             v
+---------------------------+              +---------------------------+
|  已有模块（复用）         |              |  已有模块（复用）         |
|  bid_user_message         |              |  bid_todo_task            |
|  消息推送（审批待办/      |              |  待办创建（审批/编辑任务）|
|  催办/结果通知）          |              |                           |
+---------------------------+              +---------------------------+
```

## 4. 数据流图

### 4.1 协同编辑主流程

```
[项目经理打开投标文件]
        |
        v
[分配编辑任务] --> [写入bid_collab_task] --> [推送bid_user_message]
        |
        v
[多成员WebSocket连接]
        |
        v
[Awareness同步在线成员] --> [工具栏/底部状态栏/在线成员面板实时更新人数与列表]
        |
        v
[成员编辑内容] --> [实时同步至其他在线成员]
        |
        +-- [发起评论] --> [写入bid_collab_comment] --> [推送消息给@成员]
        |       |
        |       v
        |   [回复评论] --> [更新comment] --> [标记已解决]
        |
        +-- [自动保存] --> [写入bid_doc_version] --> [版本号递增]
        |
        +-- [任务完成] --> [更新bid_collab_task状态]
```

### 4.2 版本管理流程

```
[协同编辑自动保存触发]
        |
        v
[生成版本记录] --> [写入bid_doc_version]
        |
        v
[用户进入版本管理]
        |
        +-- [差异对比] --> [查询两版本内容] --> [执行文本diff算法] --> [返回增删改标注]
        |
        +-- [添加标签/备注] --> [更新bid_doc_version标签字段]
        |
        +-- [回滚] --> [确认提示] --> [目标版本内容覆盖当前] --> [生成新版本记录（标注"回滚自V*.*"）]
```

### 4.3 审批流程主流程

```
[发起审批] --> [选择流程模板] --> [填写审批说明]
        |
        v
[按模板生成审批单] --> [写入bid_approval_flow + bid_approval_node]
        |
        v
[推送至第一节点] --> [写入bid_todo_task(approval)] --> [写入bid_user_message(approval)]
        |
        v
[审批人查阅文件并签批]
        |
        +-- [通过] --> [记录意见+时间至bid_approval_record] --> [推送至下一节点]
        |                                                              |
        |                                                              v
        |                                              [最后节点通过?]
        |                                                   |
        |                                          +--------+--------+
        |                                          | 是              | 否
        |                                          v                v
        |                                  [文件定稿锁定]    [继续流转至下一节点]
        |                                  [推送审批通过消息]
        |
        +-- [退回] --> [更新flow状态为"已退回"] --> [推送退回消息至发起人]
                              |
                              v
                     [发起人修改后重新提交] --> [流程从第一节点重新开始]
```

### 4.4 超时催办流程

```
[审批节点推送至审批人] --> [启动计时器]
        |
        v
[判断是否超时]
        |
        +-- [未超时处理完成] --> [正常流转]
        |
        +-- [超时未处理] --> [生成催办消息] --> [推送至审批人及上级] --> [bid_user_message标注超时]
```

## 5. 数据模型设计

### 5.1 bid_approval_flow_template（审批流程模板表）— 新增

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键（雪花算法） |
| template_name | varchar(100) | 模板名称（如"标准投标文件审批"） |
| node_count | int | 节点数量 |
| is_urgent_supported | tinyint(1) | 是否支持紧急审批（0否 1是） |
| status | varchar(20) | 状态（enabled/disabled） |
| create_user | bigint | 创建人 |
| create_time | datetime | 创建时间 |
| update_user | bigint | 更新人 |
| update_time | datetime | 更新时间 |

### 5.2 bid_approval_node_template（审批节点模板表）— 新增

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键（雪花算法） |
| template_id | bigint | 关联模板ID |
| node_order | int | 节点顺序（1,2,3...） |
| node_name | varchar(100) | 节点名称（如"技术审核"） |
| approver_type | varchar(20) | 审批人类型（fixed_user/role/department_leader） |
| approver_id | bigint | 固定审批人用户ID（approver_type=fixed_user时） |
| approver_role | varchar(50) | 审批人角色（approver_type=role时） |
| timeout_hours | int | 超时时限（小时），0表示不限 |
| create_time | datetime | 创建时间 |

### 5.3 bid_approval_flow（审批单表）— 新增

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键（雪花算法） |
| flow_no | varchar(50) | 审批单号（自动生成，如APV-20260526-001） |
| project_id | bigint | 关联项目ID |
| doc_version_id | bigint | 关联文件版本ID |
| template_id | bigint | 关联流程模板ID |
| applicant_id | bigint | 发起人用户ID |
| application_note | text | 审批说明 |
| attachment_url | varchar(500) | 附件URL |
| current_node_order | int | 当前节点顺序 |
| status | varchar(20) | 状态（pending/approved/rejected/recalled） |
| is_urgent | tinyint(1) | 是否紧急（0否 1是） |
| create_time | datetime | 创建时间 |
| update_time | datetime | 更新时间 |

### 5.4 bid_approval_record（审批记录表）— 新增

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键（雪花算法） |
| flow_id | bigint | 关联审批单ID |
| node_order | int | 节点顺序 |
| node_name | varchar(100) | 节点名称 |
| approver_id | bigint | 审批人用户ID |
| result | varchar(20) | 处理结果（approved/rejected） |
| opinion | text | 审批意见（必填） |
| handle_time | datetime | 处理时间 |
| is_timeout | tinyint(1) | 是否超时处理（0否 1是） |
| create_time | datetime | 创建时间 |

### 5.5 bid_doc_version（文件版本表）— 新增

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键（雪花算法） |
| project_id | bigint | 关联项目ID |
| file_name | varchar(255) | 文件名 |
| version_no | varchar(20) | 版本号（如V1.0, V1.1, V2.0） |
| version_seq | int | 版本序号（自增） |
| content_snapshot | longtext | 文件内容快照 |
| file_url | varchar(500) | 文件存储URL |
| operator_id | bigint | 操作人ID |
| label | varchar(100) | 版本标签（如"提交审批版"） |
| remark | varchar(500) | 版本备注 |
| is_approval_locked | tinyint(1) | 是否审批锁定（0否 1是） |
| rollback_from | varchar(20) | 回滚来源版本号（回滚时填写） |
| create_time | datetime | 创建时间 |

### 5.6 bid_collab_comment（协同评论表）— 新增

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键（雪花算法） |
| project_id | bigint | 关联项目ID |
| doc_version_id | bigint | 关联文件版本ID |
| paragraph_id | varchar(50) | 段落标识（定位评论位置） |
| content | text | 评论内容 |
| author_id | bigint | 评论人ID |
| parent_id | bigint | 父评论ID（回复时填写，顶级评论为空） |
| is_resolved | tinyint(1) | 是否已解决（0否 1是） |
| mention_user_ids | varchar(500) | @提及的用户ID列表（逗号分隔） |
| create_time | datetime | 创建时间 |
| update_time | datetime | 更新时间 |

### 5.7 bid_collab_task（协同任务表）— 新增

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键（雪花算法） |
| project_id | bigint | 关联项目ID |
| doc_version_id | bigint | 关联文件版本ID |
| title | varchar(200) | 任务标题 |
| assignee_id | bigint | 被分配人ID |
| assigner_id | bigint | 分配人ID |
| description | text | 任务说明 |
| due_time | datetime | 截止时间 |
| status | varchar(20) | 状态（pending/doing/done/overdue） |
| create_time | datetime | 创建时间 |
| update_time | datetime | 更新时间 |

**表关系：**
- bid_approval_flow_template 1:N bid_approval_node_template（模板包含多个节点，通过template_id关联）
- bid_approval_flow 1:N bid_approval_record（审批单包含多条审批记录，通过flow_id关联）
- bid_project 1:N bid_approval_flow（项目拥有多个审批单，通过project_id关联）
- bid_project 1:N bid_doc_version（项目拥有多个文件版本，通过project_id关联）
- bid_doc_version 1:1 bid_approval_flow（版本关联审批单，通过doc_version_id关联）
- bid_doc_version 1:N bid_collab_comment（版本拥有多条评论，通过doc_version_id关联）
- bid_doc_version 1:N bid_collab_task（版本拥有多个协同任务，通过doc_version_id关联）

## 6. 接口设计

### 6.1 协同编辑接口 — 新增

| 接口 | 方法 | 说明 |
|------|------|------|
| /collab/edit/connect | GET(WebSocket) | 建立协同编辑WebSocket连接 |
| /collab/edit/sync | WS消息 | 实时同步编辑内容 |
| /collab/comment/list | GET | 获取文件评论列表 |
| /collab/comment | POST | 发起评论 |
| /collab/comment/{id}/reply | POST | 回复评论 |
| /collab/comment/{id}/resolve | PUT | 标记评论已解决 |
| /collab/task/list | GET | 获取协同任务列表 |
| /collab/task | POST | 创建协同任务 |
| /collab/task/{id}/status | PUT | 更新任务状态 |
| /collab/members/online | GET | 获取在线编辑成员列表（保留兼容；**前端在线人数由 WebSocket 会话实时维护，协同编辑页不调用**） |

### 6.2 版本管理接口 — 新增

| 接口 | 方法 | 说明 |
|------|------|------|
| /doc/version/list | GET | 获取文件版本历史列表 |
| /doc/version/{id} | GET | 获取版本详情 |
| /doc/version/diff | GET | 两个版本差异对比 |
| /doc/version/{id}/rollback | POST | 回滚至指定版本 |
| /doc/version/{id}/label | PUT | 添加/修改版本标签和备注 |

### 6.3 审批流程接口 — 新增

| 接口 | 方法 | 说明 |
|------|------|------|
| /approval/template/list | GET | 获取审批流程模板列表 |
| /approval/template/{id} | GET | 获取模板详情（含节点列表） |
| /approval/flow | POST | 发起审批 |
| /approval/flow/{id} | GET | 获取审批单详情 |
| /approval/flow/{id}/approve | PUT | 审批通过 |
| /approval/flow/{id}/reject | PUT | 审批退回 |
| /approval/flow/{id}/recall | PUT | 撤回审批 |
| /approval/flow/mine | GET | 我待审批的列表 |
| /approval/flow/sent | GET | 我发起的审批列表 |
| /approval/flow/done | GET | 我已处理的审批列表 |
| /approval/flow/{id}/records | GET | 获取审批记录（全节点意见） |

### 6.4 已有接口复用

| 接口 | 方法 | 说明 |
|------|------|------|
| /message/list | GET | 消息列表（审批通知通过此接口展示） |
| /message/{id}/read | PUT | 标记消息已读 |
| /message/unread | GET | 未读消息数 |
| /project/{id}/todos | GET | 项目待办列表 |
| /project/todos/{taskId} | PUT | 更新待办状态 |
| /common/upload | POST | 文件上传 |

## 7. 约束与限制

- 审批单号自动生成，格式APV-日期-3位序号，全局唯一
- 审批流程模板由系统管理员配置，发起审批时选择，发起后不可修改
- 审批意见为必填项，不填写不允许提交
- 文件定稿后禁止任何成员再次编辑
- 历史版本不支持物理删除
- 回滚操作生成新版本记录，原版本历史不丢失
- 提交审批的版本在审批期间锁定，不可被覆盖
- 评论仅支持标记已解决，不支持删除
- 协同编辑WebSocket连接需鉴权，非项目成员拒绝连接
- 超时催办通知同时推送至审批人和其上级管理人员
- 所有Long类型ID使用雪花算法生成
- 审批退回后重新提交，流程从第一节点重新开始流转
