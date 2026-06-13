# 配方管理系统 API接口文档

## 一、模块架子

| 模块编号 | 模块名称 | 功能描述 |
|---------|---------|---------|
| M01 | 配方管理 | 配方基础信息的增删改查、发布、撤回、锁定等操作 |
| M02 | 配方下单 | 配方检查下单的创建、查询、更新、删除 |
| M03 | 配方测试任务 | 配方测试任务的分页查询、开始、保存、完成、报告下载 |
| M04 | 原料管理 | 原料基础信息的增删改查、粒度数据管理 |
| M05 | 原料类型管理 | 原料分类的增删改查 |
| M06 | 原料替代管理 | 原料替代关系的增删改查 |
| M07 | 中间体类型管理 | 中间体分类的增删改查、属性配置 |
| M08 | 中间体下达管理 | 中间体下达记录的创建 |
| M09 | 球磨料管理 | 球磨料数据检索 |
| M10 | 生产任务管理 | 生产任务的排产、下达、状态管理 |
| M11 | 生产任务执行 | 生产任务的执行、暂存、完成、审核验证 |
| M12 | 工序任务执行记录 | 工序任务执行记录的查询 |
| M13 | 历史任务 | 历史任务的查询、详情、导出 |
| M14 | 生产总览看板 | 生产总览数据统计 |
| M15 | 设备管理 | 设备信息的增删改查 |
| M16 | 设备保养管理 | 设备保养记录的增删改查 |
| M17 | 工作台管理 | 工作台信息的增删改查 |
| M18 | 字典管理 | 字典及枚举值的增删改查 |
| M19 | 性能属性管理 | 性能属性的增删改查 |
| M20 | 属性使用记录管理 | 属性使用记录的增删改查 |
| M21 | 通用配置管理 | 系统通用配置的增删改查 |
| M22 | 文件管理 | 文件上传、下载 |
| M23 | 用户管理 | 用户信息获取、token生成 |
| M24 | 公共API | SSO信息获取、健康检查 |
| M25 | APQP项目管理 | 项目的创建、查询、详情、分类切换 |
| M26 | APQP客户管理 | 客户信息的增删改查 |
| M27 | APQP有害物质管理 | 有害物质文件上传、履历查询 |
| M28 | APQP延期管理 | 延期申请与审批 |
| M29 | APQP附件管理 | 附件绑定、查询、删除 |
| M30 | APQP表单模板库 | 表单模板的增删改查 |
| M31 | APQP阶段主数据 | 阶段主数据的增删改查 |
| M32 | APQP矩阵配置 | 阶段-表单-分类矩阵配置 |
| M33 | APQP项目表单实例 | 表单实例的查询、提交评审、修订、归档 |
| M34 | APQP评审处理 | 评审任务的处理 |
| M35 | APQP批注管理 | 表单批注的增删改查 |
| M36 | APQP静态表单数据 | 静态表单数据的读写 |
| M37 | APQP受控编号规则 | 受控编号规则的增删改查 |
| M38 | APQP产品分类管理 | 产品分类的增删改查 |
| M39 | APQP项目分类配置 | 项目分类与流程配置管理 |
| M40 | 工序单管理 | 工序单生成、打印、作废、导出、统计 |
| M41 | 工序单扫描 | 扫码校验、任务领取、扫描记录、切换工位 |
| M42 | 设备数据对接 | 设备连接配置、测试连接、采集记录、状态刷新 |
| M43 | 电子秤调试 | 调试记录管理、自动判定、导出 |
| M44 | 工况简报 | 简报生成、详情、导出PDF |
| M45 | 生产数据分析 | 综合看板、产量统计、效率分析、质量分析、设备利用率、导出 |

## 二、API接口清单

### M01-配方管理模块

