package com.ai.parse.service;

import com.ai.parse.entity.DocInfo;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文档解析服务接口
 * 提供文件上传和Word文档解析功能
 */
public interface DocParserService {

    /**
     * 上传并解析Word文档
     * 保存文件到本地，解析全文内容，存储到数据库
     * @param file 上传的文件
     * @return 文档信息实体
     */
    DocInfo uploadAndParse(MultipartFile file);

    /**
     * 根据文档ID获取文档内容
     * @param docId 文档ID
     * @return 文档全文内容
     */
    String getDocContent(Long docId);
}
