package com.matai.formula.service;

import com.matai.formula.pojo.dto.DelayApplyDto;
import com.matai.formula.pojo.dto.DelayApproveDto;

/**
 * 延期服务接口
 *
 * @author AI
 * @date 2026-01-05
 */
public interface IDelayService {

    /**
     * 申请延期
     *
     * @param dto 申请参数
     * @return 延期记录ID
     */
    Long apply(DelayApplyDto dto);

    /**
     * 审批延期
     *
     * @param dto 审批参数
     * @return 是否成功
     */
    Boolean approve(DelayApproveDto dto);
}