| 接口名 | 路径 |
|-------|------|
| 分页查询配方列表 | POST /api/emc-formula/formula/list-formula |
| 查询配方详情 | GET /api/emc-formula/formula/get-formula/{id} |
| 创建配方 | POST /api/emc-formula/formula/create-formula |
| 更新配方 | POST /api/emc-formula/formula/update-formula |
| 删除配方 | POST /api/emc-formula/formula/delete-formula |
| 查询粒度数据列表 | POST /api/emc-formula/formula/list-psd |
| 根据B/H规则获取合并后的原料明细 | GET /api/emc-formula/formula/get-merge-material-by-bh-rule/{formulaId} |
| 根据B/H规则获取合并后的原料明细 | POST /api/emc-formula/formula/merge-material-by-bh-rule |
| 发布配方 | POST /api/emc-formula/formula/publish-formula/{id} |
| 撤回配方 | POST /api/emc-formula/formula/withdraw-formula/{id} |
| 获取当前登录用户创建的配方 | GET /api/emc-formula/formula/get-current-user-formulas |
| 获取所有配方按创建人分组 | GET /api/emc-formula/formula/list-formulas-group-by-user |
| 创建配方型号 | POST /api/emc-formula/formula/create-formula-model |
| 锁定配方 | POST /api/emc-formula/formula/lock-formula/{id} |
| 批量计算配方汇总值 | POST /api/emc-formula/formula/calculate-summary |

### M02-配方下单模块

| 接口名 | 路径 |
|-------|------|
| 分页查询配方检查下单列表 | POST /api/emc-formula/formula/order/list-formula-order |
| 查询配方检查下单详情 | GET /api/emc-formula/formula/order/get-formula-order/{id} |
| 创建配方检查下单 | POST /api/emc-formula/formula/order/create-formula-order |
| 更新配方检查下单 | POST /api/emc-formula/formula/order/update-formula-order |
| 删除配方检查下单 | POST /api/emc-formula/formula/order/delete-formula-order/{id} |
| 查询配方最近一次下单记录 | GET /api/emc-formula/formula/order/get-latest-by-formula/{formulaId} |
| 根据配方ID查询生产记录列表 | GET /api/emc-formula/formula/order/list-by-formula/{formulaId} |
| 查询生产记录详情 | GET /api/emc-formula/formula/order/get/{id} |
| 按产线查询参考批号列表 | GET /api/emc-formula/formula/order/list-reference-batches-by-line?productionLine={产线} |
| 按批号与产线查询下单详情 | GET /api/emc-formula/formula/order/get-by-batch-and-line?batchNo={批号}&productionLine={产线} |

### M03-配方测试任务模块

| 接口名 | 路径 |
|-------|------|
| 分页查询测试任务列表 | POST /api/emc-formula/test-task/page |
| 根据ID查询测试任务详情 | GET /api/emc-formula/test-task/{id} |
| 开始测试 | POST /api/emc-formula/test-task/start |
| 保存测试数据 | POST /api/emc-formula/test-task/save |
| 完成测试 | POST /api/emc-formula/test-task/complete |
| 更新测试数据 | PUT /api/emc-formula/test-task/update |
| 下载测试报告 | GET /api/emc-formula/test-task/download-report/{testTaskId} |
| 获取测试任务状态统计 | GET /api/emc-formula/test-task/status-statistics |
| 自动生成测试任务 | POST /api/emc-formula/test-task/auto-generate |

### M04-原料管理模块

| 接口名 | 路径 |
|-------|------|
| 分页查询原料列表 | POST /api/emc-formula/material/list-material |
| 获取原料标题设置 | GET /api/emc-formula/material/get-title-setting/{materialType} |
| 更新原料标题设置 | POST /api/emc-formula/material/update-title-setting/{materialType} |
| 查询原料详情 | GET /api/emc-formula/material/get-material/{id} |
| 创建原料 | POST /api/emc-formula/material/create-material |
| 更新原料 | POST /api/emc-formula/material/update-material |
| 删除原料 | POST /api/emc-formula/material/delete-material |
| 查询粒度数据列表 | POST /api/emc-formula/material/list-psd |
| 计算粒度数据列表 | POST /api/emc-formula/material/calculate-psd |
| 解析粒度数据 | POST /api/emc-formula/material/parse-psd |

### M05-原料类型管理模块

| 接口名 | 路径 |
|-------|------|
| 分页查询原料分类 | POST /api/emc-formula/material-category/list-category |
| 分页查询原料中间体分类 | POST /api/emc-formula/material-category/list-material-and-intermediate-category |
| 获取原料分类详情 | GET /api/emc-formula/material-category/get-category/{id} |
| 创建原料分类 | POST /api/emc-formula/material-category/create-category |
| 更新原料分类 | POST /api/emc-formula/material-category/update-category |
| 删除原料分类 | POST /api/emc-formula/material-category/delete-category |

