package com.ai.parse.dto;

import lombok.Data;

import java.util.List;

/**
 * 业务信息提取响应DTO
 * 返回LLM分析后入库的结果
 */
@Data
public class ExtractBusinessResponse {

    /** 项目ID */
    private Long projectId;

    /** 入库的包数量 */
    private Integer packageCount;

    /** 入库的实质性条款数量 */
    private Integer clauseCount;

    /** 入库的商务资质要求数量 */
    private Integer bizCount;

    /** 入库的商务评分细则数量 */
    private Integer scoreCount;

    /** Step1：项目基础信息提取结果（ok / error:原因） */
    private String basicResult;

    /** Step2：实质性条款提取结果 */
    private String clauseResult;

    /** Step3：商务资质要求提取结果 */
    private String bizResult;

    /** Step4：商务评分细则提取结果 */
    private String scoreResult;

    /** 各阶段累积的错误明细列表（用于前端展示和定位问题） */
    private List<String> errors;
}
