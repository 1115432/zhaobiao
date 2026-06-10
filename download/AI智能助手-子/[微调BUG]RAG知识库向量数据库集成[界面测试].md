# [微调BUG]RAG知识库向量数据库集成 - 界面测试用例

## 测试范围

本次微调BUG修改涉及：
1. 后端：MilvusClient默认host从127.0.0.1改为182.150.117.139
2. 前端：投标文件生成页面添加KbMountBar组件和未挂载知识库提示

## 前置条件

- 系统已部署，后端服务正常运行
- Milvus向量数据库182.150.117.139:19530可访问
- Ollama embedding服务182.150.117.139:11434可访问
- 已有测试账号，至少一个项目已完成招标文件解析
- RAG知识库中至少有一个知识库且已上传文件并完成向量化

---

## 测试用例1：投标文件生成页面 - KbMountBar显示已挂载知识库

**目的**：验证生成页面正确显示已挂载知识库列表

**步骤**：
1. 登录系统，进入【AI智能助手】→【投标文件生成】页面
2. 在步骤1"选择投标项目"中，点击选中一个已解析的项目
3. 观察页面顶部面包屑导航下方的知识库挂载状态条

**验证目标**：
- [ ] 页面顶部显示"📚 已挂载知识库："状态条
- [ ] 若项目已挂载知识库，状态条中显示知识库名称标签（紫色圆角标签）
- [ ] 若项目未挂载知识库，状态条显示"暂无挂载，请前往项目知识挂载"
- [ ] 点击"管理挂载 →"链接，跳转到/知识库挂载页面

**数据库验证**：
- 查询 `project_knowledge_base_mount` 表，确认该项目的挂载记录与页面显示的知识库名称一致
- SQL: `SELECT * FROM project_knowledge_base_mount WHERE project_id = '{选中项目ID}' AND is_valid = 1`

---

## 测试用例2：投标文件生成页面 - 未挂载知识库提示

**目的**：验证未挂载知识库时显示警告提示

**步骤**：
1. 登录系统，选择一个未挂载知识库的项目
2. 进入【AI智能助手】→【投标文件生成】页面
3. 在步骤1选中该项目
4. 观察KbMountBar下方的提示信息

**验证目标**：
- [ ] KbMountBar显示"暂无挂载，请前往项目知识挂载"
- [ ] 下方显示橙色警告条："当前项目未挂载知识库，AI生成将无法引用知识库内容，请先挂载知识库"
- [ ] 点击"挂载知识库"链接，跳转到/知识库挂载页面

**数据库验证**：
- 确认 `project_knowledge_base_mount` 表中该项目无有效挂载记录
- SQL: `SELECT COUNT(*) FROM project_knowledge_base_mount WHERE project_id = '{选中项目ID}' AND is_valid = 1` 应返回0

---

## 测试用例3：投标文件生成页面 - 已挂载知识库时无警告提示

**目的**：验证已挂载知识库时不显示警告提示

**步骤**：
1. 先在知识库挂载页面为某项目挂载至少1个知识库
2. 进入【AI智能助手】→【投标文件生成】页面
3. 选中已挂载知识库的项目

**验证目标**：
- [ ] KbMountBar显示已挂载的知识库名称标签
- [ ] 不显示"未挂载知识库"的橙色警告条
- [ ] mountedKbCount > 0

**数据库验证**：
- SQL: `SELECT kb_id, kb_name FROM project_knowledge_base_mount WHERE project_id = '{选中项目ID}' AND is_valid = 1`
- 页面显示的知识库名称应与数据库kb_name字段一致

---

## 测试用例4：Milvus连接配置验证

**目的**：验证MilvusClient默认host已改为182.150.117.139

**步骤**：
1. 确认 `application.yml` 中 `spring.ai.milvus.client.host` 配置为182.150.117.139
2. 重启后端服务（不配置任何环境变量覆盖）
3. 在RAG知识库页面上传一个文件，触发向量化
4. 观察后端日志中Milvus连接地址

**验证目标**：
- [ ] 后端日志显示连接到182.150.117.139:19530
- [ ] 文件向量化成功，`rag_knowledge_file.vector_status` 更新为2（成功）
- [ ] 不出现"Milvus unavailable"日志

**数据库验证**：
- SQL: `SELECT id, file_name, vector_status, vector_count FROM rag_knowledge_file WHERE kb_id = '{知识库ID}' ORDER BY create_time DESC LIMIT 1`
- vector_status应为2，vector_count应大于0

---

## 测试用例5：文件格式支持验证

**目的**：验证DocumentParserService支持所有要求的文件格式

**步骤**：
1. 进入RAG知识库管理页面
2. 依次上传以下格式文件：excel(.xlsx)、word(.docx)、txt(.txt)、pdf(.pdf)、md(.md)、doc(.doc)、html(.html)、json(.json)
3. 观察每个文件的解析状态

**验证目标**：
- [ ] 所有格式文件上传成功，不提示"不支持的文件类型"
- [ ] 每个文件解析后 `parse_status` 更新为2（成功）
- [ ] 每个文件向量化后 `vector_status` 更新为2（成功）

**数据库验证**：
- SQL: `SELECT file_name, file_type, parse_status, vector_status FROM rag_knowledge_file WHERE kb_id = '{知识库ID}'`
- 每种格式的parse_status和vector_status均应为2

---

## 测试用例6：AI对话/解析/生成加载向量数据库端到端验证

**目的**：验证AI对话、招标文件解析、投标文件生成时均能加载向量数据库

**步骤**：
1. 在RAG知识库创建知识库，上传文件并完成向量化
2. 在项目挂载页面挂载该知识库
3. 进入AI对话页面，发送与知识库内容相关的问题
4. 进入招标文件解析页面，上传文件并启动解析
5. 进入投标文件生成页面，选择项目并生成

**验证目标**：
- [ ] AI对话回复中包含知识库检索到的相关内容
- [ ] 招标文件解析结果中包含RAG上下文（`rag_context`字段非空）
- [ ] 投标文件生成时KbMountBar显示已挂载知识库

**数据库验证**：
- AI对话：`SELECT rag_context FROM ai_chat_session_config WHERE session_id = '{会话ID}' AND config_type = 'rag'`
- 解析：`SELECT rag_context FROM bid_parse_result WHERE id = '{解析结果ID}'`
- 生成：`SELECT * FROM project_knowledge_base_mount WHERE project_id = '{项目ID}' AND is_valid = 1`

---

## 测试用例7：入库→挂载→加载完整流程

**目的**：验证文档入库在RAG知识库板块，入库后需在项目挂载处挂载，再在AI对话/解析/生成时加载

**步骤**：
1. 进入RAG知识库页面，创建新知识库（属性选"项目"）
2. 上传文件，等待向量化完成
3. 进入项目知识挂载页面，将该知识库挂载到目标项目
4. 分别进入AI对话、招标文件解析、投标文件生成页面验证

**验证目标**：
- [ ] 知识库创建成功，`rag_knowledge_base.attr` = 'project'
- [ ] 文件向量化成功，`rag_knowledge_file.vector_status` = 2
- [ ] 挂载成功，`project_knowledge_base_mount` 有新记录
- [ ] 三个页面均能查询到已挂载知识库

**数据库验证**：
- `SELECT attr FROM rag_knowledge_base WHERE id = '{知识库ID}'`
- `SELECT vector_status FROM rag_knowledge_file WHERE kb_id = '{知识库ID}'`
- `SELECT * FROM project_knowledge_base_mount WHERE project_id = '{项目ID}' AND kb_id = '{知识库ID}'`