### M06-原料替代管理模块

| 接口名 | 路径 |
|-------|------|
| 分页查询原料替代列表（按旧编码聚合，替代品编码顿号拼接；见下方说明） | POST /api/emc-formula/material-replace/list |
| 创建原料替代 | POST /api/emc-formula/material-replace |
| 更新原料替代 | POST /api/emc-formula/material-replace/update |
| 按旧编码整组维护替代品（先删后增，事务） | POST /api/emc-formula/material-replace/replace-group |
| 删除原料替代 | POST /api/emc-formula/material-replace/delete/{id} |
| 批量删除原料替代 | POST /api/emc-formula/material-replace/batch-delete |
| 根据原料ID列表查询原料替换关系 | POST /api/emc-formula/material-replace/list-by-material-ids |

**说明（列表）**：`list` 返回按 **旧编码** 分组的行；`materialReplaceCode` / `materialReplaceName` 为多值时以 **顿号「、」** 分隔；含 `relationIds`、`materialReplaceCodeIds` 供删除与编辑回填。

### M07-中间体类型管理模块

| 接口名 | 路径 |
|-------|------|
| 分页查询中间体分类 | POST /api/emc-formula/intermediate-category/list-category |
| 获取中间体分类详情 | GET /api/emc-formula/intermediate-category/get-category/{id} |
| 创建中间体分类 | POST /api/emc-formula/intermediate-category/create-category |
| 更新中间体分类 | POST /api/emc-formula/intermediate-category/update-category |
| 删除中间体分类 | POST /api/emc-formula/intermediate-category/delete-category |
| 保存中间体分类属性 | POST /api/emc-formula/intermediate-category/save-category-property |
| 获取中间体性能属性 | GET /api/emc-formula/intermediate-category/get-category-property |

### M08-中间体下达管理模块

| 接口名 | 路径 |
|-------|------|
| 新增中间体下达 | POST /api/emc-formula/intermediate-order/create |

### M09-球磨料管理模块

| 接口名 | 路径 |
|-------|------|
| 球磨料数据检索 | POST /api/emc-formula/ball-mill-material/search |

### M10-生产任务管理模块

| 接口名 | 路径 |
|-------|------|
| 获取未完成排产单 | GET /api/emc-formula/process-task/orders/not-complete |
| 排产下达任务 | POST /api/emc-formula/process-task/place-order |
| 常规任务下单 | POST /api/emc-formula/process-task/normal-task-place-order |
| 创建开机顺序 | POST /api/emc-formula/process-task/startup/create |
| 删除开机顺序 | POST /api/emc-formula/process-task/startup/delete/{id} |
| 根据工序任务类型获取工作台 | POST /api/emc-formula/process-task/workstation/get-by-process-task-type |
| 根据工作台ID获取开机顺序 | POST /api/emc-formula/process-task/startup/get-by-workstation |
| 挂起订单 | POST /api/emc-formula/process-task/update-order-to-pending |
| 修改订单下任务状态 | POST /api/emc-formula/process-task/update-task-status |
| 获取今日生产任务 | POST /api/emc-formula/process-task/today/tasks |
| 获取常规任务清单 | POST /api/emc-formula/process-task/today/normal-tasks |
| 获取生产任务详情 | GET /api/emc-formula/process-task/detail/{id} |
| 修改生产任务排序 | POST /api/emc-formula/process-task/update-startup-task-order |

### M11-生产任务执行模块

| 接口名 | 路径 |
|-------|------|
| 获取任务类型列表 | GET /api/emc-formula/process-task-execute/task-types |
| 获取任务状态列表 | GET /api/emc-formula/process-task-execute/task-statuses |
| 分页查询生产任务列表 | POST /api/emc-formula/process-task-execute/list |
| 获取生产任务详情 | GET /api/emc-formula/process-task-execute/detail/{id} |
| 开始生产任务 | POST /api/emc-formula/process-task-execute/start/{taskId} |
| 暂存工序任务 | POST /api/emc-formula/process-task-execute/save |
| 完成生产任务 | POST /api/emc-formula/process-task-execute/complete |
| 审核人验证 | POST /api/emc-formula/process-task-execute/auditor/verify |

