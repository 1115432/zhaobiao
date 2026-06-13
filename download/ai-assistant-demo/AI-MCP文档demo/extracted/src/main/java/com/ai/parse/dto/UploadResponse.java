package com.ai.parse.dto;

import lombok.Data;

/**
 * 文件上传响应DTO
 * 上传.docx文件后返回文档信息和解析内容
 */
@Data
public class UploadResponse {

    /** 文档ID */
    private Long docId;

    /** 文件名称 */
    private String fileName;

    /** 文件大小（字节） */
    private Long fileSize;

    /** 文档全文内容 */
    private String content;

    /** 文档页数 */
    private Integer pageCount;
}
