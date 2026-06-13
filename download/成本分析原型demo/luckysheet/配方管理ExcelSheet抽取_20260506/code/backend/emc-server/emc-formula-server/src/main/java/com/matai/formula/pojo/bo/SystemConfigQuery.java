package com.matai.formula.pojo.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 查询通用配置BO
 *
 * @author Matai
 * @date 2025-09-02
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "查询通用配置请求对象")
public class SystemConfigQuery extends BaseQuery {

    @Schema(description = "配置名称")
    private String name;
}