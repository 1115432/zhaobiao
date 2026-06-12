package com.ai.parse.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 文档信息实体类
 * 对应数据库表 doc_info
 * 存储上传文档的基本信息和全文内容
 */
@Data
public class DocInfo {

    /** 文档ID，自增主键 */
    private Long id;

    /** 文件名称 */
    private String fileName;

    /** 文件大小（字节） */
    private Long fileSize;

    /** 文档全文内容 */
    private String content;

    /** 上传存储路径 */
    private String uploadPath;

    /** 文档页数 */
    private Integer pageCount;

    /** 上传时间 */
    private LocalDateTime createdAt;
}
