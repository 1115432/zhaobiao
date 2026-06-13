# [资料]APQP项目管理模块开发经验

## 1. 业务规则

### 1.1 项目状态与只读
- 状态：进行中/终止/已完成
- 终止/已完成时项目基础信息与内容均不可编辑

### 1.2 当前阶段判定
- 按阶段排序，找到最靠前的未完成阶段
- 所有阶段完成则显示"结束"

### 1.3 阶段截止日期
- 取当前阶段下所有任务计划完成时间的最大值

## 2. 数据库设计

### 2.1 apqp_project表新增字段
| 字段 | 类型 | 说明 |
|------|------|------|
| product_description | varchar(500) | 产品描述 |
| creator_name | varchar(50) | 创建人姓名（冗余） |

### 2.2 apqp_project_form表新增字段
| 字段 | 类型 | 说明 |
|------|------|------|
| department_id/name | bigint/varchar(100) | 责任部门 |
| reviewer_id/name | bigint/varchar(100) | 审核人 |
| plan_complete_date | date | 计划完成时间 |
| content_order | int | 内容序号 |

## 3. 接口设计

### 3.1 开发计划接口
| 方法 | 路径 | 功能 |
|------|------|------|
| POST | /development-plan/list/{projectId} | 获取计划列表 |
| POST | /development-plan/save | 保存计划 |
| GET | /development-plan/template/{projectId} | 下载模板 |
| POST | /development-plan/import | 导入计划 |

## 4. 开发要点

### 4.1 冗余存储
- creator_name、department_name、reviewer_name冗余存储避免关联查询

### 4.2 批量操作
- 使用批量更新SQL避免N+1问题

### 4.3 项目周期筛选
- 筛选周期与项目周期存在交集则符合条件

### 4.4 项目列表「项目周期」列（客户类）
- 路径：`/apqp-project-management/project-list`；列表接口 `POST /api/emc-apqp/project/list` 返回的 `planStartDate` / `planEndDate` 多为 `yyyy-MM-dd`，**列展示须规范为 `yyyy-MM~yyyy-MM`**，与新建/详情按月语义一致；库表与后端列表 VO 不必为此改动，在 `project-list.component.ts` 的 `formatPeriod`（或等价归一函数）内做展示层截取/归一即可。详见系统库《APQP项目管理模块开发经验》§1.6。

### 4.5 新建项目弹窗「确定」防连点
- **内容组件** `ProjectCreateModalComponent.save()`：校验通过后、`saving = true` 前 `if (this.saving) return`，订阅完成/失败须复位 `saving`。
- **列表弹窗 footer** `project-list.component.ts` → `addProject()`：`nzFooter` 中「确定」配置 `loading: (instance: ProjectCreateModalComponent) => !!instance?.saving`，与 Ng-Zorro `ModalButtonOptions` 一致（可参考同仓库客户导入弹窗）。
