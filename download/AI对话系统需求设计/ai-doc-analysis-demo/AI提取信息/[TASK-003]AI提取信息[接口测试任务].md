# [TASK-003] AI提取信息 - 接口测试任务

## 一、要做什么？

对后端5个接口进行自动化接口测试，验证各接口的正常流程和异常场景。

## 二、测试模块与用例清单

### 2.1 /api/upload 接口测试

| 用例名称 | 测试目的 |
|----------|----------|
| 上传成功 | 验证上传合法.docx文件返回doc_id、file_name、file_size、content、page_count |
| 格式校验失败 | 验证上传非.docx文件返回格式错误提示 |
| 大文件处理 | 验证上传超大文件时的处理（拒绝或正常处理） |

### 2.2 /api/analyze 接口测试

| 用例名称 | 测试目的 |
|----------|----------|
| 分析成功 | 验证传入合法doc_id和content，返回summary和key_info结构化结果 |
| AI调用失败 | 验证DeepSeek AI调用失败时返回错误提示 |
| JSON解析异常 | 验证AI返回非标准JSON时，parse_analysis_result的异常处理 |

### 2.3 /api/chat 接口测试

| 用例名称 | 测试目的 |
|----------|----------|
| 带文档上下文对话 | 验证传入doc_id时，AI回复基于文档内容 |
| 不带上下文对话 | 验证不传doc_id时，行为与原接口一致 |

### 2.4 /api/output-db 接口测试

| 用例名称 | 测试目的 |
|----------|----------|
| 入库成功 | 验证传入合法doc_id和results，返回写入条数 |
| 文档不存在 | 验证传入不存在的doc_id时返回错误提示 |

### 2.5 /api/save-chat 接口测试

| 用例名称 | 测试目的 |
|----------|----------|
| 保存成功 | 验证传入合法session_id和messages，返回写入条数 |
| 空消息处理 | 验证传入空messages列表时的处理 |

## 三、测试执行

- 测试框架：Pytest
- 测试文件路径：pytest/test_doc_analysis.py
- 执行命令：`pytest pytest/test_doc_analysis.py`
