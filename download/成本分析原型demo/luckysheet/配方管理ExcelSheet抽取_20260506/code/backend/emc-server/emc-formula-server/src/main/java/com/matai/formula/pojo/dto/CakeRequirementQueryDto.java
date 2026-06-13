package com.matai.formula.pojo.dto;

import com.matai.core.domain.PageParam;
import lombok.Data;

/**
 * 打饼需求查询DTO
 *
 * @author AI
 * @date 2026-02-24
 */
@Data
public class CakeRequirementQueryDto {

    /** 需求类型：1-内部测试，2-客户送样 */
    private Integer reqType;

    /** 状态：1-待排产，2-已排产，3-生产中，4-已完成 */
    private Integer status;

    /** 分页参数 */
    private PageParam pageParam = new PageParam();
}
