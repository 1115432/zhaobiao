package com.matai.formula.pojo.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Map;

/**
 * @author HuYiBao
 * @data 2025/9/10 16:04
 * @description
 */
@Data
@Schema(description = "中间体下达请求对象")
public class IntermediateOrderBo {

    @NotNull(message = "中间体ID不能为空")
    @Schema(description = "中间体ID")
    private Long intermediateId;

    @Schema(description = "中间体下达数据")
    private Map<String, Object> orderData;

}
