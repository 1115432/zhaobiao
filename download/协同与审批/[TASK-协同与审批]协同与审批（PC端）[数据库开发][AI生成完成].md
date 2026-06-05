# 协同与审批（PC端）数据库开发文档

## 一、任务概述

| 项目 | 内容 |
|------|------|
| 需求ID | 317548358238949376 |
| 模块名称 | 协同与审批（PC端） |
| 开发类型 | 数据库开发 |
| 数据库 | ry_vue |
| 执行状态 | ✅ AI生成完成 |

## 二、数据库变更清单

| 序号 | 表名 | 说明 | 操作类型 |
|------|------|------|---------|
| 1 | bid_collab_document | 协同文档表 | 新增 |
| 2 | bid_collab_document_snapshot | 文档快照表 | 新增 |
| 3 | bid_collab_comment | 协同批注表 | 新增 |
| 4 | bid_collab_task | 协同任务表 | 新增 |
| 5 | bid_doc_version | 文档版本表 | 新增 |
| 6 | bid_approval_flow_template | 审批流程模板表 | 新增 |
| 7 | bid_approval_node_template | 审批节点模板表 | 新增 |
| 8 | bid_approval_flow | 审批流程实例表 | 新增 |
| 9 | bid_approval_record | 审批记录表 | 新增 |

## 三、各表结构详情

### 3.1 协同文档表（bid_collab_document）

| 字段 | 类型 | 必填 | 默认值 | 中文含义 |
|------|------|------|--------|---------|
| id | bigint | 是 | 自增 | 主键ID |
| doc_name | varchar(128) | 是 | - | 文档唯一标识（对应Yjs room名） |
| doc_title | varchar(255) | 否 | NULL | 文档显示标题 |
| doc_type | varchar(32) | 否 | docx | 文档类型：docx/xlsx/pdf |
| project_id | bigint | 否 | NULL | 关联项目ID |
| current_version | int | 是 | 1 | 当前版本号 |
| created_by | varchar(64) | 否 | '' | 创建人 |
| create_time | datetime | 否 | CURRENT_TIMESTAMP | 创建时间 |
| updated_by | varchar(64) | 否 | '' | 最后修改人 |
| update_time | datetime | 否 | CURRENT_TIMESTAMP ON UPDATE | 最后修改时间 |
| del_flag | char(1) | 否 | '0' | 删除标志（0=存在 2=删除） |

索引：PRIMARY KEY(id), UNIQUE uk_doc_name(doc_name), idx_project_id(project_id)

### 3.2 文档快照表（bid_collab_document_snapshot）

| 字段 | 类型 | 必填 | 默认值 | 中文含义 |
|------|------|------|--------|---------|
| id | bigint | 是 | 自增 | 主键ID |
| doc_name | varchar(128) | 是 | - | 文档唯一标识 |
| snapshot_data | longblob | 是 | - | Yjs文档快照（二进制） |
| version | int | 否 | 1 | 快照版本号 |
| created_time | datetime | 否 | CURRENT_TIMESTAMP | 快照时间 |

索引：PRIMARY KEY(id), idx_doc_name(doc_name), idx_doc_version(doc_name, version)

### 3.3 协同批注表（bid_collab_comment）

| 字段 | 类型 | 必填 | 默认值 | 中文含义 |
|------|------|------|--------|---------|
| id | bigint | 是 | 自增 | 主键ID |
| doc_name | varchar(128) | 是 | - | 文档唯一标识 |
| user_id | bigint | 是 | - | 批注人用户ID |
| user_name | varchar(64) | 是 | - | 批注人姓名 |
| content | text | 是 | - | 批注内容 |
| status | tinyint | 是 | 0 | 状态：0待解决 1已解决 |
| anchor_index | int | 否 | NULL | 锚定位置（Quill index） |
| anchor_length | int | 否 | NULL | 锚定范围长度 |
| parent_id | bigint | 否 | NULL | 父批注ID（用于回复） |
| create_time | datetime | 否 | CURRENT_TIMESTAMP | 创建时间 |
| update_time | datetime | 否 | CURRENT_TIMESTAMP ON UPDATE | 更新时间 |
| del_flag | char(1) | 否 | '0' | 删除标志（0=存在 2=删除） |