### M12-工序任务执行记录模块

| 接口名 | 路径 |
|-------|------|
| 根据订单ID查询执行记录 | GET /api/emc-formula/process-task-execute-record/order/{orderId} |
| 根据工序任务ID查询执行记录 | GET /api/emc-formula/process-task-execute-record/process-task/{processTaskId} |
| 获取记录详情 | GET /api/emc-formula/process-task-execute-record/detail/{id} |

### M13-历史任务模块

| 接口名 | 路径 |
|-------|------|
| 分页查询历史任务列表 | POST /api/emc-formula/history-task/list |
| 获取历史任务详情 | GET /api/emc-formula/history-task/{id} |
| 导出历史任务Excel | POST /api/emc-formula/history-task/export |

### M14-生产总览看板模块

| 接口名 | 路径 |
|-------|------|
| 获取生产总览看板数据 | GET /api/emc-formula/production-board/overview |

### M15-设备管理模块

| 接口名 | 路径 |
|-------|------|
| 分页查询设备列表 | POST /api/emc-formula/equipment/list |
| 获取设备详情 | GET /api/emc-formula/equipment/{id} |
| 新增设备 | POST /api/emc-formula/equipment |
| 更新设备 | PUT /api/emc-formula/equipment |
| 删除设备 | POST /api/emc-formula/equipment/batch-delete |
| 设备状态变更 | PUT /api/emc-formula/equipment/change-status |
| 设备详情（含维护记录时间线） | GET /api/emc-formula/equipment/detail/{id} |
| 获取合法目标状态列表 | GET /api/emc-formula/equipment/valid-status/{currentStatus} |

### M16-设备保养管理模块

| 接口名 | 路径 |
|-------|------|
| 分页查询设备保养记录 | POST /api/emc-formula/equipment/maintenance/page |
| 新增设备保养记录 | POST /api/emc-formula/equipment/maintenance |
| 修改设备保养记录 | PUT /api/emc-formula/equipment/maintenance |
| 删除设备保养记录 | POST /api/emc-formula/equipment/maintenance/batch-delete |

### M17-工作台管理模块

| 接口名 | 路径 |
|-------|------|
| 分页查询工作台 | POST /api/emc-formula/workstation/page |
| 获取工作台详情 | GET /api/emc-formula/workstation/{id} |
| 新增工作台 | POST /api/emc-formula/workstation |
| 修改工作台 | PUT /api/emc-formula/workstation |
| 删除工作台 | DELETE /api/emc-formula/workstation/{id} |

### M18-字典管理模块

| 接口名 | 路径 |
|-------|------|
| 字典列表 | POST /api/emc-formula/dictionary/list-dictionaries |
| 新增字典 | POST /api/emc-formula/dictionary/create-dictionary |
| 查看字典详情 | POST /api/emc-formula/dictionary/get-dictionary/{id} |
| 更新字典基本信息 | POST /api/emc-formula/dictionary/update-dictionary |
| 批量删除字典 | POST /api/emc-formula/dictionary/delete-dictionaries |
| 枚举值列表 | POST /api/emc-formula/dictionary/list-enums/{dictionaryId} |
| 新增枚举值 | POST /api/emc-formula/dictionary/create-enum |
| 查看枚举值详情 | POST /api/emc-formula/dictionary/get-enum/{id} |
| 更新枚举值基本信息 | POST /api/emc-formula/dictionary/update-enum |
| 批量删除枚举值 | POST /api/emc-formula/dictionary/delete-enums |

### M19-性能属性管理模块

| 接口名 | 路径 |
|-------|------|
| 分页查询属性列表 | POST /api/emc-formula/property/list |
| 根据ID查询属性详情 | GET /api/emc-formula/property/{id} |
| 创建属性 | POST /api/emc-formula/property |
| 更新属性 | PUT /api/emc-formula/property |
| 删除属性 | DELETE /api/emc-formula/property/{id} |
| 批量删除属性 | POST /api/emc-formula/property/batch-delete |

