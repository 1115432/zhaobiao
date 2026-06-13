package com.matai.formula.pojo.dto;

import com.matai.formula.enums.FormulaOrderStatusEnum;
import com.matai.formula.enums.ProcessTaskOrderType;
import lombok.Data;

import java.util.List;

/**
 * @author HuYiBao
 * @date 2025/9/25 9:30
 * @description
 */
@Data
public class ProcessTaskOrderDto {

    /**
     * 单据ID
     */
    private Long id;

    /**
     * 配方ID
     */
    private Long formulaId;

    /**
     * 中间体ID：实际上是原料ID
     */
    private Long materialId;

    /**
     * 批号
     */
    private String batchNo;

    /**
     * 配方名称：产品名称
     */
    private String formulaName;

    /**
     * 中间体名称
     */
    private String intermediateName;

    /**
     * 状态
     */
    private FormulaOrderStatusEnum status;

    /**
     * 扩展字段
     */
    private String json;

    /**
     * 订单类型：配方单/中间体单
     */
    private ProcessTaskOrderType orderType;

    /**
     * 下单人ID
     */
    private Long createBy;

    /**
     * 生产产线
     */
    private String productionLine;

    /**
     * 工序任务
     */
    private List<ProcessTaskDto> processTask;

}
