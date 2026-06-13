package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.bo.ProjectFormQuery;
import com.matai.formula.pojo.entity.ProjectForm;
import com.matai.formula.pojo.vo.ProjectFormListVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 项目表单实例数据访问层
 *
 * @author AI
 * @date 2026-01-05
 */
@Mapper
public interface ProjectFormMapper extends BaseMapper<ProjectForm> {

    /**
     * 分页查询项目表单实例列表
     *
     * @param query 查询条件
     * @return 项目表单实例列表
     */
    List<ProjectFormListVo> listByQuery(@Param("query") ProjectFormQuery query);

    /**
     * 根据项目ID查询表单实例列表
     *
     * @param projectId 项目ID
     * @return 表单实例列表
     */
    List<ProjectFormListVo> listByProjectId(@Param("projectId") Long projectId);

    /**
     * 批量插入项目表单实例
     *
     * @param forms 表单实例列表
     * @return 插入数量
     */
    int batchInsert(@Param("list") List<ProjectForm> forms);

    /**
     * 统计项目的延期任务数量
     * 延期条件：当前日期 > 计划完成时间 且 状态为"未完成"或"审核中"
     *
     * @param projectId 项目ID
     * @return 延期任务数量
     */
    Integer countDelayedTasks(@Param("projectId") Long projectId);

    /**
     * 统计项目的已完成任务数量
     *
     * @param projectId 项目ID
     * @return 已完成任务数量
     */
    Integer countCompletedTasks(@Param("projectId") Long projectId);

    /**
     * 统计项目的总任务数量
     *
     * @param projectId 项目ID
     * @return 总任务数量
     */
    Integer countTotalTasks(@Param("projectId") Long projectId);

    /**
     * 查询项目当前阶段下所有任务的最大计划完成时间
     *
     * @param projectId 项目ID
     * @param stageId 阶段ID
     * @return 最大计划完成时间
     */
    java.time.LocalDate getMaxPlanCompleteDateByStage(@Param("projectId") Long projectId, @Param("stageId") Long stageId);
}