### M20-属性使用记录管理模块

| 接口名 | 路径 |
|-------|------|
| 查询属性使用记录列表 | POST /api/emc-formula/property-usage/list/all |
| 根据ID查询属性使用记录详情 | GET /api/emc-formula/property-usage/{id} |
| 创建属性使用记录 | POST /api/emc-formula/property-usage |
| 更新属性使用记录 | PUT /api/emc-formula/property-usage |
| 删除属性使用记录 | DELETE /api/emc-formula/property-usage/{id} |
| 批量删除属性使用记录 | POST /api/emc-formula/property-usage/batch-delete |

### M21-通用配置管理模块

| 接口名 | 路径 |
|-------|------|
| 分页查询通用配置 | POST /api/emc-formula/system-config/list-config |
| 获取通用配置详情 | GET /api/emc-formula/system-config/get-config/{id} |
| 根据名称获取通用配置 | GET /api/emc-formula/system-config/get-config-by-name/{name} |
| 创建通用配置 | POST /api/emc-formula/system-config/create-config |
| 更新通用配置 | POST /api/emc-formula/system-config/update-config |
| 删除通用配置 | POST /api/emc-formula/system-config/delete-config |

### M22-文件管理模块

| 接口名 | 路径 |
|-------|------|
| 上传文件 | POST /api/emc-formula/file/upload |
| 下载文件 | GET/POST /api/emc-formula/file/download/{fileUuid} |

### M23-用户管理模块

| 接口名 | 路径 |
|-------|------|
| 生成用户token文件 | GET /api/v1/user/emc-formula/generate-token |
| 获取当前用户 | GET /api/v1/user/emc-formula/current |
| 获取所有用户 | GET /api/v1/user/emc-formula/getAllUser |

### M24-公共API模块

| 接口名 | 路径 |
|-------|------|
| 获取SSO信息 | GET /api/v1/public/emc-formula/sso |
| 获取健康状态 | GET /api/v1/public/emc-formula/health |

### M25-APQP项目管理模块

| 接口名 | 路径 |
|-------|------|
| 查询项目列表 | POST /api/emc-apqp/project/list |
| 创建项目 | POST /api/emc-apqp/project/create |
| 获取项目详情 | POST /api/emc-apqp/project/detail/{id} |
| 切换产品分类 | POST /api/emc-apqp/project/switch-category |

### M26-APQP客户管理模块

| 接口名 | 路径 |
|-------|------|
| 查询客户列表 | POST /api/emc-apqp/customer/list |
| 新增客户 | POST /api/emc-apqp/customer/add |
| 编辑客户 | POST /api/emc-apqp/customer/update |
| 删除客户 | POST /api/emc-apqp/customer/delete/{id} |
| 检查客户是否可删除 | POST /api/emc-apqp/customer/check-deletable/{id} |

### M27-APQP有害物质管理模块

| 接口名 | 路径 |
|-------|------|
| 分页查询有害物质最新记录 | POST /api/emc-apqp/hazardous/list |
| 上传/更新有害物质文件 | POST /api/emc-apqp/hazardous/upload |
| 查询有害物质更新履历 | GET /api/emc-apqp/hazardous/history |
| 检查是否可删除 | POST /api/emc-apqp/hazardous/check-deletable/{customerId} |
| 删除客户有害物质数据 | POST /api/emc-apqp/hazardous/delete/{customerId} |

### M28-APQP延期管理模块

| 接口名 | 路径 |
|-------|------|
| 申请延期 | POST /api/emc-apqp/delay/apply |
| 审批延期 | POST /api/emc-apqp/delay/approve |

### M29-APQP附件管理模块

| 接口名 | 路径 |
|-------|------|
| 绑定附件 | POST /api/emc-apqp/attachment/bind |
| 查询附件关联列表 | POST /api/emc-apqp/attachment/list |
| 删除附件关联 | POST /api/emc-apqp/attachment/delete/{id} |

### M30-APQP表单模板库模块

| 接口名 | 路径 |
|-------|------|
| 查询表单模板列表 | POST /api/emc-apqp/form-tpl/list |
| 新建表单模板 | POST /api/emc-apqp/form-tpl/create |
| 编辑表单模板 | POST /api/emc-apqp/form-tpl/update |
| 删除表单模板 | POST /api/emc-apqp/form-tpl/delete/{id} |

