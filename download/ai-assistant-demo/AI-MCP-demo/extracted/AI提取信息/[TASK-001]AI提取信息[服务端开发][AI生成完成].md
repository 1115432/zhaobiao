# [TASK-001]AI提取信息[服务端开发][AI生成完成]

## 一、开发概述

基于详细设计文档，使用Java Spring Boot实现AI文档分析系统后端服务，包含文件上传/解析、AI分析、多轮对话、数据入库完整业务链路。

## 二、开发步骤

| 步骤 | 内容 | 状态 |
|------|------|------|
| 1 | 创建server目录和Spring Boot项目结构 | 完成 |
| 2 | 创建数据库实体类（DocInfo, DocAnalysisResult, ChatHistory） | 完成 |
| 3 | 创建DAO层（JdbcTemplate参数化查询） | 完成 |
| 4 | 创建DTO类（请求/响应对象） | 完成 |
| 5 | 创建Service层（文档解析/AI分析/DeepSeek调用/数据库服务） | 完成 |
| 6 | 创建Controller层（上传/分析/对话/输出） | 完成 |
| 7 | 创建Application启动类和CORS配置 | 完成 |
| 8 | 创建数据库schema.sql | 完成 |
| 9 | 执行mvn clean install验证编译 | 完成 |
| 10 | 代码安全审查和修复 | 完成 |

## 三、修改的类和文件

### 3.1 新增文件

| 文件路径 | 说明 |
|---------|------|
| server/pom.xml | Maven项目配置，Spring Boot 3.2.5 + Apache POI + OkHttp |
| server/src/main/resources/application.yml | 应用配置（端口8300、数据库、DeepSeek、上传目录） |
| server/src/main/resources/schema.sql | 数据库建表脚本（doc_info、doc_analysis_result、chat_history） |
| server/src/main/java/com/ai/parse/Application.java | Spring Boot启动类 |
| server/src/main/java/com/ai/parse/config/WebConfig.java | CORS跨域配置 |
| server/src/main/java/com/ai/parse/entity/DocInfo.java | 文档信息实体 |
| server/src/main/java/com/ai/parse/entity/DocAnalysisResult.java | 分析结果实体 |
| server/src/main/java/com/ai/parse/entity/ChatHistory.java | 对话历史实体 |
| server/src/main/java/com/ai/parse/dao/DocInfoDao.java | 文档信息DAO接口 |
| server/src/main/java/com/ai/parse/dao/DocAnalysisResultDao.java | 分析结果DAO接口 |
| server/src/main/java/com/ai/parse/dao/ChatHistoryDao.java | 对话历史DAO接口 |
| server/src/main/java/com/ai/parse/dao/impl/DocInfoDaoImpl.java | 文档信息DAO实现 |
| server/src/main/java/com/ai/parse/dao/impl/DocAnalysisResultDaoImpl.java | 分析结果DAO实现 |
| server/src/main/java/com/ai/parse/dao/impl/ChatHistoryDaoImpl.java | 对话历史DAO实现 |
| server/src/main/java/com/ai/parse/dto/UploadResponse.java | 上传响应DTO |
| server/src/main/java/com/ai/parse/dto/AnalyzeRequest.java | 分析请求DTO |
| server/src/main/java/com/ai/parse/dto/AnalyzeResponse.java | 分析响应DTO |
| server/src/main/java/com/ai/parse/dto/ChatRequest.java | 对话请求DTO |
| server/src/main/java/com/ai/parse/dto/ChatResponse.java | 对话响应DTO |
| server/src/main/java/com/ai/parse/dto/OutputDbRequest.java | 入库请求DTO |
| server/src/main/java/com/ai/parse/dto/SaveChatRequest.java | 保存对话请求DTO |
| server/src/main/java/com/ai/parse/dto/ApiResponse.java | 通用API响应封装 |
| server/src/main/java/com/ai/parse/service/DocParserService.java | 文档解析服务接口 |
| server/src/main/java/com/ai/parse/service/AnalysisService.java | AI分析服务接口 |
| server/src/main/java/com/ai/parse/service/DeepSeekService.java | DeepSeek AI服务接口 |
| server/src/main/java/com/ai/parse/service/DatabaseService.java | 数据库服务接口 |
| server/src/main/java/com/ai/parse/service/impl/DocParserServiceImpl.java | 文档解析服务实现（Apache POI） |
| server/src/main/java/com/ai/parse/service/impl/AnalysisServiceImpl.java | AI分析服务实现 |
| server/src/main/java/com/ai/parse/service/impl/DeepSeekServiceImpl.java | DeepSeek AI服务实现（OkHttp） |
| server/src/main/java/com/ai/parse/service/impl/DatabaseServiceImpl.java | 数据库服务实现 |
| server/src/main/java/com/ai/parse/controller/UploadController.java | 文件上传控制器 |
| server/src/main/java/com/ai/parse/controller/AnalyzeController.java | AI分析控制器 |
| server/src/main/java/com/ai/parse/controller/ChatController.java | 对话控制器 |
| server/src/main/java/com/ai/parse/controller/OutputController.java | 数据输出控制器 |

### 3.2 数据库

| 操作 | 表名 | 说明 |
|------|------|------|
| 新增 | doc_info | 文档信息表 |
| 新增 | doc_analysis_result | 分析结果表（外键关联doc_info） |
| 新增 | chat_history | 对话历史表 |

## 四、技术栈

| 技术 | 版本 | 用途 |
|------|------|------|
| Spring Boot | 3.2.5 | Web框架 |
| Apache POI | 5.2.5 | Word文档解析 |
| OkHttp | 4.12.0 | HTTP客户端调用DeepSeek API |
| JdbcTemplate | - | 数据库操作 |
| Lombok | - | 减少样板代码 |
| MySQL | - | 数据存储 |

## 五、配置说明

- 端口：8300
- DeepSeek API Key：sk-5c5eebe1490e488bb2650c1ce4f919c3
- DeepSeek Base URL：https://api.deepseek.com
- 模型：deepseek-chat
- 上传目录：uploads/
- 数据库：ai-demo（localhost:3306）

## 六、安全修复

| 问题 | 修复 |
|------|------|
| 文件上传路径遍历漏洞 | 使用UUID生成文件名 + 路径清洗 + normalize校验 |
| OkHttp客户端每次新建 | 改为懒加载单例复用连接池 |

## 七、编译验证

mvn clean install -DskipTests → BUILD SUCCESS
