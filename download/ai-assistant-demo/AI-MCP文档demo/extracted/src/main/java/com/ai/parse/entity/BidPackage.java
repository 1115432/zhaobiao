package com.ai.parse.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 投标包信息实体类
 * 对应数据库表 bid_package
 * 存储投标项目下各包的详细信息
 */
@Data
public class BidPackage {

    /** 包ID，自增主键 */
    private Long id;

    /** 项目ID，外键关联bid_project */
    private Long projectId;

    /** 包名称(如:包一) */
    private String packageName;

    /** 包预算金额 */
    private String packageBudget;

    /** 服务内容摘要 */
    private String serviceContent;

    /** 扩展字段(商务/技术等详情)，JSON格式 */
    private String extData;

    /** 创建时间 */
    private LocalDateTime createdAt;
}
