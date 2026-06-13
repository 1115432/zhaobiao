package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 报告归档实体类
 *
 * @author Matai
 * @date 2026-03-05
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("emc_report_archive")
public class ReportArchive extends BaseEntity {

    /**
     * 关联报告实例ID
     */
    @TableField("report_instance_id")
    private Long reportInstanceId;

    /**
     * 报告名称
     */
    @TableField("report_name")
    private String reportName;

    /**
     * 分类ID
     */
    @TableField("category_id")
    private Long categoryId;

    /**
     * 输出格式
     */
    @TableField("output_format")
    private String outputFormat;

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
     * 水印标识
     */
    @TableField("watermark")
    private String watermark;

    /**
     * 归档人ID
     */
    @TableField("archive_user")
    private Long archiveUser;

    /**
     * 归档人姓名
     */
    @TableField("archive_user_name")
    private String archiveUserName;

    /**
     * 归档时间
     */
    @TableField("archive_time")
    private LocalDateTime archiveTime;
}
