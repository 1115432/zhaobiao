package com.matai.formula.pojo.bo;

import com.matai.formula.enums.WorkstationTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 工作台查询对象
 *
 * @author Matai
 * @date 2025-01-22
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "工作台查询对象")
@Accessors(chain = true)
public class WorkstationQuery extends BaseQuery {

    /**
     * 工作台名称（模糊查询）
     */
    @Schema(description = "工作台名称（模糊查询）")
    private String workstationName;

    /**
     * 工作台类型（完全匹配）
     */
    @Schema(description = "工作台类型（完全匹配）")
    private WorkstationTypeEnum workstationType;

    /**
     * IP地址（模糊查询）
     */
    @Schema(description = "IP地址（模糊查询）")
    private String ipAddress;
}