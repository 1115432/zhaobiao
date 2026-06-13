package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * 研发实验室样品实体
 *
 * @author AI Assistant
 * @date 2026/03/02
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("emc_lab_sample")
@Accessors(chain = true)
@Schema(description = "研发实验室样品实体")
public class LabSample extends BaseEntity {

    @Schema(description = "样品编号，格式YP-YYYY-XXX")
    @TableField("sample_code")
    private String sampleCode;

    @Schema(description = "样品名称")
    @TableField("sample_name")
    private String sampleName;

    @Schema(description = "关联配方ID")
    @TableField("formula_id")
    private Long formulaId;

    @Schema(description = "配方版本")
    @TableField("formula_version")
    private String formulaVersion;

    @Schema(description = "样品状态：pending_receive/testing/test_completed/archived")
    @TableField("status")
    private String status;

    @Schema(description = "送样人ID")
    @TableField("sender_id")
    private Long senderId;

    @Schema(description = "送样时间")
    @TableField("send_time")
    private LocalDateTime sendTime;

    @Schema(description = "负责人ID")
    @TableField("owner_id")
    private Long ownerId;

    @Schema(description = "测试次数")
    @TableField("test_count")
    private Integer testCount;

    @Schema(description = "样品数量")
    @TableField("sample_qty")
    private Integer sampleQty;

    @Schema(description = "预计完成时间")
    @TableField("expected_complete_time")
    private LocalDateTime expectedCompleteTime;

    @Schema(description = "备注")
    @TableField("remark")
    private String remark;
}
