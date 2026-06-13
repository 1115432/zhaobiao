package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 实验室测试记录实体
 *
 * @author AI Assistant
 * @date 2026/03/02
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("emc_lab_test_record")
@Accessors(chain = true)
@Schema(description = "实验室测试记录实体")
public class LabTestRecord extends BaseEntity {

    @Schema(description = "关联样品ID")
    @TableField("sample_id")
    private Long sampleId;

    @Schema(description = "测试轮次")
    @TableField("test_round")
    private Integer testRound;

    @Schema(description = "测试项目名称")
    @TableField("test_project")
    private String testProject;

    @Schema(description = "标准值")
    @TableField("standard_value")
    private String standardValue;

    @Schema(description = "实测值")
    @TableField("actual_value")
    private String actualValue;

    @Schema(description = "单位")
    @TableField("unit")
    private String unit;

    @Schema(description = "是否合格：0-不合格，1-合格")
    @TableField("is_pass")
    private Integer isPass;

    @Schema(description = "测试人ID")
    @TableField("tester_id")
    private Long testerId;

    @Schema(description = "测试设备ID")
    @TableField("equipment_id")
    private Long equipmentId;

    @Schema(description = "备注")
    @TableField("remark")
    private String remark;
}
