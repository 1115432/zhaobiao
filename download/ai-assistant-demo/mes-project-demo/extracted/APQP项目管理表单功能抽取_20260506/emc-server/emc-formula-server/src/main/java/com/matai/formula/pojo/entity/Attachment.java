package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * APQP附件关联记录实体类
 *
 * @author AI
 * @date 2026-01-05
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("apqp_attachment")
public class Attachment extends BaseEntity {

    /**
     * 业务类型（PROJECT/FORM/REVIEW/DELAY）
     */
    @TableField("biz_type")
    private String bizType;

    /**
     * 业务ID（按biz_type逻辑关联项目/表单/评审/延期）
     */
    @TableField("biz_id")
    private Long bizId;

    /**
     * 文件UUID（由文件服务返回）
     */
    @TableField("file_uuid")
    private String fileUuid;

    /**
     * 文件名称
     */
    @TableField("file_name")
    private String fileName;

    /**
     * 文件大小（字节）
     */
    @TableField("file_size")
    private Long fileSize;

    /**
     * 文件类型
     */
    @TableField("file_type")
    private String fileType;

    /**
     * 上传人ID（逻辑关联 sys_user.id）
     */
    @TableField("uploader_id")
    private Long uploaderId;

    /**
     * 上传人姓名
     */
    @TableField("uploader_name")
    private String uploaderName;
}
