# 配方管理 Excel Sheet 功能抽取包

## 1. 抽取范围

本包抽取的是配方管理页面中基于 Luckysheet 的 Excel Sheet 编辑能力，覆盖配方树、配方版本列、原料行、配比单元格、汇总公式行、保存/更新、配方型号创建、锁定、配方检查下单、生产记录入口等相关代码。

## 2. 目录说明

| 目录 | 内容 |
| --- | --- |
| `code/frontend` | 前端 Angular 代码、Luckysheet 本地静态资源、入口脚本引用 |
| `code/backend` | 后端 controller/service/mapper/pojo/util、相关 Flyway 迁移脚本 |
| `database` | 汇总版核心 DDL，便于单独查看表结构 |
| `docs` | 配方管理相关资料、接口文档、JSON 字段说明、前后端规范 |

## 3. 前端核心文件

| 路径 | 说明 |
| --- | --- |
| `code/frontend/emc-web/src/app/routes/formula-management/formula-formula-management/formula-list` | 配方 Excel Sheet 页面主体 |
| `code/frontend/emc-web/src/assets/luckysheet` | Luckysheet 本地 CSS/JS/font/image 资源 |
| `code/frontend/emc-web/src/index.html` | Luckysheet CSS/JS 引入位置 |
| `code/frontend/emc-web/src/app/core/api/formula` | 配方接口封装与前端类型 |
| `code/frontend/emc-web/src/app/core/api/material` | 原料接口封装与前端类型 |
| `code/frontend/emc-web/src/app/routes/formula-management/formula-data-management/formula-list` | 配方检查下单、生产记录等弹窗依赖 |

## 4. 后端核心文件

| 路径 | 说明 |
| --- | --- |
| `FormulaController.java` / `FormulaServiceImpl.java` | 配方增删改查、型号分组、B/H 合并、汇总计算、导出 |
| `MaterialController.java` / `MaterialServiceImpl.java` | 原料列表、详情、PSD 粒度数据 |
| `FormulaOrderController.java` / `FormulaOrderServiceImpl.java` | 配方检查下单 |
| `FormulaModelServiceImpl.java` | 配方型号创建 |
| `PsdUtil.java` | Excel 粒度数据解析 |
| `dao` / `mapper` / `pojo` / `enums` | Mapper、实体、BO/DTO/VO、枚举依赖 |
| `resources/db/migration` | 相关建表和变更脚本 |

## 5. 数据库

核心表见 `database/formula_excel_sheet_ddl.sql`，主要包括：

| 表 | 作用 |
| --- | --- |
| `emc_formula_model` | 配方型号树节点 |
| `emc_formula` | 配方主表，`json` 保存 psd、description、formulaRemark |
| `emc_formula_proportion` | 配方与原料配比关系 |
| `emc_material` | 原料/中间体基础信息 |
| `emc_material_category` | 原料分类与粒度开关 |
| `emc_material_proportion` | 中间体组成 |
| `emc_formula_order` | 配方检查下单，`json` 保存工艺参数和原料清单 |
| `emc_property` / `emc_property_usage` | 性能属性定义与使用记录 |
| `emc_material_replace` | 原料替代关系 |
| `emc_ball_mill_material` / `emc_ball_mill_material_relation` | 球磨料编码和配方关联 |

## 6. 已排除内容

未纳入环境配置、启动配置、用户 token、数据库连接、Nacos 配置、账号密码、构建产物、日志、`node_modules`、`target` 等敏感或无关内容。

## 7. MCP 文档筛选

已调用当前项目最新版本需求文档清单。返回的 7 份文档均为售前/商务/投标/AI 提示词方向，未发现与“配方管理 Excel Sheet”直接相关的需求文档，因此未放入抽取包正文；本包使用本地已有的配方管理资料、接口文档和 JSON 字段说明作为相关文档。
