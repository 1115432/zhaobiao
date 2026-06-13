package com.ai.parse.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 投标项目信息实体类
 * 对应数据库表 bid_project
 * 存储从AI对话中提取的投标项目基本信息
 */
@Data
public class BidProject {

    /** 项目ID，自增主键 */
    private Long id;

    /** 文档ID，外键关联doc_info */
    private Long docId;

    /** 项目名称 */
    private String projectName;

    /** 采购预算 */
    private String budget;

    /** 采购单位 */
    private String purchaser;

    /** 采购代理机构 */
    private String agent;

    /** 磋商截止时间 */
    private String deadline;

    /** 磋商保证金 */
    private String deposit;

    /** 供应商资格要求 */
    private String qualification;

    /** 服务期限 */
    private String servicePeriod;

    /** 评审办法 */
    private String evalMethod;

    /** 扩展字段(放不下的信息)，JSON格式 */
    private String extData;

    /** 创建时间 */
    private LocalDateTime createdAt;
}
