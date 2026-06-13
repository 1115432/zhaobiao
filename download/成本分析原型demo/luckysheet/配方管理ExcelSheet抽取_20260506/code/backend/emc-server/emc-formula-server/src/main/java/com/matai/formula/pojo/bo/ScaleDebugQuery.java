package com.matai.formula.pojo.bo;

import com.matai.formula.enums.DebugResultEnum;
import com.matai.formula.enums.DebugTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 电子秤调试记录分页查询参数
 *
 * @author Matai
 * @date 2026-02-26
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "电子秤调试查询对象")
@Accessors(chain = true)
public class ScaleDebugQuery extends BaseQuery {

    @Schema(description = "调试编号（模糊查询）")
    private String debugCode;

    @Schema(description = "设备名称（模糊查询）")
    private String deviceName;

    @Schema(description = "设备ID")
    private Long equipmentId;

    @Schema(description = "调试类型")
    private DebugTypeEnum debugType;

    @Schema(description = "调试结果")
    private DebugResultEnum debugResult;
}