### M31-APQP阶段主数据模块

| 接口名 | 路径 |
|-------|------|
| 查询阶段主数据列表 | POST /api/emc-apqp/stage-tpl/list |
| 新建阶段主数据 | POST /api/emc-apqp/stage-tpl/create |
| 编辑阶段主数据 | POST /api/emc-apqp/stage-tpl/update |
| 删除阶段主数据 | POST /api/emc-apqp/stage-tpl/delete/{id} |

### M32-APQP矩阵配置模块

| 接口名 | 路径 |
|-------|------|
| 查询矩阵配置列表 | POST /api/emc-apqp/stage-form-matrix/list |
| 保存矩阵配置 | POST /api/emc-apqp/stage-form-matrix/save |
| 删除矩阵配置 | POST /api/emc-apqp/stage-form-matrix/delete/{id} |

### M33-APQP项目表单实例模块

| 接口名 | 路径 |
|-------|------|
| 查询项目表单实例列表 | POST /api/emc-apqp/project-form/list |
| 获取表单实例详情 | POST /api/emc-apqp/project-form/detail/{id} |
| 提交评审 | POST /api/emc-apqp/project-form/submit-review |
| 发起修订 | POST /api/emc-apqp/project-form/revise |
| 归档 | POST /api/emc-apqp/project-form/archive/{id} |

### M34-APQP评审处理模块

| 接口名 | 路径 |
|-------|------|
| 处理评审 | POST /api/emc-apqp/review/handle |
| 获取待评审任务ID | POST /api/emc-apqp/review/pending-task-id |

### M35-APQP批注管理模块

| 接口名 | 路径 |
|-------|------|
| 查询批注列表 | POST /api/emc-apqp/form-annotation/list |
| 保存批注 | POST /api/emc-apqp/form-annotation/save |
| 删除批注 | POST /api/emc-apqp/form-annotation/delete/{id} |

### M36-APQP静态表单数据模块

| 接口名 | 路径 |
|-------|------|
| 获取静态表单数据 | POST /api/emc-apqp/static-form/{pageKey}/get |
| 保存静态表单数据 | POST /api/emc-apqp/static-form/{pageKey}/save |

### M37-APQP受控编号规则模块

| 接口名 | 路径 |
|-------|------|
| 查询受控编号规则列表 | POST /api/emc-apqp/doc-number-rule/list |
| 保存受控编号规则 | POST /api/emc-apqp/doc-number-rule/save |
| 删除受控编号规则 | POST /api/emc-apqp/doc-number-rule/delete/{id} |

### M38-APQP产品分类管理模块

| 接口名 | 路径 |
|-------|------|
| 查询产品分类列表 | POST /api/emc-apqp/product-category/list |
| 新建产品分类 | POST /api/emc-apqp/product-category/create |
| 编辑产品分类 | POST /api/emc-apqp/product-category/update |
| 删除产品分类 | POST /api/emc-apqp/product-category/delete/{id} |
| 获取项目分类可选项 | POST /api/emc-apqp/product-category/project-category-options |

### M39-APQP项目分类配置模块

| 接口名 | 路径 |
|-------|------|
| 查询项目分类列表 | POST /api/emc-apqp/project-category-config/list |
| 创建项目分类 | POST /api/emc-apqp/project-category-config/create |
| 更新项目分类 | POST /api/emc-apqp/project-category-config/update/{id} |
| 删除项目分类 | POST /api/emc-apqp/project-category-config/delete/{id} |
| 启用项目分类 | POST /api/emc-apqp/project-category-config/enable/{id} |
| 停用项目分类 | POST /api/emc-apqp/project-category-config/disable/{id} |
| 查询流程配置 | GET /api/emc-apqp/project-category-config/{id}/stage-config |
| 更新流程配置 | POST /api/emc-apqp/project-category-config/{id}/stage-config |
| 添加阶段 | POST /api/emc-apqp/project-category-config/{id}/stages/create |
| 更新阶段 | POST /api/emc-apqp/project-category-config/stages/update/{id} |
| 删除阶段 | POST /api/emc-apqp/project-category-config/stages/delete/{id} |
| 添加表单模板 | POST /api/emc-apqp/project-category-config/stages/{id}/forms/add |
| 移除表单模板 | POST /api/emc-apqp/project-category-config/stage-forms/delete/{id} |
| 调整表单模板顺序 | POST /api/emc-apqp/project-category-config/stage-forms/{id}/move |
| 查询表单模板池 | GET /api/emc-apqp/project-category-config/form-templates |
| 按分组查询表单模板 | GET /api/emc-apqp/project-category-config/form-templates/group/{groupName} |
| 搜索表单模板 | GET /api/emc-apqp/project-category-config/form-templates/search |

