# [TASK-003] RAG知识库 - 接口测试任务

## 一、要做什么？

对 RAG 知识库模块后端接口进行自动化集成测试（Pytest），覆盖知识库 CRUD、文件上传与容量、挂载去重、语义检索及 MCP 检索范围。

**测试路径**：`pytest/test_rag_knowledge.py`（新增）

## 二、有哪些测试模块？

| 模块 | 涉及接口 | 说明 |
|------|----------|------|
| RAG 知识库 | /rag/knowledge-base CRUD、/rag/capacity | 知识库管理与容量 |
| RAG 知识文件 | /rag/files/upload、/rag/files、/rag/files/{fileId}、/rag/files/{fileId}/reparse | 上传、列表、删除、重解析 |
| 语义检索 | /rag/search、/rag/kb/mcp/search | 单库检索与 MCP 检索 |
| 项目挂载 | /project/mount/list、/project/mount/available、/project/mount | 挂载/卸载/列表 |
| 知识子库语义检索 | /knowledge/semantic-search | 案例库/行业标准库 |

## 三、测试用例清单

### 3.1 知识库 CRUD 与权限

| 用例名称 | 测试目的 | 验证点 |
|----------|----------|--------|
| TC-API-KB-01 创建知识库 | 验证 POST /rag/knowledge-base | 返回知识库 ID；Milvus 集合创建成功 |
| TC-API-KB-02 知识库列表 | 验证 GET /rag/knowledge-base | 支持 attr 筛选，字段含 file_count/vector_count/mount_count |
| TC-API-KB-03 编辑知识库 | 验证 PUT /rag/knowledge-base/{id} | 名称/描述/图标更新成功 |
| TC-API-KB-04 删除知识库 | 验证 DELETE /rag/knowledge-base/{id} | 逻辑删除库及文件；挂载关系清理 |
| TC-API-KB-05 全局库权限校验 | 验证非管理员创建 global 库 | 权限不足时拒绝 |
| TC-API-KB-06 同用户名称唯一 | 验证重复名称创建 | 返回错误提示 |

### 3.2 文件上传与容量

| 用例名称 | 测试目的 | 验证点 |
|----------|----------|--------|
| TC-API-FILE-01 上传文件 | 验证 POST /rag/files/upload | 返回 fileId；parse_status=0 |
| TC-API-FILE-02 文件格式校验 | 验证非白名单格式上传 | 返回 400 拒绝 |
| TC-API-FILE-03 容量 100% 阻断 | 验证容量满时上传 | 上传被阻断 |
| TC-API-FILE-04 文件列表 | 验证 GET /rag/files?kbId= | 列表含 parse_status/vector_status/vector_count |
| TC-API-FILE-05 删除文件 | 验证 DELETE /rag/files/{fileId} | 文件逻辑删除；容量释放 |
| TC-API-FILE-06 重新解析 | 验证 POST /rag/files/{fileId}/reparse | 仅失败文件可触发；状态重置 |

### 3.3 语义检索

| 用例名称 | 测试目的 | 验证点 |
|----------|----------|--------|
| TC-API-SEARCH-01 单库语义检索 | 验证 GET /rag/search | 返回 SearchResultVO 列表含 score/fileId |
| TC-API-SEARCH-02 空关键词 | 验证空 keyword 请求 | 返回 400 |
| TC-API-SEARCH-03 MCP 检索 | 验证 POST /rag/kb/mcp/search | 返回 fileIds 与 items（score） |
| TC-API-SEARCH-04 知识子库语义检索 | 验证 GET /knowledge/semantic-search | itemType=CASE/STANDARD 分别返回结果 |

### 3.4 项目挂载

| 用例名称 | 测试目的 | 验证点 |
|----------|----------|--------|
| TC-API-MNT-01 挂载知识库 | 验证 POST /project/mount | 写入 project_knowledge_base_mount；mount_count 加 1 |
| TC-API-MNT-02 挂载去重 | 验证重复挂载同一库 | 拒绝重复 |
| TC-API-MNT-03 解除挂载 | 验证 DELETE /project/mount | 逻辑删除挂载记录；mount_count 减 1 |
| TC-API-MNT-04 已挂载列表 | 验证 GET /project/mount/list | 返回当前项目已挂载库 |
| TC-API-MNT-05 可挂载列表 | 验证 GET /project/mount/available | 返回全局+个人+可用项目库 |
| TC-API-MNT-06 卸载后 MCP 范围 | 验证卸载后 POST /rag/kb/mcp/search | 检索结果不再包含已卸载库 |

### 3.5 容量查询

| 用例名称 | 测试目的 | 验证点 |
|----------|----------|--------|
| TC-API-CAP-01 查询容量 | 验证 GET /rag/capacity | 返回 total_capacity/used_capacity |

## 四、测试数据准备

| 数据 | 说明 |
|------|------|
| 测试项目 | 含 project_id，用于挂载测试 |
| 测试知识库 | global/personal 各一条 |
| 测试文件 | PDF/MD 格式，用于上传与向量化 |
| 解析失败样例 | parse_status=3 的文件，用于重解析测试 |
