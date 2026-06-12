package com.ai.parse.controller;

import com.ai.parse.dto.ApiResponse;
import com.ai.parse.dto.ExtractBusinessRequest;
import com.ai.parse.dto.ExtractBusinessResponse;
import com.ai.parse.dto.OutputDbRequest;
import com.ai.parse.dto.SaveChatRequest;
import com.ai.parse.service.DatabaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 数据输出控制器
 * 处理分析结果入库、对话记录保存和业务信息提取入库请求
 */
@RestController
@RequestMapping("/api")
public class OutputController {

    @Autowired
    private DatabaseService databaseService;

    /**
     * 分析结果写入数据库
     * 将AI提取的关键信息批量写入doc_analysis_result表
     * @param request 入库请求（包含docId和results列表）
     * @return 写入条数
     */
    @PostMapping("/output-db")
    public ApiResponse<Map<String, Object>> outputToDb(@RequestBody OutputDbRequest request) {
        /* 校验参数 */
        if (request.getDocId() == null) {
            return ApiResponse.error(400, "文档ID不能为空");
        }
        if (request.getResults() == null || request.getResults().isEmpty()) {
            return ApiResponse.error(400, "分析结果不能为空");
        }

        /* 调用数据库服务保存分析结果 */
        int count = databaseService.saveAnalysisResults(request);

        /* 构建响应 */
        Map<String, Object> data = new HashMap<>();
        data.put("count", count);
        return ApiResponse.success(data);
    }

    /**
     * 对话记录写入数据库
     * 将对话历史批量写入chat_history表
     * @param request 保存请求（包含sessionId和messages列表）
     * @return 写入条数
     */
    @PostMapping("/save-chat")
    public ApiResponse<Map<String, Object>> saveChat(@RequestBody SaveChatRequest request) {
        /* 校验参数 */
        if (request.getMessages() == null || request.getMessages().isEmpty()) {
            return ApiResponse.error(400, "对话消息不能为空");
        }

        /* 调用数据库服务保存对话记录 */
        int count = databaseService.saveChatHistory(request);

        /* 构建响应 */
        Map<String, Object> data = new HashMap<>();
        data.put("count", count);
        return ApiResponse.success(data);
    }

    /**
     * 业务信息提取入库
     * 通过LLM分析对话内容，提取投标业务信息，按项目/包结构化入库
     * @param request 提取请求（包含docId和messages列表）
     * @return 提取入库结果（包含projectId和packageCount）
     */
    @PostMapping("/extract-business")
    public ApiResponse<ExtractBusinessResponse> extractBusiness(@RequestBody ExtractBusinessRequest request) {
        /* 校验参数 */
        if (request.getDocId() == null) {
            return ApiResponse.error(400, "文档ID不能为空");
        }
        if (request.getMessages() == null || request.getMessages().isEmpty()) {
            return ApiResponse.error(400, "对话消息不能为空");
        }
        /* 调用数据库服务提取业务信息并入库 */
        ExtractBusinessResponse result = databaseService.extractAndSaveBusiness(request);
        return ApiResponse.success(result);
    }

    /**
     * 分页查询项目列表
     * 查询bid_project及其关联的bid_package列表
     * @param page 页码（从1开始，默认1）
     * @param size 每页条数（默认10）
     * @return 分页结果
     */
    @GetMapping("/projects")
    public ApiResponse<Map<String, Object>> getProjects(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        /* 参数校验 */
        if (page < 1) page = 1;
        if (size < 1) size = 10;
        if (size > 100) size = 100;

        Map<String, Object> result = databaseService.getProjectList(page, size);
        return ApiResponse.success(result);
    }

    /**
     * 查询项目4表详情
     * 按projectId查询招标基础信息、实质性条款、商务资质要求、商务评分细则
     * @param id 项目ID
     * @return 4表详情数据
     */
    @GetMapping("/project-detail/{id}")
    public ApiResponse<Map<String, Object>> getProjectDetail(@PathVariable Long id) {
        /* 校验参数 */
        if (id == null || id <= 0) {
            return ApiResponse.error(400, "项目ID不能为空");
        }

        /* 调用数据库服务查询4表详情 */
        Map<String, Object> result = databaseService.getProjectDetail(id);
        return ApiResponse.success(result);
    }
}
