package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.entity.ReviewTask;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 评审任务数据访问层
 *
 * @author AI
 * @date 2026-01-05
 */
@Mapper
public interface ReviewTaskMapper extends BaseMapper<ReviewTask> {

    /**
     * 根据表单实例ID查询评审任务列表
     *
     * @param projectFormId 表单实例ID
     * @return 评审任务列表
     */
    List<ReviewTask> listByProjectFormId(@Param("projectFormId") Long projectFormId);

    /**
     * 查询待评审任务
     *
     * @param projectFormId 表单实例ID
     * @param revision      修订版本
     * @return 待评审任务
     */
    ReviewTask getPendingTask(@Param("projectFormId") Long projectFormId, @Param("revision") Integer revision);
}
