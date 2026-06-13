package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * APQP表单模板实体类
 *
 * @author AI
 * @date 2026-01-05
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("apqp_form_tpl")
public class FormTpl extends BaseEntity {

    /**
     * 表单名称
     */
    @TableField("form_name")
    private String formName;

    /**
     * 文件编号（稳定标识）
     */
    @TableField("file_code")
    private String fileCode;

    /**
     * 模板版本
     */
    @TableField("tpl_version")
    private String tplVersion;

    /**
     * 页面标识（静态表单路由键，全局唯一）
     */
    @TableField("page_key")
    private String pageKey;

    /**
     * 模板文件UUID/路径（逻辑定位）
     */
    @TableField("template_uuid")
    private String templateUuid;

    /**
     * 来源sheet名
     */
    @TableField("sheet_name")
    private String sheetName;

    /**
     * 启用状态（1-启用，0-停用）
     */
    @TableField("enabled")
    private Integer enabled;

    /**
     * 阶段分组（用于表单模板池分组显示）
     */
    @TableField("stage_group")
    private String stageGroup;
}
