package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.entity.ProjectCategoryStageFormRef;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 项目分类阶段表单模板关联数据访问接口
 *
 * @author AI
 * @date 2026-01-09
 */
@Mapper
public interface ProjectCategoryStageFormRefMapper extends BaseMapper<ProjectCategoryStageFormRef> {

    /**
     * 根据阶段配置ID查询表单模板列表
     *
     * @param stageConfigId 阶段配置ID
     * @return 表单模板关联列表（按formOrder排序）
     */
    List<ProjectCategoryStageFormRef> selectByStageConfigId(@Param("stageConfigId") Long stageConfigId);

    /**
     * 根据阶段配置ID列表批量查询表单模板
     *
     * @param stageConfigIds 阶段配置ID列表
     * @return 表单模板关联列表
     */
    List<ProjectCategoryStageFormRef> selectByStageConfigIds(@Param("stageConfigIds") List<Long> stageConfigIds);

    /**
     * 根据阶段配置ID和表单模板ID查询关联记录
     *
     * @param stageConfigId 阶段配置ID
     * @param formTplId     表单模板ID
     * @return 表单模板关联实体
     */
    ProjectCategoryStageFormRef selectByStageAndForm(@Param("stageConfigId") Long stageConfigId,
                                                      @Param("formTplId") Long formTplId);

    /**
     * 统计阶段下的表单模板数量
     *
     * @param stageConfigId 阶段配置ID
     * @return 表单模板数量
     */
    Integer countByStageConfigId(@Param("stageConfigId") Long stageConfigId);

    /**
     * 统计项目分类下的表单模板总数
     *
     * @param projectCategoryId 项目分类ID
     * @return 表单模板总数
     */
    Integer countByProjectCategoryId(@Param("projectCategoryId") Long projectCategoryId);

    /**
     * 查询阶段下的最大排序值
     *
     * @param stageConfigId 阶段配置ID
     * @return 最大排序值
     */
    Integer selectMaxFormOrder(@Param("stageConfigId") Long stageConfigId);

    /**
     * 批量更新序号
     *
     * @param refs 表单模板关联列表
     */
    void batchUpdateSequenceNumber(@Param("refs") List<ProjectCategoryStageFormRef> refs);
}
