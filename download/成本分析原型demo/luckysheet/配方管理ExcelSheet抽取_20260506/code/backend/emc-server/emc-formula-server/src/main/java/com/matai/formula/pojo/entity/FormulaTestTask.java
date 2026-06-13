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
 * 配方测试任务实体
 *
 * @author AI Assistant
 * @date 2025/10/24
 * @description 配方测试任务表，用于管理配方生产过程中的测试任务状态、测试人员、测试时间等信息
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("emc_formula_test_task")
@Accessors(chain = true)
@Schema(description = "配方测试任务实体")
public class FormulaTestTask extends BaseEntity {

    @Schema(description = "测试任务编码")
    private String testTaskCode;

    @Schema(description = "配方订单ID")
    private Long formulaOrderId;

    @Schema(description = "工艺任务ID")
    private Long processTaskId;

    @Schema(description = "测试类型")
    private String testType;

    @Schema(description = "测试状态")
    private String testStatus;

    @Schema(description = "测试员ID")
    private Long testerId;

    @Schema(description = "测试开始时间")
    private LocalDateTime testStartTime;

    @Schema(description = "测试结束时间")
    private LocalDateTime testEndTime;

    @Schema(description = "分时指标检测数据(JSON格式)")
    @TableField("time_based_detection")
    private String timeBasedDetection;

    @Schema(description = "最终可溶性测试数据(JSON格式)")
    @TableField("final_solubility_test")
    private String finalSolubilityTest;

    @Schema(description = "最终指标检测数据(JSON格式)")
    @TableField("final_indicator_detection")
    private String finalIndicatorDetection;

    @Schema(description = "飞边测试数据(JSON格式)")
    @TableField("flash_test")
    private String flashTest;

    @Schema(description = "热硬度测试数据(JSON格式)")
    @TableField("thermal_hardness_test")
    private String thermalHardnessTest;

    @Schema(description = "总体测试结果")
    private String overallResult;

    @Schema(description = "测试备注")
    private String testRemarks;

    @Schema(description = "检测结论")
    private String testConclusion;
}
