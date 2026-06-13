package com.matai.formula.pojo.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 历史任务查询对象
 *
 * @author AI
 * @date 2025-12-12
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "历史任务查询对象")
@Accessors(chain = true)
public class HistoryTaskQuery extends BaseQuery {

    @Schema(description = "开始日期，格式：yyyy-MM-dd")
    private String startDate;

    @Schema(description = "结束日期，格式：yyyy-MM-dd")
    private String endDate;

    @Schema(description = "关键字（批号/产品代码/产品名称）")
    private String keyword;

    @Schema(description = "产品批号（精确搜索）")
    private String batchNo;

    @Schema(description = "产品型号/名称（模糊搜索）")
    private String productModel;

    @Schema(description = "产线")
    private String productionLine;

    @Schema(description = "任务类型（1配方单，2中间体单）")
    private Integer orderType;

    @Schema(description = "执行人ID")
    private Long executorId;

    @Schema(description = "状态过滤（4已完成，7已归档）")
    private Integer status;

    @Schema(description = "生产数量最小值")
    private Double quantityMin;

    @Schema(description = "生产数量最大值")
    private Double quantityMax;

    @Schema(description = "排序字段（completeTime/scheduleDate）")
    private String sortField;

    @Schema(description = "排序方向（asc/desc）")
    private String sortOrder;
}
