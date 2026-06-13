package com.matai.formula.pojo.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 客户查询对象
 *
 * @author Matai
 * @date 2025-12-19
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "客户查询对象")
public class CustomerQuery extends BaseQuery {

    @Schema(description = "关键字（支持客户名称和代码模糊查询）")
    private String keyword;
}
