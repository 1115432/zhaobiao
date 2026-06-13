package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 报告模板实体类
 *
 * @author Matai
 * @date 2026-03-05
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("emc_report_template")
public class ReportTemplate extends BaseEntity {

    /**
     * 模板名称
     */
    @TableField("template_name")
    private String templateName;

    /**
     * 报告类型（研发类/生产类/质量类/设备类）
     */
    @TableField("report_type")
    private String reportType;

    /**
     * 版本号
     */
    @TableField("version")
    private String version;

    /**
     * 状态：0-草稿 1-已发布 2-已归档
     */
    @TableField("status")
    private Integer status;

    /**
     * 输出格式（PDF/Excel/Word/图片）
     */
    @TableField("output_format")
    private String outputFormat;

    /**
     * 纸张规格（A4/A5/标签纸/自定义）
     */
    @TableField("paper_size")
    private String paperSize;

    /**
     * 数据源绑定（配方数据/生产批次/质检数据/设备运行数据）
     */
    @TableField("data_source")
    private String dataSource;

    /**
     * 模板描述
     */
    @TableField("description")
    private String description;

    /**
     * 套打模式：0-关闭 1-启用
     */
    @TableField("print_mode")
    private Integer printMode;
}