索引：PRIMARY KEY(id), idx_doc_name(doc_name), idx_user_id(user_id)

### 3.4 协同任务表（bid_collab_task）

| 字段 | 类型 | 必填 | 默认值 | 中文含义 |
|------|------|------|--------|---------|
| id | bigint | 是 | 自增 | 主键ID |
| doc_name | varchar(128) | 是 | - | 文档唯一标识 |
| title | varchar(200) | 是 | - | 任务标题 |
| assignee_id | bigint | 是 | - | 指派人用户ID |
| assignee_name | varchar(64) | 是 | - | 指派人姓名 |
| creator_id | bigint | 是 | - | 创建人用户ID |
| description | varchar(500) | 否 | NULL | 任务说明 |
| deadline | datetime | 否 | NULL | 截止时间 |
| status | tinyint | 是 | 0 | 状态：0待处理 1已完成 2已逾期 |
| create_time | datetime | 否 | CURRENT_TIMESTAMP | 创建时间 |
| update_time | datetime | 否 | CURRENT_TIMESTAMP ON UPDATE | 更新时间 |
| del_flag | char(1) | 否 | '0' | 删除标志（0=存在 2=删除） |

索引：PRIMARY KEY(id), idx_doc_name(doc_name), idx_assignee(assignee_id, status)

### 3.5 文档版本表（bid_doc_version）

| 字段 | 类型 | 必填 | 默认值 | 中文含义 |
|------|------|------|--------|---------|
| id | bigint | 是 | 自增 | 主键ID |
| doc_name | varchar(128) | 是 | - | 文档唯一标识 |
| version_no | int | 是 | - | 版本号 |
| version_label | varchar(100) | 否 | NULL | 版本标签（如：提交审批版、终稿） |
| snapshot_id | bigint | 否 | NULL | 关联快照ID |
| content_text | longtext | 否 | NULL | 版本内容文本（用于diff对比） |
| file_size | varchar(20) | 否 | NULL | 文件大小 |
| operator_id | bigint | 否 | NULL | 操作人用户ID |
| operator_name | varchar(64) | 否 | NULL | 操作人姓名 |
| remark | varchar(500) | 否 | NULL | 版本备注 |
| create_time | datetime | 否 | CURRENT_TIMESTAMP | 创建时间 |

索引：PRIMARY KEY(id), idx_doc_name(doc_name), idx_doc_version(doc_name, version_no)

### 3.6 审批流程模板表（bid_approval_flow_template）

| 字段 | 类型 | 必填 | 默认值 | 中文含义 |
|------|------|------|--------|---------|
| id | bigint | 是 | 自增 | 主键ID |
| template_name | varchar(100) | 是 | - | 模板名称 |
| template_code | varchar(50) | 是 | - | 模板编码（唯一） |
| description | varchar(500) | 否 | NULL | 模板说明 |
| status | tinyint | 是 | 0 | 状态：0启用 1停用 |
| create_by | varchar(64) | 否 | '' | 创建人 |
| create_time | datetime | 否 | CURRENT_TIMESTAMP | 创建时间 |
| update_by | varchar(64) | 否 | '' | 更新人 |
| update_time | datetime | 否 | CURRENT_TIMESTAMP ON UPDATE | 更新时间 |

索引：PRIMARY KEY(id), UNIQUE uk_template_code(template_code)

### 3.7 审批节点模板表（bid_approval_node_template）

| 字段 | 类型 | 必填 | 默认值 | 中文含义 |
|------|------|------|--------|---------|
| id | bigint | 是 | 自增 | 主键ID |
| template_id | bigint | 是 | - | 关联模板ID |
| node_order | int | 是 | - | 节点顺序（从1开始） |
| node_name | varchar(100) | 是 | - | 节点名称 |
| approver_type | varchar(20) | 是 | - | 审批人类型：user指定用户/role指定角色/dept_head部门负责人 |
| approver_id | bigint | 否 | NULL | 审批人ID（用户ID/角色ID/部门ID） |
| timeout_hours | int | 否 | NULL | 超时时间（小时），null不限 |
| create_time | datetime | 否 | CURRENT_TIMESTAMP | 创建时间 |

