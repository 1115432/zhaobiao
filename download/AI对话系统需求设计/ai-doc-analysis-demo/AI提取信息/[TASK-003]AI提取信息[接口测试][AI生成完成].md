# [TASK-003] AI提取信息 - 接口测试完成文档

## 一、任务概述

对后端5个接口进行自动化接口测试，验证各接口的正常流程和异常场景。

## 二、测试结果

| 指标 | 结果 |
|------|------|
| 总用例数 | 28 |
| 通过数 | 28 |
| 失败数 | 0 |
| 通过率 | 100% |
| 执行耗时 | 17.29s |

## 三、测试用例清单

### 3.1 /api/upload 接口测试（5条）

| 用例名称 | 测试目的 | 结果 |
|----------|----------|------|
| test_upload_success | 验证上传合法.docx文件返回docId、fileName、fileSize、content、pageCount | ✅通过 |
| test_upload_invalid_format | 验证上传非.docx文件返回格式错误提示 | ✅通过 |
| test_upload_empty_file | 验证上传空文件时的错误处理 | ✅通过 |
| test_upload_no_file_param | 验证缺少必需参数时的错误处理 | ✅通过 |
| test_upload_duplicate_file | 验证每次上传生成不同的docId | ✅通过 |

### 3.2 /api/analyze 接口测试（5条）

| 用例名称 | 测试目的 | 结果 |
|----------|----------|------|
| test_analyze_success | 验证传入合法docId和content，返回summary和keyInfo结构化结果 | ✅通过 |
| test_analyze_missing_doc_id | 验证缺少docId返回400错误 | ✅通过 |
| test_analyze_empty_content | 验证空文档内容返回400错误 | ✅通过 |
| test_analyze_missing_all_params | 验证不传任何参数返回400错误 | ✅通过 |
| test_analyze_nonexistent_doc_id | 验证传入不存在的docId的处理 | ✅通过 |

### 3.3 /api/chat 接口测试（5条）

| 用例名称 | 测试目的 | 结果 |
|----------|----------|------|
| test_chat_with_doc_context | 验证传入docId时，AI回复基于文档内容 | ✅通过 |
| test_chat_without_doc_context | 验证不传docId时，AI正常回复 | ✅通过 |
| test_chat_empty_messages | 验证空消息列表返回400错误 | ✅通过 |
| test_chat_missing_messages | 验证不传messages参数返回400错误 | ✅通过 |
| test_chat_nonexistent_doc_id | 验证对话不因文档不存在而中断 | ✅通过 |

### 3.4 /api/output-db 接口测试（6条）

| 用例名称 | 测试目的 | 结果 |
|----------|----------|------|
| test_output_db_success | 验证传入合法docId和results，返回写入条数 | ✅通过 |
| test_output_db_nonexistent_doc | 验证传入不存在的docId时返回错误 | ✅通过 |
| test_output_db_missing_doc_id | 验证缺少docId参数返回400错误 | ✅通过 |
| test_output_db_empty_results | 验证空分析结果列表返回400错误 | ✅通过 |
| test_output_db_missing_results | 验证不传results参数返回400错误 | ✅通过 |
| test_output_db_verify_data | 验证入库后数据库数据与请求一致（assert比对） | ✅通过 |

### 3.5 /api/save-chat 接口测试（6条）

| 用例名称 | 测试目的 | 结果 |
|----------|----------|------|
| test_save_chat_success | 验证传入合法sessionId和messages，返回写入条数 | ✅通过 |
| test_save_chat_empty_messages | 验证空消息列表返回400错误 | ✅通过 |
| test_save_chat_missing_messages | 验证不传messages参数返回400错误 | ✅通过 |
| test_save_chat_auto_session_id | 验证不传sessionId时自动生成 | ✅通过 |
| test_save_chat_verify_data | 验证保存后数据库数据与请求一致（assert比对） | ✅通过 |
| test_save_chat_multiple_messages | 验证批量保存多轮对话记录 | ✅通过 |

### 3.6 端到端流程测试（1条）

| 用例名称 | 测试目的 | 结果 |
|----------|----------|------|
| test_full_workflow | 验证完整业务流程：上传→分析→对话→入库→保存对话 | ✅通过 |

## 四、程序修复记录

测试过程中发现并修复了以下后端问题：

| 问题 | 修复内容 | 文件 |
|------|----------|------|
| 数据库连接字符编码错误 | characterEncoding从utf8mb4改为UTF-8 | application.yml |
| upload接口返回docId为null | insert方法使用GeneratedKeyHolder回写自增主键 | DocInfoDaoImpl.java |
| 文件上传路径不存在 | upload.dir改为绝对路径 | application.yml |
| 异常返回HTML格式而非JSON | 新增GlobalExceptionHandler全局异常处理器 | GlobalExceptionHandler.java |

## 五、测试文件

- 测试用例：`pytest/test_doc_analysis.py`
- 共享配置：`pytest/conftest.py`
- 测试数据：`pytest/test_sample.docx`
- HTML报告：`pytest/report.html`
- 执行命令：`pytest pytest/test_doc_analysis.py -v --html=pytest/report.html`
