package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 报告实例实体类
 *
 * @author Matai
 * @date 2026-03-05
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("emc_report_instance")
public class ReportInstance extends BaseEntity {

    /**
     * 报告名称
     */
    @TableField("report_name")
    private String reportName;

    /**
     * 报告类型
     */
    @TableField("report_type")
    private String reportType;

    /**
     * 关联模板ID
     */
    @TableField("template_id")
    private Long templateId;

    /**
     * 使用模板名称
     */
    @TableField("template_name")
    private String templateName;

    /**
     * 输出格式
     */
    @TableField("output_format")
    private String outputFormat;

    /**
     * 状态：0-生成中 1-待审核 2-已完成 3-已失败
     */
    @TableField("status")
    private Integer status;

    /**
     * 查询参数（批次号/配方编号/产品型号）
     */
    @TableField("query_param")
    private String queryParam;

    /**
     * 时间范围-开始
     */
    @TableField("time_range_start")
    private LocalDateTime timeRangeStart;

    /**
     * 时间范围-结束
     */
    @TableField("time_range_end")
    private LocalDateTime timeRangeEnd;

    /**
     * 水印设置（无水印/受控文件/仅供内部参考/草稿）
     */
    @TableField("watermark")
    private String watermark;

    /**
     * 电子签章：0-否 1-是
     */
    @TableField("digital_sign")
    private Integer digitalSign;

    /**
     * 文件存储路径
     */
    @TableField("file_path")
    private String filePath;

    /**
     * 文件大小（字节）
     */
    @TableField("file_size")
    private Long fileSize;

    /**
     * 失败/驳回原因
     */
    @TableField("fail_reason")
    private String failReason;

    /**
     * 生成人ID
     */
    @TableField("generate_user")
    private Long generateUser;

    /**
     * 生成人姓名
     */
    @TableField("generate_user_name")
    private String generateUserName;

    /**
     * 生成时间
     */
    @TableField("generate_time")
    private LocalDateTime generateTime;
}