### M40-工序单管理模块

| 接口名 | 路径 |
|-------|------|
| 工序单分页查询 | POST /api/emc-formula/process-order/page |
| 手动生成工序单（支持批量） | POST /api/emc-formula/process-order/generate |
| 工序单详情（含打印记录） | GET /api/emc-formula/process-order/{id} |
| 记录打印操作 | POST /api/emc-formula/process-order/print/{id} |
| 作废工序单 | POST /api/emc-formula/process-order/void |
| 导出PDF | GET /api/emc-formula/process-order/export-pdf/{id} |
| 打印记录分页查询 | POST /api/emc-formula/process-order/print-log/page |
| 统计卡片数据 | GET /api/emc-formula/process-order/statistics |

### M41-工序单扫描模块

| 接口名 | 路径 |
|-------|------|
| 扫码校验（解析+5项校验+Q-Time） | POST /api/emc-formula/process-scan/validate |
| 领取任务（状态→生产中） | POST /api/emc-formula/process-scan/claim |
| 扫描记录分页查询 | POST /api/emc-formula/process-scan/log/page |
| 切换工位 | POST /api/emc-formula/process-scan/switch-workstation |

### M42-设备数据对接模块

| 接口名 | 路径 |
|-------|------|
| 设备连接列表分页查询 | POST /api/emc-formula/device-connection/page |
| 保存对接配置 | POST /api/emc-formula/device-connection/config |
| 更新对接配置 | PUT /api/emc-formula/device-connection/config |
| 测试连接 | POST /api/emc-formula/device-connection/test/{equipmentId} |
| 刷新连接状态 | POST /api/emc-formula/device-connection/refresh-status |
| 采集记录分页查询 | POST /api/emc-formula/device-connection/collect-record/page |
| 设备数据详情 | GET /api/emc-formula/device-connection/detail/{equipmentId} |
| 统计卡片 | GET /api/emc-formula/device-connection/statistics |

### M43-电子秤调试模块

| 接口名 | 路径 |
|-------|------|
| 调试记录分页查询 | POST /api/emc-formula/scale-debug/page |
| 发起调试并保存数据 | POST /api/emc-formula/scale-debug/create |
| 判定调试结果 | POST /api/emc-formula/scale-debug/judge |
| 调试记录详情 | GET /api/emc-formula/scale-debug/detail/{id} |
| 导出调试记录 | GET /api/emc-formula/scale-debug/export |
| 可调试设备列表 | GET /api/emc-formula/scale-debug/equipment-list |

### M44-工况简报模块

| 接口名 | 路径 |
|-------|------|
| 简报列表分页查询 | POST /api/emc-formula/work-condition-report/page |
| 生成工况简报 | POST /api/emc-formula/work-condition-report/generate |
| 简报详情 | GET /api/emc-formula/work-condition-report/detail/{id} |
| 导出PDF | GET /api/emc-formula/work-condition-report/export-pdf/{id} |

### M45-生产数据分析模块

| 接口名 | 路径 |
|-------|------|
| 综合看板数据 | POST /api/emc-formula/production-analysis/dashboard |
| 工序产量统计 | POST /api/emc-formula/production-analysis/output |
| 工序执行效率分析 | POST /api/emc-formula/production-analysis/efficiency |
| 质量检测分析 | POST /api/emc-formula/production-analysis/quality |
| 设备利用率分析 | POST /api/emc-formula/production-analysis/equipment |
| 导出Excel报表 | POST /api/emc-formula/production-analysis/export/{reportType} |
