package com.matai.formula.pojo.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "有害物质查询对象")
public class HazardousSubstanceQuery extends BaseQuery {

    @Schema(description = "搜索关键词(客户名称/客户代码)")
    private String keyword;
}
