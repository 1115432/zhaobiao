# [TASK-002] AI提取信息 - 后端开发任务

## 一、要做什么？

在现有FastAPI + DeepSeek AI框架上，新增文件上传/解析、AI文档分析、分析结果入库、对话记录入库4个后端模块，并修改现有对话接口支持文档上下文注入。

## 二、类/模块清单

### 2.1 新增类

| 类型 | 类名 | 路径 | 作用 |
|------|------|------|------|
| Router | upload_router | demo/routers/ | 文件上传路由，处理.docx文件上传与解析 |
| Router | analyze_router | demo/routers/ | AI分析路由，处理文档结构化分析请求 |
| Router | output_router | demo/routers/ | 数据入库路由，处理分析结果和对话记录写入 |
| Service | DocParser | demo/services/ | 文档解析服务，使用python-docx提取.docx全文内容 |
| Service | AnalysisService | demo/services/ | AI分析服务，构建分析Prompt并调用DeepSeek |
| Service | DatabaseService | demo/services/ | 数据库操作服务，封装分析结果和对话记录的入库操作 |
| Model | DocInfo | demo/models/ | 文档信息数据模型，对应doc_info表 |
| Model | UploadResponse | demo/models/ | 上传接口响应模型，包含doc_id、file_name、file_size、content、page_count |

### 2.2 修改类

| 类型 | 类名 | 路径 | 修改内容 |
|------|------|------|----------|
| Model | ChatRequest | demo/models/ | 增加可选字段doc_id |
| 函数 | chat | app.py | 增加doc_id上下文注入逻辑 |

## 三、接口清单

| 方法 | 路径 | 功能 | 所属Router |
|------|------|------|------------|
| POST | /api/upload | 上传.docx文件并解析全文 | upload_router |
| POST | /api/analyze | AI文档结构化分析 | analyze_router |
| POST | /api/chat | 多轮对话（修改，增加doc_id可选参数） | 现有 |
| POST | /api/output-db | 分析结果写入数据库 | output_router |
| POST | /api/save-chat | 对话记录写入数据库 | output_router |

## 四、方法清单及作用

### 4.1 DocParser（文档解析服务）

| 方法 | 作用 |
|------|------|
| parse | 解析.docx文件，返回文档全文内容 |
| extract_text | 从文档对象中提取纯文本内容 |

### 4.2 AnalysisService（AI分析服务）

| 方法 | 作用 |
|------|------|
| analyze_document | 对文档内容执行AI结构化分析，返回摘要+关键信息列表 |
| build_system_prompt | 构建文档分析专用System Prompt（角色=文档分析助手，输出格式=JSON） |
| parse_analysis_result | 解析AI返回的结构化JSON结果 |

### 4.3 DatabaseService（数据库操作服务）

| 方法 | 作用 |
|------|------|
| save_doc_info | 保存文档信息到doc_info表 |
| save_analysis_results | 批量插入分析结果到doc_analysis_result表 |
| save_chat_history | 批量插入对话记录到chat_history表 |
| get_doc_content | 根据doc_id查询文档全文内容 |

### 4.4 upload_router（上传路由）

| 方法 | 作用 |
|------|------|
| upload | 校验文件格式为.docx，保存文件，调用DocParser解析，调用DatabaseService保存，返回上传结果 |

### 4.5 analyze_router（分析路由）

| 方法 | 作用 |
|------|------|
| analyze | 接收doc_id和content，调用AnalysisService执行AI分析，返回分析结果 |

### 4.6 output_router（入库路由）

| 方法 | 作用 |
|------|------|
| output_to_db | 校验doc_id存在，调用DatabaseService批量插入分析结果，返回写入条数 |
| save_chat | 生成会话ID（若未传入），调用DatabaseService批量插入对话记录，返回写入条数 |

### 4.7 chat函数（修改）

| 修改点 | 说明 |
|--------|------|
| 增加doc_id参数 | ChatRequest增加可选doc_id字段 |
| 上下文注入 | 若doc_id存在，查询doc_info获取文档内容，构建上下文System Prompt插入messages头部 |

## 五、业务规则

- 文件上传：仅支持.docx格式，文件保存到uploads目录，文档ID使用雪花算法生成
- AI分析：复用现有DeepSeek调用逻辑（httpx），System Prompt角色为文档分析助手，输出格式为JSON（summary + key_info）
- 对话上下文：doc_id可选，不传时行为与原接口一致
- 入库操作：doc_analysis_result通过外键级联关联doc_info，chat_history通过session_id逻辑关联
- 置信度枚举：高、中、低
- 会话ID规则：sess_{timestamp}_{random}
