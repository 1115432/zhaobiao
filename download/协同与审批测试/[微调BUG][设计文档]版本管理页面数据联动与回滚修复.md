# [微调BUG][设计文档]版本管理页面数据联动与回滚修复

## BUG来源

BUG ID: 323362004038799360

## BUG要求（3项）

1. 项目选择中的选项似乎并没有连接具体数据库，均显示的是unfinished
2. 由于没有选择具体的项目以及具体文件，现在的版本历史以及版本详情均无信息显示，检查后端逻辑和数据库是否正确
3. 检查回滚至此版本能否正常使用

## 现状分析

| # | 要求 | 现状 | 根因 |
|---|------|------|------|
| 1 | 项目下拉连接数据库 | 下拉框显示unfinished/空 | 前端用`p.docTitle`+`p.id`取值，但`BidProject`域对象字段为`projectName`+`projectId`，字段名不匹配导致undefined |
| 2 | 版本历史/详情有数据 | 无数据显示 | ①BUG1导致项目选不中→文件列表空→版本列表空（级联失败）；②`bid_collab_document.project_id`（13262852364867等）与`bid_project.project_id`（1001/1002/1003）不匹配；③`bid_doc_version`表0条记录 |
| 3 | 回滚可用 | 无法验证 | 依赖BUG2修复后验证；代码逻辑审查无问题 |

## 修改方案

### 一、前端修改

#### 1. 项目下拉字段映射修正

**文件**: `src/front/src/views/collaboration/version/index.vue`  
**行号**: 第8行  
**修改**: `:key="p.id" :label="p.docTitle" :value="String(p.id)"` → `:key="p.projectId" :label="p.projectName" :value="String(p.projectId)"`

**原因**: `listProjects()`返回`List<BidProject>`，`BidProject`主键为`projectId`，名称为`projectName`，无`id`/`docTitle`字段。

### 二、数据库修改

#### 2. 修正bid_collab_document的project_id外键

**SQL**:
```sql
UPDATE bid_collab_document SET project_id = 1001 WHERE doc_name = 'doc-smartcity-001';
UPDATE bid_collab_document SET project_id = 1001 WHERE doc_name = 'doc-smartcity-002';
UPDATE bid_collab_document SET project_id = 1002 WHERE doc_name = 'doc-erp-001';
UPDATE bid_collab_document SET project_id = 1003 WHERE doc_name = 'doc-sec-001';
```

**原因**: 当前project_id值（13262852364867等）与bid_project.project_id（1001/1002/1003）不匹配，导致`selectByProjectId`查询结果为空。

#### 3. 初始化bid_doc_version版本记录

**SQL**:
```sql
INSERT INTO bid_doc_version (doc_name, version_no, version_label, content_text, file_size, operator_id, operator_name, remark, create_time) VALUES
('doc-smartcity-001', 1, '初稿版本', '<h3>智慧城市项目投标技术方案</h3><p>第一章 项目概述</p><p>本项目旨在构建以数据共享为基础、以智能服务为核心的政府信息化综合管理平台。</p><p>第二章 技术方案</p><p>本方案采用微服务架构，基于云原生技术体系，构建四层技术架构。</p>', '4.2KB', 1, 'admin', '初始创建，框架搭建', NOW()),
('doc-smartcity-001', 2, '提交审批版', '<h3>智慧城市项目投标技术方案</h3><p>第一章 项目概述</p><p>本项目旨在构建以数据共享为基础、以智能服务为核心的政府信息化综合管理平台。</p><p>第二章 技术方案</p><p>核心AI分析功能采用大语言模型 + 知识图谱的混合技术路线。</p><p>第四章 质量保障</p><p>质量保障体系遵循CMMI Level 3过程规范。</p>', '5.1KB', 1, 'admin', '提交审批版', NOW()),
('doc-smartcity-001', 3, NULL, '<h3>智慧城市项目投标技术方案</h3><p>第一章 项目概述</p><p>本项目旨在构建以数据共享为基础、以智能服务为核心的政府信息化综合管理平台。</p><p>第二章 技术方案</p><p>核心AI分析功能采用大语言模型（基于Llama-3.1-70B私有化部署）+ 知识图谱的混合技术路线，通过向量数据库（Milvus 2.3）实现历史数据的语义检索与智能推荐。</p><p>第四章 质量保障</p><p>质量保障体系遵循CMMI Level 3过程规范，并获得ISO9001质量管理体系认证，测试覆盖率不低于80%。</p>', '6.8KB', 1, 'admin', '根据审批意见修改完善', NOW()),
('doc-smartcity-002', 1, '初稿版本', '<h3>商务报价文件</h3><p>项目总报价为人民币 ¥ 2,380.00 万元（含税）</p><p>软件开发费用：1,680 万元</p><p>硬件采购费用：420 万元</p><p>实施及培训费用：280 万元</p>', '2.1KB', 1, 'admin', '初始创建', NOW()),
('doc-erp-001', 1, '初稿版本', '<h3>ERP升级项目技术响应书</h3><p>第一章 项目理解</p><p>本方案针对企业现有ERP系统进行全面升级改造。</p>', '3.5KB', 1, 'admin', '初始创建', NOW()),
('doc-sec-001', 1, '初稿版本', '<h3>网络安全运维服务方案</h3><p>第一章 服务范围</p><p>涵盖网络安全巡检、漏洞扫描、应急响应等全流程服务。</p>', '2.8KB', 1, 'admin', '初始创建', NOW());
```

**原因**: `bid_doc_version`表当前0条记录，导致版本历史和版本详情无数据展示。

### 三、后端修改

无需修改。后端`listProjects`→`selectBoardListByStatus`、`listDocuments`→`selectByProjectId`、`listVersions`→`selectByDocName`逻辑均正确，问题根因在前端字段映射和数据不一致。

### 四、回滚功能验证

`DocVersionServiceImpl.rollbackVersion()`代码审查通过：
1. 查询目标版本 ✅
2. 查询文档当前信息 ✅
3. 获取快照数据（null安全处理） ✅
4. 递增版本号+创建新版本记录（标记为回滚） ✅
5. 更新文档当前版本号 ✅

修复BUG1+BUG2后，回滚功能可正常使用，无需代码改动。

## 数据流变化

```
修复前：前端→/collaboration/project/list→返回BidProject[]→前端读p.docTitle(undefined)→显示unfinished
修复后：前端→/collaboration/project/list→返回BidProject[]→前端读p.projectName→显示项目名称

修复前：选项目(projectId=1001)→/file/list/1001→selectByProjectId→JOIN ON project_id→bid_collab_document.project_id=13262852364867≠1001→返回[]
修复后：选项目(projectId=1001)→/file/list/1001→selectByProjectId→JOIN ON project_id→bid_collab_document.project_id=1001→返回文件列表

修复前：选文件→/version/list/{docName}→selectByDocName→bid_doc_version空表→返回[]
修复后：选文件→/version/list/{docName}→selectByDocName→返回版本列表→展示版本历史和详情
```
