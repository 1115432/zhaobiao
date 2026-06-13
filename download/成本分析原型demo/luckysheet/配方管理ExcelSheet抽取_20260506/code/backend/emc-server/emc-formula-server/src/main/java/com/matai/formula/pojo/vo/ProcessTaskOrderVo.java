package com.matai.formula.pojo.vo;

import com.matai.formula.enums.FormulaOrderStatusEnum;
import com.matai.formula.enums.ProcessTaskOrderType;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @author HuYiBao
 * @date 2025/9/25 9:30
 * @description
 */
@Data
public class ProcessTaskOrderVo {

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
     * 订单类型：配方单/中间体单
     */
    private ProcessTaskOrderType orderType;

    /**
     * 工序任务
     */
    private List<ProcessTaskVo> processTask;

    /**
     * 扩展字段
     */
    private Map<String, Object> extractInfo;

    /**
     * 生产产线
     */
    private String productionLine;

}
