# APQP项目管理表单功能抽取包

## 范围

- 前端：`emc-web/src/app/routes/apqp-project-management`
- 后端：`emc-server/emc-formula-server` 中 APQP 项目、表单、模板、阶段配置、表单渲染、快照、引用规则相关代码
- 数据库：原始 Flyway 迁移与独立整理 DDL
- 文档：APQP 开发经验、前端规范、服务端规范、项目功能清单、APQP 表单页面样例

## 关键接口

- 项目列表/详情：`/api/emc-apqp/project`
- 项目表单实例：`/api/emc-formula/project-form`
- 表单模板：`/api/emc-apqp/form-tpl`
- 项目分类流程配置：`/api/emc-apqp/project-category-config`
- 表单引用规则：`/api/emc-formula/admin/form-tpl/{formTplId}/reference-rules`
- 评审：`/api/emc-apqp/review`

## 目录

- `emc-web/`：前端 APQP 项目管理路由模块
- `emc-server/emc-formula-server/`：后端抽取代码、mapper、apqp-sheet 资源、迁移脚本、相关单测
- `database/apqp_project_management_form_schema.sql`：独立整理 DDL
- `config-sample/`：脱敏配置样例
- `doc/`：本地相关文档与表单样例
- `extracted-files.txt`：文件清单

## 脱敏说明

未复制真实 `application-dev.yml` 和 `bootstrap.yml`。包内仅提供 `config-sample` 下的占位配置，数据库密码、Nacos 密码、SSO secret、事件 token 均使用环境变量或占位符。

## MCP需求文档判断

已调用 `get_requirement_files(project_id=225854666976661504, version=current)`。返回文档均为售前商务、招标、投标、评审、小程序、AI 提示词管理类需求，未命中 APQP 项目管理表单功能，因此本包未纳入这些 MCP 需求文档正文。

