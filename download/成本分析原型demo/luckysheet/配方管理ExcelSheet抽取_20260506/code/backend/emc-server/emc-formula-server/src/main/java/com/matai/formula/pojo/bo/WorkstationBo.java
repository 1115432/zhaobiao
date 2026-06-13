package com.matai.formula.pojo.bo;

import com.matai.formula.enums.WorkstationTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 工作台业务对象
 *
 * @author Matai
 * @date 2025-09-04
 */
@Data
@Schema(description = "工作台业务对象")
public class WorkstationBo {

    /**
     * 主键ID（更新时必填）
     */
    @Schema(description = "主键ID")
    private Long id;

    /**
     * 工作台名称
     */
    @Schema(description = "工作台名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String workstationName;

    /**
     * 工作台类型：1-称重，2-球磨，3-高搅，4-分散，5-挤出，6-离心，7-后混，8-磁选，9-中间体生产，10-检测压机
     */
    @Schema(description = "工作台类型", requiredMode = Schema.RequiredMode.REQUIRED)
    private WorkstationTypeEnum workstationType;

    /**
     * IP地址
     */
    @Schema(description = "IP地址")
    private String ipAddress;

}