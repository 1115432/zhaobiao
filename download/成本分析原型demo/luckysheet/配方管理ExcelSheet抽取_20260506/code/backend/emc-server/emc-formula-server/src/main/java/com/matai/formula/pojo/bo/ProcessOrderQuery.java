package com.matai.formula.pojo.bo;

import com.matai.formula.enums.ProcessOrderStatusEnum;
import com.matai.formula.enums.ProcessTaskOrderType;
import com.matai.formula.enums.ProcessTaskTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 工序单分页查询参数
 *
 * @author Matai
 * @date 2026-02-26
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "工序单查询对象")
@Accessors(chain = true)
public class ProcessOrderQuery extends BaseQuery {

    @Schema(description = "工序单编号（模糊查询）")
    private String orderCode;

    @Schema(description = "工序单状态")
    private ProcessOrderStatusEnum status;

    @Schema(description = "工序类型")
    private ProcessTaskTypeEnum taskType;

    @Schema(description = "工位ID")
    private Long workstationId;

    @Schema(description = "订单类型")
    private ProcessTaskOrderType orderType;
}
