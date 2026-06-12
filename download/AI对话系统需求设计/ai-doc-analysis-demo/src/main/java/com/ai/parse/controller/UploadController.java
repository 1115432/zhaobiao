package com.ai.parse.controller;

import com.ai.parse.dto.ApiResponse;
import com.ai.parse.dto.UploadResponse;
import com.ai.parse.entity.DocInfo;
import com.ai.parse.service.DocParserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传控制器
 * 处理.docx文件上传请求，解析文档内容并返回文档信息
 */
@RestController
@RequestMapping("/api")
public class UploadController {

    @Autowired
    private DocParserService docParserService;

    /**
     * 上传.docx文件并解析全文
     * 接收multipart/form-data格式的文件上传请求
     * @param file 上传的Word文件
     * @return 上传响应（包含docId、fileName、fileSize、content、pageCount）
     */
    @PostMapping("/upload")
    public ApiResponse<UploadResponse> upload(@RequestParam("file") MultipartFile file) {
        /* 调用服务层上传并解析文档 */
        DocInfo docInfo = docParserService.uploadAndParse(file);

        /* 构建响应 */
        UploadResponse response = new UploadResponse();
        response.setDocId(docInfo.getId());
        response.setFileName(docInfo.getFileName());
        response.setFileSize(docInfo.getFileSize());
        response.setContent(docInfo.getContent());
        response.setPageCount(docInfo.getPageCount());

        return ApiResponse.success(response);
    }
}
