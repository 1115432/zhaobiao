package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 创建粒度分布数据BO
 *
 * @author Matai
 * @date 2025-08-04
 */
@Data
@Schema(description = "创建粒度分布数据请求对象")
public class PsdDto {

    @Schema(description = "粒度分布")
    private List<PsdDataDto> datas;
}
