package com.matai.formula.pojo.vo;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 配方汇总值VO
 *
 * @author Matai
 * @date 2025-12-02
 */
@Data
@Builder
public class FormulaSummaryVo {
    /**
     * 配方ID
     */
    private Long formulaId;
    
    /**
     * 配比总和（所有材料占比的总和）
     */
    private BigDecimal total;
    
    /**
     * 脱模剂占比总和（包括中间体中的脱模剂）
     */
    private BigDecimal wax;
}
