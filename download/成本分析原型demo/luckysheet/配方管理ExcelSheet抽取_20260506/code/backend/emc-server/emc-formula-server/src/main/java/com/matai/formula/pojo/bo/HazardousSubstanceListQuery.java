package com.matai.formula.pojo.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "有害物质列表查询对象")
public class HazardousSubstanceListQuery extends BaseQuery {

    @Schema(description = "客户名称关键字")
    private String keyword;
}
