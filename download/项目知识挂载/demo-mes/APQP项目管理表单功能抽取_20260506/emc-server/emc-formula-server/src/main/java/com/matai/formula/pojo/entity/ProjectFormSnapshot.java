package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * APQP 表单快照
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("apqp_project_form_snapshot")
public class ProjectFormSnapshot extends BaseEntity {

    @TableField("project_form_id")
    private Long projectFormId;

    @TableField("revision")
    private Integer revision;

    @TableField("page_key")
    private String pageKey;

    @TableField("template_version")
    private String templateVersion;

    @TableField("form_content")
    private String formContent;

    @TableField("snapshot_type")
    private String snapshotType;
}
