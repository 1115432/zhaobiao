package com.matai.formula.service;

import com.matai.formula.pojo.dto.ReviewHandleDto;

/**
 * 评审任务服务接口
 *
 * @author AI
 * @date 2026-01-05
 */
public interface IReviewService {

    /**
     * 处理评审（通过/驳回）
     *
     * @param dto 评审处理参数
     * @return 是否成功
     */
    Boolean handle(ReviewHandleDto dto);

    Long getPendingTaskId(Long projectFormId, Integer revision);
}