索引：PRIMARY KEY(id), idx_template_id(template_id)

### 3.8 审批流程实例表（bid_approval_flow）

| 字段 | 类型 | 必填 | 默认值 | 中文含义 |
|------|------|------|--------|---------|
| id | bigint | 是 | 自增 | 主键ID |
| flow_no | varchar(50) | 是 | - | 审批单号（SP-年份-序号） |
| template_id | bigint | 否 | NULL | 关联模板ID |
| title | varchar(200) | 是 | - | 审批标题 |
| description | text | 否 | NULL | 审批说明 |
| doc_name | varchar(128) | 否 | NULL | 关联文档标识 |
| project_id | bigint | 否 | NULL | 关联项目ID |
| applicant_id | bigint | 是 | - | 发起人用户ID |
| applicant_name | varchar(64) | 否 | NULL | 发起人姓名 |
| current_node | int | 否 | 1 | 当前节点序号 |
| status | tinyint | 是 | 0 | 状态：0审批中 1已通过 2已退回 3已撤回 |
| urgent_flag | tinyint | 否 | 0 | 加急标志：0普通 1加急 |
| create_time | datetime | 否 | CURRENT_TIMESTAMP | 发起时间 |
| update_time | datetime | 否 | CURRENT_TIMESTAMP ON UPDATE | 更新时间 |

索引：PRIMARY KEY(id), UNIQUE uk_flow_no(flow_no), idx_applicant(applicant_id, status), idx_doc_name(doc_name), idx_project_id(project_id)

### 3.9 审批记录表（bid_approval_record）

| 字段 | 类型 | 必填 | 默认值 | 中文含义 |
|------|------|------|--------|---------|
| id | bigint | 是 | 自增 | 主键ID |
| flow_id | bigint | 是 | - | 关联审批流程ID |
| node_order | int | 是 | - | 节点序号 |
| node_name | varchar(100) | 否 | NULL | 节点名称 |
| approver_id | bigint | 是 | - | 审批人用户ID |
| approver_name | varchar(64) | 否 | NULL | 审批人姓名 |
| action | varchar(20) | 否 | NULL | 审批动作：pass通过/reject退回/recall撤回 |
| comment | varchar(500) | 否 | NULL | 审批意见 |
| action_time | datetime | 否 | NULL | 审批时间 |
| timeout_reminded | tinyint | 否 | 0 | 是否已催办：0未催办 1已催办 |
| create_time | datetime | 否 | CURRENT_TIMESTAMP | 创建时间 |

索引：PRIMARY KEY(id), idx_flow_id(flow_id), idx_approver(approver_id, action)

## 四、数据库变更DDL文件

详见：`[TASK-协同与审批]协同与审批（PC端）-DDL.sql`

## 五、执行记录

| 序号 | 操作 | 表名 | 执行结果 |
|------|------|------|---------|
| 1 | CREATE TABLE | bid_collab_document | ✅ 成功 |
| 2 | CREATE TABLE | bid_collab_document_snapshot | ✅ 成功 |
| 3 | CREATE TABLE | bid_collab_comment | ✅ 成功 |
| 4 | CREATE TABLE | bid_collab_task | ✅ 成功 |
| 5 | CREATE TABLE | bid_doc_version | ✅ 成功 |
| 6 | CREATE TABLE | bid_approval_flow_template | ✅ 成功 |
| 7 | CREATE TABLE | bid_approval_node_template | ✅ 成功 |
| 8 | CREATE TABLE | bid_approval_flow | ✅ 成功 |
| 9 | CREATE TABLE | bid_approval_record | ✅ 成功 |

## 六、约束说明

- 所有表均未使用外键约束（遵循项目规范）
- 子表通过索引关联主表（如idx_template_id、idx_flow_id等）
- 逻辑删除使用del_flag字段（0=存在 2=删除）
