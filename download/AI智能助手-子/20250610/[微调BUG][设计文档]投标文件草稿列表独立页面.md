# [微调BUG][设计文档]投标文件草稿列表独立页面

## BUG来源

BUG ID: 322769743890567168

## BUG描述

投标文件生成后保存的文件列表不要全部显示在编辑完善界面上方，应另起一个独立页面来显示。

## 现状分析

当前草稿列表嵌入在 `generate/index.vue` 的步骤3（编辑完善）顶部（第143-170行），与编辑区域挤在同一页面，列表过长时挤压编辑空间。

| 位置 | 现状 | 问题 |
|------|------|------|
| `generate/index.vue:143-170` | draft-section嵌入step3顶部 | 占用编辑区空间，交互混乱 |
| `generate/index.vue:341-345` | draftList/draftProjectFilter数据 | 与编辑逻辑耦合 |
| `generate/index.vue:447-479` | draftProjectOptions/filteredDrafts计算属性 | 与编辑逻辑耦合 |
| `generate/index.vue:800-881` | loadDraftList/handleLoadDraft方法 | 与编辑逻辑耦合 |
| `generate/index.vue:1073-1116` | draft相关样式 | 冗余 |

## 修改方案

### 一、前端修改

#### 1. 新增草稿列表独立页面

**新建文件**: `views/ai-assistant/draft-list/index.vue`

- 从 `generate/index.vue` 迁移草稿列表相关模板/数据/方法/样式
- 页面结构：顶部筛选栏（项目下拉+搜索）+ 草稿卡片列表
- 点击草稿项 → `$router.push('/ai-assistant/generate?draftId=' + d.id)`，跳转到生成页并自动加载该草稿
- 复用已有API：`listGenerateTasks`、`getGenerateDetail`

#### 2. 修改生成页面

**文件**: `views/ai-assistant/generate/index.vue`

- 删除step3中的draft-section模板（第143-170行）
- 删除data中draftList、draftProjectFilter（第341-345行）
- 删除computed中draftProjectOptions、filteredDrafts（第447-479行）
- 删除methods中loadDraftList、handleLoadDraft（第800-881行）
- 删除draft相关样式（第1073-1116行）
- 增加：step3顶部添加"查看草稿列表"按钮，点击跳转 `/ai-assistant/draft-list`
- 增加：`created`钩子中检测 `this.$route.query.draftId`，有值则自动加载对应草稿进入编辑

#### 3. 新增菜单路由

**数据库**: `sys_menu` 表新增一条菜单记录

```sql
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, menu_type, visible, perms, icon)
VALUES (雪花ID, '投标草稿列表', 7, 6, 'draft-list', 'ai-assistant/draft-list/index', 'C', '0', 'ai:draft:view', 'list');
```

- parent_id=7（AI智能助手目录）
- component动态加载，无需改router/index.js

### 二、后端修改

无需修改。现有API已支持：
- `GET /ai-assistant/generate/list` — 列表查询
- `GET /ai-assistant/generate/{id}` — 详情查询

### 三、数据库修改

仅新增一条 `sys_menu` 记录，无表结构变更。

## 数据流

```
原流程: 生成页step3 → 内嵌draft-section → 点击草稿 → handleLoadDraft → 加载内容到编辑区

新流程: 
  1. 草稿列表页(/ai-assistant/draft-list) → listGenerateTasks → 展示草稿卡片
  2. 点击草稿 → 路由跳转 /ai-assistant/generate?draftId=xxx
  3. 生成页created → 检测draftId → getGenerateDetail → 加载内容 → 自动进入step3编辑
```
