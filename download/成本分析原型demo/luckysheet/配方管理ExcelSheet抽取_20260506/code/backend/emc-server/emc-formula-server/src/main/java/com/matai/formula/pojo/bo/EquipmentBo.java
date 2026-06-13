package com.matai.formula.pojo.bo;

import com.matai.core.validate.Create;
import com.matai.core.validate.Update;
import com.matai.formula.enums.EquipmentStatusEnum;
import com.matai.formula.enums.EquipmentTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.Map;

/**
 * 设备业务对象
 *
 * @author Matai
 * @date 2025-09-03
 */
@Data
@Schema(description = "设备业务对象")
public class EquipmentBo {

    /**
     * 主键ID（更新时必填）
     */
    @Schema(description = "主键ID")
    @Null(message = "ID必须为空", groups = Create.class)
    @NotNull(message = "ID不能为空", groups = Update.class)
    private Long id;

    /**
     * 设备名称
     */
    @Schema(description = "设备名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "设备名称不能为空")
    @Size(max = 100, message = "设备名称不能超过100个字符")
    private String equipmentName;

    /**
     * 设备编号
     */
    @Schema(description = "设备编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "设备编号不能为空")
    @Size(max = 50, message = "设备编号不能超过50个字符")
    private String equipmentCode;

    /**
     * 设备类型：1-称重，2-球磨，3-高搅，4-分散，5-挤出，6-离心，7-后混，8-磁选，9-中间体生产，10-检测压机
     */
    @Schema(description = "设备类型", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "设备类型不能为空")
    private EquipmentTypeEnum equipmentType;

    /**
     * 设备状态：1-正常使用，2-保养中，3-维修中，4-故障待修，5-停用，6-已报废
     */
    @Schema(description = "设备状态")
    private EquipmentStatusEnum equipmentStatus;

    /**
     * 所属工作台ID
     */
    @Schema(description = "所属工作台ID")
    private Long workstationId;

    /**
     * 所属部门ID
     */
    @Schema(description = "所属部门ID")
    private Long departmentId;

    /**
     * 设备管理员ID
     */
    @Schema(description = "设备管理员ID")
    private Long equipmentManagerId;

    /**
     * 设备负责人ID
     */
    @Schema(description = "设备负责人ID")
    private Long equipmentResponsibleId;

    /**
     * 其他信息（Map对象）
     */
    @Schema(description = "其他信息")
    private Map<String, Object> extraInfo;
}