package com.ai.parse.controller;

import com.ai.parse.dto.AnalyzeRequest;
import com.ai.parse.dto.AnalyzeResponse;
import com.ai.parse.dto.ApiResponse;
import com.ai.parse.service.AnalysisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * AI分析控制器
 * 处理文档AI分析请求，返回结构化分析结果
 */
@RestController
@RequestMapping("/api")
public class AnalyzeController {

    @Autowired
    private AnalysisService analysisService;

    /**
     * AI文档结构化分析
     * 接收文档ID和内容，调用DeepSeek AI进行分析
     * @param request 分析请求（包含docId和content）
     * @return 分析响应（包含summary和keyInfo列表）
     */
    @PostMapping("/analyze")
    public ApiResponse<AnalyzeResponse> analyze(@RequestBody AnalyzeRequest request) {
        /* 校验参数 */
        if (request.getDocId() == null) {
            return ApiResponse.error(400, "文档ID不能为空");
        }
        if (request.getContent() == null || request.getContent().trim().isEmpty()) {
            return ApiResponse.error(400, "文档内容不能为空");
        }

        /* 调用分析服务 */
        AnalyzeResponse response = analysisService.analyzeDocument(request.getDocId(), request.getContent());
        return ApiResponse.success(response);
    }
}
