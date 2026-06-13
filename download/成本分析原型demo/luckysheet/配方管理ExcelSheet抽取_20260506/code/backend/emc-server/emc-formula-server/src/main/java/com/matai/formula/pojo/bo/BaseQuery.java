package com.matai.formula.pojo.bo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.matai.core.domain.PageParam;
import com.matai.core.domain.SortParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @author liuchangxin
 * @date 2025/8/7
 */
@Getter
@Setter
public class BaseQuery {

    @Schema(description = "分页")
    private PageParam pageParam = new PageParam();

    @Schema(description = "排序")
    private SortParam sortParam;

    @JsonIgnore
    private List<SortParam.OrderItem> orderItems;
}
